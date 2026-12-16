package com.projectorguy.app;
import android.accessibilityservice.AccessibilityService;import android.content.*;import android.content.pm.*;import android.view.accessibility.AccessibilityEvent;
/** Observes window package changes only. Does not retrieve screen content. Only handles Home when our launcher is selected; all app navigation keys pass through. */
public final class LauncherUpdateService extends AccessibilityService {
 private long lastHomeRedirect;
 private static volatile String foreground="";private static volatile boolean connected;
 @Override protected void onServiceConnected(){connected=true;UpdateNotifications.prefs(this).edit().putBoolean("launcher_configured",true).apply();}
 boolean wantsHome(){return getSharedPreferences("home_upgrade",0).getBoolean("override_active",true)&&android.os.Build.DEVICE.startsWith("pioneer5")&&"new".equals(getSharedPreferences("home_upgrade",0).getString("choice",""));}
 void openCustomerHome(){long now=android.os.SystemClock.elapsedRealtime();if(now-lastHomeRedirect<200)return;lastHomeRedirect=now;try{startActivity(new Intent().setComponent(new ComponentName(getPackageName(),"com.projectorguy.cinema.MainActivity")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP));android.util.Log.i("PGHomeChoice","Accessibility Home override opened customer Home");}catch(Exception e){android.util.Log.w("PGHomeChoice","Home override failed",e);}}
 @Override public void onAccessibilityEvent(AccessibilityEvent event){if(event.getEventType()!=AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED||event.getPackageName()==null)return;String pkg=event.getPackageName().toString(),cls=String.valueOf(event.getClassName());if(pkg.equals(getPackageName())&&UpdateBanner.isShowing()&&!cls.endsWith("Activity"))return;foreground=pkg;ComponentName stock=ComponentName.unflattenFromString(getSharedPreferences("home_upgrade",0).getString("stock_home",""));if(wantsHome()&&stock!=null&&stock.getPackageName().equals(pkg)){openCustomerHome();return;}if(isHome(this))UpdateNotifications.deliverPending(this);else UpdateBanner.hide();}
 static boolean isHome(Context c){if(!connected)return false;Intent home=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME);ResolveInfo r=c.getPackageManager().resolveActivity(home,PackageManager.MATCH_DEFAULT_ONLY);return r!=null&&r.activityInfo!=null&&foreground.equals(r.activityInfo.packageName);}
 @Override protected boolean onKeyEvent(android.view.KeyEvent event){if(!HomeKeyPolicy.handles(wantsHome(),event.getKeyCode()))return false;if(event.getAction()==android.view.KeyEvent.ACTION_DOWN&&event.getRepeatCount()==0)openCustomerHome();return true;}
 @Override public void onInterrupt(){foreground="";UpdateBanner.hide();}
 @Override public void onDestroy(){connected=false;foreground="";UpdateBanner.hide();super.onDestroy();}
}
