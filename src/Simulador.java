import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.*;

public final class Simulador {
    private static final String REGRAS_EXEMPLO = """
            inicio X inicio X D
            inicio 0 busca X D
            inicio Y confere Y D
            inicio 1 rejeita 1 D
            inicio _ aceita _ D
            busca 0 busca 0 D
            busca Y busca Y D
            busca 1 volta Y E
            busca _ rejeita _ D
            volta 0 volta 0 E
            volta 1 volta 1 E
            volta X volta X E
            volta Y volta Y E
            volta _ inicio _ D
            confere Y confere Y D
            confere 0 rejeita 0 D
            confere 1 rejeita 1 D
            confere _ aceita _ D
            """;

    private final JTextField estados = new JTextField("inicio busca volta confere aceita rejeita");
    private final JTextField entrada = new JTextField("0 1");
    private final JTextField alfabeto = new JTextField("0 1 X Y _");
    private final JTextField branco = new JTextField("_");
    private final JTextField inicial = new JTextField("inicio");
    private final JTextField aceita = new JTextField("aceita");
    private final JTextField rejeita = new JTextField("rejeita");
    private final JTextField cadeia = new JTextField("0 0 1 1");
    private final JTextArea historico = new JTextArea(9, 25);
    private final JTextArea regras = new JTextArea(REGRAS_EXEMPLO, 9, 40);
    private final JLabel situacao = new JLabel("Carregue uma máquina para iniciar.");
    private final JLabel ultima = new JLabel(" ");
    private final JButton passo = new JButton("Executar passo");
    private final JPanel celulas = new JPanel(new GridLayout(1, 11, 4, 0));
    private MaquinaTuring maquina;

    private static void campo(JPanel painel, String nome, JTextField campo) {
        JLabel rotulo = new JLabel(nome);
        rotulo.setLabelFor(campo);
        painel.add(rotulo);
        painel.add(campo);
    }

    private static String[] elementos(String texto) {
        return texto.isBlank() ? new String[0] : texto.strip().split("\\s+");
    }

    private static Set<String> conjunto(JTextField campo) {
        return new HashSet<>(Arrays.asList(elementos(campo.getText())));
    }

    private List<MaquinaTuring.Transicao> lerRegras() {
        List<MaquinaTuring.Transicao> resultado = new ArrayList<>();
        String[] linhas = regras.getText().split("\\R");
        for (int i = 0; i < linhas.length; i++) {
            String[] partes = elementos(linhas[i]);
            if (partes.length == 0) {
                continue;
            }
            if (partes.length != 5 || partes[4].length() != 1) {
                throw new IllegalArgumentException("Formato inválido na linha " + (i + 1) + " das transições.");
            }
            resultado.add(new MaquinaTuring.Transicao(partes[0], partes[1], partes[2], partes[3], partes[4].charAt(0)));
        }
        return resultado;
    }

    private void atualizar() {
        situacao.setText("Estado " + maquina.getEstado() + " | Passos " + maquina.getPassos() + " | "
                + switch (maquina.getSituacao()) {
                    case EM_EXECUCAO -> "Em execução";
                    case ACEITA -> "Cadeia aceita";
                    case REJEITADA -> "Cadeia rejeitada";
                    case SEM_TRANSICAO -> "Parada sem transição (cadeia não aceita)";
                });
        MaquinaTuring.Transicao regra = maquina.getUltimaTransicao();
        ultima.setText(regra == null ? " " : "Última transição  (" + regra.origem() + ", " + regra.ler()
                + ") → (" + regra.destino() + ", " + regra.escrever() + ", " + regra.direcao() + ")");
        Fita fita = maquina.getFita();
        long cabecote = fita.getCabecote();
        celulas.removeAll();
        for (long posicao = cabecote - 5; posicao <= cabecote + 5; posicao++) {
            JPanel celula = new JPanel(new GridLayout(3, 1));
            celula.setBorder(BorderFactory.createEtchedBorder());
            celula.add(new JLabel(Long.toString(posicao), SwingConstants.CENTER));
            celula.add(new JLabel(" " + fita.ler(posicao) + " ", SwingConstants.CENTER));
            celula.add(new JLabel(posicao == cabecote ? "▲" : " ", SwingConstants.CENTER));
            celulas.add(celula);
        }
        celulas.revalidate();
        celulas.repaint();
        passo.setEnabled(maquina.getSituacao() == MaquinaTuring.Situacao.EM_EXECUCAO);
    }

    private void executarPasso() {
        maquina.passo();
        var regra = maquina.getUltimaTransicao();
        historico.append("%d. (%s, %s) → (%s, %s, %c)%n".formatted(maquina.getPassos(),
                regra.origem(), regra.ler(), regra.destino(), regra.escrever(), regra.direcao()));
        historico.setCaretPosition(historico.getDocument().getLength());
    }

    private void abrir() {
        JFrame janela = new JFrame("Simulador de Máquina de Turing");
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JPanel conteudo = new JPanel(new BorderLayout(8, 8));
        conteudo.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JPanel campos = new JPanel(new GridLayout(0, 2, 8, 4));
        campo(campos, "Estados", estados);
        campo(campos, "Alfabeto de entrada", entrada);
        campo(campos, "Alfabeto da fita", alfabeto);
        campo(campos, "Símbolo branco", branco);
        campo(campos, "Estado inicial", inicial);
        campo(campos, "Estado de aceitação", aceita);
        campo(campos, "Estado de rejeição", rejeita);
        campo(campos, "Cadeia (símbolos separados por espaços)", cadeia);
        conteudo.add(campos, BorderLayout.NORTH);
        JPanel editor = new JPanel(new BorderLayout(0, 4));
        JLabel formato = new JLabel("Transições por linha (origem, leitura, destino, escrita, D/E), separadas por espaços");
        formato.setLabelFor(regras);
        editor.add(formato, BorderLayout.NORTH);
        editor.add(new JScrollPane(regras), BorderLayout.CENTER);
        historico.setEditable(false);
        JPanel painelHistorico = new JPanel(new BorderLayout(0, 4));
        painelHistorico.add(new JLabel("Histórico de passos"), BorderLayout.NORTH);
        painelHistorico.add(new JScrollPane(historico), BorderLayout.CENTER);
        JPanel paineis = new JPanel(new GridLayout(1, 2, 8, 0));
        paineis.add(editor);
        paineis.add(painelHistorico);
        conteudo.add(paineis, BorderLayout.CENTER);

        JButton carregar = new JButton("Carregar / reiniciar");
        carregar.addActionListener(evento -> {
            try {
                maquina = new MaquinaTuring(conjunto(estados), conjunto(entrada), conjunto(alfabeto),
                        branco.getText().strip(), inicial.getText().strip(), aceita.getText().strip(),
                        rejeita.getText().strip(), lerRegras(), elementos(cadeia.getText()));
                historico.setText("Máquina carregada.\n");
                atualizar();
            } catch (IllegalArgumentException erro) {
                JOptionPane.showMessageDialog(janela, erro.getMessage(), "Definição inválida", JOptionPane.ERROR_MESSAGE);
            }
        });
        passo.setEnabled(false);
        passo.addActionListener(evento -> {
            executarPasso();
            atualizar();
        });
        JButton executar = new JButton("Executar até 1.000 passos");
        executar.addActionListener(evento -> {
            if (maquina == null) {
                return;
            }
            for (int i = 0; i < 1000 && maquina.getSituacao() == MaquinaTuring.Situacao.EM_EXECUCAO; i++) {
                executarPasso();
            }
            if (maquina.getSituacao() == MaquinaTuring.Situacao.EM_EXECUCAO) {
                historico.append("Limite de 1.000 passos atingido. A execução pode continuar.\n");
            }
            atualizar();
        });
        JButton exemplo = new JButton("Carregar exemplo");
        exemplo.addActionListener(evento -> {
            estados.setText("inicio busca volta confere aceita rejeita");
            entrada.setText("0 1");
            alfabeto.setText("0 1 X Y _");
            branco.setText("_");
            inicial.setText("inicio");
            aceita.setText("aceita");
            rejeita.setText("rejeita");
            cadeia.setText("0 0 1 1");
            regras.setText(REGRAS_EXEMPLO);
            carregar.doClick(0);
        });
        JButton limpar = new JButton("Limpar");
        limpar.addActionListener(evento -> {
            for (JTextField campo : List.of(estados, entrada, alfabeto, branco, inicial, aceita, rejeita, cadeia)) {
                campo.setText("");
            }
            regras.setText("");
            historico.setText("");
            maquina = null;
            situacao.setText("Carregue uma máquina para iniciar.");
            ultima.setText(" ");
            celulas.removeAll();
            celulas.revalidate();
            celulas.repaint();
            passo.setEnabled(false);
        });

        JPanel controles = new JPanel();
        controles.add(carregar);
        controles.add(passo);
        controles.add(executar);
        controles.add(exemplo);
        controles.add(limpar);
        JPanel configuracao = new JPanel(new GridLayout(0, 1));
        configuracao.add(situacao);
        configuracao.add(ultima);
        configuracao.add(celulas);
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.add(controles, BorderLayout.NORTH);
        rodape.add(configuracao, BorderLayout.CENTER);
        conteudo.add(rodape, BorderLayout.SOUTH);
        janela.setContentPane(conteudo);
        janela.pack();
        janela.setLocationRelativeTo(null);
        janela.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Simulador().abrir());
    }
}
