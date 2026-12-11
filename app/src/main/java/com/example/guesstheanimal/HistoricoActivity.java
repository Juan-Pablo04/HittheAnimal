package com.example.guesstheanimal;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HistoricoActivity extends AppCompatActivity {

    private static final int LIMITE = 10;

    private final List<Partida> recentes = new ArrayList<>();
    private final List<Partida> melhores = new ArrayList<>();

    private PartidaAdapter adapter;
    private RecyclerView recycler;
    private ProgressBar progress;
    private View painelEstado;
    private TextView txtEstado;
    private Button btnRecentes;
    private Button btnTop10;
    private Button btnTentar;

    private boolean mostrandoTop10 = false;
    private boolean carregado = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.tela_historico);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootHistorico), (v, insets) -> {
            Insets barras = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom);
            return insets;
        });

        recycler = findViewById(R.id.recyclerHistorico);
        progress = findViewById(R.id.progressHistorico);
        painelEstado = findViewById(R.id.painelEstado);
        txtEstado = findViewById(R.id.txtEstado);
        btnRecentes = findViewById(R.id.btnRecentes);
        btnTop10 = findViewById(R.id.btnTop10);
        btnTentar = findViewById(R.id.btnTentarNovamente);

        adapter = new PartidaAdapter();
        recycler.setAdapter(adapter);

        // Botão de voltar: fecha o Histórico e retorna ao menu principal
        ImageButton btnVoltar = findViewById(R.id.btnVoltar);
        btnVoltar.setOnClickListener(v -> finish());

        btnRecentes.setOnClickListener(v -> selecionarAba(false));
        btnTop10.setOnClickListener(v -> selecionarAba(true));
        btnTentar.setOnClickListener(v -> carregar());

        selecionarAba(false);
        carregar();
    }

    private void carregar() {
        carregado = false;
        mostrarCarregando();

        ApiClient.listarPartidas(new ApiClient.Callback<List<Partida>>() {
            @Override
            public void onSuccess(List<Partida> todas) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                if (todas.isEmpty()) {
                    mostrarEstado("Nenhuma partida registrada ainda.\nJogue uma partida para ela aparecer aqui!", false);
                    return;
                }
                prepararListas(todas);
                carregado = true;
                mostrarLista();
            }

            @Override
            public void onError(String mensagem) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                mostrarEstado("Não foi possível carregar o histórico.\n" + mensagem, true);
            }
        });
    }

    private void prepararListas(List<Partida> todas) {
        List<Partida> porData = new ArrayList<>(todas);
        Collections.sort(porData, (a, b) -> b.getData().compareTo(a.getData()));
        recentes.clear();
        recentes.addAll(porData.subList(0, Math.min(LIMITE, porData.size())));

        List<Partida> porPontos = new ArrayList<>(todas);
        Collections.sort(porPontos, (a, b) -> {
            int c = Integer.compare(b.getPontuacao(), a.getPontuacao());
            return c != 0 ? c : b.getData().compareTo(a.getData());
        });
        melhores.clear();
        melhores.addAll(porPontos.subList(0, Math.min(LIMITE, porPontos.size())));
    }

    private void selecionarAba(boolean top10) {
        mostrandoTop10 = top10;

        btnRecentes.setBackgroundTintList(ColorStateList.valueOf(getColor(top10 ? R.color.fundo2 : R.color.botao)));
        btnRecentes.setTextColor(getColor(top10 ? R.color.letras : R.color.white));
        btnTop10.setBackgroundTintList(ColorStateList.valueOf(getColor(top10 ? R.color.botao : R.color.fundo2)));
        btnTop10.setTextColor(getColor(top10 ? R.color.white : R.color.letras));

        if (carregado) {
            mostrarLista();
        }
    }

    private void mostrarLista() {
        progress.setVisibility(View.GONE);
        painelEstado.setVisibility(View.GONE);
        recycler.setVisibility(View.VISIBLE);
        adapter.setDados(mostrandoTop10 ? melhores : recentes, mostrandoTop10);
        recycler.scrollToPosition(0);
    }

    private void mostrarCarregando() {
        recycler.setVisibility(View.GONE);
        painelEstado.setVisibility(View.GONE);
        progress.setVisibility(View.VISIBLE);
    }

    private void mostrarEstado(String mensagem, boolean permitirNovaTentativa) {
        progress.setVisibility(View.GONE);
        recycler.setVisibility(View.GONE);
        txtEstado.setText(mensagem);
        btnTentar.setVisibility(permitirNovaTentativa ? View.VISIBLE : View.GONE);
        painelEstado.setVisibility(View.VISIBLE);
    }
}
