package com.example.guesstheanimal;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class TelaJogoActivity extends AppCompatActivity {

    public static final int DURACAO_SEGUNDOS = 60;

    private static final int PONTOS_POR_ACERTO = 5;
    private static final long INTERVALO_INICIAL_MS = 650L;
    private static final long INTERVALO_MINIMO_MS = 380L;
    private static final long REDUCAO_POR_ACERTO_MS = 8L;

    private CountDownTimer contador;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();
    private List<View> botoes;
    private int ultimoBotao = -1;
    private int ponto = 0;
    private int acertos = 0;
    private TextView pontuacao;
    private AlertDialog dialogFimDeJogo;

    private final Runnable sorteioBotao = new Runnable() {
        @Override
        public void run() {
            mostrarApenasUm();
            handler.postDelayed(this, calcularIntervalo());
        }
    };

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.tela_jogo);

        TextView nome = findViewById(R.id.nomeJogador);
        String mostrarNome = getIntent().getStringExtra("nome_jogador");
        if (mostrarNome != null && !mostrarNome.isEmpty()) {
            nome.setText(mostrarNome);
        }

        pontuacao = findViewById(R.id.numPontos);
        atualizarPontuacao();

        TextView tempo = findViewById(R.id.tempo);
        contador = new CountDownTimer(DURACAO_SEGUNDOS * 1000L, 1000L) {
            @Override
            public void onFinish() {
                tempo.setText("0s");
                handler.removeCallbacks(sorteioBotao);
                for (View botao : botoes) {
                    botao.setVisibility(View.GONE);
                }
                finalizarPartida(nome.getText().toString());
            }

            @Override
            public void onTick(long millisUntilFinished) {
                long segundos = millisUntilFinished / 1000L;
                tempo.setText(segundos + "s");
                if (segundos <= 10) {
                    tempo.setTextColor(Color.RED);
                }
            }
        }.start();

        botoes = Arrays.asList(
                findViewById(R.id.incBotao1),
                findViewById(R.id.incBotao2),
                findViewById(R.id.incBotao3),
                findViewById(R.id.incBotao4),
                findViewById(R.id.incBotao5)
        );

        for (View botao : botoes) {
            botao.setVisibility(View.GONE);
        }

        View.OnClickListener cliqueBotao = v -> {
            if (v.getVisibility() == View.VISIBLE) {
                acertos++;
                ponto += PONTOS_POR_ACERTO;
                atualizarPontuacao();
                animarPontuacao();
                animarAcerto(v);
            }
        };

        for (View botao : botoes) {
            botao.setOnClickListener(cliqueBotao);
        }

        handler.post(sorteioBotao);
    }

    private long calcularIntervalo() {
        long reducao = acertos * REDUCAO_POR_ACERTO_MS;
        return Math.max(INTERVALO_MINIMO_MS, INTERVALO_INICIAL_MS - reducao);
    }

    private void mostrarApenasUm() {
        if (botoes == null || botoes.size() <= 1) {
            return;
        }

        int botaoEscolhido;
        do {
            botaoEscolhido = random.nextInt(botoes.size());
        } while (botaoEscolhido == ultimoBotao);

        ultimoBotao = botaoEscolhido;
        View escolhido = botoes.get(botaoEscolhido);

        for (View botao : botoes) {
            if (botao != escolhido) {
                botao.setVisibility(View.GONE);
            }
        }
        escolhido.setAlpha(0f);
        escolhido.setScaleX(0.6f);
        escolhido.setScaleY(0.6f);
        escolhido.setVisibility(View.VISIBLE);
        escolhido.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(100L).start();
    }
    private void animarAcerto(View toupeira) {
        toupeira.setEnabled(false); // evita contar dois toques na mesma toupeira
        toupeira.animate()
                .scaleX(0f).scaleY(0f).alpha(0f)
                .setDuration(120L)
                .withEndAction(() -> {
                    toupeira.setVisibility(View.GONE);
                    toupeira.setScaleX(1f);
                    toupeira.setScaleY(1f);
                    toupeira.setAlpha(1f);
                    toupeira.setEnabled(true);
                })
                .start();
    }

    private void animarPontuacao() {
        pontuacao.animate().cancel();
        pontuacao.setScaleX(1f);
        pontuacao.setScaleY(1f);
        pontuacao.animate()
                .scaleX(1.35f).scaleY(1.35f)
                .setDuration(70L)
                .withEndAction(() -> pontuacao.animate().scaleX(1f).scaleY(1f).setDuration(90L).start())
                .start();
    }

    private void atualizarPontuacao() {
        if (pontuacao != null) {
            pontuacao.setText(String.valueOf(ponto));
        }
    }

    private void finalizarPartida(String nomeJogador) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        String nomeFinal = nomeJogador == null || nomeJogador.trim().isEmpty() ? "Jogador" : nomeJogador.trim();

        RecordeManager recordes = new RecordeManager(this);
        boolean novoRecorde = ponto > recordes.getMelhorPontuacao();
        boolean entrouNoTop5 = recordes.adicionar(nomeFinal, ponto);

        Partida partida = new Partida(nomeFinal, Partida.agora(), ponto, DURACAO_SEGUNDOS, novoRecorde);
        final Context appContext = getApplicationContext();
        ApiClient.registrarPartida(partida, new ApiClient.Callback<Partida>() {
            @Override
            public void onSuccess(Partida resultado) {
                Toast.makeText(appContext, "Partida registrada no servidor", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String mensagem) {
                Toast.makeText(appContext,
                        mensagem + " A partida não foi enviada, mas seu recorde local foi salvo.",
                        Toast.LENGTH_LONG).show();
            }
        });

        String resumoRecorde;
        if (novoRecorde) {
            resumoRecorde = "🏆 Novo recorde!";
        } else if (entrouNoTop5) {
            resumoRecorde = "⭐ Você entrou no Top 5!\nRecorde atual: " + recordes.getMelhorPontuacao() + " pts";
        } else {
            resumoRecorde = "Recorde atual: " + recordes.getMelhorPontuacao() + " pts";
        }

        dialogFimDeJogo = new AlertDialog.Builder(this)
                .setTitle("Fim de jogo!")
                .setMessage("Jogador: " + nomeFinal
                        + "\nPontuação final: " + ponto + " pts"
                        + "\n\n" + resumoRecorde)
                .setCancelable(false)
                .setPositiveButton("Jogar novamente", (dialog, which) -> jogarNovamente(nomeFinal))
                .setNegativeButton("Menu principal", (dialog, which) -> voltarAoMenu())
                .create();
        dialogFimDeJogo.show();
    }

    private void jogarNovamente(String nomeJogador) {
        Intent intent = new Intent(this, TelaJogoActivity.class);
        intent.putExtra("nome_jogador", nomeJogador);
        startActivity(intent);
        finish();
    }

    private void voltarAoMenu() {
        Intent intent = new Intent(this, InicioActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dialogFimDeJogo != null && dialogFimDeJogo.isShowing()) {
            dialogFimDeJogo.dismiss();
        }
        if (contador != null) {
            contador.cancel();
        }
        handler.removeCallbacks(sorteioBotao);
    }
}
