package uz.mimigoals;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.Switch;

/** Sozlamalar: Switch'lar, ma'lumotlarni tozalash va chiqish. */
public class SettingsActivity extends BaseActivity {
    private static final int[] IDS = {R.id.swNotif, R.id.swSound, R.id.swNotifTasks, R.id.swNotifGoals,
            R.id.swNotifQuotes, R.id.swNotifStreak};
    private static final String[] KEYS = {"notif", "sound", "n_tasks", "n_goals", "n_quotes", "n_streak"};

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (store == null) {
            return;
        }
        setPage(R.layout.page_settings, R.string.settings_title);
        for (int i = 0; i < IDS.length; i++) {
            Switch sw = (Switch) findViewById(IDS[i]);
            final String key = KEYS[i];
            sw.setChecked(store.flag(key));
            sw.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton v, boolean on) {
                    store.setFlag(key, on);
                    snack(getString(R.string.saved_toast));
                }
            });
        }
        findViewById(R.id.btnClearAll).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new AlertDialog.Builder(SettingsActivity.this)
                        .setTitle(R.string.dlg_reset_title)
                        .setMessage(R.string.dlg_reset_msg)
                        .setPositiveButton(R.string.dlg_yes, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface d, int w) {
                                store.clearAll();
                                toast(getString(R.string.reset_done));
                            }
                        })
                        .setNegativeButton(R.string.dlg_no, null)
                        .show();
            }
        });
        findViewById(R.id.btnLogoutSettings).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logout();
            }
        });
    }
}
