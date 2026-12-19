package com.projectorguy.app;
import java.net.URI;
final class SelfUpdatePolicy {
 static boolean valid(long installed,long remote,String digest,String url){
  if(remote<=installed||digest==null||!digest.matches("[a-fA-F0-9]{64}"))return false;
  try{URI u=new URI(url);return "https".equals(u.getScheme())&&u.getUserInfo()==null&&(u.getPort()==-1||u.getPort()==443)&&("raw.githubusercontent.com".equals(u.getHost())||"media.githubusercontent.com".equals(u.getHost()))&&(u.getPath().startsWith("/karlbutlertts/xbj-apk-store/")||"media.githubusercontent.com".equals(u.getHost())&&u.getPath().startsWith("/media/karlbutlertts/xbj-apk-store/"))&&u.getPath().endsWith(".apk")&&!u.getPath().contains("..");}catch(Exception e){return false;}
 }
}
