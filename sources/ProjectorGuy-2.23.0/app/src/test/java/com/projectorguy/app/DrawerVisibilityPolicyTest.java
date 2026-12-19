package com.projectorguy.app;
import org.junit.Test;import static org.junit.Assert.*;
public class DrawerVisibilityPolicyTest {
 @Test public void testHelpersHiddenOnlyInDrawer(){assertTrue(DrawerVisibilityPolicy.hiddenTest("com.projectorguy.a5firetv"));assertTrue(DrawerVisibilityPolicy.hiddenTest("io.github.lozza.tellygrid.speedtest"));}
 @Test public void realAppsRemainVisible(){for(String pkg:new String[]{"com.projectorguy.guide","com.bskyb.nowtv.beta","com.projectorguy.hdmi","org.beebplayer.android"})assertFalse(DrawerVisibilityPolicy.hiddenTest(pkg));}
 @Test public void requestedShortcutsRemainVisible(){assertTrue(DrawerVisibilityPolicy.visible("com.projectorguy.app","com.projectorguy.app.OriginalHomeShortcutActivity","com.projectorguy.app"));assertTrue(DrawerVisibilityPolicy.visible("com.projectorguy.app","com.projectorguy.app.ProjectorHubShortcutActivity","com.projectorguy.app"));assertFalse(DrawerVisibilityPolicy.visible("com.projectorguy.app","com.projectorguy.cinema.MainActivity","com.projectorguy.app"));}
}
