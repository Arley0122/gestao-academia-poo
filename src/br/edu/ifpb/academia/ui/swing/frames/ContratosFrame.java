package br.edu.ifpb.academia.ui.swing.frames;

import br.edu.ifpb.academia.enums.StatusContrato;
import br.edu.ifpb.academia.model.Aluno;
import br.edu.ifpb.academia.model.Contrato;
import br.edu.ifpb.academia.model.Plano;
import br.edu.ifpb.academia.model.Unidade;
import br.edu.ifpb.academia.service.AlunoService;
import br.edu.ifpb.academia.service.ContratoService;
import br.edu.ifpb.academia.service.PlanoService;
import br.edu.ifpb.academia.service.UnidadeService;
import br.edu.ifpb.academia.ui.swing.MainFrame;
import br.edu.ifpb.academia.ui.swing.components.EntityFormDialog;
import br.edu.ifpb.academia.ui.swing.components.GenericTableModel;
import br.edu.ifpb.academia.ui.swing.util.SwingUtils;

import javax.swing.*;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Frame interno para gerenciamento de Contratos.
 */
public class ContratosFrame extends JInternalFrame {

    private final MainFrame mainFrame;
    private final ContratoService service;
    private final AlunoService alunoService;
    private final UnidadeService unidadeService;
    private final PlanoService planoService;
    private final GenericTableModel<Contrato> tableModel;
    private final JTable tabela;

    public ContratosFrame(MainFrame mainFrame) {
        super("Contratos", true, true, true, true);
        this.mainFrame = mainFrame;
        this.service = mainFrame.getContratoService();
        this.alunoService = mainFrame.getAlunoService();
        this.unidadeService = mainFrame.getUnidadeService();
        this.planoService = mainFrame.getPlanoService();

        setSize(1000, 500);
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // Toolbar
        JToolBar toolbar = new JToolBar();
        toolbar.setFloatable(false);
        JButton btnNovo = new JButton("Novo");
        JButton btnEditar = new JButton("Editar");
        JButton btnCancelar = new JButton("Cancelar");
        JButton btnExcluir = new JButton("Excluir");
        JButton btnAtualizar = new JButton("Atualizar");
        toolbar.add(btnNovo);
        toolbar.add(btnEditar);
        toolbar.add(btnCancelar);
        toolbar.add(btnExcluir);
        toolbar.addSeparator();
        toolbar.add(btnAtualizar);
        toolbar.add(Box.createHorizontalGlue());
        JLabel lblBusca = new JLabel("Buscar: ");
        JTextField txtBusca = new JTextField(20);
        toolbar.add(lblBusca);
        toolbar.add(txtBusca);

        // Tabela
        String[] colunas = {"ID", "Aluno", "Unidade", "Plano", "Início", "Término", "Status"};
        tableModel = new GenericTableModel<>(colunas,
                Contrato::getId,
                c -> c.getAluno().getNome(),
                c -> c.getUnidade().getNome(),
                c -> c.getPlano().getTipo().name(),
                Contrato::getDataInicio,
                Contrato::getDataTermino,
                Contrato::getStatus
        );
        tabela = new JTable(tableModel);
        tabela.setRowHeight(25);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(50);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(200);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(150);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(120);
        tabela.getColumnModel().getColumn(4).setPreferredWidth(100);
        tabela.getColumnModel().getColumn(5).setPreferredWidth(100);
        tabela.getColumnModel().getColumn(6).setPreferredWidth(100);

        JTableHeader header = tabela.getTableHeader();
        header.setReorderingAllowed(false);

        JScrollPane scroll = SwingUtils.createTableScrollPane(tabela);

        // Ações
        btnNovo.addActionListener(this::novo);
        btnEditar.addActionListener(this::editar);
        btnCancelar.addActionListener(this::cancelar);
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
                    List<Contrato> filtrados = service.listar().stream()
                            .filter(c -> c.getAluno().getNome().toLowerCase().contains(texto)
                                    || c.getUnidade().getNome().toLowerCase().contains(texto)
                                    || c.getPlano().getTipo().name().toLowerCase().contains(texto))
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
            List<Contrato> lista = service.listar();
            tableModel.setDados(lista);
            mainFrame.setStatus("Contratos carregados: " + lista.size());
        } catch (Exception e) {
            SwingUtils.showError(this, "Erro ao carregar contratos: " + e.getMessage());
        }
    }

    private void novo(ActionEvent e) {
        List<Aluno> alunos = alunoService.listar();
        List<Unidade> unidades = unidadeService.listar();
        List<Plano> planos = planoService.listar();

        if (alunos.isEmpty() || unidades.isEmpty() || planos.isEmpty()) {
            SwingUtils.showWarning(this, "Cadastre ao menos um Aluno, uma Unidade e um Plano antes de criar contratos.");
            return;
        }

        EntityFormDialog dialog = new EntityFormDialog(SwingUtilities.getWindowAncestor(this), "Novo Contrato", true, valores -> {
            try {
                service.criar(
                        ((Aluno) valores.get("aluno")).getId(),
                        ((Unidade) valores.get("unidade")).getId(),
                        ((Plano) valores.get("plano")).getId(),
                        (LocalDate) valores.get("dataInicio"),
                        (StatusContrato) valores.get("status")
                );
                SwingUtils.showInfo(this, "Contrato criado com sucesso!");
                carregarDados();
            } catch (Exception ex) {
                SwingUtils.showError(this, "Erro ao criar contrato: " + ex.getMessage());
            }
        });

        construirFormularioContrato(dialog, alunos, unidades, planos);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void editar(ActionEvent e) {
        int row = tabela.getSelectedRow();
        if (row < 0) {
            SwingUtils.showWarning(this, "Selecione um contrato para editar.");
            return;
        }
        Contrato contrato = tableModel.getItem(tabela.convertRowIndexToModel(row));
        if (contrato == null) return;

        List<Aluno> alunos = alunoService.listar();
        List<Unidade> unidades = unidadeService.listar();
        List<Plano> planos = planoService.listar();

        EntityFormDialog dialog = new EntityFormDialog(SwingUtilities.getWindowAncestor(this), "Editar Contrato", true, valores -> {
            try {
                service.atualizar(
                        contrato.getId(),
                        ((Aluno) valores.get("aluno")).getId(),
                        ((Unidade) valores.get("unidade")).getId(),
                        ((Plano) valores.get("plano")).getId(),
                        (LocalDate) valores.get("dataInicio"),
                        (StatusContrato) valores.get("status")
                );
                SwingUtils.showInfo(this, "Contrato atualizado com sucesso!");
                carregarDados();
            } catch (Exception ex) {
                SwingUtils.showError(this, "Erro ao atualizar contrato: " + ex.getMessage());
            }
        });

        construirFormularioContrato(dialog, alunos, unidades, planos);

        Map<String, Object> dados = new HashMap<>();
        dados.put("aluno", contrato.getAluno());
        dados.put("unidade", contrato.getUnidade());
        dados.put("plano", contrato.getPlano());
        dados.put("dataInicio", contrato.getDataInicio());
        dados.put("status", contrato.getStatus());
        dialog.carregarDados(dados);
        dialog.setVisible(true);
    }

    private void cancelar(ActionEvent e) {
        int row = tabela.getSelectedRow();
        if (row < 0) {
            SwingUtils.showWarning(this, "Selecione um contrato para cancelar.");
            return;
        }
        Contrato contrato = tableModel.getItem(tabela.convertRowIndexToModel(row));
        if (contrato == null) return;

        if (!contrato.isAtivo()) {
            SwingUtils.showWarning(this, "Este contrato já está cancelado.");
            return;
        }

        if (SwingUtils.confirm(this,
                "Cancelar contrato do aluno " + contrato.getAluno().getNome() + "?\nO aluno será inativado.",
                "Confirmar Cancelamento")) {
            try {
                service.cancelar(contrato.getId());
                SwingUtils.showInfo(this, "Contrato cancelado com sucesso!");
                carregarDados();
            } catch (Exception ex) {
                SwingUtils.showError(this, "Erro ao cancelar contrato: " + ex.getMessage());
            }
        }
    }

    private void excluir(ActionEvent e) {
        int row = tabela.getSelectedRow();
        if (row < 0) {
            SwingUtils.showWarning(this, "Selecione um contrato para excluir.");
            return;
        }
        Contrato contrato = tableModel.getItem(tabela.convertRowIndexToModel(row));
        if (contrato == null) return;

        if (SwingUtils.confirm(this,
                "Excluir contrato " + contrato.getId() + " do aluno " + contrato.getAluno().getNome() + "?\nEsta ação não pode ser desfeita.",
                "Confirmar Exclusão")) {
            try {
                service.excluir(contrato.getId());
                SwingUtils.showInfo(this, "Contrato excluído com sucesso!");
                carregarDados();
            } catch (Exception ex) {
                SwingUtils.showError(this, "Erro ao excluir contrato: " + ex.getMessage());
            }
        }
    }

    private void construirFormularioContrato(EntityFormDialog dialog,
                                              List<Aluno> alunos, List<Unidade> unidades, List<Plano> planos) {
        dialog.addBusca("Aluno *", "aluno", alunos,
                a -> ((Aluno) a).getNome() + " (" + ((Aluno) a).getCpf() + ")", true)
              .addBusca("Unidade *", "unidade", unidades,
                u -> ((Unidade) u).getNome(), true)
              .addBusca("Plano *", "plano", planos,
                p -> ((Plano) p).getTipo().name() + " - " + SwingUtils.formatarMoeda(((Plano) p).getValor()), true)
              .addData("Data Início *", "dataInicio", true)
              .addEnum("Status", "status", StatusContrato.class, false);
    }
}
