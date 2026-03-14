import com.formdev.flatlaf.FlatIntelliJLaf;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;

public class CalculadoraPadrao extends JFrame {
    // Componentes de UI
    private JLabel visor;
    private JTextArea roloPapel;
    private JScrollPane scroll;
    private JRadioButton rb2, rb4, rb6;

    // Variáveis de Lógica
    private double resultado = 0;
    private String operadorAtual = "";
    private boolean novoNumero = true;
    private int casasDecimais = 2;

    public CalculadoraPadrao() {
        configurarTema();
        configurarJanela();
        inicializarComponentes();
    }

    private void configurarTema() {
        try {
            // Define o visual moderno. Requer a biblioteca FlatLaf.
            // Se não quiser baixar o .jar, o Java usará o padrão do sistema.
            UIManager.setLookAndFeel(new FlatIntelliJLaf());
        } catch (Exception e) {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ex) { ex.printStackTrace(); }
        }
    }


    private void configurarJanela() {
        setTitle("Super Calc 2026 Java");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(350, 550);
        setLayout(new BorderLayout(10, 10));
        setLocationRelativeTo(null);
        setResizable(false);

        // Foco para o teclado funcionar globalmente
        setFocusable(true);
        addKeyListener(new TecladoHandler());
    }

    private void inicializarComponentes() {
        // --- PAINEL SUPERIOR (Rolo e Visor) ---
        JPanel painelDisplay = new JPanel(new BorderLayout(5, 5));
        painelDisplay.setBorder(new EmptyBorder(10, 10, 10, 10));

        roloPapel = new JTextArea(8, 20);
        roloPapel.setEditable(false);
        roloPapel.setFont(new Font("Monospaced", Font.PLAIN, 12));
        roloPapel.setBackground(new Color(245, 245, 245));

        scroll = new JScrollPane(roloPapel);
        scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);

        visor = new JLabel("0");
        visor.setHorizontalAlignment(SwingConstants.RIGHT);
        visor.setFont(new Font("SansSerif", Font.BOLD, 32));
        visor.setPreferredSize(new Dimension(0, 60));
        visor.setForeground(new Color(33, 33, 33));

        painelDisplay.add(scroll, BorderLayout.CENTER);
        painelDisplay.add(visor, BorderLayout.SOUTH);
        add(painelDisplay, BorderLayout.NORTH);

        // --- PAINEL CENTRAL (Botões) ---
        JPanel painelBotoes = new JPanel(new GridBagLayout());
        painelBotoes.setBorder(new EmptyBorder(0, 10, 10, 10));
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weightx = 1;
        c.weighty = 1;
        c.insets = new Insets(2, 2, 2, 2);

        // Configuração Decimais
        JPanel painelRadio = new JPanel();
        rb2 = new JRadioButton("2 casas", true);
        rb4 = new JRadioButton("4 casas");
        rb6 = new JRadioButton("6 casas");
        ButtonGroup bg = new ButtonGroup();
        bg.add(rb2); bg.add(rb4); bg.add(rb6);
        painelRadio.add(rb2); painelRadio.add(rb4); painelRadio.add(rb6);

        c.gridx = 0; c.gridy = 0; c.gridwidth = 4;
        painelBotoes.add(painelRadio, c);

        // Layout dos Botões
        String[][] botoes = {
                {"CE", "C", "<", "/"},
                {"7", "8", "9", "*"},
                {"4", "5", "6", "-"},
                {"1", "2", "3", "+"},
                {"%", "0", ",", "="}
        };

        c.gridwidth = 1;
        for (int i = 0; i < botoes.length; i++) {
            for (int j = 0; j < botoes[i].length; j++) {
                JButton btn = criarBotao(botoes[i][j]);
                c.gridx = j;
                c.gridy = i + 1;
                painelBotoes.add(btn, c);
            }
        }

        add(painelBotoes, BorderLayout.CENTER);
    }

    private JButton criarBotao(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("SansSerif", Font.BOLD, 16));
        btn.setFocusable(false); // Evita roubar o foco do teclado

        // Cores diferenciadas para operadores
        if ("/*-+= ".contains(texto)) {
            btn.setBackground(new Color(230, 230, 230));
        } else if (texto.equals("=")) {
            btn.setBackground(new Color(0, 120, 215));
            btn.setForeground(Color.WHITE);
        }

        btn.addActionListener(e -> processarComando(texto));
        return btn;
    }

    private void processarComando(String cmd) {
        if ("0123456789".contains(cmd)) {
            if (novoNumero) {
                visor.setText(cmd);
                novoNumero = false;
            } else {
                visor.setText(visor.getText() + cmd);
            }
        } else if (cmd.equals(",")) {
            if (!visor.getText().contains(".")) visor.setText(visor.getText() + ".");
        } else if ("+-*/%".contains(cmd)) {
            calcular(Double.parseDouble(visor.getText()));
            operadorAtual = cmd;
            novoNumero = true;
        } else if (cmd.equals("=")) {
            calcular(Double.parseDouble(visor.getText()));
            operadorAtual = "";
            novoNumero = true;
        } else if (cmd.equals("C")) {
            limparTudo();
        } else if (cmd.equals("CE")) {
            visor.setText("0");
            novoNumero = true;
        } else if (cmd.equals("<")) {
            String t = visor.getText();
            if (t.length() > 0) visor.setText(t.substring(0, t.length() - 1));
            if (visor.getText().isEmpty()) visor.setText("0");
        }
    }

    private void calcular(double n) {
        if (operadorAtual.isEmpty()) {
            resultado = n;
        } else {
            roloPapel.append(formatar(resultado) + " " + operadorAtual + " " + formatar(n) + "\n");
            switch (operadorAtual) {
                case "+": resultado += n; break;
                case "-": resultado -= n; break;
                case "*": resultado *= n; break;
                case "/":
                    if (n != 0) resultado /= n;
                    else JOptionPane.showMessageDialog(this, "Erro: Divisão por zero!");
                    break;
                case "%": resultado = (resultado * n) / 100; break;
            }
        }
        visor.setText(formatar(resultado));
        if (operadorAtual.isEmpty() && !novoNumero) roloPapel.append("= " + formatar(resultado) + "\n---\n");
    }

    private String formatar(double d) {
        if (rb2.isSelected()) casasDecimais = 2;
        else if (rb4.isSelected()) casasDecimais = 4;
        else if (rb6.isSelected()) casasDecimais = 6;

        String pattern = "#,##0." + "0".repeat(casasDecimais);
        return new DecimalFormat(pattern).format(d);
    }

    private void limparTudo() {
        resultado = 0;
        operadorAtual = "";
        visor.setText("0");
        roloPapel.setText("");
        novoNumero = true;
    }

    // Handler para capturar teclas
    private class TecladoHandler extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            char tecla = e.getKeyChar();
            if (Character.isDigit(tecla)) processarComando(String.valueOf(tecla));
            if (tecla == '+') processarComando("+");
            if (tecla == '-') processarComando("-");
            if (tecla == '*') processarComando("*");
            if (tecla == '/') processarComando("/");
            if (tecla == ',' || tecla == '.') processarComando(",");
            if (e.getKeyCode() == KeyEvent.VK_ENTER) processarComando("=");
            if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE) processarComando("<");
            if (e.getKeyCode() == KeyEvent.VK_ESCAPE) limparTudo();
        }
    }

    public static void CalculadoraPadrao(String[] args) {
        SwingUtilities.invokeLater(() -> new CalculadoraPadrao().setVisible(true));
    }
}