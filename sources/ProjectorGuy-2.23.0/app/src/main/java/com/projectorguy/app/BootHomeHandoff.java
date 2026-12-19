package com.projectorguy.app;
import android.content.*;import java.util.concurrent.atomic.AtomicBoolean;
/** One bounded local check after the accessibility connection is ready; never polls. */
final class BootHomeHandoff {
 private static final AtomicBoolean running=new AtomicBoolean();
 static void check(Context context){Context c=context.getApplicationContext();if(!DeviceProfile.is360(c)||!selected(c)||!running.compareAndSet(false,true))return;new Thread(()->{try(LocalAdb adb=new LocalAdb(c,12000)){String resumed=HomeHandoffPolicy.resumedPackage(adb.shell("dumpsys activity activities"));if(HomeHandoffPolicy.shouldRedirect(DeviceProfile.is360(c),selected(c),resumed)){String result=adb.shell("am start --user 0 -a android.intent.action.MAIN -c android.intent.category.HOME -f 0x10200000 -n "+c.getPackageName()+"/com.projectorguy.cinema.MainActivity");android.util.Log.i("PGHomeChoice","Device-local boot handover from factory Home: "+result);}else android.util.Log.i("PGHomeChoice","Boot handover left foreground app unchanged: "+resumed);}catch(Exception e){android.util.Log.w("PGHomeChoice","Boot handover unavailable; Home button remains available",e);}finally{running.set(false);}},"PG360BootHomeHandoff").start();}
 static boolean selected(Context c){return c.getSharedPreferences("home_upgrade",0).getBoolean("override_active",true)&&"new".equals(c.getSharedPreferences("home_upgrade",0).getString("choice",""))&&c.getSharedPreferences("360_setup",0).getBoolean("complete",false);}
}
