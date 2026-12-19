package com.projectorguy.app;
final class LibraryUpdatePolicy {
 static boolean available(long installed,long library,int minSdk,int sdk){return installed>=0&&library>installed&&minSdk<=sdk;}
}
