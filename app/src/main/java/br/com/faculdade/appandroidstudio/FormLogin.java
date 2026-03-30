package br.com.faculdade.appandroidstudio;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

public class FormLogin extends AppCompatActivity {
    private static final long DELAY_BEFORE_HOME_MS = 3000L;
    private static final String SNACK_EMPTY = "Preencha todos os campos";
    private final Handler uiHandler = new Handler(Looper.getMainLooper());
    private final Runnable goToProfile = this::openProfileActivity;
    private TextView registerLink;
    private EditText emailField;
    private EditText passwordField;
    private Button submitButton;
    private ProgressBar loadingIndicator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form_login);
        resolveViews();
        bindUiEvents();
    }

    @Override
    protected void onDestroy() {
        uiHandler.removeCallbacks(goToProfile);
        super.onDestroy();
    }

    private void resolveViews() {
        registerLink = findViewById(R.id.text_tela_cadastro);
        emailField = findViewById(R.id.edit_email);
        passwordField = findViewById(R.id.edit_senha);
        submitButton = findViewById(R.id.bt_entrar);
        loadingIndicator = findViewById(R.id.progressbar);
    }

    private void bindUiEvents() {
        registerLink.setOnClickListener(v ->
                startActivity(new Intent(FormLogin.this, FormCadastro.class)));

        submitButton.setOnClickListener(v -> {
            CharSequence mail = emailField.getText();
            CharSequence secret = passwordField.getText();
            if (mail == null || secret == null || mail.length() == 0 || secret.length() == 0) {
                flashMessage(v, SNACK_EMPTY);
                return;
            }
            attemptSignIn();
        });
    }

    private void attemptSignIn() {
        String mail = emailField.getText().toString();
        String secret = passwordField.getText().toString();

        FirebaseAuth auth = FirebaseAuth.getInstance();
        auth.signInWithEmailAndPassword(mail, secret).addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                if (!task.isSuccessful()) {
                    return;
                }
                loadingIndicator.setVisibility(View.VISIBLE);
                uiHandler.postDelayed(goToProfile, DELAY_BEFORE_HOME_MS);
            }
        });
    }

    private void openProfileActivity() {
        startActivity(new Intent(FormLogin.this, TelaPrincipal.class));
        finish();
    }

    private void flashMessage(View anchor, String line) {
        Snackbar bar = Snackbar.make(anchor, line, Snackbar.LENGTH_SHORT);
        bar.setBackgroundTint(Color.WHITE);
        bar.setTextColor(Color.BLACK);
        bar.show();
    }
}
