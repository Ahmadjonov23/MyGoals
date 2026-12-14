package uz.mimigoals;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Vibrator;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.TextView;

import java.util.Locale;

/** Fokus rejimi: pomodoro taymeri (halqa), davomiylikni tanlash va sessiyalarni hisoblash. */
public class FocusActivity extends BaseActivity {
    private static final int[] CHOICES = {15, 25, 45, 60};

    private RingView ring;
    private ImageButton btnPlay;
    private TextView tvSessions;
    private CountDownTimer timer;
    private boolean running;
    private long totalMs;
    private long leftMs;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (store == null) {
            return;
        }
        setPage(R.layout.page_focus, R.string.focus_title);
        ring = (RingView) findViewById(R.id.ringFocus);
        btnPlay = (ImageButton) findViewById(R.id.btnFocusPlay);
        tvSessions = (TextView) findViewById(R.id.tvFocusSessions);
        resetTimer();

        btnPlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (running) {
                    pause();
                } else {
                    start();
                }
            }
        });
        findViewById(R.id.btnFocusReset).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pause();
                resetTimer();
            }
        });
        findViewById(R.id.btnFocusSettings).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                chooseDuration();
            }
        });
    }

    private void resetTimer() {
        totalMs = store.focusMinutes() * 60000L;
        leftMs = totalMs;
        draw();
    }

    private void draw() {
        long sec = (leftMs + 999) / 1000;
        String time = String.format(Locale.US, "%02d:%02d", sec / 60, sec % 60);
        float frac = totalMs == 0 ? 0f : (float) leftMs / totalMs;
        ring.set(frac, time, getString(running ? R.string.focus_running : R.string.focus_paused));
        btnPlay.setImageResource(running ? R.drawable.ic_pause : R.drawable.ic_play);
        tvSessions.setText(getString(R.string.focus_sessions, store.focusToday()));
    }

    private void start() {
        if (leftMs <= 0) {
            leftMs = totalMs;
        }
        running = true;
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        timer = new CountDownTimer(leftMs, 250) {
            @Override
            public void onTick(long ms) {
                leftMs = ms;
                draw();
            }

            @Override
            public void onFinish() {
                running = false;
                leftMs = 0;
                getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                store.addFocusSession();
                if (store.flag("sound")) {
                    Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
                    if (v != null) {
                        v.vibrate(600);
                    }
                }
                toast(getString(R.string.focus_done_toast));
                snack(getString(R.string.focus_cheer));
                resetTimer();
            }
        }.start();
        draw();
    }

    private void pause() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        running = false;
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        draw();
    }

    private void chooseDuration() {
        String[] items = new String[CHOICES.length];
        int checked = 0;
        for (int i = 0; i < CHOICES.length; i++) {
            items[i] = getString(R.string.focus_min_fmt, CHOICES[i]);
            if (CHOICES[i] == store.focusMinutes()) {
                checked = i;
            }
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.focus_duration_title)
                .setSingleChoiceItems(items, checked, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        pause();
                        store.setFocusMinutes(CHOICES[which]);
                        resetTimer();
                        snack(getString(R.string.focus_saved, CHOICES[which]));
                        d.dismiss();
                    }
                })
                .show();
    }

    @Override
    protected void onDestroy() {
        if (timer != null) {
            timer.cancel();
        }
        super.onDestroy();
    }
}
