package br.edu.ifpb.academia.ui.swing.frames;

import br.edu.ifpb.academia.enums.StatusTreinoAtivo;
import br.edu.ifpb.academia.model.Aluno;
import br.edu.ifpb.academia.model.TreinoAtivo;
import br.edu.ifpb.academia.service.AlunoService;
import br.edu.ifpb.academia.service.TreinoAtivoService;
import br.edu.ifpb.academia.ui.swing.MainFrame;
import br.edu.ifpb.academia.ui.swing.components.GenericTableModel;
import br.edu.ifpb.academia.ui.swing.util.SwingUtils;

import javax.swing.*;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Frame interno para consulta de Treinos Ativos e Histórico.
 */
public class TreinosAtivosFrame extends JInternalFrame {

    private final MainFrame mainFrame;
    private final TreinoAtivoService service;
    private final AlunoService alunoService;
    private final GenericTableModel<TreinoAtivo> tableModel;
    private final JTable tabela;
    private JComboBox<Aluno> comboAlunoFiltro;
    private JTextField txtBusca;

    public TreinosAtivosFrame(MainFrame mainFrame) {
        super("Treinos Ativos e Histórico", true, true, true, true);
        this.mainFrame = mainFrame;
        this.service = mainFrame.getTreinoAtivoService();
        this.alunoService = mainFrame.getAlunoService();

        setSize(1000, 500);
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // Toolbar
        JToolBar toolbar = new JToolBar();
        toolbar.setFloatable(false);
        JButton btnAtualizar = new JButton("Atualizar");
        JButton btnSincronizar = new JButton("Sincronizar Aluno");
        toolbar.add(btnAtualizar);
        toolbar.add(btnSincronizar);
        toolbar.addSeparator();
        toolbar.add(Box.createHorizontalGlue());
        JLabel lblFiltro = new JLabel("Filtrar por Aluno: ");
        comboAlunoFiltro = new JComboBox<>();
        comboAlunoFiltro.addItem(null); // "Todos"
        comboAlunoFiltro.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                if (value == null) value = "Todos os alunos";
                else if (value instanceof Aluno) value = ((Aluno) value).getNome() + " (" + ((Aluno) value).getCpf() + ")";
                return super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            }
        });
        toolbar.add(lblFiltro);
        toolbar.add(comboAlunoFiltro);
        JLabel lblBusca = new JLabel("Buscar: ");
        txtBusca = new JTextField(20);
        toolbar.add(lblBusca);
        toolbar.add(txtBusca);

        // Carrega alunos no combo
        carregarAlunosCombo(comboAlunoFiltro);

        // Tabela
        String[] colunas = {"ID", "Aluno", "Programa", "Início", "Fim", "Status"};
        tableModel = new GenericTableModel<>(colunas,
                TreinoAtivo::getId,
                t -> t.getAluno().getNome(),
                t -> t.getProgramaTreino().getNivelExperiencia().name()
                        + " - " + t.getProgramaTreino().getTipoEstrutural().name(),
                TreinoAtivo::getDataInicio,
                TreinoAtivo::getDataFim,
                TreinoAtivo::getStatus
        );
        tabela = new JTable(tableModel);
        tabela.setRowHeight(25);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(50);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(200);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(250);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(100);
        tabela.getColumnModel().getColumn(4).setPreferredWidth(100);
        tabela.getColumnModel().getColumn(5).setPreferredWidth(100);

        JTableHeader header = tabela.getTableHeader();
        header.setReorderingAllowed(false);

        JScrollPane scroll = SwingUtils.createTableScrollPane(tabela);

        // Ações
        btnAtualizar.addActionListener(e -> carregarDados());
        btnSincronizar.addActionListener(this::sincronizarAluno);
        comboAlunoFiltro.addActionListener(e -> carregarDados());
        txtBusca.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { filtrar(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { filtrar(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { filtrar(); }
            private void filtrar() {
                String texto = txtBusca.getText().toLowerCase();
                Aluno alunoSel = (Aluno) comboAlunoFiltro.getSelectedItem();
                List<TreinoAtivo> base = (alunoSel != null)
                        ? service.listarPorAluno(alunoSel.getId())
                        : service.listar();
                if (texto.isEmpty()) {
                    tableModel.setDados(base);
                } else {
                    List<TreinoAtivo> filtrados = base.stream()
                            .filter(t -> t.getAluno().getNome().toLowerCase().contains(texto)
                                    || t.getProgramaTreino().getNivelExperiencia().name().toLowerCase().contains(texto)
                                    || t.getStatus().name().toLowerCase().contains(texto))
                            .toList();
                    tableModel.setDados(filtrados);
                }
            }
        });

        add(toolbar, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        carregarDados();
    }

    private void carregarAlunosCombo(JComboBox<Aluno> combo) {
        try {
            List<Aluno> alunos = alunoService.listar();
            for (Aluno a : alunos) {
                combo.addItem(a);
            }
        } catch (Exception e) {
            SwingUtils.showError(this, "Erro ao carregar alunos: " + e.getMessage());
        }
    }

    private void carregarDados() {
        try {
            Aluno alunoSel = (Aluno) comboAlunoFiltro.getSelectedItem();
            List<TreinoAtivo> lista = (alunoSel != null)
                    ? service.listarPorAluno(alunoSel.getId())
                    : service.listar();
            tableModel.setDados(lista);
            mainFrame.setStatus("Treinos ativos carregados: " + lista.size());
        } catch (Exception e) {
            SwingUtils.showError(this, "Erro ao carregar treinos ativos: " + e.getMessage());
        }
    }

    private void sincronizarAluno(ActionEvent e) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Sincronizar Treino de Aluno", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(400, 180);
        dialog.setLocationRelativeTo(this);

        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        painel.add(new JLabel("Selecione o Aluno:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        JComboBox<Aluno> combo = new JComboBox<>();
        carregarAlunosCombo(combo);
        painel.add(combo, gbc);

        gbc.gridy = 1;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnOk = new JButton("Sincronizar");
        JButton btnCancelar = new JButton("Cancelar");
        btnOk.addActionListener(ev -> {
            Aluno aluno = (Aluno) combo.getSelectedItem();
            if (aluno == null) {
                SwingUtils.showWarning(dialog, "Selecione um aluno.");
                return;
            }
            try {
                service.sincronizar(aluno);
                SwingUtils.showInfo(this, "Treino sincronizado para " + aluno.getNome() + "!");
                dialog.dispose();
                carregarDados();
            } catch (Exception ex) {
                SwingUtils.showError(this, "Erro ao sincronizar: " + ex.getMessage());
            }
        });
        btnCancelar.addActionListener(ev -> dialog.dispose());
        botoes.add(btnOk);
        botoes.add(btnCancelar);
        painel.add(botoes, gbc);

        dialog.add(painel, BorderLayout.CENTER);
        dialog.setVisible(true);
    }
}
