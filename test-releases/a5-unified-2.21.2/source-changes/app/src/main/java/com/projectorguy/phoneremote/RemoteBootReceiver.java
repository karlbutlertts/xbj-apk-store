package com.projectorguy.phoneremote;
import android.content.*;
public final class RemoteBootReceiver extends BroadcastReceiver {
 public void onReceive(Context c,Intent i){ensure(c);}
 public static void ensure(Context c){if(!android.os.Build.DEVICE.startsWith("pioneer5")||!c.getSharedPreferences("phone_remote",0).getBoolean("enabled",false)||!c.getSharedPreferences("phone_remote",0).getBoolean("auto_start",false)||!PermissionKeepAlive.available(c))return;try{PermissionKeepAlive.restore(c);if(RemoteService.instance==null)c.startForegroundService(new Intent(c,RemoteService.class));}catch(Exception e){android.util.Log.w("PGPhoneRemote","Automatic startup unavailable; open Phone remote",e);}}
}
