package com.projectorguy.app;
/** Disk headroom for optional compilation; not a prerequisite for the rest of setup. */
final class CompilationStoragePolicy {
 static final long RESERVE_BYTES=400L*1024*1024;
 static boolean defer(long available){return available<RESERVE_BYTES;}
 static final class Pause extends Exception {
  Pause(long available,int processed){this(available,processed,false);}
  Pause(long available,int processed,boolean timeBudget){super(timeBudget?"Optional app preparation paused to keep setup moving. Other improvements are saved. Finish app preparation later from Optimise.":"App preparation paused: "+available/(1024*1024)+" MiB free; "+processed+" apps processed. Other improvements are saved. App preparation can be finished later when storage is available.");}
 }
}
