package uz.mimigoals;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

/** Kirish va yangi foydalanuvchi qo'shish oynasi. Xatolar Snackbar, muvaffaqiyat Toast orqali. */
public class LoginActivity extends Activity {

    private UserStore users;
    private boolean registerMode;

    private ViewGroup snackHost;
    private TextView tvTitle;
    private TextView tvSubtitle;
    private EditText etFullName;
    private EditText etUsername;
    private EditText etPassword;
    private EditText etPassword2;
    private Button btnSubmit;
    private Button btnSwitch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Store.of(this) != null) { // allaqachon kirgan
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }
        setContentView(R.layout.activity_login);
        users = new UserStore(this);

        snackHost = (ViewGroup) findViewById(R.id.snackHost);
        tvTitle = (TextView) findViewById(R.id.tvTitle);
        tvSubtitle = (TextView) findViewById(R.id.tvSubtitle);
        etFullName = (EditText) findViewById(R.id.etFullName);
        etUsername = (EditText) findViewById(R.id.etUsername);
        etPassword = (EditText) findViewById(R.id.etPassword);
        etPassword2 = (EditText) findViewById(R.id.etPassword2);
        btnSubmit = (Button) findViewById(R.id.btnSubmit);
        btnSwitch = (Button) findViewById(R.id.btnSwitch);

        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (registerMode) {
                    register();
                } else {
                    login();
                }
            }
        });
        btnSwitch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setMode(!registerMode);
            }
        });
        setMode(false);
    }

    private void setMode(boolean register) {
        registerMode = register;
        snackHost.removeAllViews();
        tvTitle.setText(register ? R.string.register_title : R.string.login_title);
        tvSubtitle.setText(register ? R.string.register_subtitle : R.string.login_subtitle);
        btnSubmit.setText(register ? R.string.btn_register : R.string.btn_login);
        btnSwitch.setText(register ? R.string.switch_to_login : R.string.switch_to_register);
        int vis = register ? View.VISIBLE : View.GONE;
        etFullName.setVisibility(vis);
        etPassword2.setVisibility(vis);
    }

    private void error(int resId) {
        Snack.show(snackHost, getString(resId), getString(R.string.snack_ok), null);
    }

    private void login() {
        String username = etUsername.getText().toString().trim();
        String fullName = users.login(username, etPassword.getText().toString());
        if (fullName == null) {
            error(R.string.err_wrong);
            return;
        }
        Store.login(this, username.toLowerCase(), fullName);
        startActivity(new Intent(this, MainActivity.class).putExtra("welcome", true));
        finish();
    }

    private void register() {
        String fullName = etFullName.getText().toString().trim();
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (fullName.length() < 2) {
            error(R.string.err_name);
        } else if (username.length() < 3) {
            error(R.string.err_username);
        } else if (password.length() < 4) {
            error(R.string.err_password);
        } else if (!password.equals(etPassword2.getText().toString())) {
            error(R.string.err_password2);
        } else if (!users.add(username, fullName, password)) {
            error(R.string.err_exists);
        } else {
            Toast.makeText(this, R.string.msg_registered, Toast.LENGTH_LONG).show();
            etPassword.setText("");
            etPassword2.setText("");
            setMode(false);
        }
    }
}
