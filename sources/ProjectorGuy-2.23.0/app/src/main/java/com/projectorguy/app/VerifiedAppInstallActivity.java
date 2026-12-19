package com.projectorguy.app;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.*;
import android.net.Uri;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import androidx.core.content.FileProvider;
import org.json.*;
import java.io.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.*;

/** Shared single-APK installer. Only an explicit confirmation can remove an installed app. */
public final class VerifiedAppInstallActivity extends Activity {
 static final int REMOVE=711, INSTALL=712, PERMISSION=713;
 final ExecutorService io=Executors.newSingleThreadExecutor();
 final Handler main=new Handler(Looper.getMainLooper());
 TextView title,copy; LinearLayout actions; ProgressBar progress;
 File staged; String pkg="",label="app",digest="",phase="verify",expectedHash="",expectedPackage="";
 long version=-1,expectedVersion=-1; boolean trusted,removed,dead,processing,verifying; int deferredRequest=-1,deferredResult; Intent deferredData;
 PackageInfo archive; Dialog confirmation;
 static Intent intent(Activity a,File file,String name,String packageName,long code,String sha){
  return new Intent(a,VerifiedAppInstallActivity.class).putExtra("apk_path",file.getAbsolutePath()).putExtra("app_name",name).putExtra("expected_package",packageName).putExtra("expected_version",code).putExtra("expected_sha256",sha);
 }
 public void onCreate(Bundle saved){
  super.onCreate(saved);getWindow().getDecorView().setSystemUiVisibility(5894);build();
  if(saved!=null){pkg=saved.getString("pkg","");label=saved.getString("label","app");digest=saved.getString("digest","");phase=saved.getString("phase","verify");removed=saved.getBoolean("removed");expectedHash=saved.getString("expectedHash","");expectedPackage=saved.getString("expectedPackage","");expectedVersion=saved.getLong("expectedVersion",-1);String path=saved.getString("staged","");if(!path.isEmpty())staged=new File(path);}
  else{label=getIntent().getStringExtra("app_name");if(label==null)label="app";expectedHash=getIntent().getStringExtra("expected_sha256");if(expectedHash==null)expectedHash="";expectedPackage=getIntent().getStringExtra("expected_package");if(expectedPackage==null)expectedPackage="";expectedVersion=getIntent().getLongExtra("expected_version",-1);String path=getIntent().getStringExtra("apk_path");if(path!=null)staged=new File(path);removed=getIntent().getBooleanExtra("resume_removed",false);if(removed)phase="failed_removed";}
  if(saved!=null){deferredRequest=saved.getInt("deferredRequest",-1);deferredResult=saved.getInt("deferredResult");deferredData=saved.getParcelable("deferredData");}
  String resumePhase=phase;
  verify(()->{if(removed||"remove".equals(resumePhase)||"install".equals(resumePhase)||"failed_removed".equals(resumePhase)){if(!isInstalled())removed=true;persist();showReadyToContinue();}else assess();});
 }
 void build(){
  LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setGravity(Gravity.CENTER);root.setPadding(CinemaUi.d(this,110),CinemaUi.d(this,36),CinemaUi.d(this,110),CinemaUi.d(this,36));root.setBackground(CinemaUi.background());
  root.addView(CinemaUi.brand(this,"App installation"));title=CinemaUi.text(this,"Checking your download…",30,com.projectorguy.app.LauncherTheme.color(0xfff3f7ff));title.setPadding(0,CinemaUi.d(this,30),0,CinemaUi.d(this,15));root.addView(title);copy=CinemaUi.text(this,"Your installed apps stay in place while we verify the APK.",19,com.projectorguy.app.LauncherTheme.color(0xffbdcde0));root.addView(copy);
  progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);progress.setIndeterminate(true);LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(-1,CinemaUi.d(this,8));pp.topMargin=CinemaUi.d(this,25);root.addView(progress,pp);actions=new LinearLayout(this);LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(-1,CinemaUi.d(this,60));ap.topMargin=CinemaUi.d(this,30);root.addView(actions,ap);setContentView(root);
 }
 void buttons(String first,Runnable one,String second,Runnable two){actions.removeAllViews();String[] names={first,second};Runnable[] callbacks={one,two};for(int i=0;i<2;i++)if(names[i]!=null){TextView b=CinemaUi.button(this,names[i],i==0,callbacks[i]);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1);if(i>0)lp.leftMargin=CinemaUi.d(this,14);actions.addView(b,lp);}if(actions.getChildCount()>0)actions.getChildAt(0).requestFocus();}
 void working(String heading,String body){processing=true;title.setText(heading);copy.setText(body);progress.setVisibility(View.VISIBLE);actions.removeAllViews();}
 void verify(Runnable ready){
  verifying=true;working("Verifying "+label+"…","Checking the complete download, package and signing information before changing anything.");
  io.execute(()->{try{
   if(staged==null||!staged.isFile())throw new IOException("The verified download is missing. Download the app again.");
   File f=staged.getCanonicalFile(),cache=new File(getCacheDir(),"updates").getCanonicalFile(),stable=new File(getFilesDir(),"install-staging").getCanonicalFile();
   if(!f.getParentFile().equals(cache)&&!f.getParentFile().equals(stable))throw new IOException("Unsupported installation file.");
   String actual=hash(f);if(!digest.isEmpty()&&!digest.equals(actual))throw new IOException("The APK changed. Your installed app was kept.");
   if(!expectedHash.isEmpty()&&(!expectedHash.matches("[a-fA-F0-9]{64}")||!expectedHash.equalsIgnoreCase(actual)))throw new IOException("Download verification failed. Your installed app was kept.");
   PackageInfo parsed=packageArchive(f);if(parsed==null||parsed.applicationInfo==null||signers(parsed,false).isEmpty())throw new IOException("Android could not verify this APK's package and signing information.");
   if(!expectedPackage.isEmpty()&&!expectedPackage.equals(parsed.packageName)||expectedVersion>=0&&expectedVersion!=code(parsed))throw new IOException("This APK does not match the selected library entry.");
   if(Build.VERSION.SDK_INT>=24&&parsed.applicationInfo.minSdkVersion>Build.VERSION.SDK_INT)throw new IOException("This app needs a newer Android version. Your installed app was kept.");
   if(!parsed.packageName.matches("[A-Za-z0-9_]+(\\.[A-Za-z0-9_]+)+"))throw new IOException("Invalid app package.");
   pkg=parsed.packageName;archive=parsed;version=code(parsed);digest=actual;trusted=!expectedHash.isEmpty();if("your selected app".equals(label)){parsed.applicationInfo.sourceDir=f.getAbsolutePath();parsed.applicationInfo.publicSourceDir=f.getAbsolutePath();label=parsed.applicationInfo.loadLabel(getPackageManager()).toString();}
   if(!trusted){try{String feed=GuideInstallActivity.readLimited(GuideInstallActivity.connection(GuideInstallActivity.FEED),2*1024*1024);JSONArray entries=new JSONArray(feed);for(int i=0;i<entries.length();i++){JSONObject a=entries.getJSONObject(i);if(pkg.equals(a.optString("packageName"))&&version==a.optLong("versionCode",-1)&&actual.equalsIgnoreCase(a.optString("sha256"))){trusted=true;expectedHash=actual;break;}}}catch(Exception ignored){}}
   if(!f.getParentFile().equals(stable)){if(getFilesDir().getUsableSpace()<f.length()+32L*1024*1024)throw new IOException("Not enough free storage to keep the replacement ready. Your installed app was kept.");stable.mkdirs();File destination=new File(stable,pkg+"-"+actual+".apk");try(InputStream in=new FileInputStream(f);OutputStream out=new FileOutputStream(destination)){byte[] bytes=new byte[65536];int n;while((n=in.read(bytes))!=-1)out.write(bytes,0,n);}if(!actual.equals(hash(destination))){destination.delete();throw new IOException("The staged APK failed verification.");}staged=destination;}
   persist();main.post(()->{if(!dead){verifying=false;processing=false;progress.setVisibility(View.GONE);if(deferredRequest>=0){int request=deferredRequest,result=deferredResult;Intent data=deferredData;deferredRequest=-1;deferredData=null;handleResult(request,result,data);}else ready.run();}});
  }catch(Exception e){main.post(()->{verifying=false;fail(e.getMessage());});}});
 }
 PackageInfo packageArchive(File f){return getPackageManager().getPackageArchiveInfo(f.getAbsolutePath(),Build.VERSION.SDK_INT>=28?PackageManager.GET_SIGNING_CERTIFICATES:PackageManager.GET_SIGNATURES);}
 static long code(PackageInfo p){return Build.VERSION.SDK_INT>=28?p.getLongVersionCode():p.versionCode;}
 static Set<String> signers(PackageInfo p,boolean history){Set<String> out=new HashSet<>();android.content.pm.Signature[] signatures=null;if(Build.VERSION.SDK_INT>=28&&p.signingInfo!=null)signatures=history&&!p.signingInfo.hasMultipleSigners()?p.signingInfo.getSigningCertificateHistory():p.signingInfo.getApkContentsSigners();else signatures=p.signatures;if(signatures!=null)for(android.content.pm.Signature s:signatures)out.add(s.toCharsString());return out;}
 PackageInfo installed(){try{return getPackageManager().getPackageInfo(pkg,Build.VERSION.SDK_INT>=28?PackageManager.GET_SIGNING_CERTIFICATES:PackageManager.GET_SIGNATURES);}catch(PackageManager.NameNotFoundException e){return null;}}
 boolean isInstalled(){return installed()!=null;}
 void assess(){
  PackageInfo old=installed();boolean protectedApp=pkg.equals(getPackageName())||old!=null&&(old.applicationInfo.flags&(ApplicationInfo.FLAG_SYSTEM|ApplicationInfo.FLAG_UPDATED_SYSTEM_APP|ApplicationInfo.FLAG_PERSISTENT))!=0;
  InstallCompatibility.Route route=InstallCompatibility.route(old!=null,old==null?0:code(old),version,old==null?Collections.emptySet():signers(old,false),signers(archive,false),signers(archive,true),trusted,protectedApp);
  if(route==InstallCompatibility.Route.BLOCK){fail(old!=null&&version<code(old)?"This download is older than your installed app. Nothing was removed.":protectedApp?"A factory or Projector Guy app cannot be replaced through this flow. Your installed app was kept.":"This replacement could not be verified against the app library. Your installed app was kept.");return;}
  if(route!=InstallCompatibility.Route.REPLACE){beginInstall();return;}
  if(Build.VERSION.SDK_INT<24){fail("This Android version cannot verify a safe replacement. Your current app was kept.");return;}
  if(!canInstall()){openPermission();return;}
  phase="ready";persist();title.setText("A fresh installation is needed");copy.setText(label+" uses a different signing key from your installed copy. Nothing has been removed.");
  confirmation=CinemaUi.actions(this,"Update your installed app?",label+" needs a fresh installation because its signing key has changed. Your saved login, settings and downloads may be lost, so you may need to sign in again.\n\nThe replacement APK is downloaded and verified. Android will ask you to confirm removal.",new String[]{"Keep current version","Replace & install"},new Runnable[]{()->complete(false,"Your current app was kept."),()->prepareRemoval()});
  confirmation.setOnCancelListener(d->complete(false,"Your current app was kept."));
 }
 void prepareRemoval(){
  verify(()->{PackageInfo old=installed();if(old==null){removed=true;beginInstall();return;}boolean protectedApp=pkg.equals(getPackageName())||(old.applicationInfo.flags&(ApplicationInfo.FLAG_SYSTEM|ApplicationInfo.FLAG_UPDATED_SYSTEM_APP|ApplicationInfo.FLAG_PERSISTENT))!=0;InstallCompatibility.Route route=InstallCompatibility.route(true,code(old),version,signers(old,false),signers(archive,false),signers(archive,true),trusted,protectedApp);if(route!=InstallCompatibility.Route.REPLACE){assess();return;}
   if(!canInstall()){openPermission();return;}
   Intent installer=installIntent();Intent removal=new Intent(Intent.ACTION_UNINSTALL_PACKAGE,Uri.parse("package:"+pkg)).putExtra(Intent.EXTRA_RETURN_RESULT,true);
   if(installer.resolveActivity(getPackageManager())==null||removal.resolveActivity(getPackageManager())==null){fail("Android's installer or removal screen is unavailable. Your current app was kept.");return;}
   phase="remove";persist();working("Replace "+label,"Confirm removal in Android. The verified replacement stays ready on your projector.");try{startActivityForResult(removal,REMOVE);}catch(Exception e){fail("Could not open Android's removal screen. Your current app was kept.");}
  });
 }
 boolean canInstall(){return Build.VERSION.SDK_INT<26||getPackageManager().canRequestPackageInstalls();}
 void openPermission(){phase="permission";persist();processing=false;progress.setVisibility(View.GONE);title.setText("Allow app installation");copy.setText("On the next Android screen, turn ON “Allow from this source” for Projector Guy, then press Back. We will check it before continuing. No installed app has been removed.");buttons("Open permission",()->{try{startActivityForResult(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+getPackageName())),PERMISSION);}catch(Exception e){fail("Installation permission settings are unavailable.");}},"Keep current version",()->complete(false,"Your current app was kept."));}
 Intent installIntent(){Uri uri=FileProvider.getUriForFile(this,getPackageName()+".fileprovider",staged);return new Intent(Intent.ACTION_INSTALL_PACKAGE).setData(uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION).putExtra(Intent.EXTRA_RETURN_RESULT,true);}
 void beginInstall(){
  if(!canInstall()){openPermission();return;}
  if(staged==null||!staged.exists()){fail("The replacement file is missing. Download it again from Entertainment.");return;}
  phase="ready";persist();processing=false;progress.setVisibility(View.GONE);title.setText("Ready to install "+label);copy.setText("Android will open its installer next. Choose Install, wait for App installed, then choose Done to return here. If you choose Cancel, your verified download stays ready to retry.");buttons("Open Android installer",()->launchInstall(),"Not now",()->complete(false,"Installation paused. Your verified download is saved."));
 }
 void launchInstall(){phase="install";persist();working("Installing "+label,"Choose Install in Android, then Done to return to Projector Guy.");try{startActivityForResult(installIntent(),INSTALL);}catch(Exception e){fail("Android’s installer could not be opened. Your verified APK is saved.");}}
 void showReadyToContinue(){processing=false;progress.setVisibility(View.GONE);title.setText("Finish installing "+label);copy.setText(removed?"The old app has been removed. Your verified replacement is saved on this projector; choose Install to finish.":"Your verified download is ready. Nothing else will be removed without confirmation.");buttons("Install",()->verify(()->assess()),"Later",()->complete(false,"Your verified APK is saved. Return to Entertainment to finish installing."));}
 protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(verifying||archive==null){deferredRequest=request;deferredResult=result;deferredData=data;if(!verifying)verify(()->{});return;}handleResult(request,result,data);}
 void handleResult(int request,int result,Intent data){
  if(request==REMOVE){processing=false;if(isInstalled()){complete(false,"Removal cancelled. Your installed app was kept.");return;}removed=true;phase="removed";persist();verify(()->beginInstall());}
  else if(request==PERMISSION){processing=false;if(canInstall())verify(()->assess());else fail("Installation permission was not granted. Your current app was kept.");}
  else if(request==INSTALL){processing=false;PackageInfo got=installed();boolean correct=got!=null&&code(got)==version&&signers(got,false).equals(signers(archive,false));if(result==RESULT_OK&&correct){complete(true,label+" installed. You may need to sign in again.");}else fail(removed?"Installation did not finish. Your verified APK is saved: choose Retry installation.":"Installation did not finish. Your existing app was kept.");}
 }
 void fail(String message){if(dead)return;processing=false;phase=removed?"failed_removed":"failed";persist();progress.setVisibility(View.GONE);title.setText(removed?"Finish your installation":"Your installed apps are safe");copy.setText(message==null?"Installation could not finish.":message);buttons(removed?"Retry installation":"Retry",()->verify(()->assess()),removed?"Later":"Back",()->complete(false,copy.getText().toString()));}
 void complete(boolean success,String message){if(dead)return;if(success||!removed){getSharedPreferences("verified_install",0).edit().clear().commit();if(staged!=null&&staged.getParentFile().equals(new File(getFilesDir(),"install-staging")))staged.delete();}else persist();setResult(success?RESULT_OK:RESULT_CANCELED,new Intent().putExtra("install_message",message).putExtra("package_name",pkg));finish();}
 static Intent pending(Activity a,String packageName){android.content.SharedPreferences p=a.getSharedPreferences("verified_install",0);String path=p.getString("path","");if(!p.getBoolean("removed",false)||!packageName.equals(p.getString("package",""))||path.isEmpty()||!new File(path).isFile())return null;return intent(a,new File(path),p.getString("label","app"),packageName,p.getLong("version",-1),p.getString("sha256","")).putExtra("resume_removed",true);}
 void persist(){if(staged==null)return;getSharedPreferences("verified_install",0).edit().putString("path",staged.getAbsolutePath()).putString("package",pkg).putString("label",label).putString("sha256",digest).putLong("version",version).putString("phase",phase).putBoolean("removed",removed).commit();}
 static String hash(File file)throws Exception{MessageDigest sha=MessageDigest.getInstance("SHA-256");try(InputStream in=new FileInputStream(file)){byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1)sha.update(b,0,n);}StringBuilder s=new StringBuilder();for(byte b:sha.digest())s.append(String.format(Locale.ROOT,"%02x",b&255));return s.toString();}
 protected void onSaveInstanceState(Bundle out){super.onSaveInstanceState(out);out.putInt("deferredRequest",deferredRequest);out.putInt("deferredResult",deferredResult);out.putParcelable("deferredData",deferredData);out.putString("pkg",pkg);out.putString("label",label);out.putString("digest",digest);out.putString("phase",phase);out.putBoolean("removed",removed);out.putString("expectedHash",expectedHash);out.putString("expectedPackage",expectedPackage);out.putLong("expectedVersion",expectedVersion);if(staged!=null)out.putString("staged",staged.getAbsolutePath());}
 public void onBackPressed(){if(processing){Toast.makeText(this,"Please wait for this step to finish",Toast.LENGTH_SHORT).show();return;}complete(false,removed?"Your verified APK is saved for retry.":"Your current app was kept.");}
 protected void onDestroy(){dead=true;if(confirmation!=null)confirmation.dismiss();main.removeCallbacksAndMessages(null);io.shutdownNow();super.onDestroy();}
}
