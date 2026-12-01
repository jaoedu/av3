# AV3 — Padrões Comportamentais: Template Method

Aluno: Júlio César

Grupo: 10

Padrão implementado: Template Method

Padrão analisado: Memento — João Mota

Data de entrega: 02/12/2026

Relatório individual da implementação do Template Method, elaborado com auxílio de IA. A compilação integral, as duas suítes e a demonstração integrada foram executadas novamente em 01/12/2026, conforme as evidências da seção 4. O escopo de Júlio César é exclusivamente o Template Method; o Memento de João Mota é analisado sem alterações em sua implementação, testes ou documentos.

## 1. Problema identificado

No MediClinic, o arquivo original `src/br/edu/clinica/service/RelatorioService.java` possuía o método `gerarRelatorioConsulta()`, que apenas imprimia uma mensagem indicando a geração de relatório. O próprio comentário indicava a necessidade de criar um esqueleto com cabeçalho, corpo e rodapé, com subclasses para consulta e prescrição. O sistema ainda não possuía uma estrutura reutilizável para esses relatórios. Criar cada tipo de relatório de maneira independente poderia causar repetição e inconsistência na ordem das etapas.

## 2. Justificativa

O Template Method define, em uma superclasse, a sequência de um algoritmo e permite que subclasses especializem etapas específicas. Neste caso, todos os relatórios devem possuir as mesmas etapas, mas o conteúdo depende do tipo de registro. A herança e a sobrescrita do método abstrato permitem essa variação sem duplicar o esqueleto. O método final impede que subclasses alterem a sequência definida.

## 3. Estrutura da solução

Os arquivos de serviço abaixo estão em `src/br/edu/clinica/service/`.

| Classe | Papel |
| --- | --- |
| RelatorioTemplate | Classe abstrata que fixa a sequência da geração |
| RelatorioConsulta | Classe concreta que monta o corpo com os dados do modelo Consulta |
| RelatorioPrescricao | Classe concreta que monta o corpo com o texto do modelo Prescricao |
| RelatorioService | Integra as classes ao serviço existente |
| RelatorioController | Cliente que demonstra ambos os tipos de relatório no console; localizado em `src/br/edu/clinica/controller/` |

Trecho de `RelatorioTemplate.java`:

```java
public final String gerar() {
    return cabecalho() + "\n" + corpo() + "\n" + rodape();
}

protected abstract String corpo();
```

O método `gerar()` é público e final. O cabeçalho e o rodapé são métodos privados compartilhados. O corpo é protegido e abstrato, portanto cada classe concreta fornece sua implementação.

Trecho de `RelatorioPrescricao.java`:

```java
@Override
protected String corpo() {
    return "Tipo: Prescrição\nDescrição: " + prescricao.getTextoPadronizado();
}
```

A classe RelatorioConsulta segue o mesmo contrato e usa os getters de Consulta para nome do paciente, nome do médico, data e estado. Os modelos existentes foram preservados. Não há interface adicional, pois a classe abstrata já estabelece o contrato.

## 4. Funcionamento e validação

Ao executar `ClinicaMain`, o controlador chama `RelatorioService`, que cria o relatório concreto e invoca `gerar()`. O método monta as três partes em ordem. A demonstração emprega somente dados fictícios.

Saída observada para prescrição na demonstração integrada:

```text
=== MediClinic | Relatório ===
Tipo: Prescrição
Descrição: Exemplo acadêmico
=== Fim do relatório ===
```

### 4.1 Ambiente e revisão validados

- Data da nova execução: 01/12/2026, das 14h23min50s às 14h24min, fuso America/Maceio (UTC−03:00).
- Repositório: `https://github.com/jaoedu/av3.git`.
- Branch: `av3-template-method-julio`.
- Commit do código Java validado: `57a833c272db7951fc0587b0dbf8695f2ae70561`; a conclusão posterior modifica somente a documentação e as evidências do Template Method.
- Referência da main no clone: `0f22045722945419cfcd55bb3f55e57a2b485794`.
- Sistema: macOS 27.2.1, build 26B131, host arm64.
- Ferramentas: Microsoft OpenJDK `21.0.8+9-LTS`; `javac 21.0.8`.
- Compilação: alvo Java 17, UTF-8, `-Xlint:all` e `-Werror`, sem bibliotecas externas.

Foram compilados os 29 arquivos Java de produção e, em seguida, todos os fontes junto dos dois arquivos de teste, em diretórios de saída novos e separados para evitar reutilizar classes antigas. Os dois comandos terminaram com código de saída 0, sem warnings ou erros. A [transcrição da validação](evidencias-julio-template-method.log) registra a versão do JDK, a lista explícita de fontes, as saídas e os códigos de retorno.

### 4.2 Comandos para reproduzir

Na raiz do clone, com `java` e `javac` do JDK 21 no PATH, os comandos equivalentes aos executados são apresentados abaixo. Nesta validação foram usados diretórios novos sob `out/` para o build e os testes; seus nomes exatos constam na transcrição.

```sh
mkdir -p out
find src -name '*.java' -print0 | xargs -0 javac --release 17 -encoding UTF-8 -Xlint:all -Werror -d out
find src tests -name '*.java' -print0 | xargs -0 javac --release 17 -encoding UTF-8 -Xlint:all -Werror -d out
java -ea -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp out br.edu.clinica.ProntuarioMementoTest
java -ea -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp out br.edu.clinica.RelatorioTemplateTest
java -ea -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp out br.edu.clinica.main.ClinicaMain
git diff --check
git diff --check origin/main
```

No Windows, o comando documentado continua sendo `powershell -NoProfile -File scripts/verificar.ps1 -Modo Test`. O script foi inspecionado: ele executa Memento e Template Method e interrompe em caso de falha. Não foi executado nesta validação, pois PowerShell não está instalado no ambiente macOS utilizado.

### 4.3 Resultados reais dos testes

| Verificação | Resultado observado | Código de saída |
| --- | --- | --- |
| Compilação dos 29 fontes de produção | Aprovada, sem warnings | 0 |
| Compilação integral de produção e testes | Aprovada, sem warnings | 0 |
| `ProntuarioMementoTest` — João Mota | `10 testes aprovados` | 0 |
| `RelatorioTemplateTest` — Júlio César | `4 testes Template Method aprovados` | 0 |
| `ClinicaMain` — demonstração integrada | Executada até o exemplo Visitor, sem exceções | 0 |

Total da suíte existente na branch: **14 cenários aprovados, nenhuma falha**. O inventário de `tests/` contém somente as duas classes executadas; não há Maven, Gradle ou suíte adicional configurada.

A classe `tests/br/edu/clinica/RelatorioTemplateTest.java` verifica:

1. Relatório de consulta completo, com conteúdo e ordem exatos.
2. Relatório de prescrição completo, com conteúdo e ordem exatos.
3. Uma nova subclasse preserva a estrutura definida.
4. Entradas nulas para consulta e prescrição são rejeitadas.

Saída real da suíte Template Method:

```text
OK: relatório de consulta completo e ordenado
OK: relatório de prescrição completo e ordenado
OK: extensão do template preserva a estrutura
OK: consulta e prescrição nulas são rejeitadas
4 testes Template Method aprovados
```

Os dez cenários do Memento também passaram: restauração de versões e do estado inicial; texto nulo sem alteração de estado/histórico; edição após desfazer; snapshot independente e reutilizável; rejeição de snapshot de outro prontuário; snapshot nulo; histórico vazio; serviços com históricos separados; texto vazio válido; e exigência de prontuário no histórico.

Na demonstração integrada, consulta e prescrição foram emitidas com cabeçalho, corpo e rodapé. O Memento escreveu duas entradas e restaurou a primeira:

```text
[Service] Prontuário agora: Entrada 1: sinais vitais estáveis
[Service] Prontuário agora: Entrada 2: prescrição adicionada
[Service] (undo) Restaurado: Entrada 1: sinais vitais estáveis
```

### 4.4 Erros, conflitos e regressões

A revisão confirmou que `RelatorioTemplate.gerar()` é final, fixa a ordem cabeçalho → corpo → rodapé e delega somente o corpo às classes concretas. O serviço mantém a assinatura sem argumentos utilizada pelo controlador e adiciona métodos para os modelos existentes. Não foram encontrados erros bloqueantes no fluxo acadêmico revisado.

A referência main foi atualizada com `git fetch origin main av3-template-method-julio` antes da validação e permaneceu no commit registrado acima. Ela é ancestral direta da branch: `git merge-base --is-ancestor origin/main HEAD` terminou com código 0. Antes do commit documental de conclusão, `git rev-list --left-right --count origin/main...HEAD` retornou `0 1`. Não havia commits exclusivos da main, arquivos não mesclados ou marcadores de conflito nesse recorte. Nenhum conflito de código de colegas foi encontrado ou resolvido; nenhum merge foi realizado.

Os modelos, `Prontuario.java`, `HistoricoProntuario.java`, `ProntuarioService.java`, `AtendimentoController.java` e `ProntuarioMementoTest.java` permanecem idênticos, byte a byte, à main. Os documentos de João Mota, inclusive `docs/validacao.md`, também foram preservados. A comparação integral confirmou a igualdade dos 35 arquivos rastreados da main fora dos pontos próprios de integração do Template Method. Nesta conclusão, nenhum arquivo de implementação, teste ou script foi modificado.

Como verificação adicional, os fontes da main foram extraídos para uma pasta separada, compilados com os mesmos parâmetros e executados. Seus dez testes Memento passaram, e a saída completa da suíte foi idêntica à da branch. A saída da demonstração fora do bloco Template Method também foi idêntica após normalizar apenas as datas e horas variáveis geradas por `LocalDateTime.now()`. Não foi detectada regressão nesses cenários.

A checagem inicial da branch apontou quatro espaços finais no cabeçalho deste relatório, usados como quebras Markdown. Eles foram substituídos por linhas em branco. As checagens finais de whitespace e integridade do diff passaram; a transcrição distingue a validação dos fontes das verificações documentais.

### 4.5 Comparação com a main

| Situação | Arquivos | Finalidade |
| --- | --- | --- |
| Adicionados | `service/RelatorioTemplate.java`, `service/RelatorioConsulta.java`, `service/RelatorioPrescricao.java` | Esqueleto e especializações; caminhos relativos a `src/br/edu/clinica/` |
| Adicionado | `tests/br/edu/clinica/RelatorioTemplateTest.java` | Quatro cenários do Template Method |
| Adicionados | `docs/relatorio-julio-template-method.md`, `docs/evidencias-julio-template-method.log` | Relatório individual e resultados reais |
| Modificado | `src/br/edu/clinica/service/RelatorioService.java` | Integração com os relatórios, mantendo o método sem argumentos |
| Modificado | `src/br/edu/clinica/controller/RelatorioController.java` | Inclusão da demonstração de prescrição; Visitor preservado |
| Modificado | `scripts/verificar.ps1` | Acrescenta a suíte Template Method e mantém a execução do Memento |
| Modificado | `README.md` | Inclui a responsabilidade de Júlio, instruções e referência ao relatório |

Total em relação à main conferida: seis arquivos adicionados, quatro modificados e nenhum excluído. Os quatro pontos modificados já eram alterados pelo commit de implementação; a conclusão acrescenta a transcrição e finaliza o relatório e suas referências no README.

### 4.6 Evidências e limites da validação

O arquivo próprio [evidencias-julio-template-method.log](evidencias-julio-template-method.log) acompanha o relatório no repositório. Ele contém:

- Ambiente e compilação de produção/testes com seus códigos de saída.
- Saída das duas suítes e da demonstração integrada da branch.
- Compilação, suíte Memento e demonstração da main em pasta separada.
- Comparação das saídas, ancestralidade e inventário de preservação dos colegas.
- Identificadores Git das árvores de fontes, testes e scripts validados.
- Verificações finais de whitespace e escopo documental.

Os espaços ao final das linhas de console foram removidos somente da apresentação da transcrição, para evitar warnings de whitespace no diff. A comparação de regressão utilizou a saída original, antes dessa normalização. O código 1 da pesquisa com `rg` significa que nenhum marcador de conflito foi encontrado.

Não foram executados o script PowerShell/Windows, uma JVM Java 17, testes de concorrência, scanner de segurança ou validação clínica/de produção. `--release 17` verifica a compilação para esse alvo; a execução ocorreu no JDK 21. A suíte comprova os cenários existentes e não cobre todos os campos internos nulos dos modelos, limitação já descrita na seção 5. Os exemplos herdados de outros padrões continuam sendo pontos de partida, sem certificação de conclusão das atividades dos colegas.

A conclusão documental destina-se exclusivamente à branch `av3-template-method-julio`, com Pull Request para revisão da main. A integração na main depende de autorização posterior e não faz parte desta entrega.

## 5. Avaliação crítica

A solução centraliza a ordem das etapas, reduz a possibilidade de duplicação futura e facilita a inclusão de novos tipos de relatório. A estrutura fixa torna o resultado previsível. Antes, o serviço apenas apresentava uma mensagem; agora, há conteúdo real baseado nos modelos existentes e testes do formato.

Como limitação, o padrão depende de herança. Se cada relatório exigisse uma sequência muito diferente, a superclasse poderia se tornar rígida; composição ou Strategy poderiam ser mais adequados. O exemplo gera texto para console, sem persistência, exportação, autorização de acesso ou validação clínica completa. A rejeição de entradas nulas cobre os objetos principais, não todos os campos internos. Não é adequado a dados clínicos reais.

## 6. Análise do Memento de João Mota

### Propósito e problema

O Memento captura o estado interno de um objeto para restaurá-lo posteriormente sem expor seus detalhes ao objeto que administra o histórico. No MediClinic, permite desfazer alterações no texto do prontuário.

### Componentes reais

- `src/br/edu/clinica/model/Prontuario.java`: Originator. Mantém o texto e fornece `salvar()` e `restaurar()`. A classe interna estática `Snapshot` é o Memento; seus campos são privados e finais, e a identidade impede restaurar snapshots de outro prontuário.
- `src/br/edu/clinica/service/HistoricoProntuario.java`: Caretaker. Mantém uma pilha `Deque<Prontuario.Snapshot>` e coordena o desfazer sem acessar o conteúdo do snapshot.
- `src/br/edu/clinica/service/ProntuarioService.java`: integra o histórico ao serviço de prontuário.
- `src/br/edu/clinica/controller/AtendimentoController.java`: demonstra a escrita de duas entradas e a restauração da primeira.

Trecho de HistoricoProntuario:

```java
public boolean desfazer() {
    if (versoes.isEmpty()) { return false; }
    prontuario.restaurar(versoes.peek());
    versoes.pop();
    return true;
}
```

Antes de escrever um texto, o histórico salva o estado atual com `versoes.push(prontuario.salvar())`. Ao desfazer, restaura o último snapshot e o remove da pilha. Isso mantém a ordem inversa das alterações e preserva o encapsulamento. A suíte `ProntuarioMementoTest.java` contém dez cenários, incluindo restauração do estado vazio e rejeição de snapshot de outro prontuário.

### Avaliação da implementação

A validação de texto nulo ocorre antes de salvar uma versão, preservando tanto o estado quanto o histórico em caso de falha. A restauração verifica a identidade do prontuário antes de modificar o texto. O histórico usa `peek()` para restaurar e só então remove a versão com `pop()`, mantendo o snapshot disponível caso a restauração falhe. Como o conteúdo salvo é uma `String` imutável, edições posteriores não alteram snapshots existentes. Esses comportamentos são coerentes com o papel do Memento e foram conferidos sem modificar o código de João Mota.

Os dez testes foram executados novamente nesta entrega e passaram. O teste de texto nulo preserva o histórico; o de serviços separados verifica o isolamento; e o de origem diferente confirma que um snapshot não pode restaurar outro prontuário. O Template Method utiliza os modelos de consulta e prescrição e não depende do histórico, mantendo os dois padrões independentes.

### Quando não utilizar

O Memento não é uma boa escolha isolada para uma trilha de auditoria clínica obrigatória, persistente e imutável: o histórico atual é volátil, guarda versões na memória e remove snapshots ao desfazer. Para auditoria, seriam necessários registros persistentes, controles de acesso e mecanismos apropriados de rastreabilidade. Também não é ideal para versões muito grandes sem estratégia de armazenamento.

## Referências

- Repositório coletivo: https://github.com/jaoedu/av3
- Base do professor: https://github.com/viniciusjlc/projeto-padroes-comportamentais
- Enunciado AV3 — Padrões Comportamentais.
- Arquivos de implementação e testes citados nas seções acima.
