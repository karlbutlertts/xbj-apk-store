package com.projectorguy.app;
import org.junit.Test;import static org.junit.Assert.*;
public class SelfUpdatePolicyTest {
 final String hash="a".repeat(64),url="https://raw.githubusercontent.com/karlbutlertts/xbj-apk-store/main/apks/update.apk";
 @Test public void newerVerifiedReleaseAllowed(){assertTrue(SelfUpdatePolicy.valid(125,126,hash,url));assertTrue(SelfUpdatePolicy.valid(125,126,hash,"https://media.githubusercontent.com/media/karlbutlertts/xbj-apk-store/test/update.apk"));}
 @Test public void downgradeAndUnverifiedBlocked(){assertFalse(SelfUpdatePolicy.valid(126,125,hash,url));assertFalse(SelfUpdatePolicy.valid(126,126,hash,url));assertFalse(SelfUpdatePolicy.valid(125,126,"",url));}
 @Test public void foreignOrInsecureSourceBlocked(){assertFalse(SelfUpdatePolicy.valid(125,126,hash,url.replace("https:","http:")));assertFalse(SelfUpdatePolicy.valid(125,126,hash,url.replace("karlbutlertts/","someone/")));assertFalse(SelfUpdatePolicy.valid(125,126,hash,"https://raw.githubusercontent.com.evil.test/karlbutlertts/xbj-apk-store/x.apk"));}
}
