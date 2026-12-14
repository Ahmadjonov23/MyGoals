package uz.mimigoals;

import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/** Maqsadlar: kunlik / oylik / yillik filtr (RadioGroup) va ro'yxat. */
final class GoalsTab extends Tab {
    private final LinearLayout list;
    private final TextView empty;

    GoalsTab(MainActivity main, Store store, View root) {
        super(main, store, root);
        list = (LinearLayout) find(R.id.llGoals);
        empty = (TextView) find(R.id.tvNoGoals);
        ((RadioGroup) find(R.id.rgGoalFilter)).setOnCheckedChangeListener(
                new RadioGroup.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(RadioGroup group, int checkedId) {
                        onShow();
                    }
                });
    }

    @Override
    void onShow() {
        int filter = tag(R.id.rgGoalFilter);
        list.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(main);
        final String[] frames = {str(R.string.frame0), str(R.string.frame1), str(R.string.frame2)};
        final String[] cats = {str(R.string.cat0), str(R.string.cat1), str(R.string.cat2),
                str(R.string.cat3), str(R.string.cat4)};
        int shown = 0;
        List<Store.Goal> goals = store.goals();
        for (final Store.Goal g : goals) {
            if (filter >= 0 && g.frame != filter) {
                continue;
            }
            shown++;
            View item = inflater.inflate(R.layout.item_goal, list, false);
            ((TextView) item.findViewById(R.id.tvGoalTitle)).setText(g.title);
            ((TextView) item.findViewById(R.id.tvGoalMeta)).setText(
                    main.getString(R.string.goal_meta, frames[g.frame] + " · " + cats[g.cat],
                            g.progress, g.target));
            ProgressBar pb = (ProgressBar) item.findViewById(R.id.pbGoal);
            pb.setMax(g.target);
            pb.setProgress(Math.min(g.progress, g.target));
            View plus = item.findViewById(R.id.btnGoalPlus);
            if (g.done()) {
                ((TextView) plus).setText(R.string.goal_done_badge);
                plus.setEnabled(false);
            }
            plus.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (store.bumpGoal(g.id, 1)) {
                        main.snack(main.getString(R.string.snack_goal_done, g.title));
                    }
                    onShow();
                }
            });
            item.findViewById(R.id.btnGoalDelete).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    final List<Store.Goal> all = store.goals();
                    int index = 0;
                    for (int i = 0; i < all.size(); i++) {
                        if (all.get(i).id == g.id) {
                            index = i;
                            all.remove(i);
                            break;
                        }
                    }
                    store.saveGoals(all);
                    final int at = index;
                    onShow();
                    main.snack(str(R.string.snack_deleted), str(R.string.snack_undo), new Runnable() {
                        @Override
                        public void run() {
                            List<Store.Goal> now = store.goals();
                            now.add(Math.min(at, now.size()), g);
                            store.saveGoals(now);
                            onShow();
                        }
                    });
                }
            });
            list.addView(item);
        }
        empty.setVisibility(shown == 0 ? View.VISIBLE : View.GONE);

        // Tanlangan davrga mos vazifalar (kun / oy / yil bo'yicha)
        String today = Store.today();
        List<Store.Task> tasks = new ArrayList<Store.Task>();
        for (Store.Task t : store.tasks()) {
            boolean ok = filter < 0
                    || (filter == 0 && t.due.equals(today))
                    || (filter == 1 && t.due.length() >= 7 && t.due.substring(0, 7).equals(today.substring(0, 7)))
                    || (filter == 2 && t.due.length() >= 4 && t.due.substring(0, 4).equals(today.substring(0, 4)));
            if (ok) {
                tasks.add(t);
            }
        }
        find(R.id.tvNoGoalTasks).setVisibility(tasks.isEmpty() ? View.VISIBLE : View.GONE);
        TaskList.fill(main, main, store, (LinearLayout) find(R.id.llGoalTasks), tasks, new Runnable() {
            @Override
            public void run() {
                onShow();
            }
        });
    }
}
