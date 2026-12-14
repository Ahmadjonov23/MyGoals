package uz.mimigoals;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

/** Vazifalar ro'yxatini chizadi (Bosh sahifa va Kalendarda umumiy). */
final class TaskList {
    private static final int[] PRIO = {R.string.prio0, R.string.prio1, R.string.prio2};

    private TaskList() {
    }

    static void fill(final Context ctx, final Host host, final Store store, LinearLayout container,
                     List<Store.Task> tasks, final Runnable onChange) {
        container.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(ctx);
        List<Store.Goal> goals = store.goals();
        for (final Store.Task t : tasks) {
            View item = inflater.inflate(R.layout.item_task, container, false);
            final CheckBox cb = (CheckBox) item.findViewById(R.id.cbTask);
            final TextView title = (TextView) item.findViewById(R.id.tvTaskTitle);
            title.setText(t.title);

            String goalTitle = null;
            for (Store.Goal g : goals) {
                if (g.id == t.goalId) {
                    goalTitle = g.title;
                }
            }
            String meta = goalTitle == null
                    ? ctx.getString(R.string.task_meta, t.due, ctx.getString(PRIO[t.priority]))
                    : ctx.getString(R.string.task_meta_goal, t.due, ctx.getString(PRIO[t.priority]), goalTitle);
            ((TextView) item.findViewById(R.id.tvTaskMeta)).setText(meta);

            cb.setChecked(t.done);
            strike(title, t.done);
            cb.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton b, boolean checked) {
                    Store.Goal completed = store.setTaskDone(t.id, checked);
                    strike(title, checked);
                    if (completed != null) {
                        host.snack(ctx.getString(R.string.snack_goal_done, completed.title));
                    }
                    if (onChange != null) {
                        onChange.run();
                    }
                }
            });
            item.findViewById(R.id.btnTaskDelete).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    List<Store.Task> all = store.tasks();
                    int index = 0;
                    for (int i = 0; i < all.size(); i++) {
                        if (all.get(i).id == t.id) {
                            index = i;
                            all.remove(i);
                            break;
                        }
                    }
                    store.saveTasks(all);
                    final int at = index;
                    if (onChange != null) {
                        onChange.run();
                    }
                    host.snack(ctx.getString(R.string.snack_deleted), ctx.getString(R.string.snack_undo),
                            new Runnable() {
                                @Override
                                public void run() {
                                    List<Store.Task> now = store.tasks();
                                    now.add(Math.min(at, now.size()), t);
                                    store.saveTasks(now);
                                    if (onChange != null) {
                                        onChange.run();
                                    }
                                }
                            });
                }
            });
            container.addView(item);
        }
    }

    static void strike(TextView tv, boolean on) {
        tv.setPaintFlags(on ? tv.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG
                : tv.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
        tv.setAlpha(on ? 0.55f : 1f);
    }
}
