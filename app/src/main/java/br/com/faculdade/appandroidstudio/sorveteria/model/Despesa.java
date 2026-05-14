package br.com.faculdade.appandroidstudio.sorveteria.model;

import java.util.UUID;

public class Despesa {

    private String id;
    private String descricao;
    private double valor;
    private long data;

    public Despesa() {
        this.id = UUID.randomUUID().toString();
        this.data = System.currentTimeMillis();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }

    public long getData() {
        return data;
    }

    public void setData(long data) {
        this.data = data;
    }
}
