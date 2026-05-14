package br.com.faculdade.appandroidstudio.sorveteria.model;

public final class Categoria {

    public static final String SORVETE = "Sorvete";
    public static final String MILKSHAKE = "Milkshake";
    public static final String ACAI = "Açaí";
    public static final String BEBIDA = "Bebida";

    private Categoria() {
    }

    public static String[] todas() {
        return new String[]{SORVETE, MILKSHAKE, ACAI, BEBIDA};
    }
}
