package com.projectorguy.app;
import android.content.Context;import android.os.Build;import org.json.*;import java.net.*;import java.io.*;
final class AnnouncementFeed {
 static JSONArray pending(Context c)throws Exception {
  HttpURLConnection connection=(HttpURLConnection)new URL("https://raw.githubusercontent.com/karlbutlertts/xbj-apk-store/main/announcements.json").openConnection();connection.setConnectTimeout(8000);connection.setReadTimeout(8000);connection.setUseCaches(false);
  String body;try{if(connection.getResponseCode()!=200)return new JSONArray();try(InputStream in=connection.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1){if(out.size()+n>65536)throw new IOException("Announcement feed too large");out.write(b,0,n);}body=out.toString("UTF-8");}}finally{connection.disconnect();}
  JSONArray all=new JSONArray(body),result=new JSONArray();long version=BuildConfig.VERSION_CODE,now=System.currentTimeMillis();String model=Build.DEVICE.startsWith("pioneer5")?"a5pro":"360";
  for(int i=0;i<Math.min(all.length(),20);i++){JSONObject a=all.optJSONObject(i);if(a==null)continue;String id=a.optString("id");if("projector-guy-os-preview-20261216".equals(id))continue;long expires=a.optLong("expiresAt",0);if(!AnnouncementPolicy.eligible(a.optBoolean("enabled",false),id,expires,a.optLong("minVersionCode",67),a.optLong("maxVersionCode",0),version,now)||UpdateNotifications.prefs(c).getBoolean(id,false))continue;JSONArray models=a.optJSONArray("models");boolean match=models==null;for(int k=0;models!=null&&k<models.length();k++)match|=models.optString(k).equals("all")||models.optString(k).equals(model);if(!match)continue;String title=a.optString("title"),text=a.optString("body");if(title.isEmpty()||title.length()>100||text.isEmpty()||text.length()>240)continue;result.put(new JSONObject().put("packageName","com.projectorguy.app").put("name","Projector Guy").put("noticeId",id).put("noticeTitle",title).put("noticeBody",text).put("noticeAction",a.optString("actionLabel","Open Projector Guy")).put("noticeExpiresAt",expires));break;
  }return result;
 }
}
