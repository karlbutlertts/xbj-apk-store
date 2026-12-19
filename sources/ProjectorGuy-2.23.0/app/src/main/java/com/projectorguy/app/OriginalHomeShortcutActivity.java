package com.projectorguy.app;
import android.app.Activity;import android.content.Intent;import android.os.Bundle;
/** Explicit app-drawer shortcut through the existing reversible Home-selection flow. */
public final class OriginalHomeShortcutActivity extends Activity {
 public void onCreate(Bundle saved){super.onCreate(saved);startActivity(new Intent(this,HomeUpgradeActivity.class).putExtra("restore_now",true));finish();}
}
