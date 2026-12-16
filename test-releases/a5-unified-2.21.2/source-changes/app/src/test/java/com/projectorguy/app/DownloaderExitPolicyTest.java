package com.projectorguy.app;
import org.junit.Test;import static org.junit.Assert.*;
public class DownloaderExitPolicyTest {
 @Test public void leavingToHomeCloses(){assertTrue(DownloaderExitPolicy.shouldClose(true,true,"com.projectorguy.app",true));}
 @Test public void permissionInstallerAndKeyboardDoNotClose(){for(String p:new String[]{"com.android.packageinstaller","com.android.permissioncontroller","com.android.inputmethod.pinyin","com.android.systemui","com.google.android.gms","com.esaba.downloader"})assertFalse(p,DownloaderExitPolicy.shouldClose(true,true,p,true));}
 @Test public void disabledOrUnseenOrOverlayDoesNotClose(){assertFalse(DownloaderExitPolicy.shouldClose(false,true,"com.projectorguy.app",true));assertFalse(DownloaderExitPolicy.shouldClose(true,false,"com.projectorguy.app",true));assertFalse(DownloaderExitPolicy.shouldClose(true,true,"vendor.overlay",false));}
}
