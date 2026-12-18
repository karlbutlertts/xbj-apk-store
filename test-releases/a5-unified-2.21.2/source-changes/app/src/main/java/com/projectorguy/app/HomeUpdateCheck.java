package com.projectorguy.app;
import android.content.Context;import android.os.Handler;import android.os.Looper;
/** Only our visible Home page initiates automatic checks. No activity retained. */
public final class HomeUpdateCheck {
 private static final Handler main=new Handler(Looper.getMainLooper());
 private static final java.util.concurrent.atomic.AtomicBoolean running=new java.util.concurrent.atomic.AtomicBoolean();
 private static volatile boolean visible;private static Runnable pending;
 public static boolean isVisible(){return visible;}
 public static void entered(Context context){Context app=context.getApplicationContext();visible=true;if(pending!=null)main.removeCallbacks(pending);pending=()->{pending=null;if(!visible||!UpdateNotifications.enabled(app)||!HomeUpdatePolicy.due(System.currentTimeMillis(),UpdateNotifications.prefs(app).getLong("last_home_check",0))||!running.compareAndSet(false,true))return;long started=System.currentTimeMillis();UpdateNotifications.prefs(app).edit().putLong("last_home_check",started).apply();new Thread(()->{try{if(visible){UpdateNotifications.check(app);if(visible)UpdateNotifications.deliverPending(app);}}catch(Exception e){UpdateNotifications.prefs(app).edit().putLong("last_home_check",System.currentTimeMillis()-HomeUpdatePolicy.COOLDOWN+5*60*1000L).apply();android.util.Log.i("PGUpdates","Update check deferred");}finally{running.set(false);}},"HomeUpdateCheck").start();};main.postDelayed(pending,2000);UpdateNotifications.deliverPending(app);}
 public static void left(){visible=false;if(pending!=null){main.removeCallbacks(pending);pending=null;}UpdateBanner.hide();}
}
