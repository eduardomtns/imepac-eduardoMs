package br.com.faculdade.appandroidstudio.sorveteria.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Cliente {

    private String id;
    private String nome;
    private String telefone;
    private final List<String> pedidoIds = new ArrayList<>();

    public Cliente() {
        this.id = UUID.randomUUID().toString();
    }

    public Cliente(String id, String nome, String telefone) {
        this.id = id;
        this.nome = nome;
        this.telefone = telefone;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public List<String> getPedidoIds() {
        return pedidoIds;
    }
}
