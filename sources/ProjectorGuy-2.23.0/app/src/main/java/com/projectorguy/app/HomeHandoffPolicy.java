package com.projectorguy.app;
import java.util.regex.*;
final class HomeHandoffPolicy {
 static String resumedPackage(String dump){Matcher m=Pattern.compile("(?:topResumedActivity|mResumedActivity)=[^\\r\\n]*?\\s([A-Za-z0-9_.$]+)/[A-Za-z0-9_.$]+(?:\\s|\\})").matcher(dump);return m.find()?m.group(1):"";}
 static boolean shouldRedirect(boolean supported,boolean selected,String foreground){return supported&&selected&&"com.mylove.ui".equals(foreground);}
}
