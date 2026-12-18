package com.projectorguy.app;
import javax.crypto.Mac;import javax.crypto.spec.SecretKeySpec;import java.nio.ByteBuffer;import java.util.Locale;
final class HybridCode {
 static byte[] decode(String text){java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();int bits=0,value=0;for(char c:text.toUpperCase(Locale.ROOT).toCharArray()){int digit="ABCDEFGHIJKLMNOPQRSTUVWXYZ234567".indexOf(c);if(digit<0)continue;value=(value<<5)|digit;bits+=5;if(bits>=8){out.write((value>>(bits-8))&255);bits-=8;}}return out.toByteArray();}
 static String hotp(String secret,long counter)throws Exception{Mac mac=Mac.getInstance("HmacSHA1");mac.init(new SecretKeySpec(decode(secret),"HmacSHA1"));byte[] sig=mac.doFinal(ByteBuffer.allocate(8).putLong(counter).array());int at=sig[19]&15;int n=((sig[at]&127)<<24)|((sig[at+1]&255)<<16)|((sig[at+2]&255)<<8)|(sig[at+3]&255);return String.format(Locale.ROOT,"%06d",n%1000000);}
 static boolean check(String secret,String input,long seconds,int step,int window)throws Exception{if(input==null||!input.matches("[0-9]{6}"))return false;for(int w=-window;w<=window;w++)if(input.equals(hotp(secret,Math.floorDiv(seconds+w*step,step))))return true;return false;}
}
