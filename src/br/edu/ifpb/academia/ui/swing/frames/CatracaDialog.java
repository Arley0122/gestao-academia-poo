package br.edu.ifpb.academia.ui.swing.frames;

import br.edu.ifpb.academia.model.ResultadoAcesso;
import br.edu.ifpb.academia.service.AcessoService;
import br.edu.ifpb.academia.ui.swing.MainFrame;
import br.edu.ifpb.academia.ui.swing.util.SwingUtils;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

/**
 * Dialog para verificação de acesso na catraca.
 */
public class CatracaDialog extends JDialog {

    private final MainFrame mainFrame;
    private final AcessoService service;
    private final JTextField txtAlunoId;
    private final JLabel lblResultado;
    private final JLabel lblMotivo;
    private final JPanel painelResultado;

    public CatracaDialog(MainFrame mainFrame) {
        super(mainFrame, "Verificar Acesso - Catraca", Dialog.ModalityType.APPLICATION_MODAL);
        this.mainFrame = mainFrame;
        this.service = mainFrame.getAcessoService();

        // Tamanho maior para garantir que tudo caiba na primeira exibição
        setSize(600, 380);
        setMinimumSize(new Dimension(550, 350));
        setLocationRelativeTo(mainFrame);
        setLayout(new BorderLayout(10, 10));
        getRootPane().setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Painel superior - Entrada
        JPanel painelEntrada = new JPanel(new BorderLayout(10, 10));
        painelEntrada.setBorder(BorderFactory.createTitledBorder("Identificação do Aluno"));

        JLabel lblId = new JLabel("ID do Aluno:");
        lblId.setFont(lblId.getFont().deriveFont(Font.BOLD, 14f));
        txtAlunoId = new JTextField(10);
        txtAlunoId.setFont(txtAlunoId.getFont().deriveFont(18f));
        txtAlunoId.setHorizontalAlignment(JTextField.CENTER);
        txtAlunoId.addActionListener(this::verificarAcesso);
        // Tamanho mínimo para o campo não encolher demais
        txtAlunoId.setMinimumSize(new Dimension(150, 35));
        txtAlunoId.setPreferredSize(new Dimension(180, 35));

        JButton btnVerificar = new JButton("VERIFICAR ACESSO");
        btnVerificar.setFont(btnVerificar.getFont().deriveFont(Font.BOLD, 16f));
        btnVerificar.setBackground(new Color(0x1976D2));
        btnVerificar.setForeground(Color.WHITE);
        btnVerificar.setFocusPainted(false);
        btnVerificar.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btnVerificar.addActionListener(this::verificarAcesso);
        // Tamanho mínimo para o botão não ser cortado
        btnVerificar.setMinimumSize(new Dimension(200, 50));
        btnVerificar.setPreferredSize(new Dimension(220, 50));

        // Painel de entrada usando GridBagLayout para controle preciso
        JPanel painelInput = new JPanel(new GridBagLayout());
        painelInput.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.CENTER;

        // Label - coluna 0
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        painelInput.add(lblId, gbc);

        // Campo ID - coluna 1 (expande horizontalmente)
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        painelInput.add(txtAlunoId, gbc);

        // Botão - coluna 2 (tamanho fixo/não expande)
        gbc.gridx = 2;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        painelInput.add(btnVerificar, gbc);

        painelEntrada.add(painelInput, BorderLayout.CENTER);

        // Painel central - Resultado
        painelResultado = new JPanel(new BorderLayout(10, 10));
        painelResultado.setBorder(BorderFactory.createTitledBorder("Resultado"));
        painelResultado.setPreferredSize(new Dimension(550, 200));
        painelResultado.setMinimumSize(new Dimension(500, 180));

        lblResultado = new JLabel("Aguardando verificação...", SwingConstants.CENTER);
        lblResultado.setFont(lblResultado.getFont().deriveFont(Font.BOLD, 24f));
        lblResultado.setForeground(Color.GRAY);

        lblMotivo = new JLabel("", SwingConstants.CENTER);
        lblMotivo.setFont(lblMotivo.getFont().deriveFont(14f));
        lblMotivo.setForeground(Color.DARK_GRAY);

        painelResultado.add(lblResultado, BorderLayout.CENTER);
        painelResultado.add(lblMotivo, BorderLayout.SOUTH);

        // Painel inferior - Botões
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        JButton btnLimpar = new JButton("Limpar");
        btnLimpar.setPreferredSize(new Dimension(120, 40));
        btnLimpar.setMinimumSize(new Dimension(120, 40));
        btnLimpar.addActionListener(e -> limpar());
        JButton btnFechar = new JButton("Fechar");
        btnFechar.setPreferredSize(new Dimension(120, 40));
        btnFechar.setMinimumSize(new Dimension(120, 40));
        btnFechar.addActionListener(e -> dispose());
        painelBotoes.add(btnLimpar);
        painelBotoes.add(btnFechar);

        // Atalhos de teclado
        getRootPane().registerKeyboardAction(e -> verificarAcesso(null),
                KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

        add(painelEntrada, BorderLayout.NORTH);
        add(painelResultado, BorderLayout.CENTER);
        add(painelBotoes, BorderLayout.SOUTH);

        // Foco no campo ID ao abrir
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent e) {
                txtAlunoId.requestFocusInWindow();
            }
        });
    }

    private void verificarAcesso(ActionEvent e) {
        String texto = txtAlunoId.getText().trim();
        if (texto.isEmpty()) {
            SwingUtils.showWarning(this, "Digite o ID do aluno.");
            txtAlunoId.requestFocusInWindow();
            return;
        }

        try {
            long alunoId = Long.parseLong(texto);
            ResultadoAcesso resultado = service.verificar(alunoId);
            exibirResultado(resultado);
        } catch (NumberFormatException ex) {
            SwingUtils.showError(this, "ID inválido. Digite apenas números.");
        } catch (Exception ex) {
            SwingUtils.showError(this, "Erro ao verificar acesso: " + ex.getMessage());
            exibirErro(ex.getMessage());
        }
    }

    private void exibirResultado(ResultadoAcesso resultado) {
        if (resultado.liberado()) {
            lblResultado.setText("✓ ACESSO LIBERADO");
            lblResultado.setForeground(new Color(0x2E7D32)); // Verde escuro
            painelResultado.setBackground(new Color(0xE8F5E9));
            painelResultado.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createTitledBorder("Resultado"),
                    BorderFactory.createLineBorder(new Color(0x2E7D32), 3)
            ));
        } else {
            lblResultado.setText("✗ ACESSO NEGADO");
            lblResultado.setForeground(new Color(0xC62828)); // Vermelho escuro
            painelResultado.setBackground(new Color(0xFDE0E0));
            painelResultado.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createTitledBorder("Resultado"),
                    BorderFactory.createLineBorder(new Color(0xC62828), 3)
            ));
        }
        lblMotivo.setText(resultado.motivo());
        lblMotivo.setForeground(Color.DARK_GRAY);

        // Repaint para atualizar cores
        painelResultado.revalidate();
        painelResultado.repaint();
    }

    private void exibirErro(String msg) {
        lblResultado.setText("⚠ ERRO");
        lblResultado.setForeground(new Color(0xF57F17)); // Laranja
        lblMotivo.setText(msg);
        painelResultado.setBackground(new Color(0xFFF8E1));
        painelResultado.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Resultado"),
                BorderFactory.createLineBorder(new Color(0xF57F17), 3)
        ));
        painelResultado.revalidate();
        painelResultado.repaint();
    }

    private void limpar() {
        txtAlunoId.setText("");
        lblResultado.setText("Aguardando verificação...");
        lblResultado.setForeground(Color.GRAY);
        lblMotivo.setText("");
        painelResultado.setBackground(null);
        painelResultado.setBorder(BorderFactory.createTitledBorder("Resultado"));
        painelResultado.revalidate();
        painelResultado.repaint();
        txtAlunoId.requestFocusInWindow();
    }
}
