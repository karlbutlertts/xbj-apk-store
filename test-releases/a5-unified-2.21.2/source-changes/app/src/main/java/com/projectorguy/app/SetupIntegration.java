package com.projectorguy.app;
import android.content.*;import android.os.Build;import android.provider.Settings;import java.io.*;import java.util.*;
/** Per-installation local connection only. No projector IPs, copied keys or account secrets. */
final class SetupIntegration {
 static String run(LocalAdb adb,String command)throws Exception{return TouchOverlayControl.run(adb,command).trim();}
 static boolean hasListener(Context c){if(Build.VERSION.SDK_INT>=27){android.app.NotificationManager manager=(android.app.NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);if(manager!=null)return manager.isNotificationListenerAccessGranted(new ComponentName(c,PlaybackWatcherService.class));}String raw=Settings.Secure.getString(c.getContentResolver(),"enabled_notification_listeners");ComponentName own=new ComponentName(c,PlaybackWatcherService.class);for(String id:(raw==null?"":raw).split(":"))if(own.equals(ComponentName.unflattenFromString(id)))return true;return false;}
 static String connect(Context c)throws Exception{try(LocalAdb adb=new LocalAdb(c,8000)){if(!run(adb,"su 0 id").contains("uid=0"))throw new IOException("This firmware did not grant root access. Your current settings have been kept.");return "Projector connection approved. No Mac is needed after setup.";}}
 static void apply(Context c,boolean history,boolean hd,boolean shade,boolean alerts,boolean picture)throws Exception{
  if(!Build.DEVICE.startsWith("pioneer5"))throw new IOException("A5 Pro firmware required");
  c.getSharedPreferences(WatchingHistory.PREFS,0).edit().putBoolean("enabled",history).commit();
  c.getSharedPreferences(HdArtwork.PREFS,0).edit().putBoolean("enabled",hd).commit();
  c.getSharedPreferences("app_navigation",0).edit().putBoolean("itvx_shade",shade).commit();
  try(LocalAdb adb=new LocalAdb(c,8000)){
   if(!run(adb,"su 0 id").contains("uid=0"))throw new IOException("One-time projector approval is needed");
   if(history){String component=new ComponentName(c,PlaybackWatcherService.class).flattenToString();if(!hasListener(c)){run(adb,"cmd notification allow_listener '"+component+"'");for(int attempt=0;attempt<10&&!hasListener(c);attempt++)Thread.sleep(100);}run(adb,"pm grant '"+c.getPackageName()+"' android.permission.READ_TV_LISTINGS");if(!hasListener(c))throw new IOException("Playback access needs Android approval. Open Continue watching settings, allow Projector Guy and retry.");}
   if(alerts){run(adb,"appops set '"+c.getPackageName()+"' SYSTEM_ALERT_WINDOW allow");if(!UpdateBanner.allowed(c))throw new IOException("Home-screen update alerts need Display over other apps approval. Enable it in Android settings and retry.");}
   if(picture&&!PictureMenuShortcutService.isSupported(c))throw new IOException("This firmware does not expose the tested remote picture shortcut. Your factory controls are unchanged. Turn this option off to continue.");
   if(picture)run(adb,"pm grant '"+c.getPackageName()+"' android.permission.WRITE_SECURE_SETTINGS");
   c.getSharedPreferences("picture_shortcut",0).edit().putBoolean("restore_on_boot",picture).commit();
   synchronized(FactoryTranslationSetup.class){
    String raw=run(adb,"settings get secure enabled_accessibility_services");if(raw.equals("null"))raw="";
    if(!raw.matches("[A-Za-z0-9_.$/:-]*"))throw new IOException("Accessibility settings could not be read safely");
    LinkedHashSet<String> services=new LinkedHashSet<>();ComponentName tint=new ComponentName(c,ItvxSelectionService.class),menu=new ComponentName(c,PictureMenuShortcutService.class);
    for(String id:raw.split(":")){ComponentName cn=ComponentName.unflattenFromString(id);if(cn!=null&&!cn.equals(tint)&&!cn.equals(menu)&&!cn.getPackageName().equals("com.projectorguy.netflixfocus"))services.add(cn.flattenToString());}
    services.add(new ComponentName(c,LauncherUpdateService.class).flattenToString());if(shade)services.add(tint.flattenToString());if(picture)services.add(menu.flattenToString());
    run(adb,"settings put secure enabled_accessibility_services '"+String.join(":",services)+"'");run(adb,"settings put secure accessibility_enabled 1");
   }
  }
  UpdateNotifications.activate(c);UpdateNotifications.setEnabled(c,alerts);FactoryTranslationSetup.ensureDefault(c);
 }
}
