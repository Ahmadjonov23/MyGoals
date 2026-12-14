package uz.mimigoals;

import android.app.Activity;
import android.content.Intent;
import android.content.res.TypedArray;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.Toast;
import android.widget.Toolbar;

/** Umumiy oyna: Toolbar (orqaga tugmasi bilan), Toast va Snackbar. */
public abstract class BaseActivity extends Activity implements Host {
    protected Toolbar toolbar;
    protected Store store;
    private ViewGroup snackHost;

    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        store = Store.of(this);
        if (store == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        }
    }

    /** Toolbar + sahifa mazmuni + Snackbar joyi. */
    protected void setPage(int layoutRes, int titleRes) {
        float dp = getResources().getDisplayMetrics().density;
        FrameLayout root = new FrameLayout(this);
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);

        toolbar = new Toolbar(this);
        toolbar.setBackgroundResource(R.drawable.bg_header);
        toolbar.setElevation(4 * dp);
        toolbar.setTitle(titleRes);
        toolbar.setTitleTextColor(0xFFFFFFFF);
        toolbar.setNavigationIcon(R.drawable.ic_back);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        TypedArray ta = obtainStyledAttributes(new int[]{android.R.attr.actionBarSize});
        int bar = ta.getDimensionPixelSize(0, (int) (56 * dp));
        ta.recycle();
        column.addView(toolbar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, bar));

        View content = getLayoutInflater().inflate(layoutRes, column, false);
        column.addView(content, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        root.addView(column, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        snackHost = new FrameLayout(this);
        snackHost.setPadding((int) (12 * dp), (int) (12 * dp), (int) (12 * dp), (int) (12 * dp));
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        root.addView(snackHost, lp);
        setContentView(root);
    }

    /** Asosiy oyna o'z Snackbar joyini shu orqali beradi. */
    protected void setSnackHost(ViewGroup host) {
        snackHost = host;
    }

    @Override
    public void toast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void snack(String text) {
        Snack.show(snackHost, text, null, null);
    }

    @Override
    public void snack(String text, String action, Runnable onAction) {
        Snack.show(snackHost, text, action, onAction);
    }

    protected void logout() {
        Store.logout(this);
        toast(getString(R.string.bye_toast));
        Intent i = new Intent(this, LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(i);
        finish();
    }
}
