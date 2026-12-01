import javax.swing.*;
import java.awt.*;
import java.util.HashSet;
import java.util.Set;

public class Tela extends JFrame {
    private JTextField campoInicial = new JTextField("q0");
    private JTextField campoFinais = new JTextField("qf");
    private JTextField campoEntrada = new JTextField("0,1");
    private JTextField campoAlfFita = new JTextField("0,1,X,Y,B");
    private JTextField campoBranco = new JTextField("B");
    private JTextField campoCadeia = new JTextField("0011");
    private JTextArea areaTransicoes = new JTextArea(14, 22);
    private JTextArea areaLog = new JTextArea(14, 35);
    private JLabel labelFita = new JLabel("Fita: (carregue a máquina)");
    private JLabel labelStatus = new JLabel(" ");

    private MaquinaTuring maquina;

    public Tela() {
        super("Simulador de Máquina de Turing");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        // Topo: dados de entrada
        JPanel topo = new JPanel(new GridLayout(6, 2, 3, 3));
        topo.add(new JLabel(" Estado inicial:"));           topo.add(campoInicial);
        topo.add(new JLabel(" Estados finais (vírgula):")); topo.add(campoFinais);
        topo.add(new JLabel(" Alfabeto de entrada:"));      topo.add(campoEntrada);
        topo.add(new JLabel(" Alfabeto da fita:"));         topo.add(campoAlfFita);
        topo.add(new JLabel(" Símbolo branco:"));           topo.add(campoBranco);
        topo.add(new JLabel(" Cadeia (1 caractere = 1 símbolo):")); topo.add(campoCadeia);
        add(topo, BorderLayout.NORTH);

        // Centro: transições (esquerda) e log (direita)
        areaTransicoes.setFont(new Font("Monospaced", Font.PLAIN, 13));
        areaLog.setFont(new Font("Monospaced", Font.PLAIN, 13));
        areaLog.setEditable(false);

        JPanel esquerda = new JPanel(new BorderLayout());
        esquerda.add(new JLabel(" Transições (estado símbolo próximo escreve direção):"),
                BorderLayout.NORTH);
        esquerda.add(new JScrollPane(areaTransicoes), BorderLayout.CENTER);

        JPanel direita = new JPanel(new BorderLayout());
        direita.add(new JLabel(" Passo a passo:"), BorderLayout.NORTH);
        direita.add(new JScrollPane(areaLog), BorderLayout.CENTER);

        JPanel centro = new JPanel(new GridLayout(1, 2, 5, 5));
        centro.add(esquerda);
        centro.add(direita);
        add(centro, BorderLayout.CENTER);

        // Base: fita, status e botões
        labelFita.setFont(new Font("Monospaced", Font.BOLD, 18));
        JButton btCarregar = new JButton("Carregar / Reiniciar");
        JButton btPasso = new JButton("Próximo passo");
        JButton btExecutar = new JButton("Executar tudo");
        JButton btExemplo = new JButton("Exemplo 0ⁿ1ⁿ");
        JButton btLimpar = new JButton("Limpar");

        JPanel botoes = new JPanel();
        botoes.add(btCarregar);
        botoes.add(btPasso);
        botoes.add(btExecutar);
        botoes.add(btExemplo);
        botoes.add(btLimpar);

        JPanel base = new JPanel(new GridLayout(3, 1));
        base.add(labelFita);
        base.add(labelStatus);
        base.add(botoes);
        add(base, BorderLayout.SOUTH);

        btCarregar.addActionListener(e -> carregar());
        btPasso.addActionListener(e -> darPasso());
        btExecutar.addActionListener(e -> executarTudo());
        btExemplo.addActionListener(e -> carregarExemplo());
        btLimpar.addActionListener(e -> limpar());

        pack();
        setLocationRelativeTo(null);
    }

    // Converte "0,1,X" em um conjunto {0, 1, X}
    private Set<String> lerConjunto(String texto) {
        Set<String> conjunto = new HashSet<>();
        for (String s : texto.split(",")) {
            if (!s.trim().isEmpty()) {
                conjunto.add(s.trim());
            }
        }
        return conjunto;
    }

    private void carregar() {
        try {
            // cadeia: cada caractere é um símbolo
            String texto = campoCadeia.getText().trim();
            String[] cadeia = new String[texto.length()];
            for (int i = 0; i < texto.length(); i++) {
                cadeia[i] = String.valueOf(texto.charAt(i));
            }

            Fita fita = new Fita(cadeia, lerConjunto(campoEntrada.getText()),
                    lerConjunto(campoAlfFita.getText()), campoBranco.getText().trim());
            maquina = new MaquinaTuring(fita, campoInicial.getText().trim(),
                    lerConjunto(campoFinais.getText()));

            // cada linha: estado símbolo próximo escreve direção
            String[] linhas = areaTransicoes.getText().split("\n");
            for (int i = 0; i < linhas.length; i++) {
                String linha = linhas[i].trim();
                if (linha.isEmpty()) {
                    continue;
                }
                String[] p = linha.split("\\s+");
                if (p.length != 5 || !(p[4].equals("D") || p[4].equals("E"))) {
                    throw new IllegalArgumentException("Transição inválida na linha "
                            + (i + 1) + ": use 'estado símbolo próximo escreve D/E'");
                }
                maquina.adicionarTransicao(p[0], p[1], p[2], p[3], p[4].charAt(0));
            }

            areaLog.setText("Máquina carregada.\n");
            atualizar();
        } catch (Exception ex) {
            maquina = null;
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void darPasso() {
        if (maquina == null) {
            JOptionPane.showMessageDialog(this, "Carregue a máquina primeiro.");
            return;
        }
        areaLog.append(maquina.passo() + "\n");
        atualizar();
    }

    private void executarTudo() {
        if (maquina == null) {
            JOptionPane.showMessageDialog(this, "Carregue a máquina primeiro.");
            return;
        }
        int limite = 1000; // a MT pode nunca parar, então limitamos os passos
        while (maquina.getStatus().equals("EXECUTANDO") && limite > 0) {
            areaLog.append(maquina.passo() + "\n");
            limite--;
        }
        if (maquina.getStatus().equals("EXECUTANDO")) {
            areaLog.append("Limite de 1000 passos atingido (possível laço infinito).\n");
        }
        atualizar();
    }

    private void atualizar() {
        labelFita.setText(" Fita: " + maquina.configuracao());
        labelStatus.setText(" Estado: " + maquina.getEstadoAtual()
                + "  |  Passos: " + maquina.getPassos()
                + "  |  Status: " + maquina.getStatus());
    }

    private void carregarExemplo() {
        campoInicial.setText("q0");
        campoFinais.setText("qf");
        campoEntrada.setText("0,1");
        campoAlfFita.setText("0,1,X,Y,B");
        campoBranco.setText("B");
        campoCadeia.setText("0011");
        areaTransicoes.setText(
                "q0 0 q1 X D\n" +
                "q0 Y q3 Y D\n" +
                "q0 B qf B D\n" +
                "q1 0 q1 0 D\n" +
                "q1 Y q1 Y D\n" +
                "q1 1 q2 Y E\n" +
                "q2 0 q2 0 E\n" +
                "q2 Y q2 Y E\n" +
                "q2 X q0 X D\n" +
                "q3 Y q3 Y D\n" +
                "q3 B qf B D\n");
        carregar();
    }

    // Apaga todos os campos 
    private void limpar() {
        campoInicial.setText("");
        campoFinais.setText("");
        campoEntrada.setText("");
        campoAlfFita.setText("");
        campoBranco.setText("");
        campoCadeia.setText("");
        areaTransicoes.setText("");
        areaLog.setText("");
        labelFita.setText(" Fita: (carregue a máquina)");
        labelStatus.setText(" ");
        maquina = null;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Tela().setVisible(true));
    }
}
