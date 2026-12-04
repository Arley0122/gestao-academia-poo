package br.edu.ifpb.academia.ui.swing.components;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * TableModel genérico para exibir listas de objetos em JTable.
 * Usa funções lambda para extrair valores das colunas.
 *
 * @param <T> Tipo da entidade
 */
public class GenericTableModel<T> extends AbstractTableModel {

    private final List<T> dados = new ArrayList<>();
    private final String[] nomesColunas;
    private final Function<T, Object>[] extratores;

    @SafeVarargs
    public GenericTableModel(String[] nomesColunas, Function<T, Object>... extratores) {
        this.nomesColunas = nomesColunas;
        this.extratores = extratores;
    }

    public void setDados(List<T> novaLista) {
        dados.clear();
        if (novaLista != null) {
            dados.addAll(novaLista);
        }
        fireTableDataChanged();
    }

    public void adicionar(T item) {
        dados.add(item);
        fireTableRowsInserted(dados.size() - 1, dados.size() - 1);
    }

    public void remover(int indice) {
        if (indice >= 0 && indice < dados.size()) {
            dados.remove(indice);
            fireTableRowsDeleted(indice, indice);
        }
    }

    public void atualizar(int indice, T item) {
        if (indice >= 0 && indice < dados.size()) {
            dados.set(indice, item);
            fireTableRowsUpdated(indice, indice);
        }
    }

    public T getItem(int indice) {
        if (indice >= 0 && indice < dados.size()) {
            return dados.get(indice);
        }
        return null;
    }

    public List<T> getTodos() {
        return new ArrayList<>(dados);
    }

    public void limpar() {
        int tamanho = dados.size();
        dados.clear();
        if (tamanho > 0) {
            fireTableRowsDeleted(0, tamanho - 1);
        }
    }

    @Override
    public int getRowCount() {
        return dados.size();
    }

    @Override
    public int getColumnCount() {
        return nomesColunas.length;
    }

    @Override
    public String getColumnName(int column) {
        return nomesColunas[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        T item = dados.get(rowIndex);
        if (columnIndex < extratores.length) {
            return extratores[columnIndex].apply(item);
        }
        return null;
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        if (dados.isEmpty()) {
            return Object.class;
        }
        Object valor = getValueAt(0, columnIndex);
        return valor != null ? valor.getClass() : Object.class;
    }
}
