package br.com.faculdade.appandroidstudio;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class TelaPrincipal extends AppCompatActivity {

    private static final String FALLBACK_ALIAS = "Usuário";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_principal);

        FirebaseUser session = FirebaseAuth.getInstance().getCurrentUser();
        if (session == null) {
            restartLoginFlow();
            return;
        }

        TextView nameLabel = findViewById(R.id.textNomeUsario);
        TextView mailLabel = findViewById(R.id.textEmailUsario);
        Button forwardButton = findViewById(R.id.btn_continuar);
        Button leaveButton = findViewById(R.id.btn_exit);

        String mail = session.getEmail();
        if (mail != null) {
            mailLabel.setText(mail);
        }

        hydrateDisplayName(session, mail, nameLabel);

        forwardButton.setOnClickListener(v -> launchHomeScreen());
        leaveButton.setOnClickListener(v -> terminateSession());
    }

    private void restartLoginFlow() {
        startActivity(new Intent(this, FormLogin.class));
        finish();
    }

    private void launchHomeScreen() {
        startActivity(new Intent(TelaPrincipal.this, MainActivity.class));
        finish();
    }

    private void terminateSession() {
        FirebaseAuth.getInstance().signOut();
        startActivity(new Intent(TelaPrincipal.this, FormLogin.class));
        finish();
    }

    private void hydrateDisplayName(FirebaseUser session, String mail, TextView target) {
        FirebaseFirestore.getInstance()
                .collection("Usuarios")
                .document(session.getUid())
                .get()
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                        String resolved = extractNameFromSnapshot(task, mail);
                        target.setText(resolved);
                    }
                });
    }

    private static String extractNameFromSnapshot(Task<DocumentSnapshot> task, String mail) {
        if (task.isSuccessful() && task.getResult() != null) {
            String fromCloud = task.getResult().getString("nome");
            if (fromCloud != null && !fromCloud.isEmpty()) {
                return fromCloud;
            }
        }
        return aliasFromEmail(mail);
    }

    private static String aliasFromEmail(String mail) {
        if (mail != null) {
            int at = mail.indexOf('@');
            if (at > 0) {
                return mail.substring(0, at);
            }
        }
        return FALLBACK_ALIAS;
    }
}
