package com.projectorguy.app;
/** Pure routing rules shared by the setup entry and finish gates. */
final class SetupFlowPolicy {
 static boolean resume(boolean supported,boolean activated,boolean started,boolean complete){return supported&&activated&&started&&!complete;}
 static boolean canFinish(boolean busy,boolean homeSaved,String choice){return !busy&&homeSaved&&("new".equals(choice)||"old".equals(choice));}
}
