package com.projectorguy.app;
import android.content.Context;import android.os.SystemClock;import java.io.IOException;
/** Setup waits for lifecycle callbacks, not a polling loop or a permission-write receipt. */
final class HelperReadiness {
 static final Object LOCK=new Object();
 static void changed(){synchronized(LOCK){LOCK.notifyAll();}}
 static void await(Context c,boolean playback,boolean shade)throws IOException{long until=SystemClock.elapsedRealtime()+10000;synchronized(LOCK){while(true){if(!HelperRepairService.active(c))throw new IOException("Helper repair paused. Retry this setup step after returning from Android settings.");if(KeystoneEnglishService.connected&&(!shade||ItvxSelectionService.bound)&&(!playback||PlaybackWatcherService.connected))return;long left=until-SystemClock.elapsedRealtime();if(left<=0)throw new IOException("A helper has not connected yet. Check playback access, then retry; existing apps and settings are kept.");try{LOCK.wait(left);}catch(InterruptedException e){Thread.currentThread().interrupt();throw new IOException("Helper setup interrupted");}}}}
}
