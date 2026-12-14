package uz.mimigoals;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

/** Oddiy Snackbar: pastdan chiqadi, ixtiyoriy amal tugmasi (masalan "Qaytarish") bor, o'zi yo'qoladi. */
final class Snack {
    private Snack() {
    }

    static void show(final ViewGroup host, String text, String action, final Runnable onAction) {
        host.removeAllViews();
        final View bar = LayoutInflater.from(host.getContext()).inflate(R.layout.snackbar, host, false);
        ((TextView) bar.findViewById(R.id.snackText)).setText(text);

        final Runnable dismiss = new Runnable() {
            @Override
            public void run() {
                bar.animate().alpha(0f).translationY(bar.getHeight()).setDuration(200)
                        .withEndAction(new Runnable() {
                            @Override
                            public void run() {
                                if (bar.getParent() == host) {
                                    host.removeView(bar);
                                }
                            }
                        }).start();
            }
        };

        Button button = (Button) bar.findViewById(R.id.snackAction);
        if (action == null) {
            button.setVisibility(View.GONE);
        } else {
            button.setText(action);
            button.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    bar.removeCallbacks(dismiss);
                    host.removeView(bar);
                    if (onAction != null) {
                        onAction.run();
                    }
                }
            });
        }

        float dp = host.getResources().getDisplayMetrics().density;
        bar.setAlpha(0f);
        bar.setTranslationY(40 * dp);
        host.addView(bar);
        bar.animate().alpha(1f).translationY(0f).setDuration(200).start();
        bar.postDelayed(dismiss, action == null ? 2500 : 4500);
    }
}
