package uz.mimigoals;

import android.view.View;
import android.widget.RadioGroup;
import android.widget.TextView;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/** Tahlil: hafta / oy / yil bo'yicha bajarilish foizi, diagramma va top kategoriyalar. */
final class AnalyticsTab extends Tab {
    private final RingView ring;
    private final BarChartView chart;

    AnalyticsTab(MainActivity main, Store store, View root) {
        super(main, store, root);
        ring = (RingView) find(R.id.ringOverall);
        chart = (BarChartView) find(R.id.barChart);
        ((RadioGroup) find(R.id.rgPeriod)).setOnCheckedChangeListener(
                new RadioGroup.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(RadioGroup group, int checkedId) {
                        onShow();
                    }
                });
    }

    private static Calendar parse(String s) {
        Calendar c = Calendar.getInstance();
        try {
            c.set(Integer.parseInt(s.substring(0, 4)), Integer.parseInt(s.substring(5, 7)) - 1,
                    Integer.parseInt(s.substring(8, 10)), 12, 0, 0);
        } catch (RuntimeException e) {
            return null;
        }
        return c;
    }

    @Override
    void onShow() {
        int period = Math.max(0, tag(R.id.rgPeriod)); // 0 hafta, 1 oy, 2 yil
        Calendar now = Calendar.getInstance();
        Calendar start = Calendar.getInstance();
        Calendar end = Calendar.getInstance();
        start.set(Calendar.HOUR_OF_DAY, 0);
        start.set(Calendar.MINUTE, 0);
        start.set(Calendar.SECOND, 0);
        start.set(Calendar.MILLISECOND, 0);
        end.setTime(start.getTime());
        if (period == 0) {
            int dow = (now.get(Calendar.DAY_OF_WEEK) + 5) % 7; // Dushanba = 0
            start.add(Calendar.DAY_OF_YEAR, -dow);
            end.setTime(start.getTime());
            end.add(Calendar.DAY_OF_YEAR, 6);
        } else if (period == 1) {
            start.set(Calendar.DAY_OF_MONTH, 1);
            end.setTime(start.getTime());
            end.set(Calendar.DAY_OF_MONTH, start.getActualMaximum(Calendar.DAY_OF_MONTH));
        } else {
            start.set(Calendar.DAY_OF_YEAR, 1);
            end.setTime(start.getTime());
            end.set(Calendar.DAY_OF_YEAR, start.getActualMaximum(Calendar.DAY_OF_YEAR));
        }
        String from = Store.fmt(start);
        String to = Store.fmt(end);

        int total = 0;
        int done = 0;
        int n = period == 0 ? 7 : period == 1 ? 5 : 12;
        float[] bars = new float[n];
        List<Store.Task> tasks = store.tasks();
        for (Store.Task t : tasks) {
            if (t.due.compareTo(from) >= 0 && t.due.compareTo(to) <= 0) {
                total++;
                if (t.done) {
                    done++;
                }
            }
            if (t.done && t.doneDate.length() == 10 && t.doneDate.compareTo(from) >= 0
                    && t.doneDate.compareTo(to) <= 0) {
                Calendar d = parse(t.doneDate);
                if (d == null) {
                    continue;
                }
                int idx;
                if (period == 0) {
                    idx = (d.get(Calendar.DAY_OF_WEEK) + 5) % 7;
                } else if (period == 1) {
                    idx = (d.get(Calendar.DAY_OF_MONTH) - 1) / 7;
                } else {
                    idx = d.get(Calendar.MONTH);
                }
                bars[Math.min(idx, n - 1)] += 1f;
            }
        }
        float frac = total == 0 ? 0f : (float) done / total;
        ring.set(frac, Math.round(frac * 100) + "%", str(R.string.overall_title));
        ((TextView) find(R.id.tvAnTotal)).setText(main.getString(R.string.an_total, total));
        ((TextView) find(R.id.tvAnDone)).setText(main.getString(R.string.an_done, done));
        ((TextView) find(R.id.tvAnOpen)).setText(main.getString(R.string.an_open, total - done));

        String[] labels = new String[n];
        for (int i = 0; i < n; i++) {
            if (period == 0) {
                labels[i] = new String[]{"Du", "Se", "Ch", "Pa", "Ju", "Sh", "Ya"}[i];
            } else if (period == 1) {
                labels[i] = (i * 7 + 1) + "+";
            } else {
                labels[i] = String.format(Locale.US, "%d", i + 1);
            }
        }
        chart.set(bars, labels);

        // Top kategoriyalar: maqsadlar soni bo'yicha
        int[] counts = new int[5];
        int all = 0;
        for (Store.Goal g : store.goals()) {
            if (g.cat >= 0 && g.cat < 5) {
                counts[g.cat]++;
                all++;
            }
        }
        int[] nameIds = {R.id.tvTopName0, R.id.tvTopName1, R.id.tvTopName2};
        int[] pctIds = {R.id.tvTopPct0, R.id.tvTopPct1, R.id.tvTopPct2};
        String[] cats = {str(R.string.cat0), str(R.string.cat1), str(R.string.cat2), str(R.string.cat3),
                str(R.string.cat4)};
        boolean[] used = new boolean[5];
        for (int r = 0; r < 3; r++) {
            int best = -1;
            for (int i = 0; i < 5; i++) {
                if (!used[i] && (best < 0 || counts[i] > counts[best])) {
                    best = i;
                }
            }
            used[best] = true;
            TextView name = (TextView) find(nameIds[r]);
            TextView pct = (TextView) find(pctIds[r]);
            if (all == 0 || counts[best] == 0) {
                name.setText(str(R.string.no_data));
                pct.setText("");
            } else {
                name.setText(cats[best]);
                pct.setText(Math.round(100f * counts[best] / all) + "%");
            }
        }
    }
}
