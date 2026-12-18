package com.projectorguy.app;
import org.junit.Test;import static org.junit.Assert.*;import java.util.*;
public class InstallCompatibilityTest {
 Set<String> keys(String...s){return new HashSet<>(Arrays.asList(s));}
 InstallCompatibility.Route decide(Set<String> old,Set<String> next,Set<String> history,boolean trusted,boolean system,long version){return InstallCompatibility.route(true,10,version,old,next,history,trusted,system);}
 @Test public void normalUpdateNeverNeedsRemoval(){assertEquals(InstallCompatibility.Route.UPDATE,decide(keys("A"),keys("A"),keys("A"),false,false,11));}
 @Test public void validSingleSignerRotationDoesNotRemoveData(){assertEquals(InstallCompatibility.Route.UPDATE,decide(keys("A"),keys("B"),keys("A","B"),true,false,11));}
 @Test public void changedKeyRequiresTrustedDownload(){assertEquals(InstallCompatibility.Route.BLOCK,decide(keys("A"),keys("B"),keys("B"),false,false,11));assertEquals(InstallCompatibility.Route.REPLACE,decide(keys("A"),keys("B"),keys("B"),true,false,11));}
 @Test public void sameVersionNewKeyCanOfferExplicitReplacement(){assertEquals(InstallCompatibility.Route.REPLACE,decide(keys("A"),keys("B"),keys("B"),true,false,10));}
 @Test public void protectedAppsNeverEnterRemovalRoute(){assertEquals(InstallCompatibility.Route.BLOCK,decide(keys("A"),keys("B"),keys("B"),true,true,11));assertEquals(InstallCompatibility.Route.UPDATE,decide(keys("A"),keys("A"),keys("A"),true,true,11));}
 @Test public void olderVersionsAndMissingSignaturesAreBlocked(){assertEquals(InstallCompatibility.Route.BLOCK,decide(keys("A"),keys("B"),keys("B"),true,false,9));assertEquals(InstallCompatibility.Route.BLOCK,decide(keys("A"),keys(),keys(),true,false,11));}
 @Test public void multisignerHistoryIsNotAReplacementForExactSignerSet(){assertEquals(InstallCompatibility.Route.REPLACE,decide(keys("A","C"),keys("B","C"),keys("A","B","C"),true,false,11));}
 @Test public void freshInstallHasNoRemovalStep(){assertEquals(InstallCompatibility.Route.NEW_INSTALL,InstallCompatibility.route(false,0,1,keys(),keys("B"),keys("B"),true,false));}
}
