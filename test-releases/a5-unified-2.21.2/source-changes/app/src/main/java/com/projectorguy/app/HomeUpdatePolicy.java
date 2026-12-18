package com.projectorguy.app;
final class HomeUpdatePolicy {
 static final long COOLDOWN=30*60*1000L;
 static boolean due(long now,long last){return last<=0||now<last||now-last>=COOLDOWN;}
}
