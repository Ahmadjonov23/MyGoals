package uz.mimigoals;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Foydalanuvchi ma'lumotlari. Ma'lumotlar bazasi yo'q: har bir foydalanuvchi uchun alohida
 * SharedPreferences faylida JSON matn ko'rinishida saqlanadi.
 */
final class Store {

    static final class Goal {
        long id;
        String title;
        int cat;
        int frame;      // 0 kunlik, 1 oylik, 2 yillik
        int target;
        int progress;
        String period;  // progress qaysi davrga tegishli (kun / oy / yil)

        boolean done() {
            return progress >= target;
        }
    }

    static final class Task {
        long id;
        String title;
        String due;
        int priority;   // 0 past, 1 o'rta, 2 yuqori
        long goalId;    // 0 = maqsadsiz
        boolean done;
        String doneDate = "";
    }

    private static final String APP = "app";

    private final SharedPreferences p;
    private final SharedPreferences app;

    private Store(Context c, String user) {
        app = c.getSharedPreferences(APP, Context.MODE_PRIVATE);
        p = c.getSharedPreferences("data_" + user, Context.MODE_PRIVATE);
    }

    /** Joriy (kirgan) foydalanuvchi ma'lumotlari; kirmagan bo'lsa null. */
    static Store of(Context c) {
        String user = c.getSharedPreferences(APP, Context.MODE_PRIVATE).getString("user", null);
        return user == null ? null : new Store(c, user);
    }

    static void login(Context c, String user, String name) {
        c.getSharedPreferences(APP, Context.MODE_PRIVATE).edit()
                .putString("user", user).putString("name", name).apply();
    }

    static void logout(Context c) {
        c.getSharedPreferences(APP, Context.MODE_PRIVATE).edit().clear().apply();
    }

    String user() {
        return app.getString("user", "");
    }

    String name() {
        return app.getString("name", "");
    }

    /* ---------------------------------------------------------------- sana */

    static String date(int plusDays) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, plusDays);
        return fmt(c);
    }

    static String today() {
        return date(0);
    }

    static String fmt(Calendar c) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(c.getTime());
    }

    private static String periodKey(int frame) {
        String d = today();
        return frame == 0 ? d : frame == 1 ? d.substring(0, 7) : d.substring(0, 4);
    }

    private long nextId() {
        long id = p.getLong("seq", 1);
        p.edit().putLong("seq", id + 1).apply();
        return id;
    }

    /* ---------------------------------------------------------------- maqsadlar */

    /** Maqsadlar. Davr o'zgargan bo'lsa (yangi kun/oy/yil) progress nolga tushadi. */
    List<Goal> goals() {
        List<Goal> list = new ArrayList<Goal>();
        JSONArray a = array("goals");
        boolean changed = false;
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i);
            if (o == null) {
                continue;
            }
            Goal g = new Goal();
            g.id = o.optLong("id");
            g.title = o.optString("title");
            g.cat = o.optInt("cat");
            g.frame = o.optInt("frame");
            g.target = Math.max(1, o.optInt("target", 1));
            g.progress = o.optInt("progress");
            g.period = o.optString("period");
            String now = periodKey(g.frame);
            if (!now.equals(g.period)) {
                if (g.period.length() > 0 && g.progress >= g.target) {
                    p.edit().putInt("goalsDoneBefore", p.getInt("goalsDoneBefore", 0) + 1).apply();
                }
                g.progress = 0;
                g.period = now;
                changed = true;
            }
            list.add(g);
        }
        if (changed) {
            saveGoals(list);
        }
        return list;
    }

    Goal newGoal(String title, int cat, int frame, int target) {
        Goal g = new Goal();
        g.id = nextId();
        g.title = title;
        g.cat = cat;
        g.frame = frame;
        g.target = target;
        g.progress = 0;
        g.period = periodKey(frame);
        List<Goal> all = goals();
        all.add(g);
        saveGoals(all);
        return g;
    }

    void saveGoals(List<Goal> list) {
        JSONArray a = new JSONArray();
        try {
            for (Goal g : list) {
                a.put(new JSONObject().put("id", g.id).put("title", g.title).put("cat", g.cat)
                        .put("frame", g.frame).put("target", g.target).put("progress", g.progress)
                        .put("period", g.period));
            }
        } catch (JSONException e) {
            throw new IllegalStateException(e);
        }
        p.edit().putString("goals", a.toString()).apply();
    }

    Goal goal(long id) {
        for (Goal g : goals()) {
            if (g.id == id) {
                return g;
            }
        }
        return null;
    }

    /** Maqsad progressini o'zgartiradi. Maqsad aynan hozir bajarilgan bo'lsa true. */
    boolean bumpGoal(long id, int delta) {
        List<Goal> list = goals();
        for (Goal g : list) {
            if (g.id == id) {
                boolean was = g.done();
                g.progress = Math.max(0, g.progress + delta);
                saveGoals(list);
                if (delta > 0) {
                    markActive();
                }
                return !was && g.done();
            }
        }
        return false;
    }

    int completedGoals() {
        int n = p.getInt("goalsDoneBefore", 0);
        for (Goal g : goals()) {
            if (g.done()) {
                n++;
            }
        }
        return n;
    }

    /* ---------------------------------------------------------------- vazifalar */

    List<Task> tasks() {
        List<Task> list = new ArrayList<Task>();
        JSONArray a = array("tasks");
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i);
            if (o != null) {
                Task t = new Task();
                t.id = o.optLong("id");
                t.title = o.optString("title");
                t.due = o.optString("due");
                t.priority = o.optInt("priority");
                t.goalId = o.optLong("goalId");
                t.done = o.optBoolean("done");
                t.doneDate = o.optString("doneDate");
                list.add(t);
            }
        }
        return list;
    }

    Task newTask(String title, String due, int priority, long goalId) {
        Task t = new Task();
        t.id = nextId();
        t.title = title;
        t.due = due;
        t.priority = priority;
        t.goalId = goalId;
        List<Task> all = tasks();
        all.add(t);
        saveTasks(all);
        return t;
    }

    void saveTasks(List<Task> list) {
        JSONArray a = new JSONArray();
        try {
            for (Task t : list) {
                a.put(new JSONObject().put("id", t.id).put("title", t.title).put("due", t.due)
                        .put("priority", t.priority).put("goalId", t.goalId).put("done", t.done)
                        .put("doneDate", t.doneDate));
            }
        } catch (JSONException e) {
            throw new IllegalStateException(e);
        }
        p.edit().putString("tasks", a.toString()).apply();
    }

    /**
     * Vazifani bajarilgan/bajarilmagan deb belgilaydi; bog'langan maqsad progressi ham o'zgaradi.
     * Natija: shu amal tufayli bajarilgan maqsad (bo'lmasa null).
     */
    Goal setTaskDone(long taskId, boolean done) {
        List<Task> list = tasks();
        Goal completed = null;
        for (Task t : list) {
            if (t.id == taskId && t.done != done) {
                t.done = done;
                t.doneDate = done ? today() : "";
                saveTasks(list);
                if (done) {
                    markActive();
                }
                if (t.goalId != 0 && bumpGoal(t.goalId, done ? 1 : -1)) {
                    completed = goal(t.goalId);
                }
                break;
            }
        }
        return completed;
    }

    int tasksDone() {
        int n = 0;
        for (Task t : tasks()) {
            if (t.done) {
                n++;
            }
        }
        return n;
    }

    /* ---------------------------------------------------------------- faollik / seriya / fokus */

    void markActive() {
        p.edit().putBoolean("act_" + today(), true).apply();
    }

    private boolean active(String date) {
        return p.getBoolean("act_" + date, false);
    }

    /** Ketma-ket faol kunlar soni (bugun faol bo'lmasa, kechadan boshlanadi). */
    int streak() {
        int day = active(date(0)) ? 0 : -1;
        int n = 0;
        while (active(date(day))) {
            n++;
            day--;
        }
        return n;
    }

    int focusMinutes() {
        return p.getInt("focusMin", 25);
    }

    void setFocusMinutes(int m) {
        p.edit().putInt("focusMin", m).apply();
    }

    int focusToday() {
        return p.getInt("fs_" + today(), 0);
    }

    int focusTotal() {
        return p.getInt("focusTotal", 0);
    }

    void addFocusSession() {
        p.edit().putInt("fs_" + today(), focusToday() + 1).putInt("focusTotal", focusTotal() + 1).apply();
        markActive();
    }

    /* ---------------------------------------------------------------- sozlamalar */

    boolean flag(String key) {
        return p.getBoolean("set_" + key, true);
    }

    void setFlag(String key, boolean value) {
        p.edit().putBoolean("set_" + key, value).apply();
    }

    void clearAll() {
        p.edit().clear().apply();
    }

    private JSONArray array(String key) {
        try {
            return new JSONArray(p.getString(key, "[]"));
        } catch (JSONException e) {
            return new JSONArray();
        }
    }
}
