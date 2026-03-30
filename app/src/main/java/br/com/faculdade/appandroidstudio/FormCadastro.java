package br.com.faculdade.appandroidstudio;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;

public class FormCadastro extends AppCompatActivity {

    private static final String TAG_FIRESTORE_OK = "CadastroFirestore";
    private static final String TAG_FIRESTORE_ERR = "CadastroFirestoreErr";
    private static final String SNACK_FILL = "Preencha todos os campos";
    private static final String SNACK_OK = "Cadastro realizado com sucesso";
    private EditText nameField;
    private EditText emailField;
    private EditText passwordField;
    private Button registerButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form_cadastro);
        resolveViews();
        bindUiEvents();
    }

    private void resolveViews() {
        nameField = findViewById(R.id.edit_nome);
        emailField = findViewById(R.id.edit_email);
        passwordField = findViewById(R.id.edit_senha);
        registerButton = findViewById(R.id.bt_cadastrar);
    }

    private void bindUiEvents() {
        registerButton.setOnClickListener(v -> {
            String displayName = readTrimmed(nameField);
            String mail = readTrimmed(emailField);
            String secret = readTrimmed(passwordField);
            if (displayName.isEmpty() || mail.isEmpty() || secret.isEmpty()) {
                flashShort(v, SNACK_FILL);
                return;
            }
            registerAccount(v, mail, secret, displayName);
        });
    }

    private static String readTrimmed(EditText field) {
        CharSequence raw = field.getText();
        return raw == null ? "" : raw.toString().trim();
    }

    private void registerAccount(View anchor, String mail, String secret, String displayName) {
        FirebaseAuth.getInstance()
                .createUserWithEmailAndPassword(mail, secret)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            pushDisplayNameToCloud(displayName);
                            flashShort(anchor, SNACK_OK);
                        } else {
                            flashShort(anchor, describeAuthFailure(task.getException()));
                        }
                    }
                });
    }

    private void pushDisplayNameToCloud(String displayName) {
        FirebaseUser signed = FirebaseAuth.getInstance().getCurrentUser();
        if (signed == null) {
            return;
        }
        HashMap<String, Object> row = new HashMap<>();
        row.put("nome", displayName);

        DocumentReference doc = FirebaseFirestore.getInstance()
                .collection("Usuarios")
                .document(signed.getUid());

        doc.set(row)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        Log.d(TAG_FIRESTORE_OK, "Documento gravado");
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG_FIRESTORE_ERR, "Falha ao gravar", e);
                    }
                });
    }

    private static String describeAuthFailure(Exception raw) {
        if (raw == null) {
            return "Não foi possível concluir o cadastro";
        }
        try {
            throw raw;
        } catch (FirebaseAuthWeakPasswordException e) {
            return "Use pelo menos 6 caracteres na senha";
        } catch (FirebaseAuthUserCollisionException e) {
            return "Este e-mail já está em uso";
        } catch (FirebaseAuthInvalidCredentialsException e) {
            return "E-mail inválido";
        } catch (Exception e) {
            return "Não foi possível concluir o cadastro";
        }
    }

    private void flashShort(View anchor, String line) {
        Snackbar bar = Snackbar.make(anchor, line, Snackbar.LENGTH_SHORT);
        bar.setBackgroundTint(Color.WHITE);
        bar.setTextColor(Color.BLACK);
        bar.show();
    }
}
