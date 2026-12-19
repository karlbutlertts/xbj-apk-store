package com.projectorguy.app;
import org.junit.Test;import static org.junit.Assert.*;
public class HomeKeyPolicyTest {
 @Test public void onlyOwnHomeConsumesHome(){assertTrue(HomeKeyPolicy.handles(true,3));assertFalse(HomeKeyPolicy.handles(false,3));}
 @Test public void appNavigationAndMenuPassThrough(){for(int k:new int[]{4,19,20,21,22,23,66,82,85,86,87,88})assertFalse(HomeKeyPolicy.handles(true,k));}
}
