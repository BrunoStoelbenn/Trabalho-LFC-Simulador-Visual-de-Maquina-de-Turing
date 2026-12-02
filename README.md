# Simulador Visual de Máquina de Turing

Trabalho da disciplina de Linguagens Formais e Compiladores (UNISC).

## Integrantes

- Ana Caroline Werle de Barros
- Anna Luiza Schmitt dos Santos
- Bruno Cassiano Stoelbenn
- Geórgia Gonçalves da Rosa Leipelt
- Giovana da Costa Borges
- Igor de Souza Steffens

## Funcionalidades

- Edição dos estados, alfabetos, símbolo branco, transições e cadeia de entrada.
- Validação da definição e da entrada, incluindo regras duplicadas para o mesmo par de estado e símbolo.
- Execução passo a passo, contínua com velocidade ajustável ou em lotes de até 1.000 passos.
- Visualização da fita com a posição do cabeçote, o estado atual e o histórico de transições.

## Como executar

Requer JDK 17 ou superior. Na raiz do projeto, execute:

```powershell
javac -encoding UTF-8 -d out src/*.java
java -cp out Simulador
```

Edite a definição à esquerda e informe a cadeia de teste à direita. Separe
estados e símbolos por espaços. Deixe o campo da cadeia vazio para testar
a palavra vazia. Informe uma transição por linha na ordem
`origem leitura destino escrita direção`, com `D` para direita e `E` para
esquerda. Clique em **Carregar / reiniciar** para aplicar os dados ou voltar
ao início da simulação. Use **Próximo passo** para aplicar uma transição ou
**Executar** para avançar até pausar ou chegar a uma condição de parada.
Ao editar a definição ou a cadeia, carregue novamente para liberar a execução.
**Restaurar exemplo** preenche e carrega a máquina de exemplo. **Limpar tudo**
esvazia a definição, a cadeia e o histórico.

A fita se estende nas duas direções. A entrada começa na posição 0 e as
demais posições começam em branco. Ao alcançar um estado final, a máquina
aceita ou rejeita. Em um estado sem regra aplicável, ela para sem aceitar
e a interface indica o par de estado e símbolo sem regra. O histórico registra
as transições aplicadas. Use **Até 1.000 passos**
para avançar em lote. Se atingir o limite, a máquina pode continuar a partir
da configuração atual.

A máquina de exemplo reconhece a linguagem 0ⁿ1ⁿ para n ≥ 0.
Teste `0 0 1 1`, `0 0 1` e a cadeia vazia.
