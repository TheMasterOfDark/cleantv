package com.cleantv.home;

import java.util.Locale;

/**
 * Heuristic filter that removes ad banners and vendor bloatware from the dock.
 * Many vendor TV stacks ship pseudo-apps that exist only to show advertising
 * or open web overlays; they all declare LEANBACK_LAUNCHER and clutter the
 * launcher. Matching is conservative: well-known suites are blocked by
 * package name, generic ad plumbing by keywords in the package name, and
 * only clearly ad-related words by label.
 */
public final class AppFilter {

    private AppFilter() {
    }

    /** Full package names / prefixes that are blocked entirely. */
    private static final String[] PKG_BLOCK = {
            "com.google.android.videos",
            "com.google.android.youtube.tvkids",
            "com.google.android.youtube.tvremote",
            "com.adcolony", "com.applovin", "com.chartboost", "com.inmobi",
            "com.mopub", "com.startapp", "com.unity3d.ads", "com.vungle",
            "com.appodeal", "com.tapjoy", "com.ironsrc", "com.facebook.ads",
            "com.facebook.katana", "com.facebook.orca",
            "com.amazon.amazonvideo.livingroom"
    };

    /**
     * Vendor suites where only specific members are junk:
     * rule[0] is a package prefix, rule[1..] are suffixes of the remainder.
     * A bare entry (empty remainder) is always hidden.
     */
    private static final String[][] PREFIX_RULES = {
            {"ru.yandex.tv", "widget", "kinopoisk", "music", "search", "assistant"},
            {"com.yandex.tv", "widget", "kinopoisk", "music", "search", "assistant"},
            {"ru.sberbank.tvplatform", "sports", "tribuna"},
            {"ru.ok", "tvdetki", "videodeti"},
            {"com.vk.sabaidee", "app"},
            {"com.mega.adplugin"}
    };

    /** Substrings in the package name that indicate ad plumbing. */
    private static final String[] PKG_KEYWORDS = {
            "adplugin", "adsplugin", "ad_plugin", "launcherad", "adbanner",
            "adwidget", "operalauncher", "operanews", ".izq.", "izqwidget"
    };

    /** Substrings in the app label that indicate ad banners (conservative). */
    private static final String[] LABEL_KEYWORDS = {
            "реклам", "banner"
    };

    public static boolean isAdLike(String pkg, String label) {
        if (pkg == null) return false;
        String p = pkg.toLowerCase(Locale.US);
        for (String b : PKG_BLOCK) {
            if (p.equals(b) || p.startsWith(b + ".")) return true;
        }
        for (String[] rule : PREFIX_RULES) {
            String pref = rule[0];
            if (p.equals(pref)) return true;
            if (p.startsWith(pref + ".")) {
                String rest = p.substring(pref.length() + 1);
                for (int i = 1; i < rule.length; i++) {
                    if (rest.startsWith(rule[i])) return true;
                }
            }
        }
        for (String k : PKG_KEYWORDS) {
            if (p.contains(k)) return true;
        }
        if (label != null) {
            String l = label.toLowerCase(Locale.getDefault());
            for (String k : LABEL_KEYWORDS) {
                if (l.contains(k)) return true;
            }
        }
        return false;
    }
}
