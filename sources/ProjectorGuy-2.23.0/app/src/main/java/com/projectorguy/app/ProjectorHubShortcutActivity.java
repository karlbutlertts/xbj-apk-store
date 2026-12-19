package com.projectorguy.app;
import android.app.Activity;import android.content.Intent;import android.os.Bundle;
/** Visible entry to Projector Guy's apps, updates and tools. */
public final class ProjectorHubShortcutActivity extends Activity {
 public void onCreate(Bundle state){super.onCreate(state);startActivity(new Intent(this,ProjectorHubActivity.class));finish();}
}
