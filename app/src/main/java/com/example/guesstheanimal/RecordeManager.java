package com.example.guesstheanimal;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class RecordeManager {

    private static final String PREFS_NAME = "GamePrefs";
    private static final String KEY_MAIOR = "maior_pontuacao";
    private static final String KEY_RANKING = "ranking_top5";
    private static final int MAX_RECORDES = 5;

    public static class Recorde {
        public final String nome;
        public final int pontos;

        public Recorde(String nome, int pontos) {
            this.nome = nome;
            this.pontos = pontos;
        }
    }

    private final SharedPreferences prefs;

    public RecordeManager(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public int getMelhorPontuacao() {
        return prefs.getInt(KEY_MAIOR, 0);
    }

    public List<Recorde> getRanking() {
        List<Recorde> lista = new ArrayList<>();
        String json = prefs.getString(KEY_RANKING, "[]");
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject o = array.getJSONObject(i);
                lista.add(new Recorde(o.getString("nome"), o.getInt("pontos")));
            }
        } catch (JSONException e) {

        }
        return lista;
    }

    public boolean adicionar(String nome, int pontos) {
        if (pontos <= 0) {
            return false;
        }

        SharedPreferences.Editor editor = prefs.edit();

        if (pontos > getMelhorPontuacao()) {
            editor.putInt(KEY_MAIOR, pontos);
        }

        List<Recorde> lista = getRanking();
        boolean entrou = false;
        if (lista.size() < MAX_RECORDES || pontos > lista.get(lista.size() - 1).pontos) {
            int pos = 0;
            while (pos < lista.size() && lista.get(pos).pontos >= pontos) {
                pos++;
            }
            lista.add(pos, new Recorde(nome, pontos));
            while (lista.size() > MAX_RECORDES) {
                lista.remove(lista.size() - 1);
            }
            editor.putString(KEY_RANKING, paraJson(lista));
            entrou = true;
        }

        editor.apply();
        return entrou;
    }

    private String paraJson(List<Recorde> lista) {
        JSONArray array = new JSONArray();
        try {
            for (Recorde r : lista) {
                JSONObject o = new JSONObject();
                o.put("nome", r.nome);
                o.put("pontos", r.pontos);
                array.put(o);
            }
        } catch (JSONException e) {
            return "[]";
        }
        return array.toString();
    }
}
