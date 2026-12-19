package com.projectorguy.app;
import org.junit.Test;import static org.junit.Assert.*;
public class LibraryUpdatePolicyTest {
 @Test public void newerCompatibleBuildIsAnUpdate(){assertTrue(LibraryUpdatePolicy.available(10,11,21,31));}
 @Test public void equalOlderOrIncompatibleBuildIsNotAnUpdate(){assertFalse(LibraryUpdatePolicy.available(11,11,21,31));assertFalse(LibraryUpdatePolicy.available(12,11,21,31));assertFalse(LibraryUpdatePolicy.available(10,11,34,31));}
 @Test public void longVersionCodesRemainAccurate(){assertTrue(LibraryUpdatePolicy.available(3000000000L,3000000001L,21,31));}
}
