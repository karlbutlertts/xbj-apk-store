package com.projectorguy.app;
/** Hide obsolete test front ends in our UI; never disables their working activities/services. */
public final class DrawerVisibilityPolicy {
 public static boolean hiddenTest(String pkg){return "com.projectorguy.a5firetv".equals(pkg)||"com.projectorguy.home".equals(pkg)||"com.projectorguy.cinema".equals(pkg)||"com.projectorguy.demo".equals(pkg)||"io.github.lozza.tellygrid.guidetest".equals(pkg)||"io.github.lozza.tellygrid.speedtest".equals(pkg);}
 public static boolean visible(String pkg,String activity,String own){if(pkg.equals(own))return "com.projectorguy.app.OriginalHomeShortcutActivity".equals(activity)||"com.projectorguy.app.ProjectorHubShortcutActivity".equals(activity);return !hiddenTest(pkg);}
}
