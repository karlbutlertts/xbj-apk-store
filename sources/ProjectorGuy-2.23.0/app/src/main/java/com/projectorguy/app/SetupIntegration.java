package com.projectorguy.app;
import android.content.*;import android.os.Build;import android.provider.Settings;import java.io.*;import java.util.*;
/** Per-installation local connection only. No projector IPs, copied keys or account secrets. */
final class SetupIntegration {
 static String run(LocalAdb adb,String command)throws Exception{return TouchOverlayControl.run(adb,command).trim();}
 static boolean hasListener(Context c){if(Build.VERSION.SDK_INT>=27){android.app.NotificationManager manager=(android.app.NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);if(manager!=null)return manager.isNotificationListenerAccessGranted(new ComponentName(c,PlaybackWatcherService.class));}String raw=Settings.Secure.getString(c.getContentResolver(),"enabled_notification_listeners");ComponentName own=new ComponentName(c,PlaybackWatcherService.class);for(String id:(raw==null?"":raw).split(":"))if(own.equals(ComponentName.unflattenFromString(id)))return true;return false;}
 static String connect(Context c)throws Exception{if(Projector360Optimisation.supported(c)){try(LocalAdb adb=new LocalAdb(c,60000)){String id=run(adb,"id");if(!id.contains("uid="))throw new IOException("The local connection was not verified");return "360 local connection approved. No Mac connection is used by this setup.";}}try(LocalAdb adb=new LocalAdb(c,60000)){if(!run(adb,"su 0 id").contains("uid=0"))throw new IOException("This firmware did not grant root access. Your current settings have been kept.");return "Projector connection approved. No Mac is needed after setup.";}}
 static void apply(Context c,boolean history,boolean hd,boolean shade,boolean alerts,boolean picture)throws Exception{
  if(Projector360Optimisation.supported(c)){apply360(c,history,hd,shade,alerts);return;}if(!Build.DEVICE.startsWith("pioneer5"))throw new IOException("Supported projector firmware required");
  c.getSharedPreferences(WatchingHistory.PREFS,0).edit().putBoolean("enabled",history).commit();
  c.getSharedPreferences(HdArtwork.PREFS,0).edit().putBoolean("enabled",hd).commit();
  c.getSharedPreferences("app_navigation",0).edit().putBoolean("itvx_shade",shade).commit();
  try(LocalAdb adb=new LocalAdb(c,60000)){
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
 static void apply360(Context c,boolean history,boolean hd,boolean shade,boolean alerts)throws Exception{String pkg=c.getPackageName();if(!pkg.matches("[A-Za-z0-9_.]+"))throw new IOException("Invalid package");try(LocalAdb adb=new LocalAdb(c,60000)){run(adb,"pm grant "+pkg+" android.permission.WRITE_SECURE_SETTINGS");try{run(adb,"appops set "+pkg+" ACCESS_RESTRICTED_SETTINGS allow");}catch(Exception ignored){}if(c.checkSelfPermission("android.permission.WRITE_SECURE_SETTINGS")!=android.content.pm.PackageManager.PERMISSION_GRANTED)throw new IOException("Projector helper access was not granted. Retry the one-time approval.");if(history){run(adb,"cmd notification allow_listener '"+new ComponentName(c,PlaybackWatcherService.class).flattenToString()+"'");try{run(adb,"pm grant "+pkg+" android.permission.READ_TV_LISTINGS");}catch(Exception ignored){}}if(alerts){run(adb,"appops set "+pkg+" SYSTEM_ALERT_WINDOW allow");try{run(adb,"pm grant "+pkg+" android.permission.POST_NOTIFICATIONS");}catch(Exception ignored){}} }
 c.getSharedPreferences(WatchingHistory.PREFS,0).edit().putBoolean("enabled",history).commit();c.getSharedPreferences(HdArtwork.PREFS,0).edit().putBoolean("enabled",hd).commit();c.getSharedPreferences("app_navigation",0).edit().putBoolean("itvx_shade",shade).commit();c.getSharedPreferences(HelperRepairService.PREF,0).edit().putBoolean("english",true).putBoolean("itvx",shade).commit();HelperRepairService.begin(c);if(alerts){UpdateNotifications.activate(c);UpdateNotifications.setEnabled(c,true);}else UpdateNotifications.setEnabled(c,false);
 HelperReadiness.await(c,history,shade);if(alerts&&!UpdateBanner.allowed(c))throw new IOException("Home-screen update alerts access is not yet allowed. Confirm the access and retry.");if(history&&!hasListener(c))throw new IOException("Playback access is not yet allowed. Open playback access and confirm Allow, then retry.");if(!Profile360.englishEnabled(c))throw new IOException("Helper repair is starting. Wait a moment, then retry this step."); }
}
