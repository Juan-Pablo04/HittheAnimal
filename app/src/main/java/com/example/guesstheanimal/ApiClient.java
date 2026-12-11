package com.example.guesstheanimal;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.ConnectException;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class ApiClient {

    private static final String TAG = "GuessApi";

    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(2);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    public interface Callback<T> {
        void onSuccess(T resultado);

        void onError(String mensagem);
    }

    private ApiClient() {
    }

    public static void registrarPartida(Partida partida, Callback<Partida> callback) {
        EXECUTOR.execute(() -> {
            try {
                String corpo = partida.toJson().toString();
                String resposta = requisicao("POST", ApiConfig.PARTIDAS_ENDPOINT, corpo);

                Partida salva = partida;
                if (resposta != null && resposta.trim().startsWith("{")) {
                    salva = Partida.fromJson(new JSONObject(resposta));
                }
                entregarSucesso(callback, salva);
            } catch (Exception e) {
                Log.e(TAG, "POST /partidas falhou", e);
                entregarErro(callback, mensagemDe(e));
            }
        });
    }

    public static void listarPartidas(Callback<List<Partida>> callback) {
        EXECUTOR.execute(() -> {
            try {
                String resposta = requisicao("GET", ApiConfig.PARTIDAS_ENDPOINT, null);
                if (resposta == null || !resposta.trim().startsWith("[")) {
                    throw new IOException("Resposta inesperada do servidor");
                }
                JSONArray array = new JSONArray(resposta);
                List<Partida> lista = new ArrayList<>();
                for (int i = 0; i < array.length(); i++) {
                    lista.add(Partida.fromJson(array.getJSONObject(i)));
                }
                entregarSucesso(callback, lista);
            } catch (Exception e) {
                Log.e(TAG, "GET /partidas falhou", e);
                entregarErro(callback, mensagemDe(e));
            }
        });
    }

    private static String requisicao(String metodo, String endereco, String corpoJson) throws IOException {
        HttpURLConnection conexao = null;
        try {
            conexao = (HttpURLConnection) new URL(endereco).openConnection();
            conexao.setRequestMethod(metodo);
            conexao.setConnectTimeout(ApiConfig.TIMEOUT_MS);
            conexao.setReadTimeout(ApiConfig.TIMEOUT_MS);
            conexao.setRequestProperty("Accept", "application/json");

            Log.d(TAG, "--> " + metodo + " " + endereco);

            if (corpoJson != null) {
                byte[] bytes = corpoJson.getBytes(StandardCharsets.UTF_8);
                conexao.setDoOutput(true);
                conexao.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                conexao.setFixedLengthStreamingMode(bytes.length);
                Log.d(TAG, "--> JSON enviado: " + corpoJson);
                try (OutputStream os = conexao.getOutputStream()) {
                    os.write(bytes);
                }
            }

            int codigo = conexao.getResponseCode();
            boolean sucesso = codigo >= 200 && codigo < 300;
            String resposta = lerTexto(sucesso ? conexao.getInputStream() : conexao.getErrorStream());

            Log.d(TAG, "<-- HTTP " + codigo + " " + metodo + " " + endereco);
            Log.d(TAG, "<-- JSON recebido (" + resposta.length() + " caracteres): " + resposta);

            if (!sucesso) {
                throw new IOException("Servidor respondeu HTTP " + codigo);
            }
            return resposta;
        } finally {
            if (conexao != null) {
                conexao.disconnect();
            }
        }
    }

    private static String lerTexto(InputStream in) throws IOException {
        if (in == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            char[] buffer = new char[2048];
            int lidos;
            while ((lidos = reader.read(buffer)) != -1) {
                sb.append(buffer, 0, lidos);
            }
        }
        return sb.toString();
    }

    private static String mensagemDe(Exception e) {
        if (e instanceof UnknownHostException || e instanceof ConnectException
                || e instanceof SocketTimeoutException) {
            return "Sem conexão com o servidor.";
        }
        return e.getMessage() != null ? e.getMessage() : "Erro desconhecido.";
    }

    private static <T> void entregarSucesso(Callback<T> callback, T resultado) {
        if (callback != null) {
            MAIN.post(() -> callback.onSuccess(resultado));
        }
    }

    private static <T> void entregarErro(Callback<T> callback, String mensagem) {
        if (callback != null) {
            MAIN.post(() -> callback.onError(mensagem));
        }
    }
}
