package com.projectorguy.app;
import android.app.Activity;import android.os.*;import android.content.Intent;
/** Activation precedes setup; unfinished A5 setup resumes; completed installs do not repeat it. */
public final class LaunchActivity extends Activity {
 boolean routed;
 public void onCreate(Bundle state){super.onCreate(state);if(!Build.DEVICE.startsWith("pioneer5")){route(new Intent(this,MainActivity.class));return;}HybridAccess.verifyActivation(this,active->{boolean complete=getSharedPreferences("a5_setup",0).getBoolean("complete",false);boolean started=getSharedPreferences("a5_setup",0).getBoolean("started",false);if(SetupFlowPolicy.resume(true,active,started,complete))route(new Intent(this,A5SetupActivity.class).putExtra("setup_after_selection",true).putExtra("setup_username",HybridAccess.activationUsername(this)));else if(active&&complete&&getSharedPreferences("a5_setup",0).getInt("journey_version",0)<2)route(new Intent(this,A5SetupActivity.class).putExtra("setup_after_selection",true).putExtra("setup_restart",true).putExtra("setup_upgrade",true).putExtra("setup_username",HybridAccess.activationUsername(this)));else if(active&&complete)route(new Intent(this,"old".equals(getSharedPreferences("home_upgrade",0).getString("choice","new"))?ProjectorHubActivity.class:com.projectorguy.cinema.MainActivity.class));else route(new Intent(this,MainActivity.class));});}
 void route(Intent destination){if(routed||isFinishing())return;routed=true;startActivity(destination.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP));finish();}
}
