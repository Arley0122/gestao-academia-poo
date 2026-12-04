package br.edu.ifpb.academia.ui.swing.frames;

import br.edu.ifpb.academia.enums.TipoPlano;
import br.edu.ifpb.academia.model.Plano;
import br.edu.ifpb.academia.service.PlanoService;
import br.edu.ifpb.academia.ui.swing.MainFrame;
import br.edu.ifpb.academia.ui.swing.components.EntityFormDialog;
import br.edu.ifpb.academia.ui.swing.components.GenericTableModel;
import br.edu.ifpb.academia.ui.swing.util.SwingUtils;

import javax.swing.*;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Frame interno para gerenciamento de Planos.
 */
public class PlanosFrame extends JInternalFrame {

    private final MainFrame mainFrame;
    private final PlanoService service;
    private final GenericTableModel<Plano> tableModel;
    private final JTable tabela;

    public PlanosFrame(MainFrame mainFrame) {
        super("Planos", true, true, true, true);
        this.mainFrame = mainFrame;
        this.service = mainFrame.getPlanoService();

        setSize(900, 450);
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // Toolbar
        JToolBar toolbar = new JToolBar();
        toolbar.setFloatable(false);
        JButton btnNovo = new JButton("Novo");
        JButton btnEditar = new JButton("Editar");
        JButton btnExcluir = new JButton("Excluir");
        JButton btnAtualizar = new JButton("Atualizar");
        toolbar.add(btnNovo);
        toolbar.add(btnEditar);
        toolbar.add(btnExcluir);
        toolbar.addSeparator();
        toolbar.add(btnAtualizar);
        toolbar.add(Box.createHorizontalGlue());
        JLabel lblBusca = new JLabel("Buscar: ");
        JTextField txtBusca = new JTextField(20);
        toolbar.add(lblBusca);
        toolbar.add(txtBusca);

        // Tabela
        String[] colunas = {"ID", "Tipo", "Valor", "Duração (dias)", "% Desconto", "Descrição"};
        tableModel = new GenericTableModel<>(colunas,
                Plano::getId,
                p -> p.getTipo().name(),
                p -> SwingUtils.formatarMoeda(p.getValor()),
                Plano::getDuracao,
                Plano::getPercentualDesconto,
                Plano::getDescricao
        );
        tabela = new JTable(tableModel);
        tabela.setRowHeight(25);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(50);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(120);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(100);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(100);
        tabela.getColumnModel().getColumn(4).setPreferredWidth(80);
        tabela.getColumnModel().getColumn(5).setPreferredWidth(250);

        JTableHeader header = tabela.getTableHeader();
        header.setReorderingAllowed(false);

        JScrollPane scroll = SwingUtils.createTableScrollPane(tabela);

        // Ações
        btnNovo.addActionListener(this::novo);
        btnEditar.addActionListener(this::editar);
        btnExcluir.addActionListener(this::excluir);
        btnAtualizar.addActionListener(e -> carregarDados());
        txtBusca.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { filtrar(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { filtrar(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { filtrar(); }
            private void filtrar() {
                String texto = txtBusca.getText().toLowerCase();
                if (texto.isEmpty()) {
                    carregarDados();
                } else {
                    List<Plano> filtrados = service.listar().stream()
                            .filter(p -> p.getTipo().name().toLowerCase().contains(texto)
                                    || p.getDescricao().toLowerCase().contains(texto))
                            .toList();
                    tableModel.setDados(filtrados);
                }
            }
        });

        tabela.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) editar(null);
            }
        });

        add(toolbar, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        carregarDados();
    }

    private void carregarDados() {
        try {
            List<Plano> lista = service.listar();
            tableModel.setDados(lista);
            mainFrame.setStatus("Planos carregados: " + lista.size());
        } catch (Exception e) {
            SwingUtils.showError(this, "Erro ao carregar planos: " + e.getMessage());
        }
    }

    private void novo(ActionEvent e) {
        EntityFormDialog dialog = new EntityFormDialog(SwingUtilities.getWindowAncestor(this), "Novo Plano", true, valores -> {
            try {
                service.criar(
                        (TipoPlano) valores.get("tipo"),
                        (BigDecimal) valores.get("valor"),
                        (Integer) valores.get("duracao"),
                        (BigDecimal) valores.get("percentualDesconto"),
                        (String) valores.get("descricao")
                );
                SwingUtils.showInfo(this, "Plano criado com sucesso!");
                carregarDados();
            } catch (Exception ex) {
                SwingUtils.showError(this, "Erro ao criar plano: " + ex.getMessage());
            }
        });

        dialog.addEnum("Tipo *", "tipo", TipoPlano.class, true)
              .addBigDecimal("Valor *", "valor", true)
              .addInteiro("Duração (dias) *", "duracao", true, 1, 3650)
              .addBigDecimal("% Desconto", "percentualDesconto", false)
              .addTexto("Descrição", "descricao", false);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void editar(ActionEvent e) {
        int row = tabela.getSelectedRow();
        if (row < 0) {
            SwingUtils.showWarning(this, "Selecione um plano para editar.");
            return;
        }
        Plano plano = tableModel.getItem(tabela.convertRowIndexToModel(row));
        if (plano == null) return;

        EntityFormDialog dialog = new EntityFormDialog(SwingUtilities.getWindowAncestor(this), "Editar Plano", true, valores -> {
            try {
                service.atualizar(
                        plano.getId(),
                        (TipoPlano) valores.get("tipo"),
                        (BigDecimal) valores.get("valor"),
                        (Integer) valores.get("duracao"),
                        (BigDecimal) valores.get("percentualDesconto"),
                        (String) valores.get("descricao")
                );
                SwingUtils.showInfo(this, "Plano atualizado com sucesso!");
                carregarDados();
            } catch (Exception ex) {
                SwingUtils.showError(this, "Erro ao atualizar plano: " + ex.getMessage());
            }
        });

        dialog.addEnum("Tipo *", "tipo", TipoPlano.class, true)
              .addBigDecimal("Valor *", "valor", true)
              .addInteiro("Duração (dias) *", "duracao", true, 1, 3650)
              .addBigDecimal("% Desconto", "percentualDesconto", false)
              .addTexto("Descrição", "descricao", false);

        Map<String, Object> dados = new HashMap<>();
        dados.put("tipo", plano.getTipo());
        dados.put("valor", plano.getValor());
        dados.put("duracao", plano.getDuracao());
        dados.put("percentualDesconto", plano.getPercentualDesconto());
        dados.put("descricao", plano.getDescricao());
        dialog.carregarDados(dados);
        dialog.setVisible(true);
    }

    private void excluir(ActionEvent e) {
        int row = tabela.getSelectedRow();
        if (row < 0) {
            SwingUtils.showWarning(this, "Selecione um plano para excluir.");
            return;
        }
        Plano plano = tableModel.getItem(tabela.convertRowIndexToModel(row));
        if (plano == null) return;

        if (SwingUtils.confirm(this,
                "Excluir plano " + plano.getTipo() + " (ID: " + plano.getId() + ")?",
                "Confirmar Exclusão")) {
            try {
                service.excluir(plano.getId());
                SwingUtils.showInfo(this, "Plano excluído com sucesso!");
                carregarDados();
            } catch (Exception ex) {
                SwingUtils.showError(this, "Erro ao excluir plano: " + ex.getMessage());
            }
        }
    }
}
