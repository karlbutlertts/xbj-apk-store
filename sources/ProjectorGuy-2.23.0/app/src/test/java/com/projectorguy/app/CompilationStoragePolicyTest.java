package com.projectorguy.app;
import org.junit.Test;import static org.junit.Assert.*;
public class CompilationStoragePolicyTest {
 @Test public void reserveBoundaryIsInclusive(){assertFalse(CompilationStoragePolicy.defer(400L*1024*1024));assertTrue(CompilationStoragePolicy.defer(400L*1024*1024-1));}
 @Test public void reportedA5SpaceDefersOnlyOptionalWork(){assertTrue(CompilationStoragePolicy.defer(377L*1024*1024));assertTrue(new CompilationStoragePolicy.Pause(377L*1024*1024,26).getMessage().contains("26 apps processed"));}
 @Test public void largeVolumesDoNotOverflow(){assertFalse(CompilationStoragePolicy.defer(8L*1024*1024*1024));}
}
