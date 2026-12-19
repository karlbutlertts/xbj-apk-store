package com.projectorguy.app;
import org.junit.Test;import static org.junit.Assert.*;
public class HybridCodeTest {
 final String secret="GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ";
 @Test public void matchesRfc4226()throws Exception{assertEquals("755224",HybridCode.hotp(secret,0));assertEquals("287082",HybridCode.hotp(secret,1));assertEquals("359152",HybridCode.hotp(secret,2));}
 @Test public void respectsWindow()throws Exception{String code=HybridCode.hotp(secret,100);assertTrue(HybridCode.check(secret,code,3000,30,10));assertTrue(HybridCode.check(secret,code,3300,30,10));assertFalse(HybridCode.check(secret,code,3330,30,10));}
 @Test public void rejectsInvalidInput()throws Exception{assertFalse(HybridCode.check(secret,"",3000,30,10));assertFalse(HybridCode.check(secret,"12345",3000,30,10));assertFalse(HybridCode.check(secret,"abcdef",3000,30,10));}
}