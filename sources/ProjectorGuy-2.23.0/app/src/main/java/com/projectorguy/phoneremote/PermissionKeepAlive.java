package com.projectorguy.phoneremote;
import android.content.*;import android.content.pm.PackageManager;import android.provider.Settings;import java.util.*;
final class PermissionKeepAlive {
 static boolean available(Context c){return c.checkSelfPermission("android.permission.WRITE_SECURE_SETTINGS")==PackageManager.PERMISSION_GRANTED;}
 static void restore(Context c){if(!available(c))return;String raw=Settings.Secure.getString(c.getContentResolver(),"enabled_accessibility_services");LinkedHashSet<String> all=new LinkedHashSet<>();if(raw!=null)for(String v:raw.split(":"))if(ComponentName.unflattenFromString(v)!=null)all.add(v);String own=new ComponentName(c,PointerService.class).flattenToString();if(all.add(own))Settings.Secure.putString(c.getContentResolver(),"enabled_accessibility_services",String.join(":",all));if(Settings.Secure.getInt(c.getContentResolver(),"accessibility_enabled",0)!=1)Settings.Secure.putInt(c.getContentResolver(),"accessibility_enabled",1);}
}
