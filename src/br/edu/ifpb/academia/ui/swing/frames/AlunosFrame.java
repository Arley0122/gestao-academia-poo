package br.edu.ifpb.academia.ui.swing.frames;

import br.edu.ifpb.academia.enums.NivelExperiencia;
import br.edu.ifpb.academia.enums.StatusAluno;
import br.edu.ifpb.academia.model.Aluno;
import br.edu.ifpb.academia.service.AlunoService;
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

/**
 * Frame interno para gerenciamento de Alunos.
 */
public class AlunosFrame extends JInternalFrame {

    private final MainFrame mainFrame;
    private final AlunoService service;
    private final GenericTableModel<Aluno> tableModel;
    private final JTable tabela;

    public AlunosFrame(MainFrame mainFrame) {
        super("Alunos", true, true, true, true);
        this.mainFrame = mainFrame;
        this.service = mainFrame.getAlunoService();

        setSize(900, 500);
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // Toolbar
        JToolBar toolbar = new JToolBar();
        toolbar.setFloatable(false);
        JButton btnNovo = new JButton("Novo");
        JButton btnEditar = new JButton("Editar");
        JButton btnExcluir = new JButton("Excluir");
        JButton btnAtivarInativar = new JButton("Ativar/Inativar");
        JButton btnAtualizar = new JButton("Atualizar");
        toolbar.add(btnNovo);
        toolbar.add(btnEditar);
        toolbar.add(btnExcluir);
        toolbar.addSeparator();
        toolbar.add(btnAtivarInativar);
        toolbar.addSeparator();
        toolbar.add(btnAtualizar);
        toolbar.add(Box.createHorizontalGlue());
        JLabel lblBusca = new JLabel("Buscar: ");
        JTextField txtBusca = new JTextField(20);
        toolbar.add(lblBusca);
        toolbar.add(txtBusca);

        // Tabela
        String[] colunas = {"ID", "Nome", "CPF", "Telefone", "E-mail", "Nascimento", "Peso", "Altura", "Nível", "Freq.", "Status"};
        tableModel = new GenericTableModel<>(colunas,
                Aluno::getId,
                Aluno::getNome,
                Aluno::getCpf,
                Aluno::getTelefone,
                Aluno::getEmail,
                Aluno::getDataNascimento,
                Aluno::getPeso,
                Aluno::getAltura,
                Aluno::getNivelExperiencia,
                Aluno::getFrequenciaSemanal,
                Aluno::getStatus
        );
        tabela = new JTable(tableModel);
        tabela.setRowHeight(25);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(50);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(200);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(120);
        tabela.getColumnModel().getColumn(5).setPreferredWidth(100);
        tabela.getColumnModel().getColumn(6).setPreferredWidth(60);
        tabela.getColumnModel().getColumn(7).setPreferredWidth(60);
        tabela.getColumnModel().getColumn(8).setPreferredWidth(100);
        tabela.getColumnModel().getColumn(9).setPreferredWidth(50);
        tabela.getColumnModel().getColumn(10).setPreferredWidth(80);

        JTableHeader header = tabela.getTableHeader();
        header.setReorderingAllowed(false);

        JScrollPane scroll = SwingUtils.createTableScrollPane(tabela);

        // Ações
        btnNovo.addActionListener(this::novo);
        btnEditar.addActionListener(this::editar);
        btnExcluir.addActionListener(this::excluir);
        btnAtivarInativar.addActionListener(this::ativarInativar);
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
                    List<Aluno> filtrados = service.listar().stream()
                            .filter(a -> a.getNome().toLowerCase().contains(texto)
                                    || a.getCpf().contains(texto)
                                    || a.getEmail().toLowerCase().contains(texto))
                            .toList();
                    tableModel.setDados(filtrados);
                }
            }
        });

        // Duplo clique para editar
        tabela.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editar(null);
                }
            }
        });

        add(toolbar, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        carregarDados();
    }

    private void carregarDados() {
        try {
            List<Aluno> lista = service.listar();
            tableModel.setDados(lista);
            mainFrame.setStatus("Alunos carregados: " + lista.size());
        } catch (Exception e) {
            SwingUtils.showError(this, "Erro ao carregar alunos: " + e.getMessage());
        }
    }

    private void novo(ActionEvent e) {
        EntityFormDialog dialog = new EntityFormDialog(SwingUtilities.getWindowAncestor(this), "Novo Aluno", true, valores -> {
            try {
                service.criar(
                        (String) valores.get("nome"),
                        (String) valores.get("cpf"),
                        (String) valores.get("telefone"),
                        (String) valores.get("email"),
                        (LocalDate) valores.get("dataNascimento"),
                        (BigDecimal) valores.get("peso"),
                        (BigDecimal) valores.get("altura"),
                        (NivelExperiencia) valores.get("nivelExperiencia"),
                        (Integer) valores.get("frequenciaSemanal"),
                        (StatusAluno) valores.get("status")
                );
                SwingUtils.showInfo(this, "Aluno criado com sucesso!");
                carregarDados();
            } catch (Exception ex) {
                SwingUtils.showError(this, "Erro ao criar aluno: " + ex.getMessage());
            }
        });

        construirFormularioAluno(dialog);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void editar(ActionEvent e) {
        int row = tabela.getSelectedRow();
        if (row < 0) {
            SwingUtils.showWarning(this, "Selecione um aluno para editar.");
            return;
        }
        Aluno aluno = tableModel.getItem(tabela.convertRowIndexToModel(row));
        if (aluno == null) return;

        EntityFormDialog dialog = new EntityFormDialog(SwingUtilities.getWindowAncestor(this), "Editar Aluno", true, valores -> {
            try {
                service.atualizar(
                        aluno.getId(),
                        (String) valores.get("nome"),
                        (String) valores.get("cpf"),
                        (String) valores.get("telefone"),
                        (String) valores.get("email"),
                        (LocalDate) valores.get("dataNascimento"),
                        (BigDecimal) valores.get("peso"),
                        (BigDecimal) valores.get("altura"),
                        (NivelExperiencia) valores.get("nivelExperiencia"),
                        (Integer) valores.get("frequenciaSemanal"),
                        (StatusAluno) valores.get("status")
                );
                SwingUtils.showInfo(this, "Aluno atualizado com sucesso!");
                carregarDados();
            } catch (Exception ex) {
                SwingUtils.showError(this, "Erro ao atualizar aluno: " + ex.getMessage());
            }
        });

        construirFormularioAluno(dialog);
        // Preenche com dados atuais
        Map<String, Object> dados = new HashMap<>();
        dados.put("nome", aluno.getNome());
        dados.put("cpf", aluno.getCpf());
        dados.put("telefone", aluno.getTelefone());
        dados.put("email", aluno.getEmail());
        dados.put("dataNascimento", aluno.getDataNascimento());
        dados.put("peso", aluno.getPeso());
        dados.put("altura", aluno.getAltura());
        dados.put("nivelExperiencia", aluno.getNivelExperiencia());
        dados.put("frequenciaSemanal", aluno.getFrequenciaSemanal());
        dados.put("status", aluno.getStatus());
        dialog.carregarDados(dados);
        dialog.setVisible(true);
    }

    private void excluir(ActionEvent e) {
        int row = tabela.getSelectedRow();
        if (row < 0) {
            SwingUtils.showWarning(this, "Selecione um aluno para excluir.");
            return;
        }
        Aluno aluno = tableModel.getItem(tabela.convertRowIndexToModel(row));
        if (aluno == null) return;

        if (SwingUtils.confirm(this,
                "Excluir aluno " + aluno.getNome() + " (ID: " + aluno.getId() + ")?\nEsta ação não pode ser desfeita.",
                "Confirmar Exclusão")) {
            try {
                service.excluir(aluno.getId());
                SwingUtils.showInfo(this, "Aluno excluído com sucesso!");
                carregarDados();
            } catch (Exception ex) {
                SwingUtils.showError(this, "Erro ao excluir aluno: " + ex.getMessage());
            }
        }
    }

    private void ativarInativar(ActionEvent e) {
        int row = tabela.getSelectedRow();
        if (row < 0) {
            SwingUtils.showWarning(this, "Selecione um aluno.");
            return;
        }
        Aluno aluno = tableModel.getItem(tabela.convertRowIndexToModel(row));
        if (aluno == null) return;

        try {
            if (aluno.isAtivo()) {
                service.inativar(aluno);
                SwingUtils.showInfo(this, "Aluno inativado.");
            } else {
                service.ativar(aluno);
                SwingUtils.showInfo(this, "Aluno ativado.");
            }
            carregarDados();
        } catch (Exception ex) {
            SwingUtils.showError(this, "Erro: " + ex.getMessage());
        }
    }

    private void construirFormularioAluno(EntityFormDialog dialog) {
        dialog.addTexto("Nome *", "nome", true)
              .addTexto("CPF *", "cpf", true)
              .addTexto("Telefone *", "telefone", true)
              .addTexto("E-mail *", "email", true)
              .addData("Data Nascimento *", "dataNascimento", true)
              .addBigDecimal("Peso (kg) *", "peso", true)
              .addBigDecimal("Altura (m) *", "altura", true)
              .addEnum("Nível Experiência *", "nivelExperiencia", NivelExperiencia.class, true)
              .addInteiro("Freq. Semanal *", "frequenciaSemanal", true, 3, 6)
              .addEnum("Status", "status", StatusAluno.class, false);
    }
}
