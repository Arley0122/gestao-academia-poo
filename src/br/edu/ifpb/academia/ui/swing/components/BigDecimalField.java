package br.edu.ifpb.academia.ui.swing.components;

import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.text.ParseException;
import java.util.Locale;

/**
 * Campo para valores monetários (BigDecimal) com formatação brasileira.
 * Aceita entrada como "199.90" ou "199,90" e formata como "R$ 199,90".
 */
public class BigDecimalField extends JFormattedTextField {

    private static final DecimalFormatSymbols SIMBOLOS_BR = new DecimalFormatSymbols(new Locale("pt", "BR"));
    private static final DecimalFormat FORMATO = new DecimalFormat("#,##0.00", SIMBOLOS_BR);
    private BigDecimal valor;

    public BigDecimalField() {
        super(createFormatter());
        setColumns(10);
        setHorizontalAlignment(JTextField.RIGHT);
        setValue(null);
    }

    private static AbstractFormatter createFormatter() {
        return new AbstractFormatter() {
            @Override
            public Object stringToValue(String text) throws ParseException {
                if (text == null || text.trim().isEmpty()) {
                    return null;
                }
                String limpo = text.replace("R$", "").replace(" ", "").trim();
                // Aceita tanto vírgula quanto ponto como separador decimal
                if (limpo.contains(",") && limpo.contains(".")) {
                    // Tem ambos - assume que o último é o separador decimal
                    int ultVirgula = limpo.lastIndexOf(',');
                    int ultPonto = limpo.lastIndexOf('.');
                    if (ultVirgula > ultPonto) {
                        limpo = limpo.replace(".", "").replace(",", ".");
                    } else {
                        limpo = limpo.replace(",", "");
                    }
                } else if (limpo.contains(",")) {
                    // Só tem vírgula - assume separador decimal
                    limpo = limpo.replace(",", ".");
                } else if (limpo.contains(".")) {
                    // Só tem ponto - pode ser separador de milhares ou decimal
                    // Se tem 3 dígitos após o último ponto, é separador de milhares
                    int ultPonto = limpo.lastIndexOf('.');
                    if (limpo.length() - ultPonto - 1 == 3 && limpo.length() > 4) {
                        limpo = limpo.replace(".", "");
                    } else {
                        // Assume decimal
                    }
                }
                return new BigDecimal(limpo);
            }

            @Override
            public String valueToString(Object value) {
                if (value == null) {
                    return "";
                }
                if (value instanceof BigDecimal) {
                    return FORMATO.format(value);
                }
                if (value instanceof Number) {
                    return FORMATO.format(new BigDecimal(value.toString()));
                }
                return value.toString();
            }
        };
    }

    @Override
    public void setValue(Object value) {
        if (value instanceof BigDecimal) {
            this.valor = (BigDecimal) value;
        } else if (value instanceof Number) {
            this.valor = new BigDecimal(value.toString());
        } else if (value instanceof String) {
            try {
                this.valor = (BigDecimal) getFormatter().stringToValue((String) value);
            } catch (ParseException e) {
                this.valor = null;
            }
        } else {
            this.valor = null;
        }
        super.setValue(this.valor);
    }

    public BigDecimal getBigDecimal() {
        if (valor == null) {
            // Tenta obter do campo
            try {
                Object obj = getValue();
                if (obj instanceof BigDecimal) {
                    valor = (BigDecimal) obj;
                }
            } catch (Exception ignored) {
            }
        }
        return valor;
    }

    public void setBigDecimal(BigDecimal valor) {
        this.valor = valor;
        setValue(valor);
    }

    public boolean isEmpty() {
        return valor == null || valor.signum() == 0;
    }
}
