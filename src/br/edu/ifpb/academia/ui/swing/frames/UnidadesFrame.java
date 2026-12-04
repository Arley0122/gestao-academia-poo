package br.edu.ifpb.academia.ui.swing.frames;

import br.edu.ifpb.academia.model.Unidade;
import br.edu.ifpb.academia.service.UnidadeService;
import br.edu.ifpb.academia.ui.swing.MainFrame;
import br.edu.ifpb.academia.ui.swing.components.EntityFormDialog;
import br.edu.ifpb.academia.ui.swing.components.GenericTableModel;
import br.edu.ifpb.academia.ui.swing.util.SwingUtils;

import javax.swing.*;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Frame interno para gerenciamento de Unidades.
 */
public class UnidadesFrame extends JInternalFrame {

    private final MainFrame mainFrame;
    private final UnidadeService service;
    private final GenericTableModel<Unidade> tableModel;
    private final JTable tabela;

    public UnidadesFrame(MainFrame mainFrame) {
        super("Unidades", true, true, true, true);
        this.mainFrame = mainFrame;
        this.service = mainFrame.getUnidadeService();

        setSize(800, 450);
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
        String[] colunas = {"ID", "Nome", "Endereço", "CNPJ", "Telefone"};
        tableModel = new GenericTableModel<>(colunas,
                Unidade::getId,
                Unidade::getNome,
                Unidade::getEndereco,
                Unidade::getCnpj,
                Unidade::getTelefone
        );
        tabela = new JTable(tableModel);
        tabela.setRowHeight(25);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(50);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(200);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(250);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(150);
        tabela.getColumnModel().getColumn(4).setPreferredWidth(120);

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
                    List<Unidade> filtrados = service.listar().stream()
                            .filter(u -> u.getNome().toLowerCase().contains(texto)
                                    || u.getCnpj().contains(texto)
                                    || u.getEndereco().toLowerCase().contains(texto))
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
            List<Unidade> lista = service.listar();
            tableModel.setDados(lista);
            mainFrame.setStatus("Unidades carregadas: " + lista.size());
        } catch (Exception e) {
            SwingUtils.showError(this, "Erro ao carregar unidades: " + e.getMessage());
        }
    }

    private void novo(ActionEvent e) {
        EntityFormDialog dialog = new EntityFormDialog(SwingUtilities.getWindowAncestor(this), "Nova Unidade", true, valores -> {
            try {
                service.criar(
                        (String) valores.get("nome"),
                        (String) valores.get("endereco"),
                        (String) valores.get("cnpj"),
                        (String) valores.get("telefone")
                );
                SwingUtils.showInfo(this, "Unidade criada com sucesso!");
                carregarDados();
            } catch (Exception ex) {
                SwingUtils.showError(this, "Erro ao criar unidade: " + ex.getMessage());
            }
        });

        dialog.addTexto("Nome *", "nome", true)
              .addTexto("Endereço *", "endereco", true)
              .addTexto("CNPJ *", "cnpj", true)
              .addTexto("Telefone *", "telefone", true);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void editar(ActionEvent e) {
        int row = tabela.getSelectedRow();
        if (row < 0) {
            SwingUtils.showWarning(this, "Selecione uma unidade para editar.");
            return;
        }
        Unidade unidade = tableModel.getItem(tabela.convertRowIndexToModel(row));
        if (unidade == null) return;

        EntityFormDialog dialog = new EntityFormDialog(SwingUtilities.getWindowAncestor(this), "Editar Unidade", true, valores -> {
            try {
                service.atualizar(
                        unidade.getId(),
                        (String) valores.get("nome"),
                        (String) valores.get("endereco"),
                        (String) valores.get("cnpj"),
                        (String) valores.get("telefone")
                );
                SwingUtils.showInfo(this, "Unidade atualizada com sucesso!");
                carregarDados();
            } catch (Exception ex) {
                SwingUtils.showError(this, "Erro ao atualizar unidade: " + ex.getMessage());
            }
        });

        dialog.addTexto("Nome *", "nome", true)
              .addTexto("Endereço *", "endereco", true)
              .addTexto("CNPJ *", "cnpj", true)
              .addTexto("Telefone *", "telefone", true);

        Map<String, Object> dados = new HashMap<>();
        dados.put("nome", unidade.getNome());
        dados.put("endereco", unidade.getEndereco());
        dados.put("cnpj", unidade.getCnpj());
        dados.put("telefone", unidade.getTelefone());
        dialog.carregarDados(dados);
        dialog.setVisible(true);
    }

    private void excluir(ActionEvent e) {
        int row = tabela.getSelectedRow();
        if (row < 0) {
            SwingUtils.showWarning(this, "Selecione uma unidade para excluir.");
            return;
        }
        Unidade unidade = tableModel.getItem(tabela.convertRowIndexToModel(row));
        if (unidade == null) return;

        if (SwingUtils.confirm(this,
                "Excluir unidade " + unidade.getNome() + " (ID: " + unidade.getId() + ")?",
                "Confirmar Exclusão")) {
            try {
                service.excluir(unidade.getId());
                SwingUtils.showInfo(this, "Unidade excluída com sucesso!");
                carregarDados();
            } catch (Exception ex) {
                SwingUtils.showError(this, "Erro ao excluir unidade: " + ex.getMessage());
            }
        }
    }
}
