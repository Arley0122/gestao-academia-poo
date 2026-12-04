package br.edu.ifpb.academia.ui.swing.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Dialog genérico para formulários de entidade (CRUD).
 * Coleta valores dos campos e passa para o callback como um Map.
 */
public class EntityFormDialog extends JDialog {

    private final Map<String, FormField> campos = new HashMap<>();
    private final Consumer<Map<String, Object>> onSalvar;
    private boolean salvo = false;

    public EntityFormDialog(Window owner, String titulo, boolean modal, Consumer<Map<String, Object>> onSalvar) {
        super(owner, titulo, modal ? Dialog.ModalityType.APPLICATION_MODAL : Dialog.ModalityType.MODELESS);
        this.onSalvar = onSalvar;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // Painel de campos
        JPanel painelCampos = new JPanel(new GridBagLayout());
        painelCampos.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Botões
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton btnSalvar = new JButton("Salvar");
        JButton btnCancelar = new JButton("Cancelar");

        btnSalvar.addActionListener(this::salvar);
        btnCancelar.addActionListener(e -> dispose());

        // Enter para salvar, ESC para cancelar
        getRootPane().registerKeyboardAction(e -> salvar(null),
                KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

        painelBotoes.add(btnSalvar);
        painelBotoes.add(btnCancelar);

        add(painelCampos, BorderLayout.CENTER);
        add(painelBotoes, BorderLayout.SOUTH);

        // Guarda referência ao painel para adicionar campos depois
        this.painelCampos = painelCampos;
        this.gbc = gbc;
        this.linhaAtual = 0;
    }

    // Estado para construção dinâmica
    private JPanel painelCampos;
    private GridBagConstraints gbc;
    private int linhaAtual = 0;

    /**
     * Adiciona um campo de texto simples.
     */
    public EntityFormDialog addTexto(String rotulo, String nomeCampo, boolean obrigatorio) {
        JLabel label = new JLabel(rotulo + (obrigatorio ? " *" : ""));
        JTextField campo = new JTextField(20);
        campos.put(nomeCampo, new FormField(campo, obrigatorio, FormField.Type.TEXTO));
        adicionarLinha(label, campo);
        return this;
    }

    /**
     * Adiciona um campo numérico (Integer).
     */
    public EntityFormDialog addInteiro(String rotulo, String nomeCampo, boolean obrigatorio, int min, int max) {
        JLabel label = new JLabel(rotulo + (obrigatorio ? " *" : ""));
        JSpinner campo = new JSpinner(new SpinnerNumberModel(min, min, max, 1));
        campo.setPreferredSize(new Dimension(80, 25));
        campos.put(nomeCampo, new FormField(campo, obrigatorio, FormField.Type.INTEIRO));
        adicionarLinha(label, campo);
        return this;
    }

    /**
     * Adiciona um campo BigDecimal (valores monetários).
     */
    public EntityFormDialog addBigDecimal(String rotulo, String nomeCampo, boolean obrigatorio) {
        JLabel label = new JLabel(rotulo + (obrigatorio ? " *" : ""));
        BigDecimalField campo = new BigDecimalField();
        campos.put(nomeCampo, new FormField(campo, obrigatorio, FormField.Type.BIG_DECIMAL));
        adicionarLinha(label, campo);
        return this;
    }

    /**
     * Adiciona um campo de data (LocalDate).
     */
    public EntityFormDialog addData(String rotulo, String nomeCampo, boolean obrigatorio) {
        JLabel label = new JLabel(rotulo + (obrigatorio ? " *" : ""));
        DatePickerField campo = new DatePickerField();
        campos.put(nomeCampo, new FormField(campo, obrigatorio, FormField.Type.DATA));
        adicionarLinha(label, campo);
        return this;
    }

    /**
     * Adiciona um campo Enum (ComboBox).
     */
    public <E extends Enum<E>> EntityFormDialog addEnum(String rotulo, String nomeCampo,
                                                         Class<E> enumClass, boolean obrigatorio) {
        JLabel label = new JLabel(rotulo + (obrigatorio ? " *" : ""));
        EnumComboBox<E> campo = new EnumComboBox<>(enumClass, !obrigatorio);
        campos.put(nomeCampo, new FormField(campo, obrigatorio, FormField.Type.ENUM));
        adicionarLinha(label, campo);
        return this;
    }

    /**
     * Adiciona um campo de busca (SearchableComboBox).
     */
    public EntityFormDialog addBusca(String rotulo, String nomeCampo,
                                      List<?> opcoes,
                                      java.util.function.Function<Object, String> extratorTexto,
                                      boolean obrigatorio) {
        JLabel label = new JLabel(rotulo + (obrigatorio ? " *" : ""));
        SearchableComboBox<Object> campo = new SearchableComboBox<>(extratorTexto);
        campo.setItens(new java.util.ArrayList<>(opcoes));
        campos.put(nomeCampo, new FormField(campo, obrigatorio, FormField.Type.BUSCA));
        adicionarLinha(label, campo);
        return this;
    }

    private void adicionarLinha(JLabel label, JComponent campo) {
        gbc.gridx = 0;
        gbc.gridy = linhaAtual;
        gbc.weightx = 0;
        painelCampos.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        painelCampos.add(campo, gbc);

        linhaAtual++;
    }

    /**
     * Preenche o formulário com dados de um Map (para edição).
     */
    public void carregarDados(Map<String, Object> dados) {
        for (Map.Entry<String, Object> entry : dados.entrySet()) {
            FormField field = campos.get(entry.getKey());
            if (field != null && entry.getValue() != null) {
                field.setValor(entry.getValue());
            }
        }
        pack();
        setLocationRelativeTo(getOwner());
    }

    private void salvar(ActionEvent e) {
        // Valida campos obrigatórios
        for (Map.Entry<String, FormField> entry : campos.entrySet()) {
            if (entry.getValue().obrigatorio && entry.getValue().getValor() == null) {
                JOptionPane.showMessageDialog(this,
                        "Campo obrigatório: " + entry.getKey(),
                        "Validação", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        // Coleta todos os valores
        Map<String, Object> valores = new HashMap<>();
        for (Map.Entry<String, FormField> entry : campos.entrySet()) {
            Object valor = entry.getValue().getValor();
            if (valor != null) {
                valores.put(entry.getKey(), valor);
            }
        }

        salvo = true;
        onSalvar.accept(valores);
        dispose();
    }

    public boolean isSalvo() {
        return salvo;
    }

    // Classe interna para definição de campo
    private static class FormField {
        enum Type { TEXTO, INTEIRO, BIG_DECIMAL, DATA, ENUM, BUSCA }

        final JComponent componente;
        final boolean obrigatorio;
        final Type tipo;

        FormField(JComponent componente, boolean obrigatorio, Type tipo) {
            this.componente = componente;
            this.obrigatorio = obrigatorio;
            this.tipo = tipo;
        }

        Object getValor() {
            switch (tipo) {
                case TEXTO:
                    String txt = ((JTextField) componente).getText().trim();
                    return txt.isEmpty() ? null : txt;
                case INTEIRO:
                    return ((JSpinner) componente).getValue();
                case BIG_DECIMAL:
                    return ((BigDecimalField) componente).getBigDecimal();
                case DATA:
                    return ((DatePickerField) componente).getData();
                case ENUM:
                    return ((EnumComboBox<?>) componente).getSelectedEnum();
                case BUSCA:
                    return ((SearchableComboBox<?>) componente).getSelectedItemTyped();
                default:
                    return null;
            }
        }

        @SuppressWarnings("unchecked")
        void setValor(Object valor) {
            if (valor == null) return;
            switch (tipo) {
                case TEXTO:
                    ((JTextField) componente).setText(valor.toString());
                    break;
                case INTEIRO:
                    ((JSpinner) componente).setValue(valor);
                    break;
                case BIG_DECIMAL:
                    ((BigDecimalField) componente).setBigDecimal((BigDecimal) valor);
                    break;
                case DATA:
                    ((DatePickerField) componente).setData((LocalDate) valor);
                    break;
                case ENUM:
                    ((EnumComboBox) componente).setSelectedEnum((Enum) valor);
                    break;
                case BUSCA:
                    ((SearchableComboBox<Object>) componente).setSelectedItem(valor);
                    break;
            }
        }
    }
}
