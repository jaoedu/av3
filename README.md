# AV3 Padrões Comportamentais no MediClinic

Implementação do padrão Memento para salvar e restaurar versões do texto de um
prontuário no exemplo acadêmico MediClinic. O histórico é mantido em memória.

## Equipe

| Aluno | Padrão individual | Situação |
| --- | --- | --- |
| João Mota | Memento | Implementado e testado |
| Júlio César | A informar | Aguardando definição |
| João Paulo | A informar | Aguardando definição |
| João Castelo | A informar | Aguardando definição |

O número do grupo e a data de entrega ainda não foram informados. Os demais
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

Resultado esperado dos testes: `10 testes aprovados`. Na seção Memento da
demonstração, após escrever Entrada 1 e Entrada 2, desfazer restaura Entrada 1.
O script gera classes em `out/`, ignorado pelo Git. Ele não instala pacotes.

## Estrutura do Memento

| Papel | Arquivo | Responsabilidade |
| --- | --- | --- |
| Originator | `src/br/edu/clinica/model/Prontuario.java` | Mantém texto e cria/restaura snapshots |
| Memento | `Prontuario.Snapshot`, no mesmo arquivo | Estado imutável com conteúdo privado |
| Caretaker | `src/br/edu/clinica/service/HistoricoProntuario.java` | Guarda snapshots em uma pilha sem ler o conteúdo |
| Integração | `src/br/edu/clinica/service/ProntuarioService.java` | Preserva escrever/desfazer e saída do console |
| Demonstração | `src/br/edu/clinica/controller/AtendimentoController.java` | Executa cenário no fluxo existente |

Cada edição salva o estado anterior. Desfazer restaura a última versão salva,
inclusive o texto inicial vazio. Texto nulo é rejeitado antes de modificar o
histórico; snapshots de outro prontuário também são rejeitados.

Leia o [relatório individual](docs/relatorio-joao-mota.md) e as
[evidências de validação](docs/validacao.md). A análise de um segundo padrão
depende da implementação real de um colega e ainda está pendente.

## Limitações e entrega

Sem refazer, persistência, limite de versões ou sincronização entre threads.
O uso previsto é uma única sessão de console com dados fictícios. Não é um
sistema de prontuário para produção; consulte [SECURITY.md](SECURITY.md).

Para concluir a entrega coletiva, faltam os três padrões dos colegas, suas
instruções e relatórios e a análise cruzada de cada integrante. O acesso ao
repositório privado deve ser concedido aos colegas e ao professor quando necessário.
Nenhum commit de autoria dos alunos foi fabricado.
