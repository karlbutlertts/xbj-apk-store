package com.projectorguy.app;
import android.accessibilityservice.AccessibilityService;import android.content.*;import android.content.pm.*;import android.view.accessibility.AccessibilityEvent;
/** Observes window package changes only. Does not retrieve screen content. Only handles Home when our launcher is selected; all app navigation keys pass through. */
public final class LauncherUpdateService extends AccessibilityService {
 private long lastHomeRedirect;
 private boolean downloaderSeen;private final java.util.concurrent.ExecutorService cleanupWorker=java.util.concurrent.Executors.newSingleThreadExecutor();
 private static volatile String foreground="";private static volatile boolean connected;
 @Override protected void onServiceConnected(){connected=true;UpdateNotifications.prefs(this).edit().putBoolean("launcher_configured",true).apply();new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(()->{A5HelperRestore.ensure(this);BootHomeHandoff.check(this);String top=Projector360Optimisation.SystemProperty.get("sys.lmk_top_app");if(DeviceProfile.is360(this)&&wantsHome()&&"com.mylove.ui".equals(top))openCustomerHome();},1500);}
 boolean wantsHome(){return getSharedPreferences("home_upgrade",0).getBoolean("override_active",true)&&(DeviceProfile.a5()||DeviceProfile.is360(this))&&"new".equals(getSharedPreferences("home_upgrade",0).getString("choice",""));}
 void openCustomerHome(){long now=android.os.SystemClock.elapsedRealtime();if(now-lastHomeRedirect<200)return;lastHomeRedirect=now;try{startActivity(new Intent().setComponent(new ComponentName(getPackageName(),"com.projectorguy.cinema.MainActivity")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP));android.util.Log.i("PGHomeChoice","Accessibility Home override opened customer Home");}catch(Exception e){android.util.Log.w("PGHomeChoice","Home override failed",e);}}
 @Override public void onAccessibilityEvent(AccessibilityEvent event){if(event.getEventType()!=AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED||event.getPackageName()==null)return;String pkg=event.getPackageName().toString(),cls=String.valueOf(event.getClassName());if(pkg.equals(getPackageName())&&UpdateBanner.isShowing()&&!cls.endsWith("Activity"))return;foreground=pkg;observeDownloaderExit(pkg);ComponentName stock=ComponentName.unflattenFromString(getSharedPreferences("home_upgrade",0).getString("stock_home",""));if(wantsHome()&&((stock!=null&&stock.getPackageName().equals(pkg))||(DeviceProfile.is360(this)&&pkg.equals("com.mylove.ui")))){openCustomerHome();return;}if(isHome(this))UpdateNotifications.deliverPending(this);else UpdateBanner.hide();}
 void observeDownloaderExit(String pkg){
  if(pkg.equals("com.esaba.downloader")){downloaderSeen=true;return;}
  boolean realApp=pkg.equals(getPackageName())||pkg.equals("com.zeasn.launcher")||getPackageManager().getLaunchIntentForPackage(pkg)!=null;
  boolean enabled=getSharedPreferences("projector_optimisation",0).getBoolean("close_streaming_on_home",false);
  if(!DownloaderExitPolicy.shouldClose(enabled,downloaderSeen,pkg,realApp))return;
  downloaderSeen=false;cleanupWorker.execute(()->{if(!DownloaderExitPolicy.shouldClose(enabled,true,foreground,true))return;try(LocalAdb adb=new LocalAdb(this,2500)){if(!DownloaderExitPolicy.shouldClose(enabled,true,foreground,true))return;adb.shell("am force-stop --user 0 com.esaba.downloader");android.util.Log.i("PGHomeCleanup","Closed Downloader after leaving it");}catch(Exception e){android.util.Log.w("PGHomeCleanup","Downloader cleanup unavailable",e);}});
 }
 static boolean isHome(Context c){if(HomeUpdateCheck.isVisible())return true;if(!connected||foreground.equals(c.getPackageName()))return false;Intent home=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME);ResolveInfo r=c.getPackageManager().resolveActivity(home,PackageManager.MATCH_DEFAULT_ONLY);return r!=null&&r.activityInfo!=null&&foreground.equals(r.activityInfo.packageName);}
 @Override protected boolean onKeyEvent(android.view.KeyEvent event){if(!HomeKeyPolicy.handles(wantsHome(),event.getKeyCode()))return false;if(event.getAction()==android.view.KeyEvent.ACTION_DOWN&&event.getRepeatCount()==0)openCustomerHome();return true;}
 @Override public void onInterrupt(){foreground="";UpdateBanner.hide();}
 @Override public void onDestroy(){connected=false;foreground="";cleanupWorker.shutdownNow();UpdateBanner.hide();super.onDestroy();}
}
