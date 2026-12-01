package com.example.appclima;

public class RespostaClima {

    private double latitude;
    private double longitude;
    private String timezone;
    private ClimaAtual current;

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public String getTimezone() {
        return timezone;
    }

    public ClimaAtual getCurrent() {
        return current;
    }
}
