package com.projectorguy.phoneremote;
import android.content.Context;import java.security.*;import java.nio.charset.StandardCharsets;
final class RememberedPhone {
 static String hash(String token){if(token==null||!token.matches("[a-f0-9]{48}"))return "";try{byte[] bytes=MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));StringBuilder b=new StringBuilder();for(byte x:bytes)b.append(String.format(java.util.Locale.ROOT,"%02x",x&255));return b.toString();}catch(Exception e){return "";}}
 static void remember(Context c,String token){String h=hash(token);if(!h.isEmpty())c.getSharedPreferences("phone_remote",0).edit().putString("paired_hash",h).commit();}
 static boolean authorised(Context c,String token){String saved=c.getSharedPreferences("phone_remote",0).getString("paired_hash",""),h=hash(token);return !saved.isEmpty()&&!h.isEmpty()&&MessageDigest.isEqual(saved.getBytes(StandardCharsets.US_ASCII),h.getBytes(StandardCharsets.US_ASCII));}
 static void forget(Context c){c.getSharedPreferences("phone_remote",0).edit().remove("paired_hash").commit();}
}
