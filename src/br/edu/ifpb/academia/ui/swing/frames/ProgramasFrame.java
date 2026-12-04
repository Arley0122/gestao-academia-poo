package br.edu.ifpb.academia.ui.swing.frames;

import br.edu.ifpb.academia.enums.NivelExperiencia;
import br.edu.ifpb.academia.enums.TipoEstrutural;
import br.edu.ifpb.academia.model.DiaTreino;
import br.edu.ifpb.academia.model.DiaTreinoExercicio;
import br.edu.ifpb.academia.model.Exercicio;
import br.edu.ifpb.academia.model.ProgramaTreino;
import br.edu.ifpb.academia.service.DiaTreinoExercicioService;
import br.edu.ifpb.academia.service.DiaTreinoService;
import br.edu.ifpb.academia.service.ExercicioService;
import br.edu.ifpb.academia.service.ProgramaTreinoService;
import br.edu.ifpb.academia.ui.swing.MainFrame;
import br.edu.ifpb.academia.ui.swing.components.*;
import br.edu.ifpb.academia.ui.swing.util.SwingUtils;

import javax.swing.*;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Frame interno para gerenciamento de Programas, Dias e Exercícios (abas).
 */
public class ProgramasFrame extends JInternalFrame {

    private final MainFrame mainFrame;
    private final ProgramaTreinoService programaService;
    private final DiaTreinoService diaService;
    private final ExercicioService exercicioService;
    private final DiaTreinoExercicioService diaExercicioService;

    private GenericTableModel<ProgramaTreino> tableModelProgramas;
    private JTable tabelaProgramas;
    private GenericTableModel<DiaTreino> tableModelDias;
    private JTable tabelaDias;
    private GenericTableModel<Exercicio> tableModelExercicios;
    private JTable tabelaExercicios;
    private GenericTableModel<DiaTreinoExercicio> tableModelDiaExercicios;
    private JTable tabelaDiaExercicios;

    private ProgramaTreino programaSelecionado;
    private DiaTreino diaSelecionado;

    public ProgramasFrame(MainFrame mainFrame) {
        super("Programas, Dias e Exercícios", true, true, true, true);
        this.mainFrame = mainFrame;
        this.programaService = mainFrame.getProgramaTreinoService();
        this.diaService = mainFrame.getDiaTreinoService();
        this.exercicioService = mainFrame.getExercicioService();
        this.diaExercicioService = mainFrame.getDiaTreinoExercicioService();

        setSize(1100, 600);
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // Abas
        JTabbedPane abas = new JTabbedPane();

        // Aba 1: Programas
        abas.addTab("Programas de Treino", criarAbaProgramas());

        // Aba 2: Dias de Treino
        abas.addTab("Dias de Treino", criarAbaDias());

        // Aba 3: Exercícios
        abas.addTab("Exercícios", criarAbaExercicios());

        // Aba 4: Exercícios do Dia (vínculos)
        abas.addTab("Exercícios do Dia", criarAbaDiaExercicios());

        add(abas, BorderLayout.CENTER);

        carregarProgramas();
        carregarExercicios();
    }

    private JPanel criarAbaProgramas() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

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

        String[] colunas = {"ID", "Nível", "Freq. Semanal", "Tipo Estrutural", "Descrição"};
        tableModelProgramas = new GenericTableModel<>(colunas,
                ProgramaTreino::getId,
                p -> p.getNivelExperiencia().name(),
                ProgramaTreino::getFrequenciaSemanal,
                p -> p.getTipoEstrutural().name(),
                ProgramaTreino::getDescricao
        );
        tabelaProgramas = new JTable(tableModelProgramas);
        tabelaProgramas.setRowHeight(25);
        tabelaProgramas.getColumnModel().getColumn(0).setPreferredWidth(50);
        tabelaProgramas.getColumnModel().getColumn(1).setPreferredWidth(100);
        tabelaProgramas.getColumnModel().getColumn(2).setPreferredWidth(80);
        tabelaProgramas.getColumnModel().getColumn(3).setPreferredWidth(150);
        tabelaProgramas.getColumnModel().getColumn(4).setPreferredWidth(300);

        JScrollPane scroll = SwingUtils.createTableScrollPane(tabelaProgramas);

        btnNovo.addActionListener(this::novoPrograma);
        btnEditar.addActionListener(this::editarPrograma);
        btnExcluir.addActionListener(this::excluirPrograma);
        btnAtualizar.addActionListener(e -> carregarProgramas());
        txtBusca.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { filtrarProgramas(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { filtrarProgramas(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { filtrarProgramas(); }
            private void filtrarProgramas() {
                String texto = txtBusca.getText().toLowerCase();
                if (texto.isEmpty()) carregarProgramas();
                else {
                    List<ProgramaTreino> filtrados = programaService.listar().stream()
                            .filter(p -> p.getNivelExperiencia().name().toLowerCase().contains(texto)
                                    || p.getTipoEstrutural().name().toLowerCase().contains(texto)
                                    || p.getDescricao().toLowerCase().contains(texto))
                            .toList();
                    tableModelProgramas.setDados(filtrados);
                }
            }
        });

        tabelaProgramas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tabelaProgramas.getSelectedRow();
                if (row >= 0) {
                    programaSelecionado = tableModelProgramas.getItem(tabelaProgramas.convertRowIndexToModel(row));
                    carregarDiasDoPrograma();
                }
            }
        });

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private JPanel criarAbaDias() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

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

        String[] colunas = {"ID", "Programa", "Nome do Dia", "Ordem"};
        tableModelDias = new GenericTableModel<>(colunas,
                DiaTreino::getId,
                d -> d.getProgramaTreino() != null ? d.getProgramaTreino().getId().toString() : "",
                DiaTreino::getNomeDia,
                DiaTreino::getOrdem
        );
        tabelaDias = new JTable(tableModelDias);
        tabelaDias.setRowHeight(25);
        tabelaDias.getColumnModel().getColumn(0).setPreferredWidth(50);
        tabelaDias.getColumnModel().getColumn(1).setPreferredWidth(80);
        tabelaDias.getColumnModel().getColumn(2).setPreferredWidth(200);
        tabelaDias.getColumnModel().getColumn(3).setPreferredWidth(60);

        JScrollPane scroll = SwingUtils.createTableScrollPane(tabelaDias);

        btnNovo.addActionListener(this::novoDia);
        btnEditar.addActionListener(this::editarDia);
        btnExcluir.addActionListener(this::excluirDia);
        btnAtualizar.addActionListener(e -> carregarDiasDoPrograma());
        txtBusca.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { filtrarDias(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { filtrarDias(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { filtrarDias(); }
            private void filtrarDias() {
                String texto = txtBusca.getText().toLowerCase();
                if (texto.isEmpty()) carregarDiasDoPrograma();
                else {
                    List<DiaTreino> filtrados = diaService.listar().stream()
                            .filter(d -> d.getNomeDia().toLowerCase().contains(texto))
                            .toList();
                    tableModelDias.setDados(filtrados);
                }
            }
        });

        tabelaDias.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tabelaDias.getSelectedRow();
                if (row >= 0) {
                    diaSelecionado = tableModelDias.getItem(tabelaDias.convertRowIndexToModel(row));
                    carregarExerciciosDoDia();
                }
            }
        });

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private JPanel criarAbaExercicios() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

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

        String[] colunas = {"ID", "Nome", "Musculatura Alvo"};
        tableModelExercicios = new GenericTableModel<>(colunas,
                Exercicio::getId,
                Exercicio::getNome,
                Exercicio::getMusculaturaAlvo
        );
        tabelaExercicios = new JTable(tableModelExercicios);
        tabelaExercicios.setRowHeight(25);
        tabelaExercicios.getColumnModel().getColumn(0).setPreferredWidth(50);
        tabelaExercicios.getColumnModel().getColumn(1).setPreferredWidth(250);
        tabelaExercicios.getColumnModel().getColumn(2).setPreferredWidth(200);

        JScrollPane scroll = SwingUtils.createTableScrollPane(tabelaExercicios);

        btnNovo.addActionListener(this::novoExercicio);
        btnEditar.addActionListener(this::editarExercicio);
        btnExcluir.addActionListener(this::excluirExercicio);
        btnAtualizar.addActionListener(e -> carregarExercicios());
        txtBusca.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { filtrarExercicios(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { filtrarExercicios(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { filtrarExercicios(); }
            private void filtrarExercicios() {
                String texto = txtBusca.getText().toLowerCase();
                if (texto.isEmpty()) carregarExercicios();
                else {
                    List<Exercicio> filtrados = exercicioService.listar().stream()
                            .filter(ex -> ex.getNome().toLowerCase().contains(texto)
                                    || ex.getMusculaturaAlvo().toLowerCase().contains(texto))
                            .toList();
                    tableModelExercicios.setDados(filtrados);
                }
            }
        });

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private JPanel criarAbaDiaExercicios() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        JToolBar toolbar = new JToolBar();
        toolbar.setFloatable(false);
        JButton btnNovo = new JButton("Vincular Exercício");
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

        String[] colunas = {"ID", "Dia Treino", "Exercício", "Séries", "Repetições", "Ordem"};
        tableModelDiaExercicios = new GenericTableModel<>(colunas,
                DiaTreinoExercicio::getId,
                de -> de.getDiaTreino() != null ? de.getDiaTreino().getNomeDia() : "",
                de -> de.getExercicio() != null ? de.getExercicio().getNome() : "",
                DiaTreinoExercicio::getSeries,
                DiaTreinoExercicio::getRepeticoes,
                DiaTreinoExercicio::getOrdem
        );
        tabelaDiaExercicios = new JTable(tableModelDiaExercicios);
        tabelaDiaExercicios.setRowHeight(25);
        tabelaDiaExercicios.getColumnModel().getColumn(0).setPreferredWidth(50);
        tabelaDiaExercicios.getColumnModel().getColumn(1).setPreferredWidth(150);
        tabelaDiaExercicios.getColumnModel().getColumn(2).setPreferredWidth(200);
        tabelaDiaExercicios.getColumnModel().getColumn(3).setPreferredWidth(70);
        tabelaDiaExercicios.getColumnModel().getColumn(4).setPreferredWidth(90);
        tabelaDiaExercicios.getColumnModel().getColumn(5).setPreferredWidth(60);

        JScrollPane scroll = SwingUtils.createTableScrollPane(tabelaDiaExercicios);

        btnNovo.addActionListener(this::novoDiaExercicio);
        btnEditar.addActionListener(this::editarDiaExercicio);
        btnExcluir.addActionListener(this::excluirDiaExercicio);
        btnAtualizar.addActionListener(e -> carregarExerciciosDoDia());
        txtBusca.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { filtrarDiaExercicios(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { filtrarDiaExercicios(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { filtrarDiaExercicios(); }
            private void filtrarDiaExercicios() {
                String texto = txtBusca.getText().toLowerCase();
                if (texto.isEmpty()) carregarExerciciosDoDia();
                else {
                    List<DiaTreinoExercicio> filtrados = diaExercicioService.listar().stream()
                            .filter(de -> (de.getExercicio() != null && de.getExercicio().getNome().toLowerCase().contains(texto))
                                    || (de.getDiaTreino() != null && de.getDiaTreino().getNomeDia().toLowerCase().contains(texto)))
                            .toList();
                    tableModelDiaExercicios.setDados(filtrados);
                }
            }
        });

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    // --- Carregamento de dados ---

    private void carregarProgramas() {
        try {
            List<ProgramaTreino> lista = programaService.listar();
            tableModelProgramas.setDados(lista);
            mainFrame.setStatus("Programas carregados: " + lista.size());
        } catch (Exception e) {
            SwingUtils.showError(this, "Erro ao carregar programas: " + e.getMessage());
        }
    }

    private void carregarDiasDoPrograma() {
        try {
            List<DiaTreino> lista = (programaSelecionado != null)
                    ? programaSelecionado.getDiasTreino()
                    : diaService.listar();
            tableModelDias.setDados(lista);
        } catch (Exception e) {
            SwingUtils.showError(this, "Erro ao carregar dias: " + e.getMessage());
        }
    }

    private void carregarExercicios() {
        try {
            List<Exercicio> lista = exercicioService.listar();
            tableModelExercicios.setDados(lista);
        } catch (Exception e) {
            SwingUtils.showError(this, "Erro ao carregar exercícios: " + e.getMessage());
        }
    }

    private void carregarExerciciosDoDia() {
        try {
            List<DiaTreinoExercicio> lista = (diaSelecionado != null)
                    ? diaSelecionado.getExercicios()
                    : diaExercicioService.listar();
            tableModelDiaExercicios.setDados(lista);
        } catch (Exception e) {
            SwingUtils.showError(this, "Erro ao carregar exercícios do dia: " + e.getMessage());
        }
    }

    // --- Ações Programas ---

    private void novoPrograma(ActionEvent e) {
        EntityFormDialog dialog = new EntityFormDialog(SwingUtilities.getWindowAncestor(this), "Novo Programa", true, valores -> {
            try {
                programaService.criar(
                        (NivelExperiencia) valores.get("nivelExperiencia"),
                        (Integer) valores.get("frequenciaSemanal"),
                        (TipoEstrutural) valores.get("tipoEstrutural"),
                        (String) valores.get("descricao")
                );
                SwingUtils.showInfo(this, "Programa criado com sucesso!");
                carregarProgramas();
            } catch (Exception ex) {
                SwingUtils.showError(this, "Erro ao criar programa: " + ex.getMessage());
            }
        });

        dialog.addEnum("Nível Experiência *", "nivelExperiencia", NivelExperiencia.class, true)
              .addInteiro("Freq. Semanal *", "frequenciaSemanal", true, 3, 6)
              .addEnum("Tipo Estrutural *", "tipoEstrutural", TipoEstrutural.class, true)
              .addTexto("Descrição", "descricao", false);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void editarPrograma(ActionEvent e) {
        if (programaSelecionado == null) {
            SwingUtils.showWarning(this, "Selecione um programa para editar.");
            return;
        }
        EntityFormDialog dialog = new EntityFormDialog(SwingUtilities.getWindowAncestor(this), "Editar Programa", true, valores -> {
            try {
                programaService.atualizar(
                        programaSelecionado.getId(),
                        (NivelExperiencia) valores.get("nivelExperiencia"),
                        (Integer) valores.get("frequenciaSemanal"),
                        (TipoEstrutural) valores.get("tipoEstrutural"),
                        (String) valores.get("descricao")
                );
                SwingUtils.showInfo(this, "Programa atualizado com sucesso!");
                carregarProgramas();
            } catch (Exception ex) {
                SwingUtils.showError(this, "Erro ao atualizar programa: " + ex.getMessage());
            }
        });

        dialog.addEnum("Nível Experiência *", "nivelExperiencia", NivelExperiencia.class, true)
              .addInteiro("Freq. Semanal *", "frequenciaSemanal", true, 3, 6)
              .addEnum("Tipo Estrutural *", "tipoEstrutural", TipoEstrutural.class, true)
              .addTexto("Descrição", "descricao", false);

        Map<String, Object> dados = new HashMap<>();
        dados.put("nivelExperiencia", programaSelecionado.getNivelExperiencia());
        dados.put("frequenciaSemanal", programaSelecionado.getFrequenciaSemanal());
        dados.put("tipoEstrutural", programaSelecionado.getTipoEstrutural());
        dados.put("descricao", programaSelecionado.getDescricao());
        dialog.carregarDados(dados);
        dialog.setVisible(true);
    }

    private void excluirPrograma(ActionEvent e) {
        if (programaSelecionado == null) {
            SwingUtils.showWarning(this, "Selecione um programa para excluir.");
            return;
        }
        if (SwingUtils.confirm(this,
                "Excluir programa " + programaSelecionado.getId() + "?\nEsta ação não pode ser desfeita.",
                "Confirmar Exclusão")) {
            try {
                programaService.excluir(programaSelecionado.getId());
                SwingUtils.showInfo(this, "Programa excluído com sucesso!");
                carregarProgramas();
            } catch (Exception ex) {
                SwingUtils.showError(this, "Erro ao excluir programa: " + ex.getMessage());
            }
        }
    }

    // --- Ações Dias ---

    private void novoDia(ActionEvent e) {
        List<ProgramaTreino> programas = programaService.listar();
        if (programas.isEmpty()) {
            SwingUtils.showWarning(this, "Cadastre ao menos um Programa de Treino antes.");
            return;
        }

        EntityFormDialog dialog = new EntityFormDialog(SwingUtilities.getWindowAncestor(this), "Novo Dia de Treino", true, valores -> {
            try {
                diaService.criar(
                        ((ProgramaTreino) valores.get("programaTreino")).getId(),
                        (String) valores.get("nomeDia"),
                        (Integer) valores.get("ordem")
                );
                SwingUtils.showInfo(this, "Dia de treino criado com sucesso!");
                carregarDiasDoPrograma();
            } catch (Exception ex) {
                SwingUtils.showError(this, "Erro ao criar dia: " + ex.getMessage());
            }
        });

        dialog.addBusca("Programa *", "programaTreino", programas,
                p -> ((ProgramaTreino) p).getNivelExperiencia().name()
                        + " - " + ((ProgramaTreino) p).getTipoEstrutural().name(), true)
              .addTexto("Nome do Dia *", "nomeDia", true)
              .addInteiro("Ordem *", "ordem", true, 1, 100);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void editarDia(ActionEvent e) {
        if (diaSelecionado == null) {
            SwingUtils.showWarning(this, "Selecione um dia para editar.");
            return;
        }
        List<ProgramaTreino> programas = programaService.listar();

        EntityFormDialog dialog = new EntityFormDialog(SwingUtilities.getWindowAncestor(this), "Editar Dia de Treino", true, valores -> {
            try {
                diaService.atualizar(
                        diaSelecionado.getId(),
                        ((ProgramaTreino) valores.get("programaTreino")).getId(),
                        (String) valores.get("nomeDia"),
                        (Integer) valores.get("ordem")
                );
                SwingUtils.showInfo(this, "Dia atualizado com sucesso!");
                carregarDiasDoPrograma();
            } catch (Exception ex) {
                SwingUtils.showError(this, "Erro ao atualizar dia: " + ex.getMessage());
            }
        });

        dialog.addBusca("Programa *", "programaTreino", programas,
                p -> ((ProgramaTreino) p).getNivelExperiencia().name()
                        + " - " + ((ProgramaTreino) p).getTipoEstrutural().name(), true)
              .addTexto("Nome do Dia *", "nomeDia", true)
              .addInteiro("Ordem *", "ordem", true, 1, 100);

        Map<String, Object> dados = new HashMap<>();
        dados.put("programaTreino", diaSelecionado.getProgramaTreino());
        dados.put("nomeDia", diaSelecionado.getNomeDia());
        dados.put("ordem", diaSelecionado.getOrdem());
        dialog.carregarDados(dados);
        dialog.setVisible(true);
    }

    private void excluirDia(ActionEvent e) {
        if (diaSelecionado == null) {
            SwingUtils.showWarning(this, "Selecione um dia para excluir.");
            return;
        }
        if (SwingUtils.confirm(this,
                "Excluir dia " + diaSelecionado.getNomeDia() + "?\nEsta ação não pode ser desfeita.",
                "Confirmar Exclusão")) {
            try {
                diaService.excluir(diaSelecionado.getId());
                SwingUtils.showInfo(this, "Dia excluído com sucesso!");
                carregarDiasDoPrograma();
            } catch (Exception ex) {
                SwingUtils.showError(this, "Erro ao excluir dia: " + ex.getMessage());
            }
        }
    }

    // --- Ações Exercícios ---

    private void novoExercicio(ActionEvent e) {
        EntityFormDialog dialog = new EntityFormDialog(SwingUtilities.getWindowAncestor(this), "Novo Exercício", true, valores -> {
            try {
                exercicioService.criar(
                        (String) valores.get("nome"),
                        (String) valores.get("musculaturaAlvo")
                );
                SwingUtils.showInfo(this, "Exercício criado com sucesso!");
                carregarExercicios();
            } catch (Exception ex2) {
                SwingUtils.showError(this, "Erro ao criar exercício: " + ex2.getMessage());
            }
        });

        dialog.addTexto("Nome *", "nome", true)
              .addTexto("Musculatura Alvo *", "musculaturaAlvo", true);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void editarExercicio(ActionEvent e) {
        int row = tabelaExercicios.getSelectedRow();
        if (row < 0) {
            SwingUtils.showWarning(this, "Selecione um exercício para editar.");
            return;
        }
        Exercicio ex = tableModelExercicios.getItem(tabelaExercicios.convertRowIndexToModel(row));
        if (ex == null) return;

        EntityFormDialog dialog = new EntityFormDialog(SwingUtilities.getWindowAncestor(this), "Editar Exercício", true, valores -> {
            try {
                exercicioService.atualizar(
                        ex.getId(),
                        (String) valores.get("nome"),
                        (String) valores.get("musculaturaAlvo")
                );
                SwingUtils.showInfo(this, "Exercício atualizado com sucesso!");
                carregarExercicios();
            } catch (Exception ex2) {
                SwingUtils.showError(this, "Erro ao atualizar exercício: " + ex2.getMessage());
            }
        });

        dialog.addTexto("Nome *", "nome", true)
              .addTexto("Musculatura Alvo *", "musculaturaAlvo", true);

        Map<String, Object> dados = new HashMap<>();
        dados.put("nome", ex.getNome());
        dados.put("musculaturaAlvo", ex.getMusculaturaAlvo());
        dialog.carregarDados(dados);
        dialog.setVisible(true);
    }

    private void excluirExercicio(ActionEvent e) {
        int row = tabelaExercicios.getSelectedRow();
        if (row < 0) {
            SwingUtils.showWarning(this, "Selecione um exercício para excluir.");
            return;
        }
        Exercicio ex = tableModelExercicios.getItem(tabelaExercicios.convertRowIndexToModel(row));
        if (ex == null) return;

        if (SwingUtils.confirm(this,
                "Excluir exercício " + ex.getNome() + "?\nEsta ação não pode ser desfeita.",
                "Confirmar Exclusão")) {
            try {
                exercicioService.excluir(ex.getId());
                SwingUtils.showInfo(this, "Exercício excluído com sucesso!");
                carregarExercicios();
            } catch (Exception ex2) {
                SwingUtils.showError(this, "Erro ao excluir exercício: " + ex2.getMessage());
            }
        }
    }

    // --- Ações Dia-Exercício ---

    private void novoDiaExercicio(ActionEvent e) {
        List<DiaTreino> dias = diaService.listar();
        List<Exercicio> exercicios = exercicioService.listar();

        if (dias.isEmpty() || exercicios.isEmpty()) {
            SwingUtils.showWarning(this, "Cadastre ao menos um Dia de Treino e um Exercício antes.");
            return;
        }

        EntityFormDialog dialog = new EntityFormDialog(SwingUtilities.getWindowAncestor(this), "Vincular Exercício ao Dia", true, valores -> {
            try {
                diaExercicioService.criar(
                        ((DiaTreino) valores.get("diaTreino")).getId(),
                        ((Exercicio) valores.get("exercicio")).getId(),
                        (Integer) valores.get("series"),
                        (Integer) valores.get("repeticoes"),
                        (Integer) valores.get("ordem")
                );
                SwingUtils.showInfo(this, "Exercício vinculado com sucesso!");
                carregarExerciciosDoDia();
            } catch (Exception ex) {
                SwingUtils.showError(this, "Erro ao vincular: " + ex.getMessage());
            }
        });

        dialog.addBusca("Dia Treino *", "diaTreino", dias,
                d -> ((DiaTreino) d).getNomeDia() + " (Prog: " + ((DiaTreino) d).getProgramaTreino().getId() + ")", true)
              .addBusca("Exercício *", "exercicio", exercicios,
                ex -> ((Exercicio) ex).getNome() + " (" + ((Exercicio) ex).getMusculaturaAlvo() + ")", true)
              .addInteiro("Séries *", "series", true, 1, 20)
              .addInteiro("Repetições *", "repeticoes", true, 1, 100)
              .addInteiro("Ordem *", "ordem", true, 1, 50);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void editarDiaExercicio(ActionEvent e) {
        int row = tabelaDiaExercicios.getSelectedRow();
        if (row < 0) {
            SwingUtils.showWarning(this, "Selecione um vínculo para editar.");
            return;
        }
        DiaTreinoExercicio de = tableModelDiaExercicios.getItem(tabelaDiaExercicios.convertRowIndexToModel(row));
        if (de == null) return;

        List<DiaTreino> dias = diaService.listar();
        List<Exercicio> exercicios = exercicioService.listar();

        EntityFormDialog dialog = new EntityFormDialog(SwingUtilities.getWindowAncestor(this), "Editar Vínculo", true, valores -> {
            try {
                diaExercicioService.atualizar(
                        de.getId(),
                        ((DiaTreino) valores.get("diaTreino")).getId(),
                        ((Exercicio) valores.get("exercicio")).getId(),
                        (Integer) valores.get("series"),
                        (Integer) valores.get("repeticoes"),
                        (Integer) valores.get("ordem")
                );
                SwingUtils.showInfo(this, "Vínculo atualizado com sucesso!");
                carregarExerciciosDoDia();
            } catch (Exception ex) {
                SwingUtils.showError(this, "Erro ao atualizar: " + ex.getMessage());
            }
        });

        dialog.addBusca("Dia Treino *", "diaTreino", dias,
                d -> ((DiaTreino) d).getNomeDia() + " (Prog: " + ((DiaTreino) d).getProgramaTreino().getId() + ")", true)
              .addBusca("Exercício *", "exercicio", exercicios,
                ex -> ((Exercicio) ex).getNome() + " (" + ((Exercicio) ex).getMusculaturaAlvo() + ")", true)
              .addInteiro("Séries *", "series", true, 1, 20)
              .addInteiro("Repetições *", "repeticoes", true, 1, 100)
              .addInteiro("Ordem *", "ordem", true, 1, 50);

        Map<String, Object> dados = new HashMap<>();
        dados.put("diaTreino", de.getDiaTreino());
        dados.put("exercicio", de.getExercicio());
        dados.put("series", de.getSeries());
        dados.put("repeticoes", de.getRepeticoes());
        dados.put("ordem", de.getOrdem());
        dialog.carregarDados(dados);
        dialog.setVisible(true);
    }

    private void excluirDiaExercicio(ActionEvent e) {
        int row = tabelaDiaExercicios.getSelectedRow();
        if (row < 0) {
            SwingUtils.showWarning(this, "Selecione um vínculo para excluir.");
            return;
        }
        DiaTreinoExercicio de = tableModelDiaExercicios.getItem(tabelaDiaExercicios.convertRowIndexToModel(row));
        if (de == null) return;

        if (SwingUtils.confirm(this,
                "Excluir vínculo do exercício " + de.getExercicio().getNome() + "?",
                "Confirmar Exclusão")) {
            try {
                diaExercicioService.excluir(de.getId());
                SwingUtils.showInfo(this, "Vínculo excluído com sucesso!");
                carregarExerciciosDoDia();
            } catch (Exception ex) {
                SwingUtils.showError(this, "Erro ao excluir: " + ex.getMessage());
            }
        }
    }
}
