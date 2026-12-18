package com.projectorguy.app;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.accessibility.AccessibilityManager;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.widget.Button;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public final class PictureShortcutSetupActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        buildPage();
        Button next = findViewById(R.id.pictureSetupContinue);
        next.setOnClickListener(v -> openTvSettings());
        findViewById(R.id.pictureSetupOpenPicture).setOnClickListener(v -> {
            try {
                startActivity(PictureMenuShortcutService.panelIntent());
            } catch (ActivityNotFoundException | SecurityException e) {
                Toast.makeText(this, R.string.picture_open_unavailable, Toast.LENGTH_LONG).show();
            }
        });
        Switch restore = findViewById(R.id.pictureSetupRestoreOnBoot);
        restore.setOnKeyListener((view, keyCode, event) -> {
            if (keyCode != KeyEvent.KEYCODE_DPAD_CENTER && keyCode != KeyEvent.KEYCODE_ENTER) {
                return false;
            }
            if (event.getAction() == KeyEvent.ACTION_UP && !event.isCanceled()) {
                view.performClick();
            }
            return true;
        });
        next.post(next::requestFocus);
    }

    private void buildPage(){
        android.widget.LinearLayout page=new android.widget.LinearLayout(this);page.setOrientation(1);int pad=CinemaUi.d(this,46);page.setPadding(pad,CinemaUi.d(this,24),pad,CinemaUi.d(this,24));page.setBackground(CinemaUi.background());page.addView(CinemaUi.brand(this,"Advanced picture mode"));
        TextView heading=CinemaUi.text(this,"",32,LauncherTheme.light()?0xff102947:0xffedf5ff);heading.setId(R.id.pictureSetupHeading);heading.setPadding(0,20,0,18);page.addView(heading);
        TextView instructions=CinemaUi.text(this,"",19,LauncherTheme.light()?0xff345b7b:0xffbbcede);instructions.setId(R.id.pictureSetupInstructions);instructions.setPadding(22,22,22,22);instructions.setBackground(CinemaUi.surface(this,LauncherTheme.light()?0xfff5faff:0xff1c2c42,20,false));page.addView(instructions,new android.widget.LinearLayout.LayoutParams(-1,-2));
        TextView backHint=CinemaUi.text(this,getString(R.string.picture_setup_back),17,LauncherTheme.light()?0xff345b7b:0xffbbcede);backHint.setId(R.id.pictureSetupBackHint);backHint.setPadding(0,16,0,12);page.addView(backHint);
        TextView note=CinemaUi.text(this,"",17,LauncherTheme.light()?0xff345b7b:0xffbbcede);note.setId(R.id.pictureSetupNote);note.setPadding(0,12,0,16);page.addView(note);
        Switch restore=new Switch(this);restore.setId(R.id.pictureSetupRestoreOnBoot);restore.setText(R.string.picture_setup_boot_toggle);restore.setTextSize(18);restore.setTextColor(LauncherTheme.light()?0xff102947:0xffedf5ff);restore.setPadding(16,8,16,8);CinemaUi.touchFocus(restore);page.addView(restore,new android.widget.LinearLayout.LayoutParams(-1,54));
        for(int id:new int[]{R.id.pictureSetupContinue,R.id.pictureSetupOpenPicture}){Button b=new Button(this);b.setId(id);if(id==R.id.pictureSetupOpenPicture)b.setText(R.string.picture_open_now);CinemaUi.styleButton(b,false);b.setStateListAnimator(null);android.widget.LinearLayout.LayoutParams lp=new android.widget.LinearLayout.LayoutParams(-1,54);lp.topMargin=12;page.addView(b,lp);}
        android.widget.LinearLayout.LayoutParams bp=new android.widget.LinearLayout.LayoutParams(-1,48);bp.topMargin=12;page.addView(CinemaUi.button(this,"Back",false,()->finish()),bp);android.widget.ScrollView scroll=new android.widget.ScrollView(this);scroll.setFillViewport(true);scroll.addView(page);setContentView(scroll);
    }

    @Override
    protected void onResume() {
        super.onResume();
        boolean enabled = isShortcutEnabled(this);
        ((TextView) findViewById(R.id.pictureSetupHeading)).setText(
                enabled ? R.string.picture_setup_ready : R.string.picture_setup_heading);
        ((TextView) findViewById(R.id.pictureSetupInstructions)).setText(
                enabled ? R.string.picture_setup_usage : R.string.picture_setup_instructions);
        ((TextView) findViewById(R.id.pictureSetupNote)).setText(
                enabled ? R.string.picture_setup_turn_off : R.string.picture_setup_note);
        ((Button) findViewById(R.id.pictureSetupContinue)).setText(
                enabled ? R.string.picture_setup_settings : R.string.picture_setup_continue);
        findViewById(R.id.pictureSetupBackHint).setVisibility(enabled ? View.GONE : View.VISIBLE);

        Switch restore = findViewById(R.id.pictureSetupRestoreOnBoot);
        boolean restoring = PictureShortcutBootReceiver.isOptedIn(this);
        restore.setVisibility(PictureShortcutBootReceiver.canRestore(this) && (enabled || restoring)
                ? View.VISIBLE : View.GONE);
        restore.setOnCheckedChangeListener(null);
        restore.setChecked(restoring);
        restore.setOnCheckedChangeListener((button, checked) ->
                PictureShortcutBootReceiver.setOptedIn(this, checked));
        if (enabled && restore.getVisibility() == View.VISIBLE) {
            ((TextView) findViewById(R.id.pictureSetupNote)).setText(R.string.picture_setup_boot_note);
        }
    }

    private static boolean isShortcutEnabled(Context context) {
        AccessibilityManager manager = context.getSystemService(AccessibilityManager.class);
        if (manager == null) return false;
        ComponentName shortcut = new ComponentName(context, PictureMenuShortcutService.class);
        for (AccessibilityServiceInfo service : manager.getEnabledAccessibilityServiceList(
                AccessibilityServiceInfo.FEEDBACK_ALL_MASK)) {
            if (shortcut.equals(ComponentName.unflattenFromString(service.getId()))) return true;
        }
        return false;
    }

    private void openTvSettings() {
        Intent settings = new Intent().setClassName(
                "com.android.tv.settings", "com.android.tv.settings.MainSettings");
        try {
            startActivity(settings);
        } catch (ActivityNotFoundException | SecurityException e) {
            Toast.makeText(this, R.string.picture_setup_unavailable, Toast.LENGTH_LONG).show();
        }
    }
}
