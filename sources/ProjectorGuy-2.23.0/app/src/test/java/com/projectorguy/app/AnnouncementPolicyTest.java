package com.projectorguy.app;
import org.junit.Test;import static org.junit.Assert.*;
public class AnnouncementPolicyTest {
 @Test public void eligibleCustomerBuild(){assertTrue(AnnouncementPolicy.eligible(true,"os-preview-1",2000,67,0,67,1000));}
 @Test public void disabledExpiredAndOldClientsExcluded(){assertFalse(AnnouncementPolicy.eligible(false,"n",2000,67,0,67,1000));assertFalse(AnnouncementPolicy.eligible(true,"n",1000,67,0,67,1000));assertFalse(AnnouncementPolicy.eligible(true,"n",2000,67,0,66,1000));}
 @Test public void invalidIdsAndVersionBoundsExcluded(){assertFalse(AnnouncementPolicy.eligible(true,"../unsafe",2000,67,0,67,1000));assertFalse(AnnouncementPolicy.eligible(true,"n",2000,67,70,71,1000));}
}
