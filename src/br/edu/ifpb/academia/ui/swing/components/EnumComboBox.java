package br.edu.ifpb.academia.ui.swing.components;

import javax.swing.*;
import java.util.Arrays;

/**
 * JComboBox pré-preenchido com os valores de um enum.
 */
public class EnumComboBox<E extends Enum<E>> extends JComboBox<E> {

    public EnumComboBox(Class<E> enumClass) {
        this(enumClass, true);
    }

    public EnumComboBox(Class<E> enumClass, boolean incluirNulo) {
        super(buildArray(enumClass, incluirNulo));
        setRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                                   boolean isSelected, boolean cellHasFocus) {
                if (value == null) {
                    value = "(Selecione)";
                } else if (value instanceof Enum) {
                    value = ((Enum<?>) value).name();
                }
                return super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            }
        });
    }

    @SuppressWarnings("unchecked")
    private static <E extends Enum<E>> E[] buildArray(Class<E> enumClass, boolean incluirNulo) {
        E[] valores = enumClass.getEnumConstants();
        if (incluirNulo) {
            E[] comNulo = Arrays.copyOf(valores, valores.length + 1);
            comNulo[valores.length] = null;
            return comNulo;
        }
        return valores;
    }

    public E getSelectedEnum() {
        return (E) getSelectedItem();
    }

    public void setSelectedEnum(E valor) {
        setSelectedItem(valor);
    }
}
