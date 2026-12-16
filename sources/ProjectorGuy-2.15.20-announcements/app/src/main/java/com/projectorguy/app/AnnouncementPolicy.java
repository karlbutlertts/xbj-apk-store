package com.projectorguy.app;
final class AnnouncementPolicy {
 static boolean eligible(boolean enabled,String id,long expires,long min,long max,long version,long now){return enabled&&id!=null&&id.matches("[a-zA-Z0-9_-]{1,80}")&&expires>now&&version>=min&&(max<=0||version<=max);}
}
