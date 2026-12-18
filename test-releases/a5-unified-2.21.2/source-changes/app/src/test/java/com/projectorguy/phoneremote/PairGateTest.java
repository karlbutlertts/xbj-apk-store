package com.projectorguy.phoneremote;
import org.junit.Test;import static org.junit.Assert.*;
public class PairGateTest {
 @Test public void pinHasSixDigits(){assertTrue(new PairGate().code().matches("[0-9]{6}"));}
 @Test public void invalidPinCannotPair(){assertNull(new PairGate().pair("phone","wrong",1000));}
 @Test public void correctPinCreatesToken(){PairGate g=new PairGate();String t=g.pair("phone",g.code(),1000);assertNotNull(t);assertTrue(g.authorised(t,1001));assertFalse(g.authorised("",1001));}
 @Test public void codeResetRevokesPhone(){PairGate g=new PairGate();String t=g.pair("phone",g.code(),1000);g.reset();assertFalse(g.authorised(t,1001));}
 @Test public void disconnectRevokesPhone(){PairGate g=new PairGate();String t=g.pair("phone",g.code(),1000);g.disconnect();assertFalse(g.authorised(t,1001));}
 @Test public void pairingNewPhoneRevokesOldPhone(){PairGate g=new PairGate();String a=g.pair("one",g.code(),1000),b=g.pair("two",g.code(),1001);assertFalse(g.authorised(a,1002));assertTrue(g.authorised(b,1002));}
 @Test public void sessionExpires(){PairGate g=new PairGate();String t=g.pair("phone",g.code(),1000);assertFalse(g.authorised(t,1000+8*60*60*1000L));}
 @Test public void attemptsLimitedAndRecover(){PairGate g=new PairGate();for(int i=0;i<5;i++)g.pair("phone","wrong",1000+i);assertNull(g.pair("phone",g.code(),2000));assertNotNull(g.pair("phone",g.code(),62000));}
}
