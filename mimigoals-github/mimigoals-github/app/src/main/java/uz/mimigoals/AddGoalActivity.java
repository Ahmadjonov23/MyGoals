package uz.mimigoals;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;

/** Yangi maqsad: nomi, kategoriya va davr (RadioGroup) hamda maqsad miqdori. */
public class AddGoalActivity extends BaseActivity {
    private int target = 1;
    private TextView tvTarget;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (store == null) {
            return;
        }
        setPage(R.layout.page_add_goal, R.string.add_goal_title);
        tvTarget = (TextView) findViewById(R.id.tvTarget);
        showTarget();
        findViewById(R.id.btnTargetMinus).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                target = Math.max(1, target - 1);
                showTarget();
            }
        });
        findViewById(R.id.btnTargetPlus).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                target = Math.min(99, target + 1);
                showTarget();
            }
        });
        findViewById(R.id.btnCreateGoal).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                create();
            }
        });
    }

    private void showTarget() {
        tvTarget.setText(getString(R.string.target_fmt, target));
    }

    private int tag(int groupId) {
        int id = ((RadioGroup) findViewById(groupId)).getCheckedRadioButtonId();
        return id == -1 ? 0 : Integer.parseInt((String) findViewById(id).getTag());
    }

    private void create() {
        String title = ((EditText) findViewById(R.id.etGoalTitle)).getText().toString().trim();
        if (title.length() == 0) {
            snack(getString(R.string.err_goal_title));
            return;
        }
        store.newGoal(title, tag(R.id.rgCat), tag(R.id.rgFrame), target);
        toast(getString(R.string.toast_goal_created));
        MainActivity.pendingTab = 1;
        finish();
    }
}
