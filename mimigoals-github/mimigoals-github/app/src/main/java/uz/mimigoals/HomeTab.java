package uz.mimigoals;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/** Bosh sahifa: bugungi vazifalar halqasi va ro'yxati. */
final class HomeTab extends Tab {
    private final RingView ring;
    private final TextView sub;
    private final TextView quote;
    private final TextView empty;
    private final LinearLayout list;

    HomeTab(final MainActivity main, Store store, View root) {
        super(main, store, root);
        ring = (RingView) find(R.id.ringToday);
        sub = (TextView) find(R.id.tvTodaySub);
        quote = (TextView) find(R.id.tvQuote);
        empty = (TextView) find(R.id.tvNoTasks);
        list = (LinearLayout) find(R.id.llTasks);
        find(R.id.btnQuickFocus).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                main.openFocus();
            }
        });
        find(R.id.btnQuickCalendar).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                main.openCalendar();
            }
        });
        find(R.id.btnQuickAwards).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                main.openAchievements();
            }
        });
        String[] quotes = main.getResources().getStringArray(R.array.quotes);
        quote.setText(quotes[(int) ((System.currentTimeMillis() / 86400000L) % quotes.length)]);
    }

    @Override
    void onShow() {
        String today = Store.today();
        List<Store.Task> todays = new ArrayList<Store.Task>();
        int done = 0;
        for (Store.Task t : store.tasks()) {
            if (today.equals(t.due)) {
                todays.add(t);
                if (t.done) {
                    done++;
                }
            }
        }
        int total = todays.size();
        float frac = total == 0 ? 0f : (float) done / total;
        ring.set(frac, Math.round(frac * 100) + "%", str(R.string.today));
        sub.setText(main.getString(R.string.home_today_sub, done, total));
        empty.setVisibility(total == 0 ? View.VISIBLE : View.GONE);
        TaskList.fill(main, main, store, list, todays, new Runnable() {
            @Override
            public void run() {
                onShow();
            }
        });
    }
}
