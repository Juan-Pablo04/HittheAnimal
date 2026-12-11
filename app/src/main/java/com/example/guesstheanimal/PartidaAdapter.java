package com.example.guesstheanimal;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class PartidaAdapter extends RecyclerView.Adapter<PartidaAdapter.ViewHolder> {

    private static final String[] MEDALHAS = {"", "🥇", "🥈", "🥉"};

    private final List<Partida> itens = new ArrayList<>();

    private int[] destaques = new int[0];

    private boolean mostrarPosicao;

    public void setDados(List<Partida> novos, boolean mostrarPosicao) {
        itens.clear();
        itens.addAll(novos);
        this.mostrarPosicao = mostrarPosicao;
        calcularDestaques();
        notifyDataSetChanged();
    }

    private void calcularDestaques() {
        destaques = new int[itens.size()];

        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < itens.size(); i++) {
            indices.add(i);
        }

        Collections.sort(indices, (a, b) ->
                Integer.compare(itens.get(b).getPontuacao(), itens.get(a).getPontuacao()));

        for (int posicao = 0; posicao < Math.min(3, indices.size()); posicao++) {
            int indice = indices.get(posicao);
            if (itens.get(indice).getPontuacao() > 0) {
                destaques[indice] = posicao + 1;
            }
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_partida, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Partida partida = itens.get(position);
        int destaque = destaques[position];

        holder.txtJogador.setText(partida.getJogador());
        holder.txtPontuacao.setText(partida.getPontuacao() + " pts");

        String data = partida.getDataFormatada();
        if (partida.isNovoRecorde()) {
            data += "  •  novo recorde";
        }
        holder.txtData.setText(data);

        switch (destaque) {
            case 1:
                holder.itemView.setBackgroundResource(R.drawable.bg_item_ouro);
                break;
            case 2:
                holder.itemView.setBackgroundResource(R.drawable.bg_item_prata);
                break;
            case 3:
                holder.itemView.setBackgroundResource(R.drawable.bg_item_bronze);
                break;
            default:
                holder.itemView.setBackgroundResource(R.drawable.bg_item);
                break;
        }

        if (destaque > 0) {
            holder.txtPosicao.setText(MEDALHAS[destaque]);
        } else {
            holder.txtPosicao.setText(mostrarPosicao ? String.valueOf(position + 1) : "•");
        }
    }

    @Override
    public int getItemCount() {
        return itens.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView txtPosicao;
        final TextView txtJogador;
        final TextView txtData;
        final TextView txtPontuacao;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtPosicao = itemView.findViewById(R.id.txtPosicao);
            txtJogador = itemView.findViewById(R.id.txtJogador);
            txtData = itemView.findViewById(R.id.txtData);
            txtPontuacao = itemView.findViewById(R.id.txtPontuacao);
        }
    }
}
