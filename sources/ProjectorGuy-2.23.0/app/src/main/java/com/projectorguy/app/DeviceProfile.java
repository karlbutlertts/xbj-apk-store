package com.projectorguy.app;
import android.content.Context;import android.os.Build;
public final class DeviceProfile {
 public static boolean a5(){return Build.DEVICE.startsWith("pioneer5");}
 public static boolean is360(Context c){return Projector360Optimisation.supported(c);}
 public static String model(Context c){return is360(c)?"360":a5()?"a5pro":"unsupported";}
 public static String setupPrefs(Context c){return is360(c)?"360_setup":"a5_setup";}
}
