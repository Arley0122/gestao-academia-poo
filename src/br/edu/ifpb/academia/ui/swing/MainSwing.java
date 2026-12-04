package br.edu.ifpb.academia.ui.swing;

import br.edu.ifpb.academia.config.SistemaAcademiaContexto;

import javax.swing.*;

/**
 * Ponto de entrada para a interface Swing do Sistema de Gestão de Academia.
 * Execute com: java -cp "POO/out" br.edu.ifpb.academia.ui.swing.MainSwing
 */
public class MainSwing {

    public static void main(String[] args) {
        // Configura Look and Feel do sistema operacional
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Ignora - usa o padrão
        }

        // Inicia na Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                SistemaAcademiaContexto ctx = new SistemaAcademiaContexto();
                MainFrame frame = new MainFrame(ctx);
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null,
                        "Erro ao iniciar a aplicação: " + e.getMessage(),
                        "Erro Fatal", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
