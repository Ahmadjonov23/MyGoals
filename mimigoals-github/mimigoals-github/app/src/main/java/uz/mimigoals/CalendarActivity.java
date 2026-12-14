package uz.mimigoals;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/** Oylik kalendar: kunni tanlang va o'sha kunning vazifalarini ko'ring. */
public class CalendarActivity extends BaseActivity {
    private final Calendar month = Calendar.getInstance();
    private String selected = Store.today();
    private LinearLayout grid;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (store == null) {
            return;
        }
        setPage(R.layout.page_calendar, R.string.calendar_title);
        month.set(Calendar.DAY_OF_MONTH, 1);
        grid = (LinearLayout) findViewById(R.id.llGrid);
        findViewById(R.id.btnPrevMonth).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                month.add(Calendar.MONTH, -1);
                render();
            }
        });
        findViewById(R.id.btnNextMonth).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                month.add(Calendar.MONTH, 1);
                render();
            }
        });
        findViewById(R.id.btnAddDayTask).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(CalendarActivity.this, AddTaskActivity.class)
                        .putExtra("due", selected));
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (store != null) {
            render();
        }
    }

    private void render() {
        String[] months = {"Yanvar", "Fevral", "Mart", "Aprel", "May", "Iyun", "Iyul", "Avgust",
                "Sentabr", "Oktabr", "Noyabr", "Dekabr"};
        ((TextView) findViewById(R.id.tvMonth)).setText(
                months[month.get(Calendar.MONTH)] + " " + month.get(Calendar.YEAR));

        List<Store.Task> tasks = store.tasks();
        grid.removeAllViews();
        float dp = getResources().getDisplayMetrics().density;
        String[] heads = {"Du", "Se", "Ch", "Pa", "Ju", "Sh", "Ya"};
        LinearLayout head = row();
        for (String h : heads) {
            TextView t = cell(h, false);
            t.setTextColor(getResources().getColor(R.color.text_secondary));
            head.addView(t);
        }
        grid.addView(head);

        int offset = (month.get(Calendar.DAY_OF_WEEK) + 5) % 7;
        int days = month.getActualMaximum(Calendar.DAY_OF_MONTH);
        String today = Store.today();
        LinearLayout row = null;
        for (int i = 0; i < offset + days; i++) {
            if (i % 7 == 0) {
                row = row();
                grid.addView(row);
            }
            if (i < offset) {
                row.addView(cell("", false));
                continue;
            }
            int day = i - offset + 1;
            Calendar c = (Calendar) month.clone();
            c.set(Calendar.DAY_OF_MONTH, day);
            final String key = Store.fmt(c);
            boolean has = false;
            for (Store.Task t : tasks) {
                if (key.equals(t.due)) {
                    has = true;
                    break;
                }
            }
            TextView cell = cell(String.valueOf(day) + (has ? "\n•" : ""), true);
            if (key.equals(selected)) {
                cell.setBackgroundResource(R.drawable.bg_day_selected);
                cell.setTextColor(0xFFFFFFFF);
            } else if (key.equals(today)) {
                cell.setBackgroundResource(R.drawable.bg_day_today);
            }
            cell.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selected = key;
                    render();
                }
            });
            row.addView(cell);
        }
        if (row != null) {
            for (int i = row.getChildCount(); i < 7; i++) {
                row.addView(cell("", false));
            }
        }

        List<Store.Task> day = new ArrayList<Store.Task>();
        for (Store.Task t : tasks) {
            if (selected.equals(t.due)) {
                day.add(t);
            }
        }
        ((TextView) findViewById(R.id.tvDayTitle)).setText(
                getString(R.string.cal_day_title, selected, day.size()));
        findViewById(R.id.tvNoDayTasks).setVisibility(day.isEmpty() ? View.VISIBLE : View.GONE);
        TaskList.fill(this, this, store, (LinearLayout) findViewById(R.id.llDayTasks), day,
                new Runnable() {
                    @Override
                    public void run() {
                        render();
                    }
                });
    }

    private LinearLayout row() {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        return r;
    }

    private TextView cell(String text, boolean day) {
        float dp = getResources().getDisplayMetrics().density;
        TextView t = new TextView(this);
        t.setText(text);
        t.setGravity(Gravity.CENTER);
        t.setTextSize(14);
        t.setTextColor(getResources().getColor(R.color.text));
        if (!day) {
            t.setTypeface(Typeface.DEFAULT_BOLD);
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, (int) (44 * dp), 1f);
        lp.setMargins((int) (2 * dp), (int) (2 * dp), (int) (2 * dp), (int) (2 * dp));
        t.setLayoutParams(lp);
        return t;
    }
}
