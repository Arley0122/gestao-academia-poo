package br.edu.ifpb.academia.ui.swing.components;

import javax.swing.*;
import javax.swing.text.MaskFormatter;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Campo de data com máscara dd/MM/yyyy e botão de calendário.
 */
public class DatePickerField extends JPanel {

    private final JFormattedTextField campoTexto;
    private final JButton btnCalendario;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private LocalDate data;

    public DatePickerField() {
        super(new BorderLayout(2, 0));
        setOpaque(false);

        JFormattedTextField ftf;
        try {
            MaskFormatter mascara = new MaskFormatter("##/##/####");
            mascara.setPlaceholderCharacter('_');
            ftf = new JFormattedTextField(mascara);
        } catch (ParseException e) {
            ftf = new JFormattedTextField();
        }
        this.campoTexto = ftf;

        campoTexto.setColumns(10);
        campoTexto.setHorizontalAlignment(JTextField.CENTER);
        campoTexto.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                validarEFormatar();
            }
        });

        btnCalendario = new JButton("📅");
        btnCalendario.setMargin(new Insets(0, 5, 0, 5));
        btnCalendario.addActionListener(e -> mostrarCalendario());

        add(campoTexto, BorderLayout.CENTER);
        add(btnCalendario, BorderLayout.EAST);
    }

    private void validarEFormatar() {
        String texto = campoTexto.getText().replace("_", "").trim();
        if (texto.isEmpty() || texto.equals("__/__/____")) {
            data = null;
            campoTexto.setValue(null);
            return;
        }
        try {
            data = LocalDate.parse(texto, formatter);
            campoTexto.setValue(data.format(formatter));
        } catch (DateTimeParseException ex) {
            // Mantém o texto inválido para o usuário corrigir
            data = null;
        }
    }

    private void mostrarCalendario() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, "Selecionar Data", Dialog.ModalityType.APPLICATION_MODAL);
        JPanel painelCalendario = new CalendarioPanel(data, novaData -> {
            this.data = novaData;
            campoTexto.setValue(novaData != null ? novaData.format(formatter) : null);
            dialog.dispose();
        });
        dialog.add(painelCalendario);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    public LocalDate getData() {
        if (data == null) {
            validarEFormatar();
        }
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
        campoTexto.setValue(data != null ? data.format(formatter) : null);
    }

    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        campoTexto.setEnabled(enabled);
        btnCalendario.setEnabled(enabled);
    }

    public JFormattedTextField getCampoTexto() {
        return campoTexto;
    }

    /**
     * Painel interno de calendário simples.
     */
    private static class CalendarioPanel extends JPanel {
        private final java.util.Calendar cal = java.util.Calendar.getInstance();
        private final JLabel lblMesAno = new JLabel("", SwingConstants.CENTER);
        private final JButton btnAnterior = new JButton("◀");
        private final JButton btnProximo = new JButton("▶");
        private final JPanel gridDias = new JPanel(new GridLayout(0, 7, 2, 2));
        private final java.util.function.Consumer<LocalDate> callback;

        public CalendarioPanel(LocalDate dataInicial, java.util.function.Consumer<LocalDate> callback) {
            this.callback = callback;
            setLayout(new BorderLayout(5, 5));
            setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            if (dataInicial != null) {
                cal.setTime(java.util.Date.from(dataInicial.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant()));
            }

            // Cabeçalho com navegação de mês
            JPanel header = new JPanel(new BorderLayout());
            btnAnterior.addActionListener(e -> mudarMes(-1));
            btnProximo.addActionListener(e -> mudarMes(1));
            header.add(btnAnterior, BorderLayout.WEST);
            header.add(lblMesAno, BorderLayout.CENTER);
            header.add(btnProximo, BorderLayout.EAST);
            add(header, BorderLayout.NORTH);

            // Dias da semana
            String[] diasSemana = {"Dom", "Seg", "Ter", "Qua", "Qui", "Sex", "Sáb"};
            for (String dia : diasSemana) {
                JLabel lbl = new JLabel(dia, SwingConstants.CENTER);
                lbl.setFont(lbl.getFont().deriveFont(Font.BOLD, 11f));
                gridDias.add(lbl);
            }
            add(gridDias, BorderLayout.CENTER);

            // Botões de ação
            JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            JButton btnHoje = new JButton("Hoje");
            JButton btnLimpar = new JButton("Limpar");
            JButton btnCancelar = new JButton("Cancelar");
            btnHoje.addActionListener(e -> {
                callback.accept(LocalDate.now());
            });
            btnLimpar.addActionListener(e -> {
                callback.accept(null);
            });
            btnCancelar.addActionListener(e -> {
                callback.accept(null);
            });
            botoes.add(btnHoje);
            botoes.add(btnLimpar);
            botoes.add(btnCancelar);
            add(botoes, BorderLayout.SOUTH);

            atualizarCalendario();
        }

        private void mudarMes(int delta) {
            cal.add(java.util.Calendar.MONTH, delta);
            atualizarCalendario();
        }

        private void atualizarCalendario() {
            lblMesAno.setText(new java.text.SimpleDateFormat("MMMM yyyy", new java.util.Locale("pt", "BR")).format(cal.getTime()));

            // Limpa botões de dias (mantém cabeçalho)
            while (gridDias.getComponentCount() > 7) {
                gridDias.remove(7);
            }

            cal.set(java.util.Calendar.DAY_OF_MONTH, 1);
            int primeiroDiaSemana = cal.get(java.util.Calendar.DAY_OF_WEEK) - 1; // 0=Domingo
            int diasNoMes = cal.getActualMaximum(java.util.Calendar.DAY_OF_MONTH);

            // Espaços em branco antes do primeiro dia
            for (int i = 0; i < primeiroDiaSemana; i++) {
                gridDias.add(new JLabel(""));
            }

            // Dias do mês
            LocalDate hoje = LocalDate.now();
            for (int dia = 1; dia <= diasNoMes; dia++) {
                final int diaFinal = dia;
                JButton btnDia = new JButton(String.valueOf(dia));
                btnDia.setMargin(new Insets(1, 4, 1, 4));
                btnDia.setFont(btnDia.getFont().deriveFont(11f));

                LocalDate dataDia = LocalDate.of(cal.get(java.util.Calendar.YEAR), cal.get(java.util.Calendar.MONTH) + 1, dia);
                if (dataDia.equals(hoje)) {
                    btnDia.setBackground(new Color(0xE3F2FD));
                    btnDia.setBorder(BorderFactory.createLineBorder(new Color(0x2196F3), 2));
                }

                btnDia.addActionListener(e -> callback.accept(dataDia));
                gridDias.add(btnDia);
            }

            gridDias.revalidate();
            gridDias.repaint();
        }
    }
}
