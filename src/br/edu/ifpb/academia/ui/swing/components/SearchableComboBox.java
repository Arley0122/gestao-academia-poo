package br.edu.ifpb.academia.ui.swing.components;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicComboBoxRenderer;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * ComboBox com filtro de texto (busca incremental).
 * Útil para listas longas como Alunos, Unidades, Planos.
 *
 * @param <T> Tipo do item
 */
public class SearchableComboBox<T> extends JComboBox<T> {

    private final List<T> todosItens = new ArrayList<>();
    private final Function<T, String> extratorTexto;
    private final JTextField campoBusca;
    private final DefaultComboBoxModel<T> modeloFiltrado;

    public SearchableComboBox(Function<T, String> extratorTexto) {
        this.extratorTexto = extratorTexto;
        this.modeloFiltrado = new DefaultComboBoxModel<>();
        setModel(modeloFiltrado);
        setEditable(true);
        setRenderer(new ItemRenderer());

        // Configura o campo de busca do combo editável
        campoBusca = (JTextField) getEditor().getEditorComponent();
        campoBusca.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { filtrar(); }
            @Override
            public void removeUpdate(DocumentEvent e) { filtrar(); }
            @Override
            public void changedUpdate(DocumentEvent e) { filtrar(); }
        });

        // Mostra popup ao ganhar foco
        addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (getItemCount() > 0) {
                    setPopupVisible(true);
                }
            }
        });
    }

    public void setItens(List<T> itens) {
        todosItens.clear();
        if (itens != null) {
            todosItens.addAll(itens);
        }
        filtrar();
    }

    public void adicionarItem(T item) {
        todosItens.add(item);
        filtrar();
    }

    public void removerItem(T item) {
        todosItens.remove(item);
        filtrar();
    }

    private void filtrar() {
        String texto = campoBusca.getText().toLowerCase().trim();
        modeloFiltrado.removeAllElements();

        if (texto.isEmpty()) {
            for (T item : todosItens) {
                modeloFiltrado.addElement(item);
            }
        } else {
            for (T item : todosItens) {
                String textoItem = extratorTexto.apply(item);
                if (textoItem != null && textoItem.toLowerCase().contains(texto)) {
                    modeloFiltrado.addElement(item);
                }
            }
        }

        // Mantém o texto digitado
        if (isEditable()) {
            campoBusca.setText(texto);
            campoBusca.setCaretPosition(texto.length());
        }

        if (modeloFiltrado.getSize() > 0) {
            setPopupVisible(true);
        }
    }

    @Override
    public void setSelectedItem(Object anObject) {
        // Evita loop infinito ao selecionar via código
        if (anObject != null && !anObject.equals(getSelectedItem())) {
            super.setSelectedItem(anObject);
            if (isEditable() && anObject != null) {
                campoBusca.setText(extratorTexto.apply((T) anObject));
            }
        }
    }

    public T getSelectedItemTyped() {
        return (T) getSelectedItem();
    }

    private class ItemRenderer extends BasicComboBoxRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value != null) {
                setText(extratorTexto.apply((T) value));
            }
            return this;
        }
    }
}
