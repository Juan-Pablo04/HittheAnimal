package com.example.guesstheanimal;


public final class ApiConfig {

    private ApiConfig() {
    }

    public static final String BASE_URL = "http://10.0.2.2:3000";
    public static final String PARTIDAS_ENDPOINT = BASE_URL + "/partidas";

    public static final int TIMEOUT_MS = 8000;
}
