package com.projectorguy.app;
import org.junit.Test;import static org.junit.Assert.*;
public class HomeHandoffPolicyTest {
 @Test public void readsActualForegroundInsteadOfVendorProcessHint(){assertEquals("com.mylove.ui",HomeHandoffPolicy.resumedPackage("topResumedActivity=ActivityRecord{27bb373 u0 com.mylove.ui/.MainActivity t3}"));}
 @Test public void acceptsLegacyAndroidDump(){assertEquals("com.projectorguy.app",HomeHandoffPolicy.resumedPackage("mResumedActivity=ActivityRecord{abcd u0 com.projectorguy.app/com.projectorguy.cinema.MainActivity t3}"));}
 @Test public void malformedDumpCannotRedirect(){assertEquals("",HomeHandoffPolicy.resumedPackage("sys.lmk_top_app=com.mylove.ui"));}
 @Test public void neverInterruptsStreamingOrSettings(){assertFalse(HomeHandoffPolicy.shouldRedirect(true,true,"com.netflix.mediaclient"));assertFalse(HomeHandoffPolicy.shouldRedirect(true,true,"com.android.tv.settings"));}
 @Test public void originalChoiceAndUnsupportedHardwareStayUntouched(){assertFalse(HomeHandoffPolicy.shouldRedirect(true,false,"com.mylove.ui"));assertFalse(HomeHandoffPolicy.shouldRedirect(false,true,"com.mylove.ui"));}
 @Test public void redirectsOnlyConfirmedFactoryHome(){assertTrue(HomeHandoffPolicy.shouldRedirect(true,true,"com.mylove.ui"));}
}
