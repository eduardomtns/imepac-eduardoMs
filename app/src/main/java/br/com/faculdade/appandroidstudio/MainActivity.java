package br.com.faculdade.appandroidstudio;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Ponto de entrada visual após autenticação (fluxo vindo de {@link TelaPrincipal}).
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
    }
}
