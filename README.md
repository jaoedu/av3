# AV3 Padrões Comportamentais no MediClinic

Implementação dos padrões Memento, Template Method, Interpreter e Chain of Responsibility
no exemplo acadêmico MediClinic. O Memento salva e restaura versões do texto de
um prontuário, o Template Method padroniza a geração de relatórios e o Chain
of Responsibility encaminha solicitações fictícias entre setores; todos são
mantidos em memória.

## Equipe

| Aluno        | Padrão individual       | Situação                  |
| ------------ | ----------------------- | ------------------------- |
| João Mota    | Memento                 | Implementado e testado    |
| Júlio César  | Template Method         | Implementado e testado    |
| João Paulo e Kevin Lucas | Interpreter | Implementação compartilhada |
| João Castelo | Chain of Responsibility | Implementado e testado    |

Grupo 10 — entrega em 02/12/2026. Os demais
exemplos herdados são pontos de partida; sua presença não significa que os
outros padrões da equipe estejam concluídos.

## Origem e repositório

Base: [projeto do professor](https://github.com/viniciusjlc/projeto-padroes-comportamentais),
commit `a6a0186d7808bdcaf7b8f97da6e4fd651bae8c1e`.
A pasta `av3` é o repositório local do trabalho, com o histórico original preservado.
O remoto `upstream` identifica a base do professor. O remoto `origin` aponta para
o [repositório coletivo da equipe](https://github.com/jaoedu/av3), criado como privado.
Não foi encontrada licença explícita na base; verificar as condições de
redistribuição com o professor antes da publicação.

## Executar no Windows

Java puro, sem bibliotecas externas. Usar JDK 21 com `java` e `javac` no PATH;
o build gera bytecode compatível com Java 17. A configuração IntelliJ herdada
indica JDK 22; pode ser necessário selecionar o JDK disponível no IDE.

Nesta máquina foi autorizado e baixado um JDK portátil Temurin 21.0.13.1+2.
Para usá-lo somente na sessão PowerShell atual:

```powershell
$env:PATH = (Join-Path $env:LOCALAPPDATA 'av3-tools\jdk-21.0.13.1+2\bin') + ';' + $env:PATH
```

Dentro da pasta `av3`:

```powershell
# Compilação e lint com warnings tratados como erros
powershell -NoProfile -File scripts/verificar.ps1 -Modo Build
# Suíte automatizada sem JUnit ou dependências adicionais
powershell -NoProfile -File scripts/verificar.ps1 -Modo Test
# Demonstração integrada com todos os exemplos herdados
powershell -NoProfile -File scripts/verificar.ps1 -Modo Run
```

Resultado esperado: `10 testes aprovados` no Memento, `4 testes Template
Method aprovados` e `6 testes de Chain of Responsibility aprovados`. Na seção
Memento da demonstração, após escrever Entrada 1 e Entrada 2, desfazer
restaura Entrada 1. O script gera classes em `out/`, ignorado pelo Git. Ele
não instala pacotes.

## Estrutura do Memento

| Papel        | Arquivo                                                    | Responsabilidade                                 |
| ------------ | ---------------------------------------------------------- | ------------------------------------------------ |
| Originator   | `src/br/edu/clinica/model/Prontuario.java`                 | Mantém texto e cria/restaura snapshots           |
| Memento      | `Prontuario.Snapshot`, no mesmo arquivo                    | Estado imutável com conteúdo privado             |
| Caretaker    | `src/br/edu/clinica/service/HistoricoProntuario.java`      | Guarda snapshots em uma pilha sem ler o conteúdo |
| Integração   | `src/br/edu/clinica/service/ProntuarioService.java`        | Preserva escrever/desfazer e saída do console    |
| Demonstração | `src/br/edu/clinica/controller/AtendimentoController.java` | Executa cenário no fluxo existente               |

Cada edição salva o estado anterior. Desfazer restaura a última versão salva,
inclusive o texto inicial vazio. Texto nulo é rejeitado antes de modificar o
histórico; snapshots de outro prontuário também são rejeitados.

## Estrutura do Chain of Responsibility

João Castelo implementou o encaminhamento em cadeia para demonstrar a passagem
de uma solicitação fictícia entre triagem, clínico geral e especialista. O tipo
de encaminhamento fica separado do modelo `Paciente`; nenhum critério clínico é
inferido pelo programa.

| Papel               | Arquivo ou classe                                              | Responsabilidade                                                           |
| ------------------- | -------------------------------------------------------------- | -------------------------------------------------------------------------- |
| Solicitação         | `SolicitacaoEncaminhamento` e `TipoEncaminhamento`             | Mantêm paciente e tipo didático, rejeitando valores nulos                  |
| Handler base        | `EncaminhamentoHandler`                                        | Atende ou repassa a solicitação ao próximo handler                         |
| Handlers concretos  | `TriagemHandler`, `ClinicoGeralHandler`, `EspecialistaHandler` | Atendem os tipos correspondentes                                           |
| Cadeia e integração | `EncaminhamentoService`, `AtendimentoController`               | Montam a sequência e demonstram cada destino e ausência de correspondência |

Para verificar esta parte, execute o comando de testes acima. O teste dedicado
confirma atendimento por cada handler, passagem ao próximo, ausência de handler
e rejeição de paciente ou tipo nulos. A demonstração integrada também exercita
os quatro cenários.

Leia os relatórios individuais: [João Mota — Memento](docs/relatorio-joao-mota.md),
[Júlio César — Template Method](docs/relatorio-julio-template-method.md) e
[João Castelo — Chain of Responsibility](docs/relatorio-joao-castelo.md),
além das [evidências de validação](docs/validacao.md). Ainda estão pendentes:
os relatórios individuais do Interpreter, e a análise do Chain of
Responsibility na seção correspondente do relatório do João Mota.

## Limitações e entrega

Sem refazer, persistência, limite de versões ou sincronização entre threads.
O uso previsto é uma única sessão de console com dados fictícios. Não é um
sistema de prontuário para produção; consulte [SECURITY.md](SECURITY.md).

Para concluir a entrega coletiva, faltam os relatórios individuais do Interpreter e a análise do Chain of Responsibility na seção
correspondente do relatório do João Mota. O acesso ao
repositório privado deve ser concedido aos colegas e ao professor quando necessário.
Nenhum commit de autoria dos alunos foi fabricado.

## Template Method — relatórios (Júlio César)

O método final `RelatorioTemplate.gerar()` fixa a ordem cabeçalho, corpo e rodapé.
As classes `RelatorioConsulta` e `RelatorioPrescricao` especializam somente o corpo,
usando os modelos existentes. O `RelatorioService` integra os tipos de relatório
ao `RelatorioController`, sem alterações no Memento. Dados da demonstração fictícios.

No Windows, o script de testes acima executa as duas suítes. Em macOS/Linux,
na raiz do repositório com JDK 21:

```sh
mkdir -p out
find src tests -name '*.java' -print0 | xargs -0 javac --release 17 -encoding UTF-8 -Xlint:all -Werror -d out
java -cp out br.edu.clinica.RelatorioTemplateTest
java -cp out br.edu.clinica.ProntuarioMementoTest
java -cp out br.edu.clinica.EncaminhamentoChainTest
java -cp out br.edu.clinica.main.ClinicaMain
```

Resultado esperado: 4 testes Template Method aprovados e 10 testes Memento aprovados.
Em 01/12/2026, no commit `57a833c`, a compilação integral, os 14 cenários das duas
suítes e a demonstração integrada passaram em um clone com Microsoft OpenJDK
21.0.8 no macOS, com `--release 17 -Xlint:all -Werror`. O código e os testes do
Memento foram preservados. O script PowerShell/Windows foi inspecionado, mas
não executado nesse ambiente; consulte os resultados e limites no relatório.
Os 14 cenários e a demonstração foram executados novamente em 01/12/2026 antes
da conclusão do relatório, com os mesmos resultados e os arquivos dos colegas preservados.
Ver [relatório individual](docs/relatorio-julio-template-method.md) e
[transcrição da validação](docs/evidencias-julio-template-method.log).

## Interpreter — prescrições fictícias (Kevin Lucas e João Paulo)

Kevin Lucas: `ExpressaoQuantidade`, `ExpressaoIntervalo`, `ExpressaoDuracao` e seus testes unitários. João Paulo: composição `ExpressaoPrescricao`, modelo `PrescricaoInterpretada`, integração com serviço/controlador e testes de integração, conforme o patch em `docs/interpreter/`.

A gramática aceita inteiros positivos sem zeros à esquerda, intervalo com números iguais (`N/Nh`) e a palavra `por`. Exemplo: `1cp 8/8h por 5d` resulta em quantidade 1, intervalo 8 horas e duração 5 dias. Entradas inválidas lançam `IllegalArgumentException`. Uso exclusivamente acadêmico, sem validação clínica.

O modo Test do script executa os 15 cenários unitários e os 11 de integração, além das suítes existentes. O modo Run demonstra o resultado no console. Em Linux/macOS, após a compilação indicada acima:

```sh
java -cp out br.edu.clinica.ExpressaoQuantidadeTest
java -cp out br.edu.clinica.ExpressaoIntervaloTest
java -cp out br.edu.clinica.ExpressaoDuracaoTest
java -cp out br.edu.clinica.PrescricaoInterpreterTest
```
