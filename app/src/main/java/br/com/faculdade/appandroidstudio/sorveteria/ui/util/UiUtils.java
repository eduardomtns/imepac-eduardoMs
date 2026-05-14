package br.com.faculdade.appandroidstudio.sorveteria.ui.util;

import java.text.NumberFormat;
import java.util.Locale;

public final class UiUtils {

    private UiUtils() {
    }

    public static String formatMoney(double value) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
        return nf.format(value);
    }
}
