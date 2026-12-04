package br.edu.ifpb.academia.ui.swing.frames;

import br.edu.ifpb.academia.enums.FormaPagamento;
import br.edu.ifpb.academia.enums.StatusCobranca;
import br.edu.ifpb.academia.model.Cobranca;
import br.edu.ifpb.academia.model.Contrato;
import br.edu.ifpb.academia.service.CobrancaService;
import br.edu.ifpb.academia.service.ContratoService;
import br.edu.ifpb.academia.ui.swing.MainFrame;
import br.edu.ifpb.academia.ui.swing.components.*;
import br.edu.ifpb.academia.ui.swing.util.SwingUtils;

import javax.swing.*;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Frame interno para gerenciamento de Cobranças e Pagamentos.
 */
public class CobrancasFrame extends JInternalFrame {

    private final MainFrame mainFrame;
    private final CobrancaService service;
    private final ContratoService contratoService;
    private final GenericTableModel<Cobranca> tableModel;
    private final JTable tabela;

    public CobrancasFrame(MainFrame mainFrame) {
        super("Cobranças e Pagamentos", true, true, true, true);
        this.mainFrame = mainFrame;
        this.service = mainFrame.getCobrancaService();
        this.contratoService = mainFrame.getContratoService();

        setSize(1000, 500);
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // Toolbar
        JToolBar toolbar = new JToolBar();
        toolbar.setFloatable(false);
        JButton btnNovo = new JButton("Nova Cobrança");
        JButton btnEditar = new JButton("Editar");
        JButton btnPagar = new JButton("Registrar Pagamento");
        JButton btnExcluir = new JButton("Excluir");
        JButton btnAtualizar = new JButton("Atualizar");
        JButton btnNotificacoes = new JButton("Rotina Notificações/Atrasos");
        toolbar.add(btnNovo);
        toolbar.add(btnEditar);
        toolbar.add(btnPagar);
        toolbar.add(btnExcluir);
        toolbar.addSeparator();
        toolbar.add(btnAtualizar);
        toolbar.addSeparator();
        toolbar.add(btnNotificacoes);
        toolbar.add(Box.createHorizontalGlue());
        JLabel lblBusca = new JLabel("Buscar: ");
        JTextField txtBusca = new JTextField(20);
        toolbar.add(lblBusca);
        toolbar.add(txtBusca);

        // Tabela
        String[] colunas = {"ID", "Contrato", "Aluno", "Vencimento", "Valor", "Pagamento", "Forma", "Status"};
        tableModel = new GenericTableModel<>(colunas,
                Cobranca::getId,
                c -> "Contrato #" + c.getContrato().getId(),
                c -> c.getContrato().getAluno().getNome(),
                Cobranca::getDataVencimento,
                c -> SwingUtils.formatarMoeda(c.getValor()),
                Cobranca::getDataPagamento,
                Cobranca::getFormaPagamento,
                Cobranca::getStatus
        );
        tabela = new JTable(tableModel);
        tabela.setRowHeight(25);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(50);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(100);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(200);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(100);
        tabela.getColumnModel().getColumn(4).setPreferredWidth(100);
        tabela.getColumnModel().getColumn(5).setPreferredWidth(100);
        tabela.getColumnModel().getColumn(6).setPreferredWidth(100);
        tabela.getColumnModel().getColumn(7).setPreferredWidth(100);

        // Colorir linhas por status
        tabela.setDefaultRenderer(Object.class, new StatusTableCellRenderer());

        JTableHeader header = tabela.getTableHeader();
        header.setReorderingAllowed(false);

        JScrollPane scroll = SwingUtils.createTableScrollPane(tabela);

        // Ações
        btnNovo.addActionListener(this::novo);
        btnEditar.addActionListener(this::editar);
        btnPagar.addActionListener(this::pagar);
        btnExcluir.addActionListener(this::excluir);
        btnAtualizar.addActionListener(e -> carregarDados());
        btnNotificacoes.addActionListener(this::executarNotificacoes);
        txtBusca.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { filtrar(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { filtrar(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { filtrar(); }
            private void filtrar() {
                String texto = txtBusca.getText().toLowerCase();
                if (texto.isEmpty()) {
                    carregarDados();
                } else {
                    List<Cobranca> filtrados = service.listar().stream()
                            .filter(c -> c.getContrato().getAluno().getNome().toLowerCase().contains(texto)
                                    || String.valueOf(c.getId()).contains(texto)
                                    || c.getStatus().name().toLowerCase().contains(texto))
                            .toList();
                    tableModel.setDados(filtrados);
                }
            }
        });

        tabela.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) pagar(null);
            }
        });

        add(toolbar, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        carregarDados();
    }

    private void carregarDados() {
        try {
            List<Cobranca> lista = service.listar();
            tableModel.setDados(lista);
            mainFrame.setStatus("Cobranças carregadas: " + lista.size());
        } catch (Exception e) {
            SwingUtils.showError(this, "Erro ao carregar cobranças: " + e.getMessage());
        }
    }

    private void novo(ActionEvent e) {
        List<Contrato> contratos = contratoService.listar().stream()
                .filter(Contrato::isAtivo)
                .collect(Collectors.toList());

        if (contratos.isEmpty()) {
            SwingUtils.showWarning(this, "Não há contratos ativos para gerar cobrança.");
            return;
        }

        EntityFormDialog dialog = new EntityFormDialog(SwingUtilities.getWindowAncestor(this), "Nova Cobrança", true, valores -> {
            try {
                service.criar(
                        ((Contrato) valores.get("contrato")).getId(),
                        (LocalDate) valores.get("dataVencimento"),
                        (LocalDate) valores.get("dataPagamento"),
                        (FormaPagamento) valores.get("formaPagamento"),
                        (StatusCobranca) valores.get("status")
                );
                SwingUtils.showInfo(this, "Cobrança criada com sucesso!");
                carregarDados();
            } catch (Exception ex) {
                SwingUtils.showError(this, "Erro ao criar cobrança: " + ex.getMessage());
            }
        });

        dialog.addBusca("Contrato *", "contrato", contratos,
                c -> "Contrato #" + ((Contrato) c).getId() + " - " + ((Contrato) c).getAluno().getNome()
                        + " (" + ((Contrato) c).getPlano().getTipo().name() + ")", true)
              .addData("Vencimento *", "dataVencimento", true)
              .addData("Pagamento", "dataPagamento", false)
              .addEnum("Forma Pagamento", "formaPagamento", FormaPagamento.class, false)
              .addEnum("Status", "status", StatusCobranca.class, false);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void editar(ActionEvent e) {
        int row = tabela.getSelectedRow();
        if (row < 0) {
            SwingUtils.showWarning(this, "Selecione uma cobrança para editar.");
            return;
        }
        Cobranca cobranca = tableModel.getItem(tabela.convertRowIndexToModel(row));
        if (cobranca == null) return;

        if (cobranca.isPaga()) {
            SwingUtils.showWarning(this, "Não é possível editar uma cobrança já paga.");
            return;
        }

        List<Contrato> contratos = contratoService.listar();

        EntityFormDialog dialog = new EntityFormDialog(SwingUtilities.getWindowAncestor(this), "Editar Cobrança", true, valores -> {
            try {
                service.atualizar(
                        cobranca.getId(),
                        ((Contrato) valores.get("contrato")).getId(),
                        (LocalDate) valores.get("dataVencimento"),
                        (LocalDate) valores.get("dataPagamento"),
                        (FormaPagamento) valores.get("formaPagamento"),
                        (StatusCobranca) valores.get("status")
                );
                SwingUtils.showInfo(this, "Cobrança atualizada com sucesso!");
                carregarDados();
            } catch (Exception ex) {
                SwingUtils.showError(this, "Erro ao atualizar cobrança: " + ex.getMessage());
            }
        });

        dialog.addBusca("Contrato *", "contrato", contratos,
                c -> "Contrato #" + ((Contrato) c).getId() + " - " + ((Contrato) c).getAluno().getNome(), true)
              .addData("Vencimento *", "dataVencimento", true)
              .addData("Pagamento", "dataPagamento", false)
              .addEnum("Forma Pagamento", "formaPagamento", FormaPagamento.class, false)
              .addEnum("Status", "status", StatusCobranca.class, false);

        Map<String, Object> dados = new HashMap<>();
        dados.put("contrato", cobranca.getContrato());
        dados.put("dataVencimento", cobranca.getDataVencimento());
        dados.put("dataPagamento", cobranca.getDataPagamento());
        dados.put("formaPagamento", cobranca.getFormaPagamento());
        dados.put("status", cobranca.getStatus());
        dialog.carregarDados(dados);
        dialog.setVisible(true);
    }

    private void pagar(ActionEvent e) {
        int row = tabela.getSelectedRow();
        if (row < 0) {
            SwingUtils.showWarning(this, "Selecione uma cobrança para registrar pagamento.");
            return;
        }
        Cobranca cobranca = tableModel.getItem(tabela.convertRowIndexToModel(row));
        if (cobranca == null) return;

        if (cobranca.isPaga()) {
            SwingUtils.showWarning(this, "Esta cobrança já foi paga.");
            return;
        }

        // Dialog simples para pagamento
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Registrar Pagamento", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(400, 220);
        dialog.setLocationRelativeTo(this);

        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblInfo = new JLabel("Cobrança #" + cobranca.getId() + " - " + cobranca.getContrato().getAluno().getNome());
        lblInfo.setFont(lblInfo.getFont().deriveFont(Font.BOLD, 12f));
        gbc.gridwidth = 2;
        painel.add(lblInfo, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        painel.add(new JLabel("Data Pagamento *"), gbc);
        gbc.gridx = 1;
        DatePickerField campoData = new DatePickerField();
        campoData.setData(LocalDate.now());
        painel.add(campoData, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        painel.add(new JLabel("Forma Pagamento *"), gbc);
        gbc.gridx = 1;
        EnumComboBox<FormaPagamento> comboForma = new EnumComboBox<>(FormaPagamento.class, false);
        painel.add(comboForma, gbc);

        gbc.gridy = 3;
        gbc.gridwidth = 2;
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnConfirmar = new JButton("Confirmar");
        JButton btnCancelar = new JButton("Cancelar");
        btnConfirmar.addActionListener(ev -> {
            try {
                service.pagar(cobranca.getId(), campoData.getData(), comboForma.getSelectedEnum());
                SwingUtils.showInfo(this, "Pagamento registrado com sucesso!");
                dialog.dispose();
                carregarDados();
            } catch (Exception ex) {
                SwingUtils.showError(this, "Erro ao registrar pagamento: " + ex.getMessage());
            }
        });
        btnCancelar.addActionListener(ev -> dialog.dispose());
        botoes.add(btnConfirmar);
        botoes.add(btnCancelar);
        painel.add(botoes, gbc);

        dialog.add(painel, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    private void excluir(ActionEvent e) {
        int row = tabela.getSelectedRow();
        if (row < 0) {
            SwingUtils.showWarning(this, "Selecione uma cobrança para excluir.");
            return;
        }
        Cobranca cobranca = tableModel.getItem(tabela.convertRowIndexToModel(row));
        if (cobranca == null) return;

        if (SwingUtils.confirm(this,
                "Excluir cobrança #" + cobranca.getId() + "?\nEsta ação não pode ser desfeita.",
                "Confirmar Exclusão")) {
            try {
                service.excluir(cobranca.getId());
                SwingUtils.showInfo(this, "Cobrança excluída com sucesso!");
                carregarDados();
            } catch (Exception ex) {
                SwingUtils.showError(this, "Erro ao excluir cobrança: " + ex.getMessage());
            }
        }
    }

    private void executarNotificacoes(ActionEvent e) {
        try {
            service.notificacoesAutomaticas();
            SwingUtils.showInfo(this, "Rotina de notificações e atualização de atrasos executada com sucesso!");
            carregarDados();
        } catch (Exception ex) {
            SwingUtils.showError(this, "Erro ao executar rotina: " + ex.getMessage());
        }
    }

    /**
     * Renderer que colore as linhas conforme o status da cobrança.
     */
    private static class StatusTableCellRenderer extends javax.swing.table.DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            if (!isSelected) {
                // Pega o status da última coluna
                Object statusObj = table.getValueAt(row, table.getColumnCount() - 1);
                if (statusObj instanceof StatusCobranca) {
                    StatusCobranca status = (StatusCobranca) statusObj;
                    switch (status) {
                        case PAGO -> c.setBackground(new Color(0xC8E6C9)); // Verde claro
                        case ATRASADO -> c.setBackground(new Color(0xFFCDD2)); // Vermelho claro
                        case PENDENTE -> c.setBackground(new Color(0xFFF9C4)); // Amarelo claro
                        default -> c.setBackground(Color.WHITE);
                    }
                } else {
                    c.setBackground(Color.WHITE);
                }
            } else {
                c.setBackground(table.getSelectionBackground());
            }
            return c;
        }
    }
}
