package br.com.faculdade.appandroidstudio;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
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
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;

public class FormLogin extends AppCompatActivity {
    private static final String SNACK_EMPTY = "Preencha todos os campos";
    private static final String SNACK_GENERIC_FAIL = "Não foi possível entrar. Verifique seus dados.";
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
            String mail = readTrimmed(emailField);
            String secret = readTrimmed(passwordField);
            if (mail.isEmpty() || secret.isEmpty()) {
                flashMessage(v, SNACK_EMPTY);
                return;
            }
            autenticarUsuario(v, mail, secret);
        });
    }

    private static String readTrimmed(EditText field) {
        CharSequence raw = field.getText();
        return raw == null ? "" : raw.toString().trim();
    }

    private void autenticarUsuario(View anchor, String mail, String secret) {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        submitButton.setEnabled(false);
        loadingIndicator.setVisibility(View.VISIBLE);

        auth.signInWithEmailAndPassword(mail, secret)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        loadingIndicator.setVisibility(View.INVISIBLE);
                        submitButton.setEnabled(true);

                        if (task.isSuccessful()) {
                            openProfileActivity();
                            return;
                        }

                        flashMessage(anchor, describeLoginFailure(task.getException()));
                    }
                });
    }

    private void openProfileActivity() {
        startActivity(new Intent(FormLogin.this, TelaPrincipal.class));
        finish();
    }

    private static String describeLoginFailure(Exception raw) {
        if (raw == null) {
            return SNACK_GENERIC_FAIL;
        }
        try {
            throw raw;
        } catch (FirebaseAuthInvalidUserException e) {
            return "Usuário não encontrado";
        } catch (FirebaseAuthInvalidCredentialsException e) {
            return "E-mail ou senha incorretos";
        } catch (Exception e) {
            return SNACK_GENERIC_FAIL;
        }
    }

    private void flashMessage(View anchor, String line) {
        Snackbar bar = Snackbar.make(anchor, line, Snackbar.LENGTH_SHORT);
        bar.setBackgroundTint(Color.WHITE);
        bar.setTextColor(Color.BLACK);
        bar.show();
    }
}
