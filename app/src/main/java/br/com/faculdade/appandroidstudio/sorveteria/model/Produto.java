package br.com.faculdade.appandroidstudio.sorveteria.model;

import java.util.UUID;

public class Produto {

    private String id;
    private String nome;
    private double preco;
    private String categoria;
    private int estoque;
    private String imagemUri;

    public Produto() {
        this.id = UUID.randomUUID().toString();
    }

    public Produto(String id, String nome, double preco, String categoria, int estoque, String imagemUri) {
        this.id = id;
        this.nome = nome;
        this.preco = preco;
        this.categoria = categoria;
        this.estoque = estoque;
        this.imagemUri = imagemUri;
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

    public double getPreco() {
        return preco;
    }

    public void setPreco(double preco) {
        this.preco = preco;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public int getEstoque() {
        return estoque;
    }

    public void setEstoque(int estoque) {
        this.estoque = estoque;
    }

    public String getImagemUri() {
        return imagemUri;
    }

    public void setImagemUri(String imagemUri) {
        this.imagemUri = imagemUri;
    }
}
