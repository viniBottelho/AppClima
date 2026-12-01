package com.example.appclima;

public class ClimaAtual {

    private String time;
    private double temperature_2m;
    private double apparent_temperature;
    private int weather_code;
    private double wind_speed_10m;

    public String getTime() {
        return time;
    }

    public double getTemperatura() {
        return temperature_2m;
    }

    public double getSensacaoTermica() {
        return apparent_temperature;
    }

    public int getCodigoTempo() {
        return weather_code;
    }

    public double getVelocidadeVento() {
        return wind_speed_10m;
    }

    // Converte o formato da data, basicamente deixa ela formatada para que seja mais facil de ler
    public String getDataHoraFormatada() {
        if (time == null || !time.contains("T")) {
            return "-";
        }

        String data = time.split("T")[0];
        String hora = time.split("T")[1];
        String[] partes = data.split("-");

        return partes[2] + "/" + partes[1] + "/" + partes[0] + " " + hora;
    }

    // traduz o weather_code (tabela WMO da documentação da Open-Meteo)
    public String getCondicao() {
        switch (weather_code) {
            case 0:
                return "Céu limpo";
            case 1:
                return "Predominantemente limpo";
            case 2:
                return "Parcialmente nublado";
            case 3:
                return "Nublado";
            case 45:
            case 48:
                return "Nevoeiro";
            case 51:
            case 53:
            case 55:
                return "Garoa";
            case 56:
            case 57:
                return "Garoa congelante";
            case 61:
                return "Chuva fraca";
            case 63:
                return "Chuva moderada";
            case 65:
                return "Chuva forte";
            case 66:
            case 67:
                return "Chuva congelante";
            case 71:
            case 73:
            case 75:
                return "Neve";
            case 77:
                return "Grãos de neve";
            case 80:
                return "Pancadas de chuva fracas";
            case 81:
                return "Pancadas de chuva moderadas";
            case 82:
                return "Pancadas de chuva fortes";
            case 85:
            case 86:
                return "Pancadas de neve";
            case 95:
                return "Trovoada";
            case 96:
            case 99:
                return "Trovoada com granizo";
            default:
                return "Condição desconhecida";
        }
    }
}
