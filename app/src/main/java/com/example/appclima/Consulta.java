package com.example.appclima;

public class Consulta {

    private String id;
    private String dataHora;
    private long momento;
    private double latitude;
    private double longitude;
    private String endereco;
    private double temperatura;
    private double sensacaoTermica;
    private String condicao;
    private double velocidadeVento;
    private String observacao;
    private boolean favorita;

    public Consulta() {
    }

    public Consulta(String id, String dataHora, long momento, double latitude,
                    double longitude, String endereco, double temperatura,
                    double sensacaoTermica, String condicao, double velocidadeVento,
                    String observacao, boolean favorita) {
        this.id = id;
        this.dataHora = dataHora;
        this.momento = momento;
        this.latitude = latitude;
        this.longitude = longitude;
        this.endereco = endereco;
        this.temperatura = temperatura;
        this.sensacaoTermica = sensacaoTermica;
        this.condicao = condicao;
        this.velocidadeVento = velocidadeVento;
        this.observacao = observacao;
        this.favorita = favorita;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDataHora() {
        return dataHora;
    }

    public void setDataHora(String dataHora) {
        this.dataHora = dataHora;
    }

    public long getMomento() {
        return momento;
    }

    public void setMomento(long momento) {
        this.momento = momento;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public double getTemperatura() {
        return temperatura;
    }

    public void setTemperatura(double temperatura) {
        this.temperatura = temperatura;
    }

    public double getSensacaoTermica() {
        return sensacaoTermica;
    }

    public void setSensacaoTermica(double sensacaoTermica) {
        this.sensacaoTermica = sensacaoTermica;
    }

    public String getCondicao() {
        return condicao;
    }

    public void setCondicao(String condicao) {
        this.condicao = condicao;
    }

    public double getVelocidadeVento() {
        return velocidadeVento;
    }

    public void setVelocidadeVento(double velocidadeVento) {
        this.velocidadeVento = velocidadeVento;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

    public boolean isFavorita() {
        return favorita;
    }

    public void setFavorita(boolean favorita) {
        this.favorita = favorita;
    }
}
