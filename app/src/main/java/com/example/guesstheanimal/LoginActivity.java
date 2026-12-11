package com.example.guesstheanimal;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {
    private static final String PREFS_NAME = "GamePrefs";
    private static final String KEY_NAME_JOGADOR = "nome_jogador";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.tela_jogador);

        EditText nomeJogador = findViewById(R.id.nomejogador);
        Button iniciarJogo = findViewById(R.id.btnIniciar);
        SharedPreferences player = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        iniciarJogo.setOnClickListener(v -> {
            String nome = nomeJogador.getText().toString().trim();
            if (nome.isEmpty()) {
                nomeJogador.setError("Digite o seu nickName");
                Toast.makeText(this, "Por Favor, Digite o seu nome!", Toast.LENGTH_SHORT).show();
                return;
            }
            player.edit().putString(KEY_NAME_JOGADOR, nome).apply();
            nomeJogador.setText("");

            Intent intent = new Intent(LoginActivity.this, TelaJogoActivity.class);
            intent.putExtra(KEY_NAME_JOGADOR, nome);
            startActivity(intent);
        });
    }
}
