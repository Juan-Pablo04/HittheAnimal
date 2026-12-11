package com.example.guesstheanimal;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class InicioActivity extends AppCompatActivity {

    private TextView txtRecorde;
    private TextView txtRanking;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.tela_inicial);

        Button btnNewGame = findViewById(R.id.btnNovoJogo);
        Button btnHistorico = findViewById(R.id.btnHistorico);
        txtRecorde = findViewById(R.id.txtRecorde);
        txtRanking = findViewById(R.id.txtRanking);

        btnNewGame.setOnClickListener(v -> {
            Intent intent = new Intent(InicioActivity.this, LoginActivity.class);
            startActivity(intent);
        });
        btnHistorico.setOnClickListener(v -> {
            Intent intent = new Intent(InicioActivity.this, HistoricoActivity.class);
            startActivity(intent);
        });
    }

    /** Atualiza o recorde sempre que a tela inicial volta a ser exibida (ex.: após uma partida). */
    @Override
    protected void onResume() {
        super.onResume();
        atualizarRecordes();
    }

    private void atualizarRecordes() {
        RecordeManager recordes = new RecordeManager(this);
        List<RecordeManager.Recorde> ranking = recordes.getRanking();

        txtRecorde.setText("Recorde: " + recordes.getMelhorPontuacao() + " pts");

        if (ranking.isEmpty()) {
            txtRanking.setText("Nenhum recorde ainda");
            return;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ranking.size(); i++) {
            RecordeManager.Recorde r = ranking.get(i);
            sb.append(i + 1).append(". ")
                    .append(r.nome).append(" - ")
                    .append(r.pontos).append(" pts");
            if (i < ranking.size() - 1) {
                sb.append("\n");
            }
        }
        txtRanking.setText(sb.toString());
    }
}
