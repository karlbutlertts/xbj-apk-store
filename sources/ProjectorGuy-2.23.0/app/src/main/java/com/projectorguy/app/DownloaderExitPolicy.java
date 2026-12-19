package com.projectorguy.app;
final class DownloaderExitPolicy {
 static boolean shouldClose(boolean enabled,boolean seen,String next,boolean realApp){
  if(!enabled||!seen||!realApp||next==null||next.isEmpty()||next.equals("com.esaba.downloader"))return false;
  return !next.startsWith("com.android.")&&!next.startsWith("com.google.android.")&&!next.equals("android")&&!next.equals("com.zhiying.settings");
 }
}
