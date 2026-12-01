public class Transicao {
    public String proximoEstado;
    public String escrever;
    public char direcao; // 'D' = direita, 'E' = esquerda

    public Transicao(String proximoEstado, String escrever, char direcao) {
        this.proximoEstado = proximoEstado;
        this.escrever = escrever;
        this.direcao = direcao;
    }
}
