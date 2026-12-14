package uz.mimigoals;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.TextView;

/** Yutuqlar: guruh bo'yicha filtr (RadioGroup) va 3 ustunli nishonlar. */
public class AchievementsActivity extends BaseActivity {
    private LinearLayout badges;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (store == null) {
            return;
        }
        setPage(R.layout.page_achievements, R.string.ach_title);
        badges = (LinearLayout) findViewById(R.id.llBadges);
        ((RadioGroup) findViewById(R.id.rgAch)).setOnCheckedChangeListener(
                new RadioGroup.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(RadioGroup g, int id) {
                        render();
                    }
                });
        render();
    }

    private void render() {
        int id = ((RadioGroup) findViewById(R.id.rgAch)).getCheckedRadioButtonId();
        int filter = id == -1 ? -1 : Integer.parseInt((String) findViewById(id).getTag());
        String[] names = getResources().getStringArray(R.array.ach_titles);
        String[] descs = getResources().getStringArray(R.array.ach_descs);
        ((TextView) findViewById(R.id.tvAchCount)).setText(getString(R.string.ach_count,
                Achievements.unlockedCount(store), Achievements.ICONS.length));
        badges.removeAllViews();
        LayoutInflater inf = LayoutInflater.from(this);
        LinearLayout row = null;
        int col = 0;
        for (int i = 0; i < Achievements.ICONS.length; i++) {
            if (filter >= 0 && Achievements.GROUPS[i] != filter) {
                continue;
            }
            if (col % 3 == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                badges.addView(row, new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
            }
            View cell = inf.inflate(R.layout.item_badge, row, false);
            boolean open = Achievements.unlocked(store, i);
            TextView icon = (TextView) cell.findViewById(R.id.tvBadgeIcon);
            icon.setText(open ? Achievements.ICONS[i] : "🔒");
            icon.setBackgroundResource(open ? R.drawable.bg_badge_open : R.drawable.bg_badge_locked);
            ((TextView) cell.findViewById(R.id.tvBadgeName)).setText(names[i]);
            ((TextView) cell.findViewById(R.id.tvBadgeDesc)).setText(descs[i]);
            final String msg = names[i] + " — " + (open ? getString(R.string.ach_open)
                    : getString(R.string.ach_locked));
            cell.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    snack(msg);
                }
            });
            row.addView(cell);
            col++;
        }
        if (row != null) {
            for (int k = row.getChildCount(); k < 3; k++) {
                View pad = new View(this);
                row.addView(pad, new LinearLayout.LayoutParams(0, 1, 1f));
            }
        }
    }
}
