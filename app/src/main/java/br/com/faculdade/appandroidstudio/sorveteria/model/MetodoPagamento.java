package br.com.faculdade.appandroidstudio.sorveteria.model;

public enum MetodoPagamento {
    DINHEIRO("Dinheiro"),
    CARTAO("Cartão"),
    PIX("PIX");

    private final String rotulo;

    MetodoPagamento(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }
}
