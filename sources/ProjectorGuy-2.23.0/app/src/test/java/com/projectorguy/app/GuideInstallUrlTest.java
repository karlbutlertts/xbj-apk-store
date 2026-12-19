package com.projectorguy.app;
import org.junit.Test;import java.net.URL;import static org.junit.Assert.*;
public class GuideInstallUrlTest {
 @Test public void catalogueAndOwnedApksAllowed()throws Exception{assertTrue(GuideInstallActivity.trusted(new URL("https://karlbutlertts.github.io/xbj-apk-store/apps.json")));assertTrue(GuideInstallActivity.trusted(new URL("https://raw.githubusercontent.com/karlbutlertts/xbj-apk-store/main/apks/ITVX.apk")));}
 @Test public void untrustedTransportOwnersAndCredentialsRejected()throws Exception{for(String u:new String[]{"http://karlbutlertts.github.io/xbj-apk-store/apps.json","https://evil.example/app.apk","https://raw.githubusercontent.com/other/project/main/app.apk","https://user@raw.githubusercontent.com/karlbutlertts/xbj-apk-store/main/app.apk","https://karlbutlertts.github.io:444/xbj-apk-store/app.apk"})assertFalse(u,GuideInstallActivity.trusted(new URL(u)));}
}
