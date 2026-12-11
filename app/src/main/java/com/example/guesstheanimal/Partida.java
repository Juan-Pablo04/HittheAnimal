package com.example.guesstheanimal;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;


public class Partida {

    private static final String FORMATO_API = "yyyy-MM-dd'T'HH:mm:ss'Z'";
    private final String jogador;
    private final String data;
    private final int pontuacao;
    private final int duracao;
    private final boolean novoRecorde;

    public Partida(String jogador, String data, int pontuacao, int duracao, boolean novoRecorde) {
        this.jogador = jogador;
        this.data = data;
        this.pontuacao = pontuacao;
        this.duracao = duracao;
        this.novoRecorde = novoRecorde;
    }

    public String getJogador() {
        return jogador;
    }

    public String getData() {
        return data;
    }

    public int getPontuacao() {
        return pontuacao;
    }

    public int getDuracao() {
        return duracao;
    }

    public boolean isNovoRecorde() {
        return novoRecorde;
    }

    public static String agora() {
        return new SimpleDateFormat(FORMATO_API, Locale.US).format(new Date());
    }

    public JSONObject toJson() throws JSONException {
        JSONObject o = new JSONObject();
        o.put("jogador", jogador);
        o.put("data", data);
        o.put("pontuacao", pontuacao);
        o.put("duracao", duracao);
        o.put("novoRecorde", novoRecorde);
        return o;
    }

    public static Partida fromJson(JSONObject o) {
        return new Partida(
                o.optString("jogador", "Anônimo"),
                o.optString("data", ""),
                o.optInt("pontuacao", 0),
                o.optInt("duracao", 0),
                o.optBoolean("novoRecorde", false));
    }

    public String getDataFormatada() {
        if (data == null || data.isEmpty()) {
            return "—";
        }
        try {
            String base = data.length() >= 19 ? data.substring(0, 19) : data;
            Date d = new SimpleDateFormat(FORMATO_API, Locale.US).parse(base);
            return new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("pt-BR")).format(d);
        } catch (Exception e) {
            return data;
        }
    }
}
