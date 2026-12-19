package com.projectorguy.app;
import android.app.Application;import android.content.Context;
public final class LauncherTheme extends Application {
 private static volatile boolean light,setupMode;
 public void onCreate(){super.onCreate();light=getSharedPreferences("cinema_home",0).getBoolean("light_theme",false);registerActivityLifecycleCallbacks(new android.app.Application.ActivityLifecycleCallbacks(){public void onActivityPreCreated(android.app.Activity a,android.os.Bundle b){if((a.getClass().getName().equals("com.projectorguy.cinema.MainActivity")||a.getClass().getName().equals("com.projectorguy.app.ProjectorHubActivity"))&&a.getSharedPreferences(DeviceProfile.setupPrefs(a),0).getBoolean("complete",false))setupMode=false;a.setTheme(light()?R.style.Theme_ProjectorGuy_Light:R.style.Theme_ProjectorGuy);}public void onActivityCreated(android.app.Activity a,android.os.Bundle b){}public void onActivityStarted(android.app.Activity a){}public void onActivityResumed(android.app.Activity a){if(DeviceProfile.is360(a))HelperRepairService.resumeIfPaused(a);else A5HelperRestore.ensure(a);}public void onActivityPaused(android.app.Activity a){}public void onActivityStopped(android.app.Activity a){}public void onActivitySaveInstanceState(android.app.Activity a,android.os.Bundle b){}public void onActivityDestroyed(android.app.Activity a){}});}
 public static boolean light(){return light&&!setupMode;}
 public static void beginSetup(){setupMode=true;}
 public static void chooseHomeTheme(Context c,boolean selectedLight){light=selectedLight;c.getSharedPreferences("cinema_home",0).edit().putBoolean("light_theme",selectedLight).apply();}
 public static void toggle(Context c){light=!light;c.getSharedPreferences("cinema_home",0).edit().putBoolean("light_theme",light).apply();}
 public static int color(int c){if(!light())return c;int a=c>>>24,r=(c>>16)&255,g=(c>>8)&255,b=c&255;if(a==0)return c;
 if(c==0xff192a40||c==0xff1c2c42||c==0xff132237||c==0xff202c40||c==0xff17283f)return 0xfff5faff;
 if(c==0xff35465e||c==0xff30465e)return 0xffabc7df;
 if(c==0xff2b465f||c==0xff35536f||c==0xcc334c70)return 0xffcee5ff;
if(c==0xffb7e5ff||c==0xffb0ebff||c==0xff97eaff)return 0xff52616e;
 // Status text must remain legible on pale cards.
 if(g>r*1.3&&g>b*1.12&&r+g+b>400)return (a<<24)|0x167548;
 // Preserve vivid status colours otherwise.
 if(g>r*1.3&&g>b*1.12)return c;
 if(r+g+b<350)return (a<<24)|0xe5f1fa;
 if(r+g+b<550)return (a<<24)|0xcbdff1;
 if(r+g+b>650)return (a<<24)|0x102947;
 return (a<<24)|0x345b7b;
 }
 public static void web(android.webkit.WebView web){web.addJavascriptInterface(new Object(){@android.webkit.JavascriptInterface public boolean isLight(){return LauncherTheme.light();}},"LauncherAppearance");}
}
