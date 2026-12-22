package com.istanbul.yediray.maps;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;

import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * GitHub Releases update system. Manual check always allowed; auto-check
 * throttled to once per 6h; auto-download only when the user enabled it.
 * A downloaded APK is offered for install only after package name,
 * higher versionCode and signing-certificate match are verified.
 * Android still asks the user for final install confirmation.
 */
final class UpdateManager {
    interface Listener { void onUpdateState(String json); }

    private static final String API_URL =
            "https://api.github.com/repos/Erdincozy/YediRay/releases/latest";
    private static final String PREFS = "yediray_updates";
    private static final long AUTO_CHECK_INTERVAL_MS = 6L * 60 * 60 * 1000;

    private final Activity activity;
    private final SharedPreferences prefs;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile Listener listener;

    private volatile boolean checking = false;
    private volatile boolean downloading = false;
    private volatile int progress = -1;
    private volatile String error = "";
    private volatile String status = "";

    UpdateManager(Activity activity) {
        this.activity = activity;
        this.prefs = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        // A downloaded file for an already-installed (or older) version is stale.
        String dlVersion = prefs.getString("downloadedVersion", "");
        if (!dlVersion.isEmpty()
                && UpdateLogic.compareVersions(dlVersion, currentVersion()) <= 0) {
            clearDownloaded();
        }
    }

    void setListener(Listener listener) { this.listener = listener; }

    String currentVersion() {
        try {
            PackageInfo info = activity.getPackageManager()
                    .getPackageInfo(activity.getPackageName(), 0);
            return info.versionName != null ? info.versionName : "";
        } catch (Exception e) {
            return "";
        }
    }

    private long currentVersionCode() {
        try {
            PackageInfo info = activity.getPackageManager()
                    .getPackageInfo(activity.getPackageName(), 0);
            return Build.VERSION.SDK_INT >= 28 ? info.getLongVersionCode() : info.versionCode;
        } catch (Exception e) {
            return 0;
        }
    }

    boolean autoCheck() { return prefs.getBoolean("autoCheck", true); }
    boolean autoDownload() { return prefs.getBoolean("autoDownload", false); }

    void setAutoCheck(boolean on) {
        prefs.edit().putBoolean("autoCheck", on).apply();
        pushState();
        if (on) maybeAutoCheck();
    }

    void setAutoDownload(boolean on) {
        prefs.edit().putBoolean("autoDownload", on).apply();
        pushState();
        if (on && isAvailable() && !isDownloaded()) download();
    }

    private String latestVersion() { return prefs.getString("latestVersion", ""); }

    private boolean isAvailable() {
        String latest = latestVersion();
        return !latest.isEmpty()
                && UpdateLogic.compareVersions(latest, currentVersion()) > 0
                && !prefs.getString("assetUrl", "").isEmpty();
    }

    private File downloadedFile() {
        String path = prefs.getString("downloadedPath", "");
        return path.isEmpty() ? null : new File(path);
    }

    private boolean isDownloaded() {
        File f = downloadedFile();
        String v = prefs.getString("downloadedVersion", "");
        return f != null && f.isFile() && f.length() > 0
                && UpdateLogic.compareVersions(v, currentVersion()) > 0;
    }

    void maybeAutoCheck() {
        if (!autoCheck() || checking || downloading) return;
        long lastAttempt = prefs.getLong("lastAutoAttempt", 0);
        if (System.currentTimeMillis() - lastAttempt < AUTO_CHECK_INTERVAL_MS) {
            // Still honour auto-download for a previously found update.
            if (autoDownload() && isAvailable() && !isDownloaded()) download();
            return;
        }
        prefs.edit().putLong("lastAutoAttempt", System.currentTimeMillis()).apply();
        check(false);
    }

    void checkManually() { check(true); }

    private void check(boolean manual) {
        if (checking || downloading) { pushState(); return; }
        checking = true;
        error = "";
        status = "GitHub’da yeni sürüm denetleniyor…";
        pushState();
        executor.execute(() -> {
            try {
                String body = httpGet(API_URL);
                UpdateLogic.Release rel = UpdateLogic.parseRelease(body);
                if (rel == null || rel.version == null) {
                    throw new Exception("Sürüm bilgisi okunamadı.");
                }
                prefs.edit()
                        .putString("latestVersion", rel.version)
                        .putString("assetName", rel.assetName != null ? rel.assetName : "")
                        .putString("assetUrl", rel.assetUrl != null ? rel.assetUrl : "")
                        .putLong("assetSize", rel.assetSize)
                        .putLong("lastCheck", System.currentTimeMillis())
                        .apply();
                int cmp = UpdateLogic.compareVersions(rel.version, currentVersion());
                if (cmp > 0 && (rel.assetUrl == null || rel.assetUrl.isEmpty())) {
                    error = "Yeni sürüm var (v" + rel.version
                            + ") ancak indirilebilir APK bulunamadı.";
                    status = error;
                } else if (cmp > 0) {
                    status = "Yeni sürüm var: v" + rel.version + ".";
                } else {
                    // Same or older on GitHub (e.g. v7.14.17 while running
                    // v7.14.23): up to date, never offer a downgrade.
                    status = "Uygulama güncel (v" + currentVersion() + ").";
                    if (!isDownloaded()) clearDownloaded();
                }
                checking = false;
                pushState();
                if (cmp > 0 && autoDownload() && isAvailable() && !isDownloaded()) {
                    download();
                }
            } catch (Exception e) {
                checking = false;
                error = friendlyError(e);
                status = error;
                pushState();
            }
        });
    }

    void download() {
        if (downloading || checking) { pushState(); return; }
        if (!isAvailable()) {
            status = "İndirilecek güncelleme yok. Önce güncellemeleri denetleyin.";
            pushState();
            return;
        }
        if (isDownloaded()) { pushState(); return; }
        downloading = true;
        progress = 0;
        error = "";
        status = "Güncelleme indiriliyor…";
        pushState();
        final String url = prefs.getString("assetUrl", "");
        final String version = latestVersion();
        final long expectedSize = prefs.getLong("assetSize", 0);
        executor.execute(() -> {
            File dir = new File(activity.getFilesDir(), "updates");
            File part = new File(dir, "YediRay-v" + version + ".apk.part");
            File target = new File(dir, "YediRay-v" + version + ".apk");
            try {
                if (!dir.exists() && !dir.mkdirs()) throw new Exception("Depolama açılamadı.");
                downloadTo(url, part, expectedSize);
                if (expectedSize > 0 && part.length() != expectedSize) {
                    throw new Exception("İndirilen dosya boyutu beklenenle uyuşmuyor.");
                }
                verifyApk(part, version);
                if (target.exists() && !target.delete()) throw new Exception("Eski dosya silinemedi.");
                if (!part.renameTo(target)) throw new Exception("Dosya hazırlanamadı.");
                prefs.edit()
                        .putString("downloadedPath", target.getAbsolutePath())
                        .putString("downloadedVersion", version)
                        .apply();
                downloading = false;
                progress = 100;
                status = "Güncelleme indirildi ve doğrulandı. Kurulum Android onayıyla yapılır.";
                pushState();
            } catch (Exception e) {
                // Partial/invalid downloads never stay behind as installable.
                try { if (part.exists()) part.delete(); } catch (Exception ignored) { }
                downloading = false;
                progress = -1;
                error = friendlyError(e);
                status = error;
                pushState();
            }
        });
    }

    private void downloadTo(String url, File part, long expectedSize) throws Exception {
        HttpURLConnection conn = open(url);
        try {
            int code = conn.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) {
                throw new Exception("İndirme başarısız (HTTP " + code + ").");
            }
            long total = conn.getContentLengthLong();
            if (total <= 0) total = expectedSize;
            long done = 0;
            int lastPushed = -1;
            try (InputStream in = conn.getInputStream();
                 FileOutputStream out = new FileOutputStream(part)) {
                byte[] buf = new byte[64 * 1024];
                int n;
                while ((n = in.read(buf)) != -1) {
                    out.write(buf, 0, n);
                    done += n;
                    if (total > 0) {
                        int p = (int) Math.min(100, done * 100 / total);
                        if (p != lastPushed) {
                            lastPushed = p;
                            progress = p;
                            status = "Güncelleme indiriliyor · %" + p;
                            pushState();
                        }
                    }
                }
                out.flush();
            }
        } finally {
            conn.disconnect();
        }
    }

    private void verifyApk(File apk, String expectedVersion) throws Exception {
        PackageManager pm = activity.getPackageManager();
        int flags = Build.VERSION.SDK_INT >= 28
                ? PackageManager.GET_SIGNING_CERTIFICATES
                : PackageManager.GET_SIGNATURES;
        PackageInfo archive = pm.getPackageArchiveInfo(apk.getAbsolutePath(), flags);
        if (archive == null) throw new Exception("İndirilen dosya geçerli bir APK değil.");
        if (!activity.getPackageName().equals(archive.packageName)) {
            throw new Exception("İndirilen APK bu uygulamaya ait değil.");
        }
        long archiveCode = Build.VERSION.SDK_INT >= 28
                ? archive.getLongVersionCode() : archive.versionCode;
        if (archiveCode <= currentVersionCode()) {
            throw new Exception("İndirilen sürüm geçerli sürümden yeni değil.");
        }
        if (archive.versionName != null
                && UpdateLogic.compareVersions(archive.versionName, expectedVersion) != 0) {
            throw new Exception("İndirilen sürüm beklenen sürümle uyuşmuyor.");
        }
        PackageInfo installed = pm.getPackageInfo(activity.getPackageName(), flags);
        Set<String> archiveCerts = certDigests(archive);
        Set<String> installedCerts = certDigests(installed);
        if (archiveCerts.isEmpty() || !archiveCerts.equals(installedCerts)) {
            throw new Exception("İndirilen APK’nın imzası bu uygulamayla uyuşmuyor.");
        }
    }

    private static Set<String> certDigests(PackageInfo info) throws Exception {
        Set<String> out = new HashSet<>();
        Signature[] sigs = null;
        if (Build.VERSION.SDK_INT >= 28 && info.signingInfo != null) {
            sigs = info.signingInfo.getApkContentsSigners();
        } else {
            sigs = info.signatures;
        }
        if (sigs == null) return out;
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        for (Signature s : sigs) {
            byte[] digest = md.digest(s.toByteArray());
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) sb.append(String.format("%02x", b));
            out.add(sb.toString());
            md.reset();
        }
        return out;
    }

    void install() {
        if (!isDownloaded()) {
            status = "Kurulacak indirilmiş güncelleme yok.";
            pushState();
            return;
        }
        if (Build.VERSION.SDK_INT >= 26
                && !activity.getPackageManager().canRequestPackageInstalls()) {
            status = "Kurulum için Android’in “bilinmeyen uygulama kurma” iznini vermeniz gerekiyor.";
            pushState();
            try {
                Intent intent = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:" + activity.getPackageName()));
                activity.startActivity(intent);
            } catch (Exception ignored) { }
            return;
        }
        File file = downloadedFile();
        Uri uri = new Uri.Builder()
                .scheme("content")
                .authority(UpdateFileProvider.AUTHORITY)
                .appendPath(file.getName())
                .build();
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(uri, "application/vnd.android.package-archive");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            activity.startActivity(intent);
            status = "Kurulum ekranı açıldı; Android son onayı isteyecek.";
        } catch (Exception e) {
            error = "Kurulum ekranı açılamadı.";
            status = error;
        }
        pushState();
    }

    private void clearDownloaded() {
        File f = downloadedFile();
        try { if (f != null && f.exists()) f.delete(); } catch (Exception ignored) { }
        prefs.edit().remove("downloadedPath").remove("downloadedVersion").apply();
    }

    private String httpGet(String url) throws Exception {
        HttpURLConnection conn = open(url);
        try {
            int code = conn.getResponseCode();
            if (code == 403 || code == 429) {
                throw new Exception("GitHub denetim sınırına ulaşıldı; biraz sonra tekrar deneyin.");
            }
            if (code != HttpURLConnection.HTTP_OK) {
                throw new Exception("Güncelleme denetimi başarısız (HTTP " + code + ").");
            }
            try (InputStream in = conn.getInputStream()) {
                byte[] buf = new byte[64 * 1024];
                StringBuilder sb = new StringBuilder();
                int n;
                while ((n = in.read(buf)) != -1) {
                    sb.append(new String(buf, 0, n, "UTF-8"));
                    if (sb.length() > 2_000_000) throw new Exception("Yanıt çok büyük.");
                }
                return sb.toString();
            }
        } finally {
            conn.disconnect();
        }
    }

    private HttpURLConnection open(String url) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(30000);
        conn.setInstanceFollowRedirects(true);
        conn.setRequestProperty("Accept", "application/vnd.github+json");
        conn.setRequestProperty("User-Agent", "YediRay/" + currentVersion());
        return conn;
    }

    private static String friendlyError(Exception e) {
        String m = e.getMessage();
        if (m != null && (m.contains("Unable to resolve host")
                || m.contains("failed to connect") || m.contains("timeout")
                || m.contains("Network is unreachable"))) {
            return "İnternet bağlantısı yok; güncelleme denetlenemedi.";
        }
        return m != null && !m.isEmpty() ? m : "Güncelleme işlemi başarısız oldu.";
    }

    String stateJson() {
        try {
            JSONObject o = new JSONObject();
            o.put("native", true);
            o.put("currentVersion", currentVersion());
            o.put("currentVersionCode", currentVersionCode());
            o.put("latestVersion", latestVersion());
            o.put("available", isAvailable());
            o.put("checking", checking);
            o.put("downloading", downloading);
            o.put("progress", progress);
            o.put("downloaded", isDownloaded());
            o.put("downloadedVersion", prefs.getString("downloadedVersion", ""));
            o.put("error", error);
            o.put("status", status);
            o.put("lastCheck", prefs.getLong("lastCheck", 0));
            o.put("autoCheck", autoCheck());
            o.put("autoDownload", autoDownload());
            o.put("canInstall", Build.VERSION.SDK_INT < 26
                    || activity.getPackageManager().canRequestPackageInstalls());
            return o.toString();
        } catch (Exception e) {
            return "{\"native\":true}";
        }
    }

    void pushState() {
        Listener l = listener;
        if (l != null) l.onUpdateState(stateJson());
    }

    void shutdown() {
        executor.shutdownNow();
    }
}
