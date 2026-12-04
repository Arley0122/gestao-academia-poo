package br.edu.ifpb.academia.ui.swing.util;

import javax.swing.*;
import java.awt.*;

/**
 * Utilitários para interface Swing.
 */
public class SwingUtils {

    private SwingUtils() {}

    /**
     * Exibe mensagem de erro.
     */
    public static void showError(Component parent, String mensagem) {
        JOptionPane.showMessageDialog(parent, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Exibe mensagem de informação.
     */
    public static void showInfo(Component parent, String mensagem) {
        JOptionPane.showMessageDialog(parent, mensagem, "Informação", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Exibe mensagem de aviso.
     */
    public static void showWarning(Component parent, String mensagem) {
        JOptionPane.showMessageDialog(parent, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    /**
     * Pergunta de confirmação (Sim/Não).
     */
    public static boolean confirm(Component parent, String mensagem, String titulo) {
        int result = JOptionPane.showConfirmDialog(parent, mensagem, titulo,
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return result == JOptionPane.YES_OPTION;
    }

    /**
     * Centraliza uma janela na tela ou relativa a um componente pai.
     */
    public static void centralizar(Window window, Component parent) {
        window.pack();
        if (parent != null) {
            window.setLocationRelativeTo(parent);
        } else {
            window.setLocationRelativeTo(null);
        }
    }

    /**
     * Configura Look and Feel do sistema (tema nativo).
     */
    public static void configurarLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Ignora - usa o padrão
        }
    }

    /**
     * Cria um JScrollPane configurado para tabelas.
     */
    public static JScrollPane createTableScrollPane(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        return scroll;
    }

    /**
     * Formata valor monetário para exibição (R$ 1.234,56).
     */
    public static String formatarMoeda(java.math.BigDecimal valor) {
        if (valor == null) return "R$ 0,00";
        java.text.NumberFormat fmt = java.text.NumberFormat.getCurrencyInstance(new java.util.Locale("pt", "BR"));
        return fmt.format(valor);
    }

    /**
     * Formata data para exibição (dd/MM/yyyy).
     */
    public static String formatarData(java.time.LocalDate data) {
        if (data == null) return "";
        return data.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    /**
     * Executa uma tarefa em background e atualiza UI no final (SwingWorker simplificado).
     */
    public static <T> void executarAsync(Component parent, String mensagemCarregando,
                                          java.util.concurrent.Callable<T> tarefa,
                                          java.util.function.Consumer<T> onSuccess,
                                          java.util.function.Consumer<Exception> onError) {
        Window owner = SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, "Aguarde", Dialog.ModalityType.APPLICATION_MODAL);
        JLabel label = new JLabel(mensagemCarregando, SwingConstants.CENTER);
        label.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        dialog.add(label);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);

        SwingWorker<T, Void> worker = new SwingWorker<>() {
            @Override
            protected T doInBackground() throws Exception {
                return tarefa.call();
            }

            @Override
            protected void done() {
                dialog.dispose();
                try {
                    T resultado = get();
                    onSuccess.accept(resultado);
                } catch (Exception ex) {
                    onError.accept(ex);
                }
            }
        };

        worker.execute();
        dialog.setVisible(true);
    }
}
