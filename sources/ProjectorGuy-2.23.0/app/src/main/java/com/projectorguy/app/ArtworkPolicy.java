package com.projectorguy.app;
import java.text.Normalizer;import java.util.Locale;
/** Conservative matching and minimum real pixel size, independent of Android APIs. */
public final class ArtworkPolicy {
 public static String normalise(String s){return Normalizer.normalize(s==null?"":s,Normalizer.Form.NFKC).toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]+"," ").trim();}
 public static boolean exact(String a,String b){String n=normalise(a);return n.length()>=3&&n.equals(normalise(b));}
 public static boolean landscape(int width,int height){double aspect=height>0?(double)width/height:0;return width>=1200&&height>=675&&aspect>=1.55&&aspect<=2.05;}
}
