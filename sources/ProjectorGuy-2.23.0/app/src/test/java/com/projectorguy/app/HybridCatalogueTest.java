package com.projectorguy.app;
import org.junit.Test;import static org.junit.Assert.*;
public class HybridCatalogueTest {
 @Test public void acceptsPublishedEntertainmentFolders(){for(String path:new String[]{"entertainment/streaming/netmirrortv.apk","entertainment/tools/LinkDrop-1.0.38.apk","entertainment/sports/aksports.apk","entertainment/movies/moviecube.apk","entertainment/livetv/hdstreamer.apk","entertainment/streaming/StreamingServices-VyseTV-1.0.1.apk"})assertTrue(path,HybridCatalogue.singleApkPath(path));}
 @Test public void rejectsTraversalBundlesAndExternalPaths(){for(String path:new String[]{"entertainment/streaming/../../other.apk","entertainment/streaming/%2e%2e.apk","entertainment/streaming/app.apkm","https://example.com/app.apk","other/app.apk"})assertFalse(path,HybridCatalogue.singleApkPath(path));}
}