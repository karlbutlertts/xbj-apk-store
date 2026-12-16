package com.projectorguy.app;
final class HomeKeyPolicy {
 static boolean handles(boolean ownHome,int keyCode){return ownHome&&keyCode==3;}
}
