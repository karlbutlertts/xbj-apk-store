package com.projectorguy.app;
import android.content.*;import org.json.*;import java.util.*;
/** Small, device-local playback history. No account data or network reporting. */
public final class WatchingHistory {
 public static final String PREFS="watching_history";
 public static boolean enabled(Context c){return c.getSharedPreferences(PREFS,0).getBoolean("enabled",false);}
 public static boolean supported(String p){return Arrays.asList("com.netflix.mediaclient","com.netflix.ninja","org.beebplayer.android","air.ITVMobilePlayer","com.itv.itvplayer","com.channel4.ondemand","com.mobileiq.demand5","com.channel5.my5","com.disney.disneyplus","com.amazon.amazonvideo.livingroom","com.amazon.avod.thirdpartyclient","com.google.android.youtube","com.google.android.youtube.tv").contains(p);}
 public static synchronized void save(Context c,JSONObject item){try{JSONArray old=new JSONArray(c.getSharedPreferences(PREFS,0).getString("items","[]")),next=new JSONArray();next.put(item);for(int i=0;i<old.length()&&next.length()<24;i++){JSONObject o=old.getJSONObject(i);if(!(o.optString("package_name").equals(item.optString("package_name"))&&o.optString("title").equals(item.optString("title"))))next.put(o);}c.getSharedPreferences(PREFS,0).edit().putString("items",next.toString()).apply();}catch(Exception ignored){}}
 public static void append(Context c,ArrayList<JSONObject> rows){if(!enabled(c))return;try{JSONArray a=new JSONArray(c.getSharedPreferences(PREFS,0).getString("items","[]"));for(int i=0;i<a.length();i++){JSONObject o=a.getJSONObject(i);boolean duplicate=false;for(JSONObject r:rows)if(r.optString("package_name").equals(o.optString("package_name"))&&r.optString("title").equalsIgnoreCase(o.optString("title"))){duplicate=true;if(o.optLong("last_engagement_time_utc_millis")>r.optLong("last_engagement_time_utc_millis"))r.put("last_engagement_time_utc_millis",o.optLong("last_engagement_time_utc_millis"));break;}if(!duplicate)rows.add(o);}}catch(Exception ignored){}}
}
