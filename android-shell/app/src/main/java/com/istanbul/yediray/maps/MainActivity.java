package com.istanbul.yediray.maps;

import android.Manifest;
import android.app.Activity;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.BitmapFactory;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.speech.tts.Voice;
import android.view.View;
import android.view.WindowManager;
import android.webkit.GeolocationPermissions;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.ImageView;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class MainActivity extends Activity {
    private static final int REQ_PERMISSIONS = 1001;
    private static final int REQ_NOTIFICATION = 1002;
    private static final String CHANNEL_ID = "yediray-duyurular";
    private WebView webView;
    private ImageView splash;
    private long splashShownAt;
    private int notificationSeq = 1;
    // Native TTS: WebView speechSynthesis Android'de ses üretemediği için
    // Dinle/navigasyon sesi buradan konuşur (JS: YediRayNative.speak).
    private TextToSpeech tts;
    private volatile boolean ttsReady = false;
    private volatile boolean ttsTurkishOk = false;
    private final List<String[]> pendingUtterances = new ArrayList<>();
    // Pusula kalibrasyonu: manyetik sensör doğruluğu (JS: startCompassAccuracy).
    private SensorManager sensorManager;
    private Sensor compassSensor;
    private volatile int compassAccuracy = -1; // -1 bilinmiyor, 0..3 Android
    private volatile boolean compassAccuracyWanted = false;
    private boolean compassAccuracyRegistered = false;
    // GitHub güncelleme sistemi (JS: getUpdateState/checkForUpdates/...).
    private UpdateManager updateManager;

    private final SensorEventListener compassAccuracyListener = new SensorEventListener() {
        @Override public void onSensorChanged(SensorEvent event) {
            if (event.accuracy >= 0) setCompassAccuracy(event.accuracy);
        }
        @Override public void onAccuracyChanged(Sensor sensor, int accuracy) {
            setCompassAccuracy(accuracy);
        }
    };

    private void setCompassAccuracy(int accuracy) {
        int value = Math.max(0, Math.min(3, accuracy));
        if (value == compassAccuracy) return;
        compassAccuracy = value;
        if (webView != null) {
            runOnUiThread(() -> webView.evaluateJavascript(
                    "window.__yrCompassAccuracy && window.__yrCompassAccuracy(" + value + ")", null));
        }
    }

    private synchronized void registerCompassAccuracy() {
        if (compassAccuracyRegistered) return;
        if (sensorManager == null) {
            sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        }
        if (sensorManager == null) return;
        compassSensor = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
        if (compassSensor == null) {
            compassSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR);
        }
        if (compassSensor == null) return;
        compassAccuracyRegistered = sensorManager.registerListener(
                compassAccuracyListener, compassSensor, SensorManager.SENSOR_DELAY_UI);
    }

    private synchronized void unregisterCompassAccuracy() {
        if (sensorManager != null && compassAccuracyRegistered) {
            sensorManager.unregisterListener(compassAccuracyListener);
        }
        compassAccuracyRegistered = false;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        splashShownAt = System.currentTimeMillis();

        FrameLayout root = new FrameLayout(this);
        webView = new WebView(this);
        root.addView(webView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        splash = new ImageView(this);
        splash.setImageResource(R.drawable.splash);
        splash.setScaleType(ImageView.ScaleType.CENTER_CROP);
        root.addView(splash, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        setContentView(root);

        createNotificationChannel();
        updateManager = new UpdateManager(this);
        updateManager.setListener(json -> runOnUiThread(() -> {
            if (webView != null) {
                webView.evaluateJavascript(
                        "window.__yrUpdateState && window.__yrUpdateState("
                                + org.json.JSONObject.quote(json) + ")", null);
            }
        }));
        initTts();
        setupWebView();
        requestStartupPermissions();
        webView.loadUrl("file:///android_asset/index.html");
    }

    private void setupWebView() {
        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setGeolocationEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        webView.setBackgroundColor(0xFFEFF6F7);
        webView.addJavascriptInterface(new NativeBridge(), "YediRayNative");

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onGeolocationPermissionsShowPrompt(String origin, GeolocationPermissions.Callback callback) {
                callback.invoke(origin, hasLocationPermission(), false);
                if (!hasLocationPermission()) requestStartupPermissions();
            }
            @Override
            public void onPermissionRequest(PermissionRequest request) {
                runOnUiThread(() -> request.grant(request.getResources()));
            }
        });

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                String url = uri.toString();
                if (url.startsWith("file:///android_asset/") || url.startsWith("about:") || url.startsWith("data:")) {
                    return false;
                }
                // Dış bağlantılar (Google/Yandex/tarife/mailto/tel) sistemde açılır.
                try {
                    Intent intent;
                    if (url.startsWith("intent:")) {
                        intent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME);
                    } else {
                        intent = new Intent(Intent.ACTION_VIEW, uri);
                    }
                    startActivity(intent);
                } catch (Exception ignored) { }
                return true;
            }

            @Override
            public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
                injectPolyfills();
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                injectPolyfills();
                if (updateManager != null) {
                    updateManager.pushState();
                    updateManager.maybeAutoCheck();
                }
                long elapsed = System.currentTimeMillis() - splashShownAt;
                long delay = Math.max(0, 2500 - elapsed);
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    if (splash != null) splash.setVisibility(View.GONE);
                }, delay);
            }
        });
    }

    private void injectPolyfills() {
        String js = "(function(){"
            + "if(window.__yrNativeReady)return;window.__yrNativeReady=true;"
            + "function YRNotification(title,opts){opts=opts||{};"
            + "try{YediRayNative.notify(String(title||''),String(opts.body||''));}catch(e){}"
            + "this.title=title;this.body=opts.body||'';this.tag=opts.tag||'';"
            + "this.onclick=null;this.onclose=null;}"
            + "YRNotification.prototype.close=function(){};"
            + "YRNotification.prototype.addEventListener=function(){};"
            + "YRNotification.prototype.removeEventListener=function(){};"
            + "Object.defineProperty(YRNotification,'permission',{get:function(){"
            + "try{return YediRayNative.hasNotificationPermission()?'granted':'default';}catch(e){return 'default';}}});"
            + "YRNotification.requestPermission=function(cb){"
            + "return new Promise(function(resolve){window.__yrNotifResolve=resolve;"
            + "try{YediRayNative.requestNotificationPermission();}catch(e){resolve('denied');}"
            + "if(cb){window.__yrNotifCb=cb;}});};"
            + "window.__yrNotifPerm=function(p){"
            + "if(window.__yrNotifResolve){window.__yrNotifResolve(p);window.__yrNotifResolve=null;}"
            + "if(window.__yrNotifCb){window.__yrNotifCb(p);window.__yrNotifCb=null;}};"
            + "window.Notification=YRNotification;"
            + "try{if(!navigator.wakeLock){navigator.wakeLock={request:function(){"
            + "try{YediRayNative.setKeepScreenOn(true);}catch(e){}"
            + "return Promise.resolve({release:function(){try{YediRayNative.setKeepScreenOn(false);}catch(e){}return Promise.resolve();},addEventListener:function(){}});}};}}catch(e){}"
            + "})();";
        webView.evaluateJavascript(js, null);
    }

    public class NativeBridge {
        @JavascriptInterface
        public void notify(String title, String body) {
            runOnUiThread(() -> showNotification(title, body));
        }
        @JavascriptInterface
        public boolean hasNotificationPermission() {
            if (Build.VERSION.SDK_INT < 33) return true;
            return checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
        }
        @JavascriptInterface
        public void requestNotificationPermission() {
            runOnUiThread(() -> {
                if (Build.VERSION.SDK_INT >= 33 && !hasNotificationPermission()) {
                    requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQ_NOTIFICATION);
                } else {
                    webView.evaluateJavascript("window.__yrNotifPerm && window.__yrNotifPerm('granted')", null);
                }
            });
        }

        @JavascriptInterface
        public boolean isTtsAvailable() {
            return ttsReady && ttsTurkishOk;
        }
        @JavascriptInterface
        public boolean speak(String text, double rate, double pitch, String id) {
            if (text == null || text.trim().isEmpty()) return false;
            final String uid = (id == null || id.isEmpty()) ? "yr" : id;
            synchronized (pendingUtterances) {
                if (!ttsReady) {
                    // Motor hâlâ açılıyor: sıraya al, hazır olunca konuş.
                    pendingUtterances.clear();
                    pendingUtterances.add(new String[]{text, String.valueOf(rate),
                            String.valueOf(pitch), uid});
                    return true;
                }
            }
            if (!ttsTurkishOk || tts == null) return false;
            runOnUiThread(() -> speakNow(text, (float) rate, (float) pitch, uid));
            return true;
        }
        @JavascriptInterface
        public void stopSpeaking() {
            synchronized (pendingUtterances) { pendingUtterances.clear(); }
            if (tts != null) tts.stop();
        }
        @JavascriptInterface
        public void startCompassAccuracy() {
            compassAccuracyWanted = true;
            runOnUiThread(() -> registerCompassAccuracy());
        }
        @JavascriptInterface
        public String getCompassAccuracy() {
            // Bilinmiyorsa boş: JS bunu "ölçülemedi" sayar, 0 (güvenilir
            // değil) ile karıştırmaz.
            return compassAccuracy >= 0 ? String.valueOf(compassAccuracy) : "";
        }
        @JavascriptInterface
        public String getUpdateState() {
            return updateManager != null ? updateManager.stateJson() : "{\"native\":true}";
        }
        @JavascriptInterface
        public void checkForUpdates() {
            if (updateManager != null) updateManager.checkManually();
        }
        @JavascriptInterface
        public void downloadUpdate() {
            if (updateManager != null) updateManager.download();
        }
        @JavascriptInterface
        public void installUpdate() {
            runOnUiThread(() -> { if (updateManager != null) updateManager.install(); });
        }
        @JavascriptInterface
        public void setUpdateAutoCheck(boolean on) {
            if (updateManager != null) updateManager.setAutoCheck(on);
        }
        @JavascriptInterface
        public void setUpdateAutoDownload(boolean on) {
            if (updateManager != null) updateManager.setAutoDownload(on);
        }
@JavascriptInterface
        public void fetchLiveBuses(String hatKodu, String requestId) {
            // Canlı İETT araç konumu: SOAP isteği native tarafta yapılır
            // (WebView/tarayıcı CORS'una takılmaz), sonuç JS'e JSON olarak döner.
            final String hat = hatKodu == null ? "" : hatKodu.trim();
            final String reqId = requestId == null ? "" : requestId;
            if (!hat.matches("[A-Za-z0-9ÇĞİÖŞÜçğıöşü]{1,8}")) {
                liveBusCallback(reqId, null);
                return;
            }
            new Thread(() -> {
                String result = null;
                HttpURLConnection conn = null;
                try {
                    String body = "<?xml version=\"1.0\" encoding=\"utf-8\"?>"
                            + "<soap:Envelope xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\"><soap:Body>"
                            + "<GetHatOtoKonum_json xmlns=\"http://tempuri.org/\"><HatKodu>"
                            + hat + "</HatKodu></GetHatOtoKonum_json>"
                            + "</soap:Body></soap:Envelope>";
                    conn = (HttpURLConnection) new URL(
                            "https://api.ibb.gov.tr/iett/FiloDurum/SeferGerceklesme.asmx").openConnection();
                    conn.setRequestMethod("POST");
                    conn.setConnectTimeout(12000);
                    conn.setReadTimeout(15000);
                    conn.setDoOutput(true);
                    conn.setRequestProperty("Content-Type", "text/xml; charset=utf-8");
                    conn.setRequestProperty("SOAPAction", "http://tempuri.org/GetHatOtoKonum_json");
                    try (OutputStream os = conn.getOutputStream()) {
                        os.write(body.getBytes(StandardCharsets.UTF_8));
                    }
                    if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                        StringBuilder sb = new StringBuilder();
                        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                                conn.getInputStream(), StandardCharsets.UTF_8))) {
                            String line;
                            while ((line = br.readLine()) != null) sb.append(line);
                        }
                        String xml = sb.toString();
                        int a = xml.indexOf("<GetHatOtoKonum_jsonResult>");
                        int b = xml.indexOf("</GetHatOtoKonum_jsonResult>");
                        if (a >= 0 && b > a) {
                            result = xml.substring(a + 27, b)
                                    .replace("&quot;", "\"").replace("&amp;", "&")
                                    .replace("&lt;", "<").replace("&gt;", ">");
                            if (!result.trim().startsWith("[")) result = null;
                        }
                    }
                } catch (Exception ignored) {
                    result = null;
                } finally {
                    if (conn != null) conn.disconnect();
                }
                liveBusCallback(reqId, result);
            }).start();
        }
        private void liveBusCallback(String reqId, String json) {
            runOnUiThread(() -> {
                if (webView != null) {
                    webView.evaluateJavascript(
                            "window.__yrLiveBuses && window.__yrLiveBuses("
                                    + org.json.JSONObject.quote(reqId) + ","
                                    + (json == null ? "null" : org.json.JSONObject.quote(json))
                                    + ")", null);
                }
            });
        }
        @JavascriptInterface
        public void exitApp() {
            runOnUiThread(() -> finishAndRemoveTask());
        }
        @JavascriptInterface
        public void setKeepScreenOn(boolean on) {
            runOnUiThread(() -> {
                if (on) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            });
        }
    }


    private void initTts() {
        tts = new TextToSpeech(this, status -> {
            if (status != TextToSpeech.SUCCESS || tts == null) {
                ttsReady = true; ttsTurkishOk = false;
                flushPendingUtterances();
                return;
            }
            Locale tr = new Locale("tr", "TR");
            int lang = tts.setLanguage(tr);
            ttsTurkishOk = lang != TextToSpeech.LANG_MISSING_DATA
                    && lang != TextToSpeech.LANG_NOT_SUPPORTED;
            if (ttsTurkishOk) pickBestTurkishVoice(tr);
            tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                @Override public void onStart(String id) { ttsEvent(id, "start"); }
                @Override public void onDone(String id) { ttsEvent(id, "done"); }
                @Override public void onError(String id) { ttsEvent(id, "error"); }
                @Override public void onError(String id, int code) { ttsEvent(id, "error"); }
                @Override public void onStop(String id, boolean interrupted) { ttsEvent(id, "done"); }
            });
            ttsReady = true;
            flushPendingUtterances();
        });
    }

    private void pickBestTurkishVoice(Locale tr) {
        try {
            Set<Voice> voices = tts.getVoices();
            if (voices == null) return;
            Voice best = null; int bestScore = Integer.MIN_VALUE;
            for (Voice v : voices) {
                Locale l = v.getLocale();
                if (l == null || !"tr".equals(l.getLanguage())) continue;
                int score = v.getQuality() * 10 - v.getLatency();
                if (!v.isNetworkConnectionRequired()) score += 50; // çevrimdışı ses yeğlenir
                if (v.getFeatures() != null
                        && v.getFeatures().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)) {
                    score -= 1000;
                }
                if (score > bestScore) { bestScore = score; best = v; }
            }
            if (best != null) tts.setVoice(best);
        } catch (Exception ignored) { }
    }

    private void flushPendingUtterances() {
        List<String[]> copy;
        synchronized (pendingUtterances) {
            copy = new ArrayList<>(pendingUtterances);
            pendingUtterances.clear();
        }
        for (String[] u : copy) {
            if (ttsTurkishOk && tts != null) {
                speakNow(u[0], Float.parseFloat(u[1]), Float.parseFloat(u[2]), u[3]);
            } else {
                ttsEvent(u[3], "error");
            }
        }
    }

    private void speakNow(String text, float rate, float pitch, String id) {
        if (tts == null) { ttsEvent(id, "error"); return; }
        tts.setSpeechRate(rate > 0 ? rate : 1.0f);
        tts.setPitch(pitch > 0 ? pitch : 1.0f);
        // QUEUE_FLUSH: yeni yönlendirme eskisini keser (eski cancel davranışı).
        int r = tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, id);
        if (r != TextToSpeech.SUCCESS) ttsEvent(id, "error");
    }

    private void ttsEvent(String id, String ev) {
        if (webView == null || id == null) return;
        String safe = id.replaceAll("[^A-Za-z0-9_-]", "");
        runOnUiThread(() -> webView.evaluateJavascript(
                "window.__yrTtsEvent && window.__yrTtsEvent('" + safe + "','" + ev + "')", null));
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager nm = getSystemService(NotificationManager.class);
            if (nm != null && nm.getNotificationChannel(CHANNEL_ID) == null) {
                NotificationChannel ch = new NotificationChannel(
                        CHANNEL_ID, "YediRay Duyuruları", NotificationManager.IMPORTANCE_DEFAULT);
                ch.setDescription("Metro İstanbul duyuru bildirimleri");
                nm.createNotificationChannel(ch);
            }
        }
    }

    private void showNotification(String title, String body) {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (nm == null) return;
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        android.app.Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new android.app.Notification.Builder(this, CHANNEL_ID)
                : new android.app.Notification.Builder(this);
        b.setSmallIcon(R.mipmap.ic_launcher)
         .setLargeIcon(BitmapFactory.decodeResource(getResources(), R.mipmap.ic_launcher))
         .setContentTitle(title)
         .setContentText(body)
         .setStyle(new android.app.Notification.BigTextStyle().bigText(body))
         .setContentIntent(pi)
         .setAutoCancel(true);
        try { nm.notify(notificationSeq++, b.build()); } catch (SecurityException ignored) { }
    }

    private boolean hasLocationPermission() {
        return checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
            || checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestStartupPermissions() {
        List<String> need = new ArrayList<>();
        if (!hasLocationPermission()) {
            need.add(Manifest.permission.ACCESS_FINE_LOCATION);
            need.add(Manifest.permission.ACCESS_COARSE_LOCATION);
        }
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            need.add(Manifest.permission.POST_NOTIFICATIONS);
        }
        if (!need.isEmpty()) requestPermissions(need.toArray(new String[0]), REQ_PERMISSIONS);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_NOTIFICATION) {
            boolean granted = grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED;
            webView.evaluateJavascript(
                    "window.__yrNotifPerm && window.__yrNotifPerm('" + (granted ? "granted" : "denied") + "')", null);
        }
    }

    @Override
    public void onBackPressed() {
        if (webView == null) { super.onBackPressed(); return; }
        // Geri tuşunu sayfa katmanları yönetir (ayarlar, duyurular, rota,
        // navigasyon...); açık katman yoksa sayfa çıkış onayı gösterir ve
        // "Evet" köprüden exitApp() çağırır. Fonksiyon yoksa/hata verirse
        // eski davranış: WebView geçmişi, yoksa uygulamayı kapat.
        webView.evaluateJavascript(
                "(function(){try{return window.__yrHandleBack?String(window.__yrHandleBack()):'false';}"
                        + "catch(e){return 'false';}})()",
                value -> {
                    if (!"\"true\"".equals(value)) {
                        if (webView.canGoBack()) webView.goBack();
                        else super.onBackPressed();
                    }
                });
    }

    @Override
    protected void onDestroy() {
        unregisterCompassAccuracy();
        if (updateManager != null) updateManager.shutdown();
        if (tts != null) { tts.stop(); tts.shutdown(); tts = null; }
        super.onDestroy();
    }

    @Override
    protected void onPause() {
        unregisterCompassAccuracy();
        super.onPause();
        if (webView != null) webView.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) webView.onResume();
        if (compassAccuracyWanted) registerCompassAccuracy();
        if (updateManager != null) {
            updateManager.pushState();
            updateManager.maybeAutoCheck();
        }
    }
}
