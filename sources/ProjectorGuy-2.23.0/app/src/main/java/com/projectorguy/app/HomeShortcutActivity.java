package com.projectorguy.app;
import android.app.Activity;import android.content.Intent;import android.os.Bundle;
/** Visible route back to Home selection from the original launcher's app tray. */
public final class HomeShortcutActivity extends Activity {
 @Override public void onCreate(Bundle state){super.onCreate(state);boolean ready=HybridAccess.activated(this)&&getSharedPreferences("a5_setup",0).getBoolean("complete",false);startActivity(new Intent(this,ready?HomeUpgradeActivity.class:LaunchActivity.class));finish();}
}
