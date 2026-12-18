package com.projectorguy.app;
import org.json.*;import java.net.*;import java.io.*;
/** Best-effort public title lookup. Exact unique film/series matches only; no account data. */
final class OnlineArtwork {
 static JSONObject find(JSONObject item)throws Exception{
  String title=item.optString("series_title",item.optString("title")).trim();if(title.length()<2||title.length()>160||item.optString("package_name").contains("youtube"))return null;
  String query=title.toLowerCase(java.util.Locale.ROOT);String initial=query.substring(0,1);if(!initial.matches("[a-z0-9]"))return null;
  HttpURLConnection c=(HttpURLConnection)new URL("https://v3.sg.media-imdb.com/suggestion/"+initial+"/"+URLEncoder.encode(query,"UTF-8").replace("+","%20")+".json").openConnection();c.setConnectTimeout(3500);c.setReadTimeout(3500);c.setRequestProperty("User-Agent","ProjectorGuyArtwork/1.0");
  JSONObject response;try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1){if(out.size()+n>750000)throw new IOException("Artwork response too large");out.write(b,0,n);}response=new JSONObject(out.toString("UTF-8"));}finally{c.disconnect();}
  JSONArray results=response.optJSONArray("d");if(results==null)return null;JSONObject unique=null;int matches=0;
  for(int i=0;i<results.length();i++){JSONObject r=results.getJSONObject(i);String kind=r.optString("qid");if(!(kind.equals("movie")||kind.equals("tvSeries")||kind.equals("tvMiniSeries"))||!ArtworkPolicy.exact(title,r.optString("l")))continue;matches++;unique=r;}
  if(matches!=1||unique==null)return null;JSONObject image=unique.optJSONObject("i");if(image==null)return null;int w=image.optInt("width"),h=image.optInt("height");String url=image.optString("imageUrl");if(!HdArtwork.safeImage(url)||!HdArtwork.highResolution(w,h))return null;
  return new JSONObject().put("url",url).put("width",w).put("height",h).put("name",title).put("credit","IMDb").put("source_url","https://www.imdb.com/title/"+unique.optString("id")+"/");
 }
}
