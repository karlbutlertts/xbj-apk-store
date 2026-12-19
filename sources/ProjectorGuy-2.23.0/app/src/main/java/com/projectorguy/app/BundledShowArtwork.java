package com.projectorguy.app;
import android.content.Context;import org.json.*;import java.io.*;
/** Offline artwork for exact, verified programme identities only. */
public final class BundledShowArtwork {
 private static JSONArray entries;
 private static synchronized JSONArray entries(Context c){if(entries==null)try(InputStream in=c.getAssets().open("cinema/show-artwork.json");ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1)out.write(b,0,n);entries=new JSONArray(out.toString("UTF-8"));}catch(Exception e){entries=new JSONArray();}return entries;}
 public static String find(Context c,JSONObject item){String title=item.optString("series_title");if(title.isEmpty())title=item.optString("title");String pkg=item.optString("package_name");for(int i=0;i<entries(c).length();i++){JSONObject row=entries(c).optJSONObject(i);if(row==null)continue;String expected=row.optString("package");boolean same=pkg.equals(expected)||(pkg.equals("com.amazon.avod.thirdpartyclient")&&expected.equals("com.amazon.amazonvideo.livingroom"));if(same&&ArtworkPolicy.exact(title,row.optString("title"))&&ArtworkPolicy.landscape(row.optInt("width"),row.optInt("height")))return "asset:"+row.optString("asset");}return "";}
}
