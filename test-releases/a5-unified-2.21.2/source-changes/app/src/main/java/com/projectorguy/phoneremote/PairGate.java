package com.projectorguy.phoneremote;
import java.security.*;import java.util.*;
final class PairGate {
 private final SecureRandom random=new SecureRandom();private String pin,token="";private long expires;private final Map<String,long[]> attempts=new HashMap<>();
 PairGate(){reset();}
 synchronized void reset(){pin=String.format(Locale.US,"%06d",100000+random.nextInt(900000));token="";expires=0;attempts.clear();}
 synchronized String code(){return pin;}
 synchronized String pair(String peer,String code,long now){if(attempts.size()>32)attempts.clear();long[] a=attempts.get(peer);if(a==null||now-a[0]>=60000){a=new long[]{now,0};attempts.put(peer,a);}if(a[1]>=5)return null;a[1]++;if(!MessageDigest.isEqual(pin.getBytes(java.nio.charset.StandardCharsets.UTF_8),code.getBytes(java.nio.charset.StandardCharsets.UTF_8)))return null;byte[] b=new byte[24];random.nextBytes(b);StringBuilder out=new StringBuilder();for(byte x:b)out.append(String.format(Locale.US,"%02x",x&255));token=out.toString();expires=now+8*60*60*1000L;return token;}
 synchronized boolean authorised(String supplied,long now){return !token.isEmpty()&&now<expires&&MessageDigest.isEqual(token.getBytes(java.nio.charset.StandardCharsets.UTF_8),supplied.getBytes(java.nio.charset.StandardCharsets.UTF_8));}
 synchronized boolean paired(long now){return !token.isEmpty()&&now<expires;}
 synchronized void disconnect(){token="";expires=0;}
}
