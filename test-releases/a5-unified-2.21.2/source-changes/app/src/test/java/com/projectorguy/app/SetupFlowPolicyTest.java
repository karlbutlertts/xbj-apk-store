package com.projectorguy.app;
import org.junit.Test;import static org.junit.Assert.*;
public class SetupFlowPolicyTest {
 @Test public void activationMustPrecedeResume(){assertFalse(SetupFlowPolicy.resume(true,false,true,false));}
 @Test public void unfinishedSetupResumes(){assertTrue(SetupFlowPolicy.resume(true,true,true,false));}
 @Test public void completedSetupDoesNotRepeat(){assertFalse(SetupFlowPolicy.resume(true,true,true,true));}
 @Test public void unsupportedModelsDoNotEnter(){assertFalse(SetupFlowPolicy.resume(false,true,true,false));}
 @Test public void freshInstallStillChoosesProjector(){assertFalse(SetupFlowPolicy.resume(true,true,false,false));}
 @Test public void homeMustBeSavedBeforeCompletion(){assertFalse(SetupFlowPolicy.canFinish(false,false,"new"));assertFalse(SetupFlowPolicy.canFinish(true,true,"new"));assertFalse(SetupFlowPolicy.canFinish(false,true,""));assertTrue(SetupFlowPolicy.canFinish(false,true,"new"));assertTrue(SetupFlowPolicy.canFinish(false,true,"old"));}
}
