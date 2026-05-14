package br.com.faculdade.appandroidstudio.sorveteria.model;

public class ItemPedido {

    private String produtoId;
    private String nomeProduto;
    private int quantidade;
    private double precoUnitario;

    public ItemPedido(String produtoId, String nomeProduto, int quantidade, double precoUnitario) {
        this.produtoId = produtoId;
        this.nomeProduto = nomeProduto;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
    }

    public String getProdutoId() {
        return produtoId;
    }

    public String getNomeProduto() {
        return nomeProduto;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public double getPrecoUnitario() {
        return precoUnitario;
    }

    public double subtotal() {
        return precoUnitario * quantidade;
    }
}
