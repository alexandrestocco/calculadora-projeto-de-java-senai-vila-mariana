import CalculadoraCientifica.CalculadoraCientifica;
import com.formdev.flatlaf.FlatDarkLaf;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class PainelPrincipal extends JFrame {

    public PainelPrincipal() {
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
        setTitle("Menu de Calculadoras");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 300);
        setLocationRelativeTo(null);
        setResizable(false);
    }

    private void inicializarComponentes() {
        JPanel painelConteudo = new JPanel(new BorderLayout(20, 20));
        painelConteudo.setBorder(new EmptyBorder(30, 30, 30, 30));

        // Título
        JLabel titulo = new JLabel("Escolha o Modo de Cálculo", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        painelConteudo.add(titulo, BorderLayout.NORTH);

        // Painel de Botões (Grid de 1 linha e 2 colunas)
        JPanel painelSelecao = new JPanel(new GridLayout(1, 2, 20, 0));

        JButton btnPadrao = criarBotaoMenu("Padrão", "🔢", new Color(70, 70, 70));
        JButton btnCientifica = criarBotaoMenu("Científica", "🔬", new Color(0, 102, 204));

        // Ações dos botões
        btnPadrao.addActionListener(e -> abrirCalculadoraPadrao());
        btnCientifica.addActionListener(e -> abrirCalculadoraCientifica());

        painelSelecao.add(btnPadrao);
        painelSelecao.add(btnCientifica);

        painelConteudo.add(painelSelecao, BorderLayout.CENTER);
        add(painelConteudo);
    }

    private JButton criarBotaoMenu(String texto, String icone, Color corFundo) {
        // Usando HTML para colocar o ícone grande sobre o texto
        JButton btn = new JButton("<html><center><font size='10'>" + icone + "</font><br><br>" + texto + "</center></html>");
        btn.setFont(new Font("SansSerif", Font.BOLD, 16));
        btn.setBackground(corFundo);
        btn.setForeground(Color.WHITE);
        btn.setFocusable(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Efeito de hover simples (opcional com FlatLaf)
        btn.putClientProperty("JButton.buttonType", "roundRect");

        return btn;
    }

    private void abrirCalculadoraPadrao() {
        // Aqui você instancia sua classe de Calculadora Padrão
         new CalculadoraPadrao().setVisible(true);
        this.dispose();
       // JOptionPane.showMessageDialog(this, "Abrindo Calculadora Padrão...");
    }

    private void abrirCalculadoraCientifica() {
        // Instancia a classe que criamos anteriormente
        new CalculadoraCientifica().setVisible(true);
        this.dispose(); // Fecha o menu principal se desejar
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PainelPrincipal().setVisible(true));
    }
}