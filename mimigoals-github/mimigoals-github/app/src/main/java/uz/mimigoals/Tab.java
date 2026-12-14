package uz.mimigoals;

import android.view.View;

/** Pastki navigatsiyadagi bitta bo'lim. */
abstract class Tab {
    final MainActivity main;
    final Store store;
    final View root;

    Tab(MainActivity main, Store store, View root) {
        this.main = main;
        this.store = store;
        this.root = root;
    }

    abstract void onShow();

    String str(int resId) {
        return main.getString(resId);
    }

    View find(int id) {
        return root.findViewById(id);
    }

    /** Chip RadioGroup'ida tanlangan elementning tag (son) qiymati; tanlanmagan bo'lsa -2. */
    int tag(int groupId) {
        int id = ((android.widget.RadioGroup) find(groupId)).getCheckedRadioButtonId();
        return id == -1 ? -2 : Integer.parseInt((String) find(id).getTag());
    }
}
