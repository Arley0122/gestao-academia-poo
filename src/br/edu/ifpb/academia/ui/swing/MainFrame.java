package br.edu.ifpb.academia.ui.swing;

import br.edu.ifpb.academia.config.SistemaAcademiaContexto;
import br.edu.ifpb.academia.service.*;
import br.edu.ifpb.academia.ui.swing.frames.*;
import br.edu.ifpb.academia.ui.swing.util.SwingUtils;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.DefaultTreeCellRenderer;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Janela principal MDI (Multiple Document Interface) do sistema.
 */
public class MainFrame extends JFrame {

    private final SistemaAcademiaContexto ctx;
    private final JDesktopPane desktop;
    private final JTree treeMenu;
    private final JLabel lblStatus;

    // Referências aos frames internos (para reutilizar/instanciar sob demanda)
    private AlunosFrame frameAlunos;
    private UnidadesFrame frameUnidades;
    private PlanosFrame framePlanos;
    private ContratosFrame frameContratos;
    private CobrancasFrame frameCobrancas;
    private ProgramasFrame frameProgramas;
    private TreinosAtivosFrame frameTreinosAtivos;

    public MainFrame(SistemaAcademiaContexto ctx) {
        this.ctx = ctx;
        setTitle("Sistema de Gestão de Academia");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setExtendedState(MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(1024, 700));

        // Configura Look and Feel
        SwingUtils.configurarLookAndFeel();

        // Layout principal: Menu lateral + Desktop
        setLayout(new BorderLayout());

        // Menu lateral (JTree)
        treeMenu = criarArvoreMenu();
        treeMenu.addTreeSelectionListener(e -> {
            var path = treeMenu.getSelectionPath();
            if (path != null) {
                Object node = path.getLastPathComponent();
                if (node instanceof DefaultMutableTreeNode) {
                    Object userObject = ((DefaultMutableTreeNode) node).getUserObject();
                    if (userObject instanceof MenuAction) {
                        ((MenuAction) userObject).executar();
                    }
                }
            }
        });

        JScrollPane scrollMenu = new JScrollPane(treeMenu);
        scrollMenu.setPreferredSize(new Dimension(220, 0));
        scrollMenu.setMinimumSize(new Dimension(200, 0));

        // Desktop central
        desktop = new JDesktopPane();
        desktop.setBackground(new Color(0xE0E0E0));
        desktop.setDragMode(JDesktopPane.OUTLINE_DRAG_MODE);

        // Split pane divisível
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollMenu, desktop);
        splitPane.setDividerLocation(220);
        splitPane.setResizeWeight(0.0);
        splitPane.setContinuousLayout(true);
        add(splitPane, BorderLayout.CENTER);

        // Barra de status
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(BorderFactory.createEtchedBorder());
        lblStatus = new JLabel("  Pronto  |  Usuário: Recepcionista  |  Versão 1.0  ");
        lblStatus.setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));
        statusBar.add(lblStatus, BorderLayout.WEST);
        add(statusBar, BorderLayout.SOUTH);

        // Menu bar superior
        setJMenuBar(criarMenuBar());

        // Listener para fechar
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                confirmarSaida();
            }
        });

        // Centraliza e exibe
        setLocationRelativeTo(null);

        // Abre tela inicial (Alunos) após a janela estar visível
        SwingUtilities.invokeLater(this::abrirTelaInicial);
    }

    /**
     * Abre a tela inicial (Alunos) quando a aplicação inicia.
     */
    private void abrirTelaInicial() {
        abrirFrameAlunos();
    }

    private JMenuBar criarMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // Arquivo
        JMenu menuArquivo = new JMenu("Arquivo");
        JMenuItem miSair = new JMenuItem("Sair");
        miSair.addActionListener(e -> confirmarSaida());
        menuArquivo.add(miSair);
        menuBar.add(menuArquivo);

        // Cadastros
        JMenu menuCadastros = new JMenu("Cadastros");
        menuCadastros.add(criarMenuItem("Alunos", () -> abrirFrameAlunos()));
        menuCadastros.add(criarMenuItem("Unidades", () -> abrirFrameUnidades()));
        menuCadastros.add(criarMenuItem("Planos", () -> abrirFramePlanos()));
        menuCadastros.add(criarMenuItem("Programas, Dias e Exercícios", () -> abrirFrameProgramas()));
        menuBar.add(menuCadastros);

        // Operações
        JMenu menuOperacoes = new JMenu("Operações");
        menuOperacoes.add(criarMenuItem("Contratos", () -> abrirFrameContratos()));
        menuOperacoes.add(criarMenuItem("Cobranças e Pagamentos", () -> abrirFrameCobrancas()));
        menuOperacoes.add(criarMenuItem("Verificar Acesso (Catraca)", () -> abrirCatraca()));
        menuBar.add(menuOperacoes);

        // Consultas
        JMenu menuConsultas = new JMenu("Consultas");
        menuConsultas.add(criarMenuItem("Treinos Ativos", () -> abrirFrameTreinosAtivos()));
        menuBar.add(menuConsultas);

        // Ajuda
        JMenu menuAjuda = new JMenu("Ajuda");
        JMenuItem miSobre = new JMenuItem("Sobre");
        miSobre.addActionListener(e -> SwingUtils.showInfo(this,
                "Sistema de Gestão de Academia\nVersão 1.0\n\nDesenvolvido para disciplina de Análise e Projeto de Sistemas"));
        menuAjuda.add(miSobre);
        menuBar.add(menuAjuda);

        return menuBar;
    }

    private JMenuItem criarMenuItem(String titulo, Runnable acao) {
        JMenuItem item = new JMenuItem(titulo);
        item.addActionListener(e -> acao.run());
        return item;
    }

    /**
     * Classe para representar uma ação do menu com nome legível.
     */
    private static class MenuAction {
        private final String nome;
        private final Runnable acao;

        public MenuAction(String nome, Runnable acao) {
            this.nome = nome;
            this.acao = acao;
        }

        public void executar() {
            if (acao != null) {
                acao.run();
            }
        }

        @Override
        public String toString() {
            return nome;
        }
    }

    private JTree criarArvoreMenu() {
        // Nó raiz
        DefaultMutableTreeNode raiz = new DefaultMutableTreeNode("Sistema");

        // Cadastros
        DefaultMutableTreeNode cadastros = new DefaultMutableTreeNode("Cadastros");
        cadastros.add(new DefaultMutableTreeNode(new MenuAction("Alunos", this::abrirFrameAlunos)));
        cadastros.add(new DefaultMutableTreeNode(new MenuAction("Unidades", this::abrirFrameUnidades)));
        cadastros.add(new DefaultMutableTreeNode(new MenuAction("Planos", this::abrirFramePlanos)));
        cadastros.add(new DefaultMutableTreeNode(new MenuAction("Programas, Dias e Exercícios", this::abrirFrameProgramas)));
        raiz.add(cadastros);

        // Operações
        DefaultMutableTreeNode operacoes = new DefaultMutableTreeNode("Operações");
        operacoes.add(new DefaultMutableTreeNode(new MenuAction("Contratos", this::abrirFrameContratos)));
        operacoes.add(new DefaultMutableTreeNode(new MenuAction("Cobranças e Pagamentos", this::abrirFrameCobrancas)));
        operacoes.add(new DefaultMutableTreeNode(new MenuAction("Verificar Acesso (Catraca)", this::abrirCatraca)));
        raiz.add(operacoes);

        // Consultas
        DefaultMutableTreeNode consultas = new DefaultMutableTreeNode("Consultas");
        consultas.add(new DefaultMutableTreeNode(new MenuAction("Treinos Ativos", this::abrirFrameTreinosAtivos)));
        raiz.add(consultas);

        // Modelo da árvore
        DefaultTreeModel model = new DefaultTreeModel(raiz);
        JTree tree = new JTree(model);
        tree.setRootVisible(false);
        tree.setShowsRootHandles(true);
        tree.setCellRenderer(new DefaultTreeCellRenderer() {
            @Override
            public Component getTreeCellRendererComponent(JTree tree, Object value, boolean sel, boolean expanded,
                                                          boolean leaf, int row, boolean hasFocus) {
                super.getTreeCellRendererComponent(tree, value, sel, expanded, leaf, row, hasFocus);
                if (value instanceof DefaultMutableTreeNode) {
                    DefaultMutableTreeNode node = (DefaultMutableTreeNode) value;
                    Object userObject = node.getUserObject();
                    if (userObject instanceof MenuAction) {
                        setText(((MenuAction) userObject).nome);
                        setIcon(UIManager.getIcon("FileView.fileIcon"));
                    } else if (!leaf) {
                        setIcon(UIManager.getIcon("FileView.directoryIcon"));
                    }
                }
                return this;
            }
        });
        // Expande todos por padrão
        for (int i = 0; i < tree.getRowCount(); i++) {
            tree.expandRow(i);
        }
        return tree;
    }

    // --- Ações do menu ---

    private void abrirFrameAlunos() {
        if (frameAlunos == null || frameAlunos.isClosed()) {
            frameAlunos = new AlunosFrame(this);
            desktop.add(frameAlunos);
            frameAlunos.setVisible(true);
            try { frameAlunos.setSelected(true); } catch (Exception ignored) {}
        } else {
            try { frameAlunos.setSelected(true); } catch (Exception ignored) {}
            frameAlunos.toFront();
        }
    }

    private void abrirFrameUnidades() {
        if (frameUnidades == null || frameUnidades.isClosed()) {
            frameUnidades = new UnidadesFrame(this);
            desktop.add(frameUnidades);
            frameUnidades.setVisible(true);
            try { frameUnidades.setSelected(true); } catch (Exception ignored) {}
        } else {
            try { frameUnidades.setSelected(true); } catch (Exception ignored) {}
            frameUnidades.toFront();
        }
    }

    private void abrirFramePlanos() {
        if (framePlanos == null || framePlanos.isClosed()) {
            framePlanos = new PlanosFrame(this);
            desktop.add(framePlanos);
            framePlanos.setVisible(true);
            try { framePlanos.setSelected(true); } catch (Exception ignored) {}
        } else {
            try { framePlanos.setSelected(true); } catch (Exception ignored) {}
            framePlanos.toFront();
        }
    }

    private void abrirFrameContratos() {
        if (frameContratos == null || frameContratos.isClosed()) {
            frameContratos = new ContratosFrame(this);
            desktop.add(frameContratos);
            frameContratos.setVisible(true);
            try { frameContratos.setSelected(true); } catch (Exception ignored) {}
        } else {
            try { frameContratos.setSelected(true); } catch (Exception ignored) {}
            frameContratos.toFront();
        }
    }

    private void abrirFrameCobrancas() {
        if (frameCobrancas == null || frameCobrancas.isClosed()) {
            frameCobrancas = new CobrancasFrame(this);
            desktop.add(frameCobrancas);
            frameCobrancas.setVisible(true);
            try { frameCobrancas.setSelected(true); } catch (Exception ignored) {}
        } else {
            try { frameCobrancas.setSelected(true); } catch (Exception ignored) {}
            frameCobrancas.toFront();
        }
    }

    private void abrirFrameProgramas() {
        if (frameProgramas == null || frameProgramas.isClosed()) {
            frameProgramas = new ProgramasFrame(this);
            desktop.add(frameProgramas);
            frameProgramas.setVisible(true);
            try { frameProgramas.setSelected(true); } catch (Exception ignored) {}
        } else {
            try { frameProgramas.setSelected(true); } catch (Exception ignored) {}
            frameProgramas.toFront();
        }
    }

    private void abrirFrameTreinosAtivos() {
        if (frameTreinosAtivos == null || frameTreinosAtivos.isClosed()) {
            frameTreinosAtivos = new TreinosAtivosFrame(this);
            desktop.add(frameTreinosAtivos);
            frameTreinosAtivos.setVisible(true);
            try { frameTreinosAtivos.setSelected(true); } catch (Exception ignored) {}
        } else {
            try { frameTreinosAtivos.setSelected(true); } catch (Exception ignored) {}
            frameTreinosAtivos.toFront();
        }
    }

    private void abrirCatraca() {
        new CatracaDialog(this).setVisible(true);
    }

    private void confirmarSaida() {
        if (SwingUtils.confirm(this, "Deseja realmente sair do sistema?", "Confirmar Saída")) {
            dispose();
            System.exit(0);
        }
    }

    // --- Getters para os Services ---

    public AlunoService getAlunoService() { return ctx.getAlunoService(); }
    public UnidadeService getUnidadeService() { return ctx.getUnidadeService(); }
    public PlanoService getPlanoService() { return ctx.getPlanoService(); }
    public ContratoService getContratoService() { return ctx.getContratoService(); }
    public CobrancaService getCobrancaService() { return ctx.getCobrancaService(); }
    public ProgramaTreinoService getProgramaTreinoService() { return ctx.getProgramaTreinoService(); }
    public DiaTreinoService getDiaTreinoService() { return ctx.getDiaTreinoService(); }
    public ExercicioService getExercicioService() { return ctx.getExercicioService(); }
    public DiaTreinoExercicioService getDiaTreinoExercicioService() { return ctx.getDiaTreinoExercicioService(); }
    public TreinoAtivoService getTreinoAtivoService() { return ctx.getTreinoAtivoService(); }
    public AcessoService getAcessoService() { return ctx.getAcessoService(); }

    public JDesktopPane getDesktop() { return desktop; }
    public void setStatus(String msg) { lblStatus.setText("  " + msg + "  "); }
}
