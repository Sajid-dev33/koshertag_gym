package cl.duoc.gestion.controlador;

import java.text.NumberFormat;
import java.util.Locale;

public class ClienteControlador {

    public class FormatoMoneda {

        private static final NumberFormat FORMATO_CLP =
                NumberFormat.getCurrencyInstance(Locale.of("es", "CL"));

        public static String formatearCLP(double monto) {
            FORMATO_CLP.setMaximumFractionDigits(0);
            FORMATO_CLP.setMinimumFractionDigits(0);
            return FORMATO_CLP.format(Math.round(monto));
        }
    }








}
