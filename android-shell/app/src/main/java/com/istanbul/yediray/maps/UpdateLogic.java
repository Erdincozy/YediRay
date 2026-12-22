package com.istanbul.yediray.maps;

import org.json.JSONArray;
import org.json.JSONObject;

/** Pure update-decision logic (unit-testable without Android UI). */
final class UpdateLogic {
    static final class Release {
        String version;
        String assetName;
        String assetUrl;
        long assetSize;
    }

    private UpdateLogic() {}

    static int[] parseVersion(String raw) {
        if (raw == null) return null;
        String v = raw.trim();
        if (v.startsWith("v") || v.startsWith("V")) v = v.substring(1);
        int dash = v.indexOf('-');
        if (dash >= 0) v = v.substring(0, dash);
        String[] parts = v.split("\\.");
        if (parts.length == 0 || parts.length > 4) return null;
        int[] out = new int[4];
        for (int i = 0; i < parts.length; i++) {
            if (parts[i].isEmpty()) return null;
            try {
                out[i] = Integer.parseInt(parts[i]);
            } catch (NumberFormatException e) {
                return null;
            }
            if (out[i] < 0) return null;
        }
        return out;
    }

    static String normalizeVersion(String raw) {
        int[] p = parseVersion(raw);
        if (p == null) return null;
        // Keep the dotted shape users see (7.14.23); trim trailing zero parts beyond 3.
        return p[0] + "." + p[1] + "." + p[2] + (p[3] > 0 ? "." + p[3] : "");
    }

    /** @return >0 if a newer than b, 0 equal, <0 older; Integer.MIN_VALUE if unparsable. */
    static int compareVersions(String a, String b) {
        int[] pa = parseVersion(a);
        int[] pb = parseVersion(b);
        if (pa == null || pb == null) return Integer.MIN_VALUE;
        for (int i = 0; i < 4; i++) {
            if (pa[i] != pb[i]) return pa[i] > pb[i] ? 1 : -1;
        }
        return 0;
    }

    static Release parseRelease(String json) throws Exception {
        JSONObject root = new JSONObject(json);
        Release r = new Release();
        r.version = normalizeVersion(root.optString("tag_name", ""));
        if (r.version == null) return null;
        JSONArray assets = root.optJSONArray("assets");
        if (assets == null) return r;
        JSONObject fallback = null;
        for (int i = 0; i < assets.length(); i++) {
            JSONObject a = assets.optJSONObject(i);
            if (a == null) continue;
            String name = a.optString("name", "");
            String url = a.optString("browser_download_url", "");
            if (!name.toLowerCase().endsWith(".apk") || url.isEmpty()) continue;
            if (fallback == null) fallback = a;
            if (name.startsWith("YediRay-v")) {
                r.assetName = name;
                r.assetUrl = url;
                r.assetSize = a.optLong("size", 0);
                return r;
            }
        }
        if (fallback != null) {
            r.assetName = fallback.optString("name", "");
            r.assetUrl = fallback.optString("browser_download_url", "");
            r.assetSize = fallback.optLong("size", 0);
        }
        return r;
    }
}
