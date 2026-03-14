package CalculadoraCientifica;

import com.formdev.flatlaf.FlatDarkLaf;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;

public class CalculadoraCientifica extends JFrame {
    private JLabel visor;
    private JTextArea historico;
    private double valorAcumulado = 0;
    private String operador = "";
    private boolean inicioNovoNumero = true;

    public CalculadoraCientifica() {
        configurarTema();
        configurarJanela();
        inicializarComponentes();
    }

    private void configurarTema() {
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void configurarJanela() {
        setTitle("Java Sci-Calc Pro JAVA 2026");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
    }

    private void inicializarComponentes() {
        // --- DISPLAY ---
        JPanel painelSuperior = new JPanel(new BorderLayout(5, 5));
        painelSuperior.setBorder(new EmptyBorder(15, 15, 15, 15));

        historico = new JTextArea(5, 20);
        historico.setEditable(false);
        historico.setFont(new Font("Monospaced", Font.PLAIN, 12));
        historico.setForeground(Color.GRAY);
        JScrollPane scroll = new JScrollPane(historico);
        scroll.setBorder(null);

        visor = new JLabel("0");
        visor.setHorizontalAlignment(SwingConstants.RIGHT);
        visor.setFont(new Font("SansSerif", Font.BOLD, 40));
        visor.setPreferredSize(new Dimension(0, 80));

        painelSuperior.add(scroll, BorderLayout.NORTH);
        painelSuperior.add(visor, BorderLayout.CENTER);
        add(painelSuperior, BorderLayout.NORTH);

        // --- BOTÕES ---
        JPanel painelBotoes = new JPanel(new GridBagLayout());
        painelBotoes.setBorder(new EmptyBorder(0, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.insets = new Insets(3, 3, 3, 3);

        String[] labels = {
                "sin", "cos", "tan", "sqrt", "C",
                "log", "ln", "^", "PI", "/",
                "7", "8", "9", "*", "(",
                "4", "5", "6", "-", ")",
                "1", "2", "3", "+", "Exp",
                "0", ".", "!", "=", "DEL"
        };

        int x = 0, y = 0;
        for (String texto : labels) {
            JButton btn = criarBotao(texto);
            gbc.gridx = x;
            gbc.gridy = y;
            painelBotoes.add(btn, gbc);
            x++;
            if (x > 4) { x = 0; y++; }
        }

        add(painelBotoes, BorderLayout.CENTER);
    }

    private JButton criarBotao(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 14));
        btn.setFocusable(false);

        // Estilização por tipo
        if (texto.matches("[0-9]")) {
            btn.setBackground(new Color(60, 60, 60));
        } else if (texto.equals("=")) {
            btn.setBackground(new Color(0, 102, 204));
            btn.setForeground(Color.WHITE);
        } else if ("+-*/^".contains(texto)) {
            btn.setBackground(new Color(75, 75, 75));
        } else {
            btn.setBackground(new Color(50, 50, 50));
            btn.setFont(new Font("SansSerif", Font.ITALIC, 13));
        }

        btn.addActionListener(new BotaoHandler());
        return btn;
    }

    private class BotaoHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String comando = e.getActionCommand();

            if (comando.matches("[0-9.]")) {
                if (inicioNovoNumero) {
                    visor.setText(comando);
                    inicioNovoNumero = false;
                } else {
                    visor.setText(visor.getText() + comando);
                }
            } else if (comando.equals("C")) {
                visor.setText("0");
                valorAcumulado = 0;
                operador = "";
                historico.setText("");
                inicioNovoNumero = true;
            } else if (comando.equals("=")) {
                calcular(Double.parseDouble(visor.getText()));
                operador = "";
                inicioNovoNumero = true;
            } else if ("+-*/^".contains(comando)) {
                calcular(Double.parseDouble(visor.getText()));
                operador = comando;
                inicioNovoNumero = true;
            } else {
                executarFuncaoCientifica(comando);
            }
        }
    }

    private void executarFuncaoCientifica(String func) {
        double num = Double.parseDouble(visor.getText());
        double res = 0;
        String logText = func + "(" + num + ") = ";

        switch (func) {
            case "sin": res = Math.sin(Math.toRadians(num)); break;
            case "cos": res = Math.cos(Math.toRadians(num)); break;
            case "tan": res = Math.tan(Math.toRadians(num)); break;
            case "sqrt": res = Math.sqrt(num); break;
            case "log": res = Math.log10(num); break;
            case "ln": res = Math.log(num); break;
            case "PI": res = Math.PI; break;
            case "DEL":
                String t = visor.getText();
                visor.setText(t.length() > 1 ? t.substring(0, t.length()-1) : "0");
                return;
        }

        visor.setText(formatar(res));
        historico.append(logText + formatar(res) + "\n");
        inicioNovoNumero = true;
    }

    private void calcular(double n) {
        if (operador.isEmpty()) {
            valorAcumulado = n;
        } else {
            historico.append(formatar(valorAcumulado) + " " + operador + " " + formatar(n) + "\n");
            switch (operador) {
                case "+": valorAcumulado += n; break;
                case "-": valorAcumulado -= n; break;
                case "*": valorAcumulado *= n; break;
                case "/": valorAcumulado /= n; break;
                case "^": valorAcumulado = Math.pow(valorAcumulado, n); break;
            }
        }
        visor.setText(formatar(valorAcumulado));
    }

    private String formatar(double d) {
        return new DecimalFormat("#.#######").format(d);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CalculadoraCientifica().setVisible(true));
    }
}