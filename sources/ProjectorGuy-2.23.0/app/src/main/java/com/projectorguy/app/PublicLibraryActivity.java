package com.projectorguy.app;
import android.content.*;import org.json.*;import java.util.*;
/** Shares the native library shell and verified installer; Entertainment stays separately locked. */
public final class PublicLibraryActivity extends HybridEntertainmentActivity {
 @Override boolean entertainmentMode(){return false;}
 @Override ArrayList<JSONObject> loadEntries()throws Exception{
  java.io.File f=new java.io.File(getFilesDir(),"hybrid-apps.json");String data=HybridAccess.read(f.exists()?new java.io.FileInputStream(f):getAssets().open("hybrid/apps.json"));JSONArray all=new JSONArray(data);ArrayList<JSONObject> out=new ArrayList<>();java.util.HashSet<String> seen=new java.util.HashSet<>();
  for(int i=0;i<all.length();i++){JSONObject a=all.getJSONObject(i);if(a.optString("file").startsWith("entertainment/")||a.optString("packageName").isEmpty()||a.optString("packageName").equals(getPackageName()))continue;JSONArray models=a.optJSONArray("models");boolean match=false;for(int j=0;models!=null&&j<models.length();j++)match|=Arrays.asList(DeviceProfile.model(this),"all").contains(models.optString(j));if(match&&a.optInt("minSdk",21)<=android.os.Build.VERSION.SDK_INT&&!a.optString("packageName").startsWith("io.github.lozza.tellygrid")&&seen.add(a.optString("packageName")))out.add(a);}
  out.add(new JSONObject("{\"name\":\"Live TV guide\",\"packageName\":\"com.projectorguy.guide\",\"versionCode\":1,\"tags\":[\"livetv\"],\"icon\":\"icons/tellygrid-app.svg\"}"));return out;
 }
 @Override void download(JSONObject a){if(a.optString("packageName").equals("com.projectorguy.guide")){startActivity(new Intent(this,HomeUpgradeActivity.class).putExtra("guide_only",true));return;}super.download(a);}
 @Override void select(JSONObject a){if(a.optString("packageName").equals("com.projectorguy.guide")){if(installed(a))open(a);else startActivity(new Intent(this,HomeUpgradeActivity.class).putExtra("guide_only",true));return;}JSONArray parts=a.optJSONArray("splits");if(parts!=null&&parts.length()>0&&(!installed(a)||newer(a))){CinemaUi.actions(this,"Install "+a.optString("name"),"This library entry uses Android’s multi-file installer. Open the existing app library to install it. Your current apps and sign-ins stay in place.",new String[]{"Open installer library","Back"},new Runnable[]{()->startActivity(new Intent(this,MainActivity.class).putExtra("setup_destination","home").putExtra("catalogue_view","streaming")),()->{}});return;}super.select(a);}
}
