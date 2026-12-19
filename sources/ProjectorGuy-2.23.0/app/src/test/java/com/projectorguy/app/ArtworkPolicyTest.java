package com.projectorguy.app;
import org.junit.Test;import static org.junit.Assert.*;
public class ArtworkPolicyTest {
 @Test public void rejectsUpscaledThumbnailsAndPortraits(){assertFalse(ArtworkPolicy.landscape(356,200));assertFalse(ArtworkPolicy.landscape(228,320));assertFalse(ArtworkPolicy.landscape(1920,500));assertTrue(ArtworkPolicy.landscape(1920,1080));assertTrue(ArtworkPolicy.landscape(1200,675));}
 @Test public void conservativeExactMatchDoesNotAcceptFuzzyOrShortNames(){assertTrue(ArtworkPolicy.exact("The Gentlemen","THE GENTLEMEN"));assertFalse(ArtworkPolicy.exact("Go!!","Go"));assertFalse(ArtworkPolicy.exact("The Gentlemen","Gentleman"));assertFalse(ArtworkPolicy.exact("",""));}
}
