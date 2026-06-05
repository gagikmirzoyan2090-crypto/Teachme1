package gagik.mirzoyam.teachme1;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class Register extends BaseActivity {
//gago12
    private EditText emailEdit, passwordEdit;
    private Button registerBtn;
    private TextView login, btnGuest;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);


        auth = FirebaseAuth.getInstance();


        emailEdit = findViewById(R.id.emailEdit);
        passwordEdit = findViewById(R.id.passwordEdit);
        registerBtn = findViewById(R.id.registerBtn);
        login = findViewById(R.id.login);
        btnGuest = findViewById(R.id.btnGuest);


        View cardView = findViewById(android.R.id.content);
        Animation fadeIn = AnimationUtils.loadAnimation(this, android.R.anim.fade_in);
        fadeIn.setDuration(1000);
        if (registerBtn != null) registerBtn.startAnimation(fadeIn);


        if (login != null) {
            login.setOnClickListener(v -> {
                startActivity(new Intent(Register.this, Login.class));
                overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right);
                finish();
            });
        }


        if (btnGuest != null) {
            btnGuest.setOnClickListener(v -> {
                startActivity(new Intent(Register.this, MainActivity.class));
                finish();
            });
        }


        if (registerBtn != null) {
            registerBtn.setOnClickListener(v -> handleRegistration());
        }
    }

    private void handleRegistration() {
        String email = emailEdit.getText().toString().trim();
        String password = passwordEdit.getText().toString().trim();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, R.string.fill_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(this, R.string.password_length_error, Toast.LENGTH_SHORT).show();
            return;
        }


        registerBtn.setEnabled(false);
        registerBtn.setText("Creating account...");

        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = auth.getCurrentUser();
                        if (user != null) {
                            sendVerificationEmail(user);
                            auth.signOut();
                            startActivity(new Intent(Register.this, MainActivity.class));
                            finish();
                        }
                    } else {
                        registerBtn.setEnabled(true);
                        registerBtn.setText("Create Account");
                        String errorMsg = task.getException() != null ? task.getException().getMessage() : "Registration failed";
                        Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void sendVerificationEmail(FirebaseUser user) {
        user.sendEmailVerification()
                .addOnCompleteListener(verifyTask -> {
                    if (verifyTask.isSuccessful()) {
                        Toast.makeText(this,
                                getString(R.string.verification_email_sent, user.getEmail()),
                                Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this, R.string.verification_email_failed, Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
