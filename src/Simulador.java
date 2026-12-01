import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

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

    // Paleta de cores
    private static final Color COR_FUNDO = new Color(244, 246, 249);
    private static final Color COR_CARTAO = Color.WHITE;
    private static final Color COR_BORDA = new Color(214, 220, 229);
    private static final Color COR_TEXTO = new Color(30, 41, 59);
    private static final Color COR_TEXTO_SUAVE = new Color(100, 116, 139);
    private static final Color COR_PRIMARIA = new Color(37, 99, 235);
    private static final Color COR_CABECOTE_FUNDO = new Color(239, 246, 255);
    private static final Color COR_SUCESSO = new Color(22, 163, 74);
    private static final Color COR_ERRO = new Color(220, 38, 38);

    // Fontes
    private static final Font FONTE_UI = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font FONTE_UI_NEGRITO = new Font("SansSerif", Font.BOLD, 13);
    private static final Font FONTE_TITULO = new Font("SansSerif", Font.BOLD, 18);
    private static final Font FONTE_DESTAQUE = new Font("SansSerif", Font.BOLD, 15);
    private static final Font FONTE_MONO = new Font("Monospaced", Font.PLAIN, 13);
    private static final Font FONTE_CELULA = new Font("Monospaced", Font.BOLD, 24);

    // Campos de configuração
    private final JTextField estados = criarCampoTexto("inicio busca volta confere aceita rejeita");
    private final JTextField entrada = criarCampoTexto("0 1");
    private final JTextField alfabeto = criarCampoTexto("0 1 X Y _");
    private final JTextField branco = criarCampoTexto("_");
    private final JTextField inicial = criarCampoTexto("inicio");
    private final JTextField aceita = criarCampoTexto("aceita");
    private final JTextField rejeita = criarCampoTexto("rejeita");
    private final JTextField cadeia = criarCampoTexto("0 0 1 1");

    // Componentes de simulação
    private final JTextArea historico = new JTextArea(8, 30);
    private final JTextArea regras = new JTextArea(REGRAS_EXEMPLO, 14, 40);
    private final JLabel lblEstado = new JLabel("-");
    private final JLabel lblPassos = new JLabel("0");
    private final JLabel lblSituacao = new JLabel("Aguardando carregamento");
    private final JLabel lblExplicacao = new JLabel("Clique em \"Carregar / Reiniciar\" para preparar a fita.");
    private final JButton btnPasso = criarBotao("Próximo passo", false);
    private final JButton btnPlayPause = criarBotao("Play", false);
    private final JSlider sliderVelocidade = new JSlider(80, 1200, 450);
    private final JPanel painelCelulas = new JPanel(new GridLayout(1, 11, 8, 0));

    private MaquinaTuring maquina;
    private Timer timerAnimacao;

    private static JTextField criarCampoTexto(String texto) {
        JTextField campo = new JTextField(texto);
        campo.setFont(FONTE_MONO);
        campo.setForeground(COR_TEXTO);
        campo.setBorder(new CompoundBorder(
                new LineBorder(COR_BORDA, 1, true),
                new EmptyBorder(6, 8, 6, 8)));
        return campo;
    }

    private static JButton criarBotao(String texto, boolean primario) {
        JButton botao = new JButton(texto);
        botao.setFont(FONTE_UI_NEGRITO);
        botao.setFocusPainted(false);
        botao.setContentAreaFilled(false);
        botao.setOpaque(true);
        botao.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botao.setBorder(new CompoundBorder(
                new LineBorder(primario ? COR_PRIMARIA : COR_BORDA, 1, true),
                new EmptyBorder(7, 14, 7, 14)));
        if (primario) {
            botao.setBackground(COR_PRIMARIA);
            botao.setForeground(Color.WHITE);
        } else {
            botao.setBackground(Color.WHITE);
            botao.setForeground(COR_TEXTO);
        }
        return botao;
    }

    private static JPanel criarCartao(String titulo) {
        JPanel cartao = new JPanel(new BorderLayout(0, 8));
        cartao.setBackground(COR_CARTAO);
        cartao.setBorder(new CompoundBorder(
                new LineBorder(COR_BORDA, 1, true),
                new EmptyBorder(12, 14, 12, 14)));

        if (titulo != null && !titulo.isBlank()) {
            JLabel rotulo = new JLabel(titulo);
            rotulo.setFont(FONTE_UI_NEGRITO);
            rotulo.setForeground(COR_TEXTO_SUAVE);
            cartao.add(rotulo, BorderLayout.NORTH);
        }
        return cartao;
    }

    private static JPanel criarBlocoIndicador(String titulo, JLabel valor) {
        JPanel bloco = new JPanel(new BorderLayout(0, 4));
        bloco.setBackground(new Color(248, 250, 252));
        bloco.setBorder(new CompoundBorder(
                new LineBorder(COR_BORDA, 1, true),
                new EmptyBorder(8, 12, 8, 12)));

        JLabel rotulo = new JLabel(titulo);
        rotulo.setFont(new Font("SansSerif", Font.PLAIN, 11));
        rotulo.setForeground(COR_TEXTO_SUAVE);

        valor.setFont(FONTE_DESTAQUE);
        valor.setForeground(COR_TEXTO);

        bloco.add(rotulo, BorderLayout.NORTH);
        bloco.add(valor, BorderLayout.CENTER);
        return bloco;
    }

    private static void adicionarCampo(JPanel painel, String nome, JTextField campo) {
        JPanel grupo = new JPanel(new BorderLayout(0, 4));
        grupo.setOpaque(false);
        JLabel rotulo = new JLabel(nome);
        rotulo.setFont(FONTE_UI);
        rotulo.setForeground(COR_TEXTO_SUAVE);
        rotulo.setLabelFor(campo);
        grupo.add(rotulo, BorderLayout.NORTH);
        grupo.add(campo, BorderLayout.CENTER);
        painel.add(grupo);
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
            resultado.add(new MaquinaTuring.Transicao(
                    partes[0], partes[1], partes[2], partes[3], partes[4].charAt(0)));
        }
        return resultado;
    }

    private void pararAnimacao() {
        if (timerAnimacao != null && timerAnimacao.isRunning()) {
            timerAnimacao.stop();
        }
        btnPlayPause.setText("Play");
    }

    private void atualizar() {
        lblEstado.setText(maquina.getEstado());
        lblPassos.setText(Long.toString(maquina.getPassos()));

        String textoSituacao = switch (maquina.getSituacao()) {
            case EM_EXECUCAO -> "Em execução";
            case ACEITA -> "Cadeia aceita";
            case REJEITADA -> "Cadeia rejeitada";
            case SEM_TRANSICAO -> "Parada (sem transição)";
        };
        lblSituacao.setText(textoSituacao);
        lblSituacao.setForeground(switch (maquina.getSituacao()) {
            case EM_EXECUCAO -> COR_PRIMARIA;
            case ACEITA -> COR_SUCESSO;
            case REJEITADA, SEM_TRANSICAO -> COR_ERRO;
        });

        MaquinaTuring.Transicao regra = maquina.getUltimaTransicao();
        if (regra == null) {
            lblExplicacao.setText("Máquina pronta no estado inicial \"" + maquina.getEstado()
                    + "\". Clique em \"Próximo passo\" ou \"Play\".");
        } else {
            String dirTexto = regra.direcao() == 'D' ? "Direita (D)" : "Esquerda (E)";
            lblExplicacao.setText("<html>No estado <b>" + regra.origem()
                    + "</b>, leu <b>" + regra.ler()
                    + "</b> &rarr; escreveu <b>" + regra.escrever()
                    + "</b>, moveu para a <b>" + dirTexto
                    + "</b> e foi para o estado <b>" + regra.destino() + "</b>.</html>");
        }

        Fita fita = maquina.getFita();
        long cabecote = fita.getCabecote();
        painelCelulas.removeAll();

        for (long posicao = cabecote - 5; posicao <= cabecote + 5; posicao++) {
            boolean ativa = (posicao == cabecote);
            JPanel celula = new JPanel(new BorderLayout(0, 4));
            celula.setBackground(ativa ? COR_CABECOTE_FUNDO : Color.WHITE);
            celula.setBorder(new CompoundBorder(
                    new LineBorder(ativa ? COR_PRIMARIA : COR_BORDA, ativa ? 2 : 1, true),
                    new EmptyBorder(8, 4, 8, 4)));

            JLabel indice = new JLabel(Long.toString(posicao), SwingConstants.CENTER);
            indice.setFont(new Font("SansSerif", Font.PLAIN, 11));
            indice.setForeground(ativa ? COR_PRIMARIA : COR_TEXTO_SUAVE);

            JLabel simbolo = new JLabel(fita.ler(posicao), SwingConstants.CENTER);
            simbolo.setFont(FONTE_CELULA);
            simbolo.setForeground(ativa ? COR_PRIMARIA : COR_TEXTO);

            JLabel seta = new JLabel(ativa ? "▲ LER" : " ", SwingConstants.CENTER);
            seta.setFont(new Font("SansSerif", Font.BOLD, 10));
            seta.setForeground(COR_PRIMARIA);

            celula.add(indice, BorderLayout.NORTH);
            celula.add(simbolo, BorderLayout.CENTER);
            celula.add(seta, BorderLayout.SOUTH);
            painelCelulas.add(celula);
        }

        painelCelulas.revalidate();
        painelCelulas.repaint();

        boolean executando = maquina.getSituacao() == MaquinaTuring.Situacao.EM_EXECUCAO;
        btnPasso.setEnabled(executando);
        btnPlayPause.setEnabled(executando);
        if (!executando) {
            pararAnimacao();
        }
    }

    private void executarPasso() {
        maquina.passo();
        var regra = maquina.getUltimaTransicao();
        if (regra != null) {
            historico.append("%d. (%s, %s) → (%s, %s, %c)%n".formatted(
                    maquina.getPassos(), regra.origem(), regra.ler(),
                    regra.destino(), regra.escrever(), regra.direcao()));
            historico.setCaretPosition(historico.getDocument().getLength());
        }
    }

    private void abrir() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        JFrame janela = new JFrame("Simulador de Máquina de Turing");
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel raiz = new JPanel(new BorderLayout(0, 10));
        raiz.setBackground(COR_FUNDO);
        raiz.setBorder(new EmptyBorder(12, 16, 12, 16));

        JLabel titulo = new JLabel("Simulador de Máquina de Turing");
        titulo.setFont(FONTE_TITULO);
        titulo.setForeground(COR_TEXTO);
        raiz.add(titulo, BorderLayout.NORTH);

        // Botões principais
        JButton btnCarregar = criarBotao("Carregar / Reiniciar", true);
        JButton btnExecutar = criarBotao("Até 1.000 passos", false);
        JButton btnExemplo = criarBotao("Restaurar exemplo", false);
        JButton btnLimpar = criarBotao("Limpar tudo", false);

        btnPasso.setEnabled(false);
        btnPlayPause.setEnabled(false);

        sliderVelocidade.setOpaque(false);
        sliderVelocidade.setInverted(true);
        sliderVelocidade.setPreferredSize(new Dimension(130, 24));
        sliderVelocidade.setToolTipText("Velocidade do Play");
        sliderVelocidade.addChangeListener(e -> {
            if (timerAnimacao != null) {
                timerAnimacao.setDelay(sliderVelocidade.getValue());
            }
        });

        timerAnimacao = new Timer(sliderVelocidade.getValue(), e -> {
            if (maquina != null && maquina.getSituacao() == MaquinaTuring.Situacao.EM_EXECUCAO) {
                executarPasso();
                atualizar();
            } else {
                pararAnimacao();
            }
        });

        // Ações
        btnCarregar.addActionListener(evento -> {
            pararAnimacao();
            try {
                maquina = new MaquinaTuring(
                        conjunto(estados), conjunto(entrada), conjunto(alfabeto),
                        branco.getText().strip(), inicial.getText().strip(),
                        aceita.getText().strip(), rejeita.getText().strip(),
                        lerRegras(), elementos(cadeia.getText()));
                historico.setText("Máquina carregada com sucesso.\n");
                atualizar();
            } catch (IllegalArgumentException erro) {
                JOptionPane.showMessageDialog(janela, erro.getMessage(),
                        "Definição inválida", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnPasso.addActionListener(evento -> {
            pararAnimacao();
            executarPasso();
            atualizar();
        });

        btnPlayPause.addActionListener(evento -> {
            if (maquina == null || maquina.getSituacao() != MaquinaTuring.Situacao.EM_EXECUCAO) {
                return;
            }
            if (timerAnimacao.isRunning()) {
                pararAnimacao();
            } else {
                timerAnimacao.setDelay(sliderVelocidade.getValue());
                timerAnimacao.start();
                btnPlayPause.setText("Pausar");
            }
        });

        btnExecutar.addActionListener(evento -> {
            pararAnimacao();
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

        btnExemplo.addActionListener(evento -> {
            pararAnimacao();
            estados.setText("inicio busca volta confere aceita rejeita");
            entrada.setText("0 1");
            alfabeto.setText("0 1 X Y _");
            branco.setText("_");
            inicial.setText("inicio");
            aceita.setText("aceita");
            rejeita.setText("rejeita");
            cadeia.setText("0 0 1 1");
            regras.setText(REGRAS_EXEMPLO);
            btnCarregar.doClick(0);
        });

        btnLimpar.addActionListener(evento -> {
            pararAnimacao();
            for (JTextField campo : List.of(estados, entrada, alfabeto, branco, inicial, aceita, rejeita, cadeia)) {
                campo.setText("");
            }
            regras.setText("");
            historico.setText("");
            maquina = null;
            lblEstado.setText("-");
            lblPassos.setText("0");
            lblSituacao.setText("Aguardando carregamento");
            lblSituacao.setForeground(COR_TEXTO_SUAVE);
            lblExplicacao.setText("Configure a máquina ou clique em \"Restaurar exemplo\".");
            painelCelulas.removeAll();
            painelCelulas.revalidate();
            painelCelulas.repaint();
            btnPasso.setEnabled(false);
            btnPlayPause.setEnabled(false);
        });

        // ================= ABA 1: SIMULAÇÃO (APRESENTAÇÃO) =================
        JPanel abaSimulacao = new JPanel(new BorderLayout(0, 12));
        abaSimulacao.setBackground(COR_FUNDO);
        abaSimulacao.setBorder(new EmptyBorder(12, 12, 12, 12));

        // Barra superior da simulação: Cadeia de entrada + Carregar
        JPanel cartaoEntrada = criarCartao("Entrada para teste");
        JPanel linhaEntrada = new JPanel(new BorderLayout(10, 0));
        linhaEntrada.setOpaque(false);
        linhaEntrada.add(cadeia, BorderLayout.CENTER);
        JPanel botoesEntrada = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoesEntrada.setOpaque(false);
        botoesEntrada.add(btnCarregar);
        botoesEntrada.add(btnExemplo);
        linhaEntrada.add(botoesEntrada, BorderLayout.EAST);
        cartaoEntrada.add(linhaEntrada, BorderLayout.CENTER);
        abaSimulacao.add(cartaoEntrada, BorderLayout.NORTH);

        // Centro da simulação: Indicadores + Fita + Explicação + Controles
        JPanel cartaoFita = criarCartao("Fita e Execução");
        JPanel corpoFita = new JPanel(new BorderLayout(0, 12));
        corpoFita.setOpaque(false);

        JPanel indicadores = new JPanel(new GridLayout(1, 3, 12, 0));
        indicadores.setOpaque(false);
        indicadores.add(criarBlocoIndicador("ESTADO ATUAL", lblEstado));
        indicadores.add(criarBlocoIndicador("PASSOS EXECUTADOS", lblPassos));
        indicadores.add(criarBlocoIndicador("SITUAÇÃO", lblSituacao));
        corpoFita.add(indicadores, BorderLayout.NORTH);

        painelCelulas.setOpaque(false);
        painelCelulas.setPreferredSize(new Dimension(820, 104));
        corpoFita.add(painelCelulas, BorderLayout.CENTER);

        // Explicação em português claro + Controles
        JPanel rodapeFita = new JPanel(new BorderLayout(0, 10));
        rodapeFita.setOpaque(false);

        lblExplicacao.setFont(FONTE_UI);
        lblExplicacao.setForeground(COR_TEXTO);
        lblExplicacao.setOpaque(true);
        lblExplicacao.setBackground(new Color(248, 250, 252));
        lblExplicacao.setBorder(new CompoundBorder(
                new LineBorder(COR_BORDA, 1, true),
                new EmptyBorder(10, 12, 10, 12)));
        rodapeFita.add(lblExplicacao, BorderLayout.NORTH);

        JPanel barraControles = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        barraControles.setOpaque(false);
        barraControles.add(btnPasso);
        barraControles.add(btnPlayPause);
        JLabel rotuloVel = new JLabel("Velocidade:");
        rotuloVel.setFont(FONTE_UI);
        rotuloVel.setForeground(COR_TEXTO_SUAVE);
        barraControles.add(rotuloVel);
        barraControles.add(sliderVelocidade);
        barraControles.add(btnExecutar);
        rodapeFita.add(barraControles, BorderLayout.SOUTH);

        corpoFita.add(rodapeFita, BorderLayout.SOUTH);
        cartaoFita.add(corpoFita, BorderLayout.CENTER);
        abaSimulacao.add(cartaoFita, BorderLayout.CENTER);

        // Rodapé da simulação: Histórico
        historico.setFont(FONTE_MONO);
        historico.setForeground(COR_TEXTO);
        historico.setEditable(false);
        historico.setBackground(new Color(248, 250, 252));
        historico.setBorder(new EmptyBorder(6, 8, 6, 8));

        JPanel cartaoHistorico = criarCartao("Histórico de passos");
        JScrollPane scrollHistorico = new JScrollPane(historico);
        scrollHistorico.setBorder(new LineBorder(COR_BORDA, 1, true));
        cartaoHistorico.add(scrollHistorico, BorderLayout.CENTER);
        abaSimulacao.add(cartaoHistorico, BorderLayout.SOUTH);

        // ================= ABA 2: DEFINIÇÃO FORMAL =================
        JPanel abaConfig = new JPanel(new BorderLayout(0, 12));
        abaConfig.setBackground(COR_FUNDO);
        abaConfig.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel cartaoDefinicao = criarCartao("Parâmetros da Máquina (separados por espaço)");
        JPanel gradeCampos = new JPanel(new GridLayout(2, 4, 12, 10));
        gradeCampos.setOpaque(false);
        adicionarCampo(gradeCampos, "Estados", estados);
        adicionarCampo(gradeCampos, "Alfabeto de entrada", entrada);
        adicionarCampo(gradeCampos, "Alfabeto da fita", alfabeto);
        adicionarCampo(gradeCampos, "Símbolo branco", branco);
        adicionarCampo(gradeCampos, "Estado inicial", inicial);
        adicionarCampo(gradeCampos, "Estado de aceitação", aceita);
        adicionarCampo(gradeCampos, "Estado de rejeição", rejeita);
        cartaoDefinicao.add(gradeCampos, BorderLayout.CENTER);
        abaConfig.add(cartaoDefinicao, BorderLayout.NORTH);

        regras.setFont(FONTE_MONO);
        regras.setForeground(COR_TEXTO);
        regras.setBorder(new EmptyBorder(8, 10, 8, 10));

        JPanel cartaoRegras = criarCartao("Regras de Transição (origem  leitura  destino  escrita  D/E)");
        JScrollPane scrollRegras = new JScrollPane(regras);
        scrollRegras.setBorder(new LineBorder(COR_BORDA, 1, true));
        cartaoRegras.add(scrollRegras, BorderLayout.CENTER);

        JPanel rodapeConfig = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rodapeConfig.setOpaque(false);
        rodapeConfig.add(btnLimpar);
        cartaoRegras.add(rodapeConfig, BorderLayout.SOUTH);
        abaConfig.add(cartaoRegras, BorderLayout.CENTER);

        // Abas
        JTabbedPane abas = new JTabbedPane();
        abas.setFont(FONTE_UI_NEGRITO);
        abas.addTab("1. Simulação (Apresentação)", abaSimulacao);
        abas.addTab("2. Definição Formal e Regras", abaConfig);
        raiz.add(abas, BorderLayout.CENTER);

        janela.setContentPane(raiz);
        janela.setMinimumSize(new Dimension(920, 680));
        janela.pack();
        janela.setLocationRelativeTo(null);
        janela.setVisible(true);

        // Já carrega o exemplo automaticamente ao abrir para facilitar a apresentação
        btnCarregar.doClick(0);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Simulador().abrir());
    }
}