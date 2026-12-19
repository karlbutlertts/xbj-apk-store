package com.projectorguy.app;
import org.junit.Test;import static org.junit.Assert.*;
public class HomeUpdatePolicyTest {
 @Test public void firstVisitChecks(){assertTrue(HomeUpdatePolicy.due(1000,0));}
 @Test public void quickReturnDoesNotCheck(){assertFalse(HomeUpdatePolicy.due(10000,9000));}
 @Test public void cooldownBoundaryChecks(){assertTrue(HomeUpdatePolicy.due(1000+HomeUpdatePolicy.COOLDOWN,1000));}
 @Test public void beforeBoundaryWaits(){assertFalse(HomeUpdatePolicy.due(1000+HomeUpdatePolicy.COOLDOWN-1,1000));}
 @Test public void clockCorrectionDoesNotBlockForever(){assertTrue(HomeUpdatePolicy.due(500,1000));}
 @Test public void promptWaitsUntilHomeSettles(){assertFalse(HomeUpdatePolicy.settled(2999,1000));assertTrue(HomeUpdatePolicy.settled(3000,1000));}
 @Test public void invalidElapsedTimestampDoesNotOfferEarly(){assertFalse(HomeUpdatePolicy.settled(500,1000));}
}
