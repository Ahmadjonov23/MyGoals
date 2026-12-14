package uz.mimigoals;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toolbar;

/** Asosiy oyna: Toolbar + 4 bo'lim + pastki navigatsiya + "+" tugmasi. */
public class MainActivity extends BaseActivity {
    private static final int[] NAV_IDS = {R.id.navHome, R.id.navGoals, R.id.navAnalytics, R.id.navProfile};
    private static final int[] NAV_ICONS = {R.drawable.ic_home, R.drawable.ic_goal, R.drawable.ic_chart,
            R.drawable.ic_person};
    private static final int[] TITLES = {R.string.nav_home, R.string.goals_title, R.string.analytics_title,
            R.string.nav_profile};

    /** Boshqa oynadan qaytganda ochiladigan bo'lim (-1 = o'zgarmaydi). */
    static int pendingTab = -1;

    private Tab[] tabs;
    private TextView[] navs;
    private int current = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (store == null) {
            return;
        }
        setContentView(R.layout.activity_main);
        setSnackHost((ViewGroup) findViewById(R.id.snackHost));

        toolbar = (Toolbar) findViewById(R.id.toolbar);
        setActionBar(toolbar);
        toolbar.setTitleTextColor(0xFFFFFFFF);
        toolbar.setSubtitleTextColor(0xFFE9DDFF);
        toolbar.setSubtitle(getString(R.string.hello, store.name()));

        tabs = new Tab[]{
                new HomeTab(this, store, findViewById(R.id.tabHome)),
                new GoalsTab(this, store, findViewById(R.id.tabGoals)),
                new AnalyticsTab(this, store, findViewById(R.id.tabAnalytics)),
                new ProfileTab(this, store, findViewById(R.id.tabProfile))
        };
        navs = new TextView[NAV_IDS.length];
        for (int i = 0; i < NAV_IDS.length; i++) {
            final int index = i;
            navs[i] = (TextView) findViewById(NAV_IDS[i]);
            navs[i].setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    select(index);
                }
            });
        }
        findViewById(R.id.btnAdd).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddChooser();
            }
        });
        select(0);

        if (savedInstanceState == null && getIntent().getBooleanExtra("welcome", false)) {
            toast(getString(R.string.welcome_toast, store.name()));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (tabs == null) {
            return;
        }
        if (pendingTab >= 0) {
            int t = pendingTab;
            pendingTab = -1;
            ((android.widget.RadioButton) findViewById(R.id.rbGfAll)).setChecked(true);
            select(t);
        } else if (current >= 0) {
            tabs[current].onShow();
        }
    }

    void select(int index) {
        current = index;
        toolbar.setTitle(TITLES[index]);
        for (int i = 0; i < tabs.length; i++) {
            tabs[i].root.setVisibility(i == index ? View.VISIBLE : View.GONE);
            int color = getResources().getColor(i == index ? R.color.primary : R.color.text_secondary);
            Drawable icon = getResources().getDrawable(NAV_ICONS[i]).mutate();
            icon.setTint(color);
            navs[i].setCompoundDrawablesWithIntrinsicBounds(null, icon, null, null);
            navs[i].setTextColor(color);
        }
        tabs[index].onShow();
    }

    private void showAddChooser() {
        final String[] items = {getString(R.string.add_goal_item), getString(R.string.add_task_item)};
        new AlertDialog.Builder(this)
                .setTitle(R.string.add_choose_title)
                .setItems(items, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        startActivity(new Intent(MainActivity.this,
                                which == 0 ? AddGoalActivity.class : AddTaskActivity.class));
                    }
                })
                .show();
    }

    void openCalendar() {
        startActivity(new Intent(this, CalendarActivity.class));
    }

    void openFocus() {
        startActivity(new Intent(this, FocusActivity.class));
    }

    void openAchievements() {
        startActivity(new Intent(this, AchievementsActivity.class));
    }

    void openSettings() {
        startActivity(new Intent(this, SettingsActivity.class));
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_focus) {
            openFocus();
        } else if (id == R.id.action_calendar) {
            openCalendar();
        } else if (id == R.id.action_achievements) {
            openAchievements();
        } else if (id == R.id.action_settings) {
            openSettings();
        } else if (id == R.id.action_logout) {
            logout();
        } else {
            return super.onOptionsItemSelected(item);
        }
        return true;
    }
}
