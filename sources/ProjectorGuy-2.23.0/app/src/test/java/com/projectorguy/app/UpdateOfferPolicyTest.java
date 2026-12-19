package com.projectorguy.app;
import java.util.*;import org.junit.Test;import static org.junit.Assert.*;
public class UpdateOfferPolicyTest {
 private UpdateOfferPolicy.Offer offer(String pkg,long v){return new UpdateOfferPolicy.Offer(pkg,v);}
 private List<UpdateOfferPolicy.Offer> select(List<UpdateOfferPolicy.Offer> a,Map<String,Long> installed,Map<String,Long> shown){return UpdateOfferPolicy.select(a,installed,shown);}
 @Test public void sameAppVersionOnlyOfferedOnce(){Map<String,Long> installed=new HashMap<>(Map.of("app",1L));List<UpdateOfferPolicy.Offer> candidates=List.of(offer("app",2));List<UpdateOfferPolicy.Offer> first=select(candidates,installed,Map.of());assertEquals(1,first.size());Map<String,Long> persisted=UpdateOfferPolicy.markShown(Map.of(),first);assertTrue(select(candidates,installed,new HashMap<>(persisted)).isEmpty());}
 @Test public void unrelatedBatchCannotReplayAnOlderNotification(){Map<String,Long> installed=Map.of("a",1L,"b",1L);Map<String,Long> shown=UpdateOfferPolicy.markShown(Map.of(),List.of(offer("a",2)));shown=UpdateOfferPolicy.markShown(shown,List.of(offer("b",2)));assertTrue(select(List.of(offer("a",2)),installed,shown).isEmpty());}
 @Test public void queuedUpdateDisappearsAfterInstallation(){assertTrue(select(List.of(offer("app",7)),Map.of("app",7L),Map.of()).isEmpty());assertTrue(select(List.of(offer("app",7)),Map.of("app",8L),Map.of()).isEmpty());}
 @Test public void uninstalledOrNeverInstalledAppIsNotAnUpdate(){assertTrue(select(List.of(offer("missing",2),offer("invalid",2)),Map.of("invalid",-1L),Map.of()).isEmpty());}
 @Test public void genuinelyNewerVersionStillNotifies(){List<UpdateOfferPolicy.Offer> result=select(List.of(offer("app",9)),Map.of("app",5L),Map.of("app",8L));assertEquals(1,result.size());assertEquals(9,result.get(0).version);}
 @Test public void recordingOlderBatchCannotLowerShownVersion(){Map<String,Long> original=Map.of("app",10L);Map<String,Long> saved=UpdateOfferPolicy.markShown(original,List.of(offer("app",8)));assertEquals(Long.valueOf(10),saved.get("app"));assertEquals(Long.valueOf(10),original.get("app"));}
 @Test public void duplicateCatalogueRowsChooseHighestVersion(){List<UpdateOfferPolicy.Offer> result=select(List.of(offer("app",3),offer("app",5),offer("app",4)),Map.of("app",1L),Map.of());assertEquals(1,result.size());assertEquals(5,result.get(0).version);}
 @Test public void appVersionsDoNotSuppressAnotherPackage(){List<UpdateOfferPolicy.Offer> result=select(List.of(offer("a",4),offer("b",4)),Map.of("a",1L,"b",1L),Map.of("a",4L));assertEquals(1,result.size());assertEquals("b",result.get(0).pkg);}
 @Test public void longVersionCodesStayAccurate(){assertEquals(1,select(List.of(offer("app",3000000001L)),Map.of("app",3000000000L),Map.of()).size());}
 @Test public void malformedAndNonpositiveCandidatesAreIgnored(){assertTrue(select(Arrays.asList(null,offer(null,2),offer("",2),offer("app",0),offer("app",-1)),Map.of("app",0L),Map.of()).isEmpty());}
}
