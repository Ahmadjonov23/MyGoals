package uz.mimigoals;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import java.util.Calendar;
import java.util.List;

/** Yangi vazifa: nomi, sana, muhimlik (RadioGroup) va ixtiyoriy maqsadga bog'lash (RadioGroup). */
public class AddTaskActivity extends BaseActivity {
    private String due = Store.today();
    private Button btnDue;
    private RadioGroup rgGoalPick;
    private long[] goalIds;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (store == null) {
            return;
        }
        setPage(R.layout.page_add_task, R.string.add_task_title);
        String pre = getIntent().getStringExtra("due");
        if (pre != null) {
            due = pre;
        }
        btnDue = (Button) findViewById(R.id.btnDue);
        btnDue.setText(due);
        btnDue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickDate();
            }
        });

        rgGoalPick = (RadioGroup) findViewById(R.id.rgGoalPick);
        List<Store.Goal> goals = store.goals();
        goalIds = new long[goals.size() + 1];
        addOption(getString(R.string.no_goal), 0, 0, true);
        for (int i = 0; i < goals.size(); i++) {
            goalIds[i + 1] = goals.get(i).id;
            addOption(goals.get(i).title, i + 1, i + 1, false);
        }
        findViewById(R.id.btnAddTask).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                save();
            }
        });
    }

    private void addOption(String text, int tag, int viewId, boolean checked) {
        RadioButton rb = new RadioButton(this, null, 0, R.style.Option);
        rb.setId(1000 + viewId);
        rb.setTag(String.valueOf(tag));
        rb.setText(text);
        rgGoalPick.addView(rb, new RadioGroup.LayoutParams(RadioGroup.LayoutParams.MATCH_PARENT,
                RadioGroup.LayoutParams.WRAP_CONTENT));
        if (checked) {
            rb.setChecked(true);
        }
    }

    private void pickDate() {
        Calendar c = Calendar.getInstance();
        try {
            c.set(Integer.parseInt(due.substring(0, 4)), Integer.parseInt(due.substring(5, 7)) - 1,
                    Integer.parseInt(due.substring(8, 10)));
        } catch (RuntimeException ignored) {
        }
        new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int y, int m, int d) {
                Calendar x = Calendar.getInstance();
                x.set(y, m, d);
                due = Store.fmt(x);
                btnDue.setText(due);
            }
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void save() {
        String title = ((EditText) findViewById(R.id.etTaskTitle)).getText().toString().trim();
        if (title.length() == 0) {
            snack(getString(R.string.err_task_title));
            return;
        }
        int pid = ((RadioGroup) findViewById(R.id.rgPrio)).getCheckedRadioButtonId();
        int prio = pid == -1 ? 1 : Integer.parseInt((String) findViewById(pid).getTag());
        int gid = rgGoalPick.getCheckedRadioButtonId();
        long goalId = 0;
        if (gid != -1) {
            int idx = Integer.parseInt((String) findViewById(gid).getTag());
            goalId = goalIds[idx];
        }
        store.newTask(title, due, prio, goalId);
        toast(getString(R.string.toast_task_added));
        if (getIntent().getStringExtra("due") == null) {
            MainActivity.pendingTab = 1;
        }
        finish();
    }
}
