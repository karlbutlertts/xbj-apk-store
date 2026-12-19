package com.projectorguy.app;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import org.json.*;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

/** Private A5 setup test. Native actions accept catalogue IDs, never web commands. */
public class A5SetupActivity extends Activity {
 private WebView web;
 private boolean is360(){return Projector360Optimisation.supported(this);}
 private String model(){return is360()?"360":"a5pro";}
 private String pref(){return is360()?"360_setup":"a5_setup";}
 private String assets(){return is360()?"setup360/":"setup/";}
 private final AtomicBoolean busy=new AtomicBoolean();
 private final Map<String,JSONObject> catalogue=new LinkedHashMap<>();
 private volatile String snapshot="{\"state\":\"scanning\",\"message\":\"Checking the projector and app library…\"}";
 private volatile boolean stop;
 private String activeIcon="",activeName="",activeStage="";private double appFraction;
 private static final String FEED="https://raw.githubusercontent.com/karlbutlertts/xbj-apk-store/main/apps.json";
 private static final String BASE="https://raw.githubusercontent.com/karlbutlertts/xbj-apk-store/main/apks/";
 @Override public void onCreate(Bundle saved){super.onCreate(saved);LauncherTheme.beginSetup();
  if((!android.os.Build.DEVICE.startsWith("pioneer5") && !is360()) || (!getIntent().getBooleanExtra("setup_after_selection",false) && !(BuildConfig.DEBUG && getIntent().getBooleanExtra("care_preview",false)))) { startActivity(new Intent(this,MainActivity.class));finish();return; }
  if(getSharedPreferences(pref(),0).getBoolean("complete",false) && !getIntent().getBooleanExtra("setup_restart",false) && !getIntent().getBooleanExtra("setup_endcard",false) && !(BuildConfig.DEBUG && getIntent().getBooleanExtra("care_preview",false))) {
   startActivity(new Intent(this,MainActivity.class).putExtra("setup_destination","home"));finish();return;
  }
  if(!HybridAccess.activated(this)){startActivity(new Intent(this,MainActivity.class));finish();return;}
  getSharedPreferences(pref(),0).edit().putBoolean("started",true).commit();
  getWindow().getDecorView().setSystemUiVisibility(5894);
  web=new WebView(this);LauncherTheme.web(web);setContentView(web);web.setFocusableInTouchMode(true);web.requestFocus();
  web.setBackgroundColor(com.projectorguy.app.LauncherTheme.color(0xff0b1527));
  web.getSettings().setDefaultTextEncodingName("UTF-8");
  web.getSettings().setJavaScriptEnabled(true);web.getSettings().setDomStorageEnabled(true);
  web.getSettings().setAllowFileAccess(true);web.getSettings().setAllowFileAccessFromFileURLs(false);
  web.addJavascriptInterface(new SetupBridge(),"A5Setup");
  web.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView view,String url){return !url.startsWith("file:///android_asset/"+assets());}});
  WebView.setWebContentsDebuggingEnabled(BuildConfig.DEBUG);
  if(BuildConfig.DEBUG && getIntent().getBooleanExtra("setup_endcard",false)) {
   web.loadUrl("file:///android_asset/"+assets()+"endcard.html");
  } else {
   web.loadUrl("file:///android_asset/"+assets()+"index.html"+(BuildConfig.DEBUG && getIntent().getBooleanExtra("care_preview",false)?"#care-options":""));scan();
  }
 }
 private void publish(String state,String message,JSONArray apps,int index,int total)throws Exception{
  JSONObject j=new JSONObject().put("state",state).put("message",message).put("index",index).put("total",total);
  if("optimising".equals(state)&&message.startsWith("Preparing ")){activeIcon="";activeName=message.substring(10);for(android.content.pm.ApplicationInfo info:getPackageManager().getInstalledApplications(0)){if(!getPackageManager().getApplicationLabel(info).toString().equals(activeName))continue;try{android.graphics.drawable.Drawable drawable=getPackageManager().getApplicationIcon(info);android.graphics.Bitmap bitmap=android.graphics.Bitmap.createBitmap(96,96,android.graphics.Bitmap.Config.ARGB_8888);drawable.setBounds(0,0,96,96);drawable.draw(new android.graphics.Canvas(bitmap));java.io.ByteArrayOutputStream bytes=new java.io.ByteArrayOutputStream();bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG,100,bytes);bitmap.recycle();activeIcon="data:image/png;base64,"+android.util.Base64.encodeToString(bytes.toByteArray(),android.util.Base64.NO_WRAP);}catch(Exception ignored){}break;}}
  if("installing".equals(state)||"optimising".equals(state))j.put("activeIcon",activeIcon).put("activeName",activeName).put("activeStage",activeStage).put("appFraction",appFraction);
  final boolean working=java.util.Arrays.asList("installing","optimising","integrating").contains(state);runOnUiThread(()->{if(web!=null)web.setKeepScreenOn(working);});
  if(apps!=null)j.put("apps",apps);{j.put("compilationDeferred",getSharedPreferences("projector_optimisation",0).getBoolean("compilation_pending",false));j.put("compilationNotice",getSharedPreferences("projector_optimisation",0).getString("compilation_notice",""));}snapshot=j.toString();
 }
 private long code(PackageInfo p){return Build.VERSION.SDK_INT>=28?p.getLongVersionCode():p.versionCode;}
 private PackageInfo installed(String pkg){try{return getPackageManager().getPackageInfo(pkg,PackageManager.GET_SIGNATURES);}catch(Exception e){return null;}}
 private static boolean allowed(String u){try{URI x=new URI(u);return "https".equals(x.getScheme())&&Arrays.asList("raw.githubusercontent.com","media.githubusercontent.com").contains(x.getHost())&&x.getPath().startsWith((x.getHost().equals("media.githubusercontent.com")?"/media":"")+"/karlbutlertts/xbj-apk-store/main/");}catch(Exception e){return false;}}
 private HttpURLConnection connection(String u)throws Exception{
  if(!allowed(u))throw new IOException("Untrusted library URL");
  HttpURLConnection c=(HttpURLConnection)new URL(u).openConnection();c.setConnectTimeout(15000);c.setReadTimeout(30000);c.setInstanceFollowRedirects(false);
  if(c.getResponseCode()!=200){c.disconnect();throw new IOException("Library download returned HTTP "+c.getResponseCode());}return c;
 }
 private void scan(){if(!busy.compareAndSet(false,true))return;new Thread(()->{
  try{
   if(!Build.DEVICE.startsWith("pioneer5")&&!is360())throw new IOException("Setup is unavailable on this firmware.");
   HttpURLConnection c=connection(FEED);ByteArrayOutputStream b=new ByteArrayOutputStream();
   try(InputStream in=c.getInputStream()){byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1){b.write(buf,0,n);if(b.size()>2000000)throw new IOException("Library response too large");}}finally{c.disconnect();}
   JSONArray feed=new JSONArray(b.toString("UTF-8")),apps=new JSONArray();catalogue.clear();
   for(int i=0;i<feed.length();i++){
    JSONObject a=feed.getJSONObject(i);JSONArray models=a.optJSONArray("models"),tags=a.optJSONArray("tags");
    String file=a.optString("file"),pkg=a.optString("packageName");
    if(models==null||tags==null||file.startsWith("entertainment/")||pkg.equals("com.projectorguy.app"))continue;
    boolean model=false;for(int n=0;n<models.length();n++)model|=Arrays.asList("all",model()).contains(models.getString(n));
    boolean stream=false,live=false;for(int n=0;n<tags.length();n++){stream|=tags.getString(n).equals("streaming");live|=tags.getString(n).equals("livetv");}
    if(!model||(!stream&&!live)||pkg.isEmpty()||catalogue.containsKey(pkg)||a.optInt("minSdk",21)>Build.VERSION.SDK_INT)continue;
    if(!is360() && (pkg.equals("io.github.lozza.tellygrid")||pkg.equals("io.github.lozza.tellygrid.speedtest")))continue;
    PackageInfo current=installed(pkg);long version=current==null?0:code(current),target=a.optLong("versionCode");
    JSONObject item=new JSONObject(a.toString());item.put("id",pkg).put("installedCode",version).put("kind",current==null?"install":version<target?"update":"keep");
    item.put("detail",current==null?"Not installed · add to your projector":version<target?"Update available · "+current.versionName+" → "+a.optString("versionName"):"Already installed · "+current.versionName);
    if(pkg.equals("org.beebplayer.android"))item.put("detail",item.getString("detail")+" · installs Beeb, independent BBC player");
    item.put("group",live?"live":"streaming");catalogue.put(pkg,item);apps.put(item);
   }
   apps.put(new JSONObject("{\"id\":\"com.projectorguy.guide\",\"name\":\"Live TV guide\",\"icon\":\"https://raw.githubusercontent.com/karlbutlertts/xbj-apk-store/main/icons/tellygrid-app.svg\",\"group\":\"live\",\"kind\":\"keep\",\"included\":true,\"detail\":\"Included with your new Home\"}"));
   publish("scanned","Installed apps checked against the current library",apps,0,apps.length());
  }catch(Exception e){fail(e);}finally{busy.set(false);}
 },"A5SetupScan").start();}
 private void fail(Exception e){try{String message=e.getMessage()==null?e.toString():e.getMessage();
  if(message.contains("127.0.0.1")||message.contains("ADB authorisation")||message.contains("Approve Projector Guy")) message="One-time projector connection needed. Enable USB debugging in Developer options, then approve Projector Guy on this projector and retry. No app data has been removed.\n\n"+message;
  publish("error",message,null,0,0);}catch(Exception ignored){}}
 private String command(LocalAdb adb,String cmd)throws Exception{return TouchOverlayControl.run(adb,cmd);}
 private void install(String ids){if(!busy.compareAndSet(false,true))return;stop=false;new Thread(()->{
  JSONArray results=new JSONArray();
  try(LocalAdb adb=new LocalAdb(this)){
   JSONArray selected=new JSONArray(ids);if(selected.length()>50)throw new IOException("Too many selected apps");
   for(int i=0;i<selected.length();i++){
    String id=selected.getString(i);JSONObject a=catalogue.get(id);if(a==null)throw new IOException("Unknown app selection");
    JSONObject r=new JSONObject().put("id",id).put("name",a.getString("name"));
    if(stop){r.put("status","skipped");results.put(r);continue;}
    PackageInfo existing=installed(id);
    if(existing!=null&&code(existing)>=a.getLong("versionCode")){r.put("status","kept");results.put(r);continue;}
    activeIcon=a.optString("icon","");activeName=a.getString("name");activeStage="download";appFraction=0;
    File folder=new File(getExternalFilesDir(null),"setup-"+i);folder.mkdirs();String session=null;
    try{
     JSONArray parts=a.optJSONArray("splits");if(parts==null)parts=new JSONArray().put(new JSONObject().put("file",a.getString("file")).put("url",a.optString("url","")).put("sha256",a.optString("sha256","")));
     List<File> files=new ArrayList<>();long total=0;android.content.pm.Signature[] signer=null;
     for(int n=0;n<parts.length();n++){
      JSONObject part=parts.getJSONObject(n);String url=part.optString("url");if(url.isEmpty())url=BASE+part.getString("file");
      publish("installing","Downloading "+a.getString("name")+" · file "+(n+1)+"/"+parts.length(),results,i,selected.length());
      File f=new File(folder,n==0?"base.apk":"split_"+n+".apk");HttpURLConnection c=connection(url);long expected=c.getContentLengthLong(),got=0;java.security.MessageDigest digest=java.security.MessageDigest.getInstance("SHA-256");
      try(InputStream in=c.getInputStream();OutputStream out=new FileOutputStream(f)){byte[] buf=new byte[65536];int count;long last=0;
       while((count=in.read(buf))!=-1){out.write(buf,0,count);digest.update(buf,0,count);got+=count;if(getExternalFilesDir(null).getUsableSpace()<100000000)throw new IOException("Not enough free storage");
        if(android.os.SystemClock.elapsedRealtime()-last>=400){appFraction=.85*(n+(expected>0?Math.min(1,(double)got/expected):0))/parts.length();publish("installing","Downloading "+a.getString("name")+" · "+(got/1048576)+" MB"+(expected>0?" / "+(expected/1048576)+" MB":""),results,i,selected.length());last=android.os.SystemClock.elapsedRealtime();}}
      }finally{c.disconnect();}
      if(got==0||(expected>0&&got!=expected))throw new IOException("Incomplete download");
      String expectedHash=part.isNull("sha256")?"":part.optString("sha256","");if(!expectedHash.isEmpty()){StringBuilder actualHash=new StringBuilder();for(byte value:digest.digest())actualHash.append(String.format(java.util.Locale.ROOT,"%02x",value));if(!expectedHash.matches("[a-fA-F0-9]{64}")||!expectedHash.equalsIgnoreCase(actualHash.toString()))throw new IOException("Download hash does not match the library. Your existing app has been kept.");}
      PackageInfo archive=getPackageManager().getPackageArchiveInfo(f.getAbsolutePath(),PackageManager.GET_SIGNATURES);
      if(archive==null||!id.equals(archive.packageName)||code(archive)!=a.getLong("versionCode"))throw new IOException("APK package/version does not match the library");
      if(archive.applicationInfo.minSdkVersion>Build.VERSION.SDK_INT)throw new IOException("Requires a newer Android version");
      if(n==0)signer=archive.signatures;
      if(signer==null||signer.length==0||!Arrays.equals(signer,archive.signatures))throw new IOException("APK signature check failed");
      if(existing!=null&&!Arrays.equals(existing.signatures,archive.signatures))throw new IOException("Needs a fresh install: signature differs. Kept your existing app and login.");
      files.add(f);total+=f.length();
     }
     activeStage="install";appFraction=.9;publish("installing","Installing "+a.getString("name"),results,i,selected.length());
     String made=command(adb,"pm install-create -r -S "+total);java.util.regex.Matcher match=java.util.regex.Pattern.compile("\\[(\\d+)\\]").matcher(made);
     if(!match.find())throw new IOException(made);session=match.group(1);
     for(File f:files){String written=command(adb,"cat '"+f.getAbsolutePath()+"' | pm install-write -S "+f.length()+" "+session+" "+f.getName()+" -");if(!written.contains("Success"))throw new IOException(written);}
     String committed=command(adb,"pm install-commit "+session);session=null;if(!committed.contains("Success"))throw new IOException(committed);
     PackageInfo after=installed(id);if(after==null||code(after)!=a.getLong("versionCode"))throw new IOException("Installation could not be verified");
     r.put("status","ready");activeStage="done";appFraction=1;publish("installing",a.getString("name")+" is ready",results,i,selected.length());Thread.sleep(650);
    }catch(Exception e){r.put("status","attention").put("message",String.valueOf(e.getMessage()));}
    finally{if(session!=null)try{command(adb,"pm install-abandon "+session);}catch(Exception ignored){}File[] fs=folder.listFiles();if(fs!=null)for(File f:fs)f.delete();folder.delete();}
    results.put(r);getSharedPreferences(pref(),0).edit().putString("results",results.toString()).commit();
   }
   publish("installed","App setup finished. Check any apps needing attention.",results,selected.length(),selected.length());
  }catch(Exception e){fail(e);}finally{busy.set(false);}
 },"A5SetupInstall").start();}
 private void applyChoices(JSONObject choices,ProjectorOptimisation.SetupProgress progress)throws Exception{if(is360())new Projector360Optimisation(this).applySetup(choices,progress);else new ProjectorOptimisation(this).applySetup(choices,progress);}
 private class SetupBridge{
  @JavascriptInterface public String defaults(){try{JSONObject d=new JSONObject(getSharedPreferences(pref(),0).getString("optimise","{}"));d.put("history",getSharedPreferences(WatchingHistory.PREFS,0).getBoolean("enabled",true));d.put("hd",getSharedPreferences(HdArtwork.PREFS,0).getBoolean("enabled",true));d.put("shade",getSharedPreferences("app_navigation",0).getBoolean("itvx_shade",true));d.put("alerts",UpdateNotifications.prefs(A5SetupActivity.this).getBoolean("enabled",true));d.put("picture",getSharedPreferences("picture_shortcut",0).getBoolean("restore_on_boot",true));return d.toString();}catch(Exception e){return "{}";}}
  @JavascriptInterface public boolean upgrade(){return getIntent().getBooleanExtra("setup_upgrade",false);}
  @JavascriptInterface public String clockStatus(){try{return new JSONObject().put("time",java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.MEDIUM,java.text.DateFormat.SHORT).format(new java.util.Date())).put("zone",java.util.TimeZone.getDefault().getID()).put("automatic",android.provider.Settings.Global.getInt(getContentResolver(),android.provider.Settings.Global.AUTO_TIME,0)==1).toString();}catch(Exception e){return "{}";}}
  @JavascriptInterface public void dateTimeSettings(){runOnUiThread(()->{try{startActivity(new Intent(android.provider.Settings.ACTION_DATE_SETTINGS));}catch(Exception e){android.widget.Toast.makeText(A5SetupActivity.this,"Open projector settings, then Date & time",android.widget.Toast.LENGTH_LONG).show();}});}
  @JavascriptInterface public String edition(){return Projector360Edition.identify(Build.DEVICE,Build.HARDWARE,Projector360Optimisation.SystemProperty.get("ro.product.firmware"));}

  @JavascriptInterface public void openDeveloperOptions(){runOnUiThread(()->{try{startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS));}catch(Exception e){startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS));}});}
  @JavascriptInterface public String status(){return snapshot;}
  @JavascriptInterface public long freeMiB(){return new android.os.StatFs(android.os.Environment.getDataDirectory().getAbsolutePath()).getAvailableBytes()/(1024*1024);}
  @JavascriptInterface public void retryScan(){scan();}
  @JavascriptInterface public void installSelected(String ids){install(ids);}
  @JavascriptInterface public void stopAfterApp(){stop=true;}
  @JavascriptInterface public String model(){return A5SetupActivity.this.model();}
  @JavascriptInterface public void optimise(String json){if(!busy.compareAndSet(false,true))return;new Thread(()->{
   try{JSONObject choices=new JSONObject(json);applyChoices(choices,(message,done,total)->{try{publish("optimising",message,null,done,total);}catch(Exception ignored){}});
    String cleanupMessage="";
    if(choices.optBoolean("closeBackgroundOnExit",false)) {
      publish("optimising","Closing eligible background apps…",null,99,100);
      try (ProjectorCare cleanup=new ProjectorCare(A5SetupActivity.this)) { cleanupMessage=" "+cleanup.freeRam(); }
      catch(Exception cleanupError) { cleanupMessage=" Background cleanup could not finish; your optimisation settings are saved. You can retry from Tools."; }
    }
    getSharedPreferences(pref(),0).edit().putString("optimise",json).commit();publish("optimised","Your optimisation choices are saved."+cleanupMessage,null,1,1);
   }catch(Exception e){fail(e);}finally{busy.set(false);}
  },"A5SetupOptimise").start();}
  @JavascriptInterface public void phoneRemoteSetup(){if(!is360())runOnUiThread(()->startActivity(new Intent(A5SetupActivity.this,com.projectorguy.phoneremote.MainActivity.class)));}
  @JavascriptInterface public void chooseHomeTheme(String theme){if(theme.equals("dark")||theme.equals("light"))LauncherTheme.chooseHomeTheme(A5SetupActivity.this,theme.equals("light"));}
  @JavascriptInterface public void markComplete(){if(is360()&&!busy.get())getSharedPreferences(pref(),0).edit().putBoolean("complete",true).commit();}
  @JavascriptInterface public void checkConnection(){if(!busy.compareAndSet(false,true))return;new Thread(()->{try{publish("connecting","Checking the projector’s one-time approval…",null,0,1);String message=SetupIntegration.connect(A5SetupActivity.this);publish("connected",message,null,1,1);}catch(Exception e){fail(e);}finally{busy.set(false);}},"SetupConnection").start();}
  @JavascriptInterface public void experience(String json){if(!busy.compareAndSet(false,true))return;new Thread(()->{try{JSONObject choices=new JSONObject(json);publish("integrating","Connecting playback history, HD artwork and app navigation…",null,0,1);SetupIntegration.apply(A5SetupActivity.this,choices.optBoolean("history",true),true,choices.optBoolean("shade",true),choices.optBoolean("alerts",true),choices.optBoolean("picture",true));getSharedPreferences(pref(),0).edit().putBoolean("experience_ready",true).commit();publish("integrated","Your Home helpers and preferences are connected.",null,1,1);}catch(Exception e){fail(e);}finally{busy.set(false);}},"SetupExperience").start();}
  @JavascriptInterface public String permissionStatus(){try{JSONObject j=new JSONObject();j.put("history",SetupIntegration.hasListener(A5SetupActivity.this));j.put("alerts",UpdateBanner.allowed(A5SetupActivity.this));return j.toString();}catch(Exception e){return "{}";}}
  @JavascriptInterface public void grantPermission(String kind){runOnUiThread(()->{try{if("history".equals(kind))startActivity(new Intent("android.settings.NOTIFICATION_LISTENER_DETAIL_SETTINGS").putExtra("android.provider.extra.NOTIFICATION_LISTENER_COMPONENT_NAME",new android.content.ComponentName(A5SetupActivity.this,PlaybackWatcherService.class).flattenToString()));else if("alerts".equals(kind))startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,android.net.Uri.parse("package:"+getPackageName())));}catch(Exception e){if("history".equals(kind))startActivity(new Intent(android.provider.Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));}});}
  @JavascriptInterface public void playbackSettings(){runOnUiThread(()->startActivity(new Intent(A5SetupActivity.this,WatchingHistoryActivity.class)));}
  @JavascriptInterface public void homeUpgradeThenEndCard(){if(busy.get())return;runOnUiThread(()->startActivityForResult(new Intent(A5SetupActivity.this,HomeUpgradeActivity.class),881));}
  @JavascriptInterface public void endCard(){runOnUiThread(()->web.loadUrl("file:///android_asset/"+assets()+"endcard.html"));}
  @JavascriptInterface public String username(){return getIntent().getStringExtra("setup_username")==null?"":getIntent().getStringExtra("setup_username");}
  @JavascriptInterface public void openDestination(String destination){if(busy.get())return;if(is360()&&!HomeUpgradeActivity.verified(A5SetupActivity.this))return;if(!is360()&&!SetupFlowPolicy.canFinish(false,getSharedPreferences("home_upgrade",0).getString("choice","").equals(getSharedPreferences("home_upgrade",0).getString("boot_choice_verified","!")),getSharedPreferences("home_upgrade",0).getString("choice","")))return;getSharedPreferences(pref(),0).edit().putBoolean("complete",true).putInt("journey_version",2).commit();runOnUiThread(()->{Intent intent;if(is360()){intent=new Intent(A5SetupActivity.this,"entertainment".equals(destination)?HybridEntertainmentActivity.class:com.projectorguy.cinema.MainActivity.class);}else{if("entertainment".equals(destination))intent=new Intent(A5SetupActivity.this,HybridEntertainmentActivity.class);else intent=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME);}intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);startActivity(intent);finish();});}
 }
 @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==881&&web!=null){if(result==RESULT_OK){String choice=getSharedPreferences("home_upgrade",0).getString("choice","");if(is360()||SetupFlowPolicy.canFinish(busy.get(),choice.equals(getSharedPreferences("home_upgrade",0).getString("boot_choice_verified","!")),choice)){getSharedPreferences(pref(),0).edit().putBoolean("complete",true).putInt("journey_version",2).commit();web.loadUrl("file:///android_asset/"+assets()+"endcard.html");}}else web.evaluateJavascript("window.pgHomeChoiceCancelled&&window.pgHomeChoiceCancelled()",null);}}
 @Override protected void onPause(){if(web!=null)web.onPause();super.onPause();}
 @Override protected void onResume(){super.onResume();if(web!=null){web.onResume();web.evaluateJavascript("window.pgClockReturn&&window.pgClockReturn()",null);web.evaluateJavascript("window.pgPermissionReturn&&window.pgPermissionReturn()",null);}}
 @Override protected void onDestroy(){if(web!=null){web.stopLoading();web.removeJavascriptInterface("A5Setup");web.destroy();web=null;}super.onDestroy();}
 @Override public boolean dispatchKeyEvent(android.view.KeyEvent event){
  int key=event.getKeyCode();
  if(BuildConfig.DEBUG)android.util.Log.i("PGSetupKeys","key="+key+" action="+event.getAction());
  if((key==19||key==20||key==21||key==22||key==23||key==66)&&event.getAction()==android.view.KeyEvent.ACTION_UP)return true;
  if(web!=null){
   if(key==android.view.KeyEvent.KEYCODE_DPAD_CENTER||key==android.view.KeyEvent.KEYCODE_ENTER){if(event.getRepeatCount()==0)web.evaluateJavascript("(function(){var e=document.activeElement;if(!e||!e.matches('button,input'))e=document.querySelector('.pg-actions .primary')||document.querySelector('button');if(e){if(e.type==='checkbox'){e.checked=!e.checked;e.dispatchEvent(new Event('change',{bubbles:true}));}else e.click();}return {tag:e&&e.tagName,action:e&&e.dataset.act};})()",r->{if(BuildConfig.DEBUG)android.util.Log.i("PGSetupKeys","target="+r);});return true;}
   String direction=key==19?"ArrowUp":key==20?"ArrowDown":key==21?"ArrowLeft":key==22?"ArrowRight":null;
   if(direction!=null){web.evaluateJavascript("(function(){var e=document.activeElement;if(!e||e===document.body){e=document.querySelector('.pg-actions .primary')||document.querySelector('button');if(e)e.focus();}if(e)e.dispatchEvent(new KeyboardEvent('keydown',{key:'"+direction+"',bubbles:true,cancelable:true}));})()",null);return true;}
  }return super.dispatchKeyEvent(event);
 }
 @Override public void onBackPressed(){if(busy.get())return;web.evaluateJavascript("window.pgSetupBack?.()",null);}
}
