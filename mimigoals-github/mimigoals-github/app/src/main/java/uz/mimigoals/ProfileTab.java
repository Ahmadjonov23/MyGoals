package uz.mimigoals;

import android.view.View;
import android.widget.TextView;

/** Profil: statistika va bo'limlarga tezkor o'tish. */
final class ProfileTab extends Tab {
    ProfileTab(final MainActivity main, Store store, View root) {
        super(main, store, root);
        find(R.id.rowGoals).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                main.select(1);
            }
        });
        find(R.id.rowCalendar).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                main.openCalendar();
            }
        });
        find(R.id.rowAwards).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                main.openAchievements();
            }
        });
        find(R.id.rowSettings).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                main.openSettings();
            }
        });
        find(R.id.rowAbout).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                main.snack(main.getString(R.string.about_text));
            }
        });
    }

    @Override
    void onShow() {
        ((TextView) find(R.id.tvProfileName)).setText(store.name());
        ((TextView) find(R.id.tvProfileUser)).setText("@" + store.user());
        ((TextView) find(R.id.tvPsGoals)).setText(String.valueOf(store.goals().size()));
        ((TextView) find(R.id.tvPsDone)).setText(String.valueOf(store.completedGoals()));
        ((TextView) find(R.id.tvPsStreak)).setText(String.valueOf(store.streak()));
    }
}
