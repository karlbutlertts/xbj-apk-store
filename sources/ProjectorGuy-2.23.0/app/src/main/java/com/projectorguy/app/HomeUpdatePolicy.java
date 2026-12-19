package com.projectorguy.app;
final class HomeUpdatePolicy {
 static boolean externalHome(String foreground,String own,String resolvedHome){return foreground!=null&&resolvedHome!=null&&!foreground.equals(own)&&foreground.equals(resolvedHome);}
 static final long OFFER_DELAY=2000;
 static boolean settled(long now,long entered){return now>=entered&&now-entered>=OFFER_DELAY;}
 static final long COOLDOWN=30*60*1000L;
 static boolean due(long now,long last){return last<=0||now<last||now-last>=COOLDOWN;}
}
