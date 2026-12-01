# Template Method — Júlio César

Grupo 10 · MediClinic AV3 · entrega em 02/12/2026

Este arquivo reúne a contribuição de Júlio César no Template Method: implementação, integração do relatório, teste completo, relatório individual e referências às evidências. O material foi elaborado com auxílio de IA e conserva o reconhecimento das implementações dos colegas.

Consolidação documental baseada na `main`, commit `474394fa2a931f2a77cb29cf5e9f757ec2e314cb`. As classes e o teste abaixo são transcrições dos arquivos existentes nessa revisão. Os links apontam para os arquivos originais a partir da raiz do repositório.

## Índice

- [Arquivos](#arquivos)
- [Resultados atuais](#resultados-atuais)
- [Classes do Template Method](#classes-do-template-method)
- [Uso no controlador](#uso-no-controlador)
- [Teste completo](#teste-completo)
- [Relatório individual original](#relatório-individual-original)
- [Log de evidências](#log-de-evidências)

## Arquivos

| Arquivo | Conteúdo da contribuição |
| --- | --- |
| [RelatorioTemplate.java](src/br/edu/clinica/service/RelatorioTemplate.java) | Classe abstrata com o método final `gerar()` e a ordem cabeçalho, corpo e rodapé |
| [RelatorioConsulta.java](src/br/edu/clinica/service/RelatorioConsulta.java) | Corpo do relatório de consulta |
| [RelatorioPrescricao.java](src/br/edu/clinica/service/RelatorioPrescricao.java) | Corpo do relatório de prescrição |
| [RelatorioService.java](src/br/edu/clinica/service/RelatorioService.java) | Integra os relatórios aos modelos existentes |
| [RelatorioController.java](src/br/edu/clinica/controller/RelatorioController.java) | Método `gerarRelatorio()` que demonstra os relatórios; arquivo compartilhado com outro exemplo |
| [RelatorioTemplateTest.java](tests/br/edu/clinica/RelatorioTemplateTest.java) | Quatro cenários automatizados do Template Method |
| [Relatório individual de Júlio César](docs/relatorio-julio-template-method.md) | Relatório completo, também transcrito adiante como registro original |
| [Evidências do Template Method](docs/evidencias-julio-template-method.log) | Transcrição completa da validação original de 01/12/2026 |

## Resultados atuais

A validação conjunta da `main` em `474394fa2a931f2a77cb29cf5e9f757ec2e314cb` já foi realizada e confirmada em 01/12/2026. O resumo abaixo registra esses resultados; a criação deste arquivo é somente documental e não executa uma nova compilação ou novos testes.

| Verificação | Resultado confirmado |
| --- | --- |
| Ambiente | Microsoft OpenJDK 21.0.8 |
| Compilação | `--release 17 -encoding UTF-8 -Xlint:all -Werror`, sem warnings ou erros |
| Inventário compilado | 35 arquivos Java de produção e 3 arquivos de teste |
| Template Method — Júlio César | 4 cenários aprovados |
| Memento — João Mota | 10 cenários aprovados |
| Chain of Responsibility — João Castelo | 6 cenários aprovados |
| Total das três suítes | 20 cenários aprovados, nenhuma falha |
| Demonstração integrada | 11 seções executadas, até Visitor, sem exceções |

A inclusão dos resultados conjuntos mostra a integração do Template Method com os demais exemplos. As implementações de Memento e Chain of Responsibility pertencem aos colegas indicados. Esta consolidação não modifica os arquivos existentes.

A execução ocorreu no JDK 21 com alvo de compilação Java 17. PowerShell/Windows e uma JVM Java 17 não foram executados nessa validação. A suíte cobre os cenários existentes do exemplo acadêmico; não representa validação clínica ou de produção.

## Classes do Template Method

O método final `RelatorioTemplate.gerar()` mantém a sequência cabeçalho → corpo → rodapé. As duas classes concretas fornecem o corpo. O serviço preserva o método sem argumentos utilizado pela demonstração e oferece os métodos que recebem `Consulta` e `Prescricao`.

### RelatorioTemplate.java

Fonte: [src/br/edu/clinica/service/RelatorioTemplate.java](src/br/edu/clinica/service/RelatorioTemplate.java).

```java
package br.edu.clinica.service;

public abstract class RelatorioTemplate {
    public final String gerar() {
        return cabecalho() + "\n" + corpo() + "\n" + rodape();
    }

    private String cabecalho() {
        return "=== MediClinic | Relatório ===";
    }

    protected abstract String corpo();

    private String rodape() {
        return "=== Fim do relatório ===";
    }
}
```

### RelatorioConsulta.java

Fonte: [src/br/edu/clinica/service/RelatorioConsulta.java](src/br/edu/clinica/service/RelatorioConsulta.java).

```java
package br.edu.clinica.service;

import br.edu.clinica.model.Consulta;
import java.util.Objects;

public class RelatorioConsulta extends RelatorioTemplate {
    private final Consulta consulta;

    public RelatorioConsulta(Consulta consulta) {
        this.consulta = Objects.requireNonNull(consulta, "Consulta obrigatória");
    }

    @Override
    protected String corpo() {
        return "Tipo: Consulta\nPaciente: " + consulta.getPaciente().getNome()
                + "\nMédico: " + consulta.getMedico().getNome()
                + "\nData: " + consulta.getDataHora()
                + "\nEstado: " + consulta.getEstado();
    }
}
```

### RelatorioPrescricao.java

Fonte: [src/br/edu/clinica/service/RelatorioPrescricao.java](src/br/edu/clinica/service/RelatorioPrescricao.java).

```java
package br.edu.clinica.service;

import br.edu.clinica.model.Prescricao;
import java.util.Objects;

public class RelatorioPrescricao extends RelatorioTemplate {
    private final Prescricao prescricao;

    public RelatorioPrescricao(Prescricao prescricao) {
        this.prescricao = Objects.requireNonNull(prescricao, "Prescrição obrigatória");
    }

    @Override
    protected String corpo() {
        return "Tipo: Prescrição\nDescrição: " + prescricao.getTextoPadronizado();
    }
}
```

### RelatorioService.java

Fonte: [src/br/edu/clinica/service/RelatorioService.java](src/br/edu/clinica/service/RelatorioService.java).

```java
package br.edu.clinica.service;

import br.edu.clinica.model.Consulta;
import br.edu.clinica.model.Medico;
import br.edu.clinica.model.Paciente;
import br.edu.clinica.model.Prescricao;
import java.time.LocalDateTime;

public class RelatorioService {
    // Mantém a demonstração original disponível, com dados fictícios.
    public void gerarRelatorioConsulta() {
        var consulta = new Consulta(new Paciente("Paciente Exemplo", "000"),
                new Medico("Médico Exemplo", "CRM-000", "Clínico"),
                LocalDateTime.of(2026, 12, 2, 10, 0));
        System.out.println(gerarRelatorioConsulta(consulta));
    }

    public String gerarRelatorioConsulta(Consulta consulta) {
        return new RelatorioConsulta(consulta).gerar();
    }

    public String gerarRelatorioPrescricao(Prescricao prescricao) {
        return new RelatorioPrescricao(prescricao).gerar();
    }
}
```

## Uso no controlador

Trecho completo do método `gerarRelatorio()` de [RelatorioController.java](src/br/edu/clinica/controller/RelatorioController.java), com a demonstração de consulta e prescrição:

```java
    public void gerarRelatorio(){
        view.titulo("Template Method — Relatórios");
        relatorioService.gerarRelatorioConsulta();
        System.out.println(relatorioService.gerarRelatorioPrescricao(
                new Prescricao("Exemplo acadêmico")));
        view.linha();
    }
```

## Teste completo

Fonte: [RelatorioTemplateTest.java](tests/br/edu/clinica/RelatorioTemplateTest.java). Os quatro cenários verificam os relatórios completos, a extensão do template e a rejeição de consulta ou prescrição nulas.

```java
package br.edu.clinica;

import br.edu.clinica.model.*;
import br.edu.clinica.service.*;
import java.time.LocalDateTime;

public class RelatorioTemplateTest {
    public static void main(String[] args) {
        var service = new RelatorioService();
        var consulta = new Consulta(new Paciente("Ana Fictícia", "000"),
                new Medico("Carlos Fictício", "CRM-000", "Clínico"),
                LocalDateTime.of(2026, 12, 2, 10, 0));
        String inicio = "=== MediClinic | Relatório ===\n";
        String fim = "\n=== Fim do relatório ===";
        igual(inicio + "Tipo: Consulta\nPaciente: Ana Fictícia\nMédico: Carlos Fictício"
                + "\nData: 2026-12-02T10:00\nEstado: AGENDADA" + fim,
                service.gerarRelatorioConsulta(consulta));
        System.out.println("OK: relatório de consulta completo e ordenado");
        igual(inicio + "Tipo: Prescrição\nDescrição: Exemplo acadêmico" + fim,
                service.gerarRelatorioPrescricao(new Prescricao("Exemplo acadêmico")));
        System.out.println("OK: relatório de prescrição completo e ordenado");
        RelatorioTemplate novoTipo = new RelatorioTemplate() {
            @Override protected String corpo() { return "Novo conteúdo"; }
        };
        igual(inicio + "Novo conteúdo" + fim, novoTipo.gerar());
        System.out.println("OK: extensão do template preserva a estrutura");
        rejeita(() -> service.gerarRelatorioConsulta(null));
        rejeita(() -> service.gerarRelatorioPrescricao(null));
        System.out.println("OK: consulta e prescrição nulas são rejeitadas");
        System.out.println("4 testes Template Method aprovados");
    }

    private static void igual(String esperado, String atual) {
        if (!esperado.equals(atual)) {
            throw new AssertionError("Relatório diferente do esperado: " + atual);
        }
    }

    private static void rejeita(Runnable acao) {
        try {
            acao.run();
        } catch (NullPointerException esperado) {
            return;
        }
        throw new AssertionError("Entrada nula deveria ser rejeitada");
    }
}
```

## Relatório individual original

O texto abaixo transcreve integralmente o [relatório individual de Júlio César](docs/relatorio-julio-template-method.md). A numeração original foi mantida; somente os níveis dos títulos e os links para as evidências foram ajustados para este arquivo na raiz. A análise do Memento integra esse relatório individual e mantém o crédito a João Mota.

> **Contexto histórico do registro:** a execução descrita neste relatório ocorreu em 01/12/2026, das 14h23min50s às 14h24min, sobre o código do commit `57a833c272db7951fc0587b0dbf8695f2ae70561`, na branch `av3-template-method-julio`, com referência da main em `0f22045722945419cfcd55bb3f55e57a2b485794`. Esse registro antecede a validação conjunta da main em `474394fa2a931f2a77cb29cf5e9f757ec2e314cb`. Seus 29 fontes, duas suítes e 14 cenários pertencem àquela revisão; os 35 fontes, três suítes e 20 cenários atuais estão resumidos acima. As menções à integração ainda pendente e à ausência de merge descrevem o momento original do relatório.

### AV3 — Padrões Comportamentais: Template Method

Aluno: Júlio César

Grupo: 10

Padrão implementado: Template Method

Padrão analisado: Memento — João Mota

Data de entrega: 02/12/2026

Relatório individual da implementação do Template Method, elaborado com auxílio de IA. A compilação integral, as duas suítes e a demonstração integrada foram executadas novamente em 01/12/2026, conforme as evidências da seção 4. O escopo de Júlio César é exclusivamente o Template Method; o Memento de João Mota é analisado sem alterações em sua implementação, testes ou documentos.

#### 1. Problema identificado

No MediClinic, o arquivo original `src/br/edu/clinica/service/RelatorioService.java` possuía o método `gerarRelatorioConsulta()`, que apenas imprimia uma mensagem indicando a geração de relatório. O próprio comentário indicava a necessidade de criar um esqueleto com cabeçalho, corpo e rodapé, com subclasses para consulta e prescrição. O sistema ainda não possuía uma estrutura reutilizável para esses relatórios. Criar cada tipo de relatório de maneira independente poderia causar repetição e inconsistência na ordem das etapas.

#### 2. Justificativa

O Template Method define, em uma superclasse, a sequência de um algoritmo e permite que subclasses especializem etapas específicas. Neste caso, todos os relatórios devem possuir as mesmas etapas, mas o conteúdo depende do tipo de registro. A herança e a sobrescrita do método abstrato permitem essa variação sem duplicar o esqueleto. O método final impede que subclasses alterem a sequência definida.

#### 3. Estrutura da solução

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

#### 4. Funcionamento e validação

Ao executar `ClinicaMain`, o controlador chama `RelatorioService`, que cria o relatório concreto e invoca `gerar()`. O método monta as três partes em ordem. A demonstração emprega somente dados fictícios.

Saída observada para prescrição na demonstração integrada:

```text
=== MediClinic | Relatório ===
Tipo: Prescrição
Descrição: Exemplo acadêmico
=== Fim do relatório ===
```

##### 4.1 Ambiente e revisão validados

- Data da nova execução: 01/12/2026, das 14h23min50s às 14h24min, fuso America/Maceio (UTC−03:00).
- Repositório: `https://github.com/jaoedu/av3.git`.
- Branch: `av3-template-method-julio`.
- Commit do código Java validado: `57a833c272db7951fc0587b0dbf8695f2ae70561`; a conclusão posterior modifica somente a documentação e as evidências do Template Method.
- Referência da main no clone: `0f22045722945419cfcd55bb3f55e57a2b485794`.
- Sistema: macOS 27.2.1, build 26B131, host arm64.
- Ferramentas: Microsoft OpenJDK `21.0.8+9-LTS`; `javac 21.0.8`.
- Compilação: alvo Java 17, UTF-8, `-Xlint:all` e `-Werror`, sem bibliotecas externas.

Foram compilados os 29 arquivos Java de produção e, em seguida, todos os fontes junto dos dois arquivos de teste, em diretórios de saída novos e separados para evitar reutilizar classes antigas. Os dois comandos terminaram com código de saída 0, sem warnings ou erros. A [transcrição da validação](docs/evidencias-julio-template-method.log) registra a versão do JDK, a lista explícita de fontes, as saídas e os códigos de retorno.

##### 4.2 Comandos para reproduzir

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

##### 4.3 Resultados reais dos testes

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

##### 4.4 Erros, conflitos e regressões

A revisão confirmou que `RelatorioTemplate.gerar()` é final, fixa a ordem cabeçalho → corpo → rodapé e delega somente o corpo às classes concretas. O serviço mantém a assinatura sem argumentos utilizada pelo controlador e adiciona métodos para os modelos existentes. Não foram encontrados erros bloqueantes no fluxo acadêmico revisado.

A referência main foi atualizada com `git fetch origin main av3-template-method-julio` antes da validação e permaneceu no commit registrado acima. Ela é ancestral direta da branch: `git merge-base --is-ancestor origin/main HEAD` terminou com código 0. Antes do commit documental de conclusão, `git rev-list --left-right --count origin/main...HEAD` retornou `0 1`. Não havia commits exclusivos da main, arquivos não mesclados ou marcadores de conflito nesse recorte. Nenhum conflito de código de colegas foi encontrado ou resolvido; nenhum merge foi realizado.

Os modelos, `Prontuario.java`, `HistoricoProntuario.java`, `ProntuarioService.java`, `AtendimentoController.java` e `ProntuarioMementoTest.java` permanecem idênticos, byte a byte, à main. Os documentos de João Mota, inclusive `docs/validacao.md`, também foram preservados. A comparação integral confirmou a igualdade dos 35 arquivos rastreados da main fora dos pontos próprios de integração do Template Method. Nesta conclusão, nenhum arquivo de implementação, teste ou script foi modificado.

Como verificação adicional, os fontes da main foram extraídos para uma pasta separada, compilados com os mesmos parâmetros e executados. Seus dez testes Memento passaram, e a saída completa da suíte foi idêntica à da branch. A saída da demonstração fora do bloco Template Method também foi idêntica após normalizar apenas as datas e horas variáveis geradas por `LocalDateTime.now()`. Não foi detectada regressão nesses cenários.

A checagem inicial da branch apontou quatro espaços finais no cabeçalho deste relatório, usados como quebras Markdown. Eles foram substituídos por linhas em branco. As checagens finais de whitespace e integridade do diff passaram; a transcrição distingue a validação dos fontes das verificações documentais.

##### 4.5 Comparação com a main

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

##### 4.6 Evidências e limites da validação

O arquivo próprio [evidencias-julio-template-method.log](docs/evidencias-julio-template-method.log) acompanha o relatório no repositório. Ele contém:

- Ambiente e compilação de produção/testes com seus códigos de saída.
- Saída das duas suítes e da demonstração integrada da branch.
- Compilação, suíte Memento e demonstração da main em pasta separada.
- Comparação das saídas, ancestralidade e inventário de preservação dos colegas.
- Identificadores Git das árvores de fontes, testes e scripts validados.
- Verificações finais de whitespace e escopo documental.

Os espaços ao final das linhas de console foram removidos somente da apresentação da transcrição, para evitar warnings de whitespace no diff. A comparação de regressão utilizou a saída original, antes dessa normalização. O código 1 da pesquisa com `rg` significa que nenhum marcador de conflito foi encontrado.

Não foram executados o script PowerShell/Windows, uma JVM Java 17, testes de concorrência, scanner de segurança ou validação clínica/de produção. `--release 17` verifica a compilação para esse alvo; a execução ocorreu no JDK 21. A suíte comprova os cenários existentes e não cobre todos os campos internos nulos dos modelos, limitação já descrita na seção 5. Os exemplos herdados de outros padrões continuam sendo pontos de partida, sem certificação de conclusão das atividades dos colegas.

A conclusão documental destina-se exclusivamente à branch `av3-template-method-julio`, com Pull Request para revisão da main. A integração na main depende de autorização posterior e não faz parte desta entrega.

#### 5. Avaliação crítica

A solução centraliza a ordem das etapas, reduz a possibilidade de duplicação futura e facilita a inclusão de novos tipos de relatório. A estrutura fixa torna o resultado previsível. Antes, o serviço apenas apresentava uma mensagem; agora, há conteúdo real baseado nos modelos existentes e testes do formato.

Como limitação, o padrão depende de herança. Se cada relatório exigisse uma sequência muito diferente, a superclasse poderia se tornar rígida; composição ou Strategy poderiam ser mais adequados. O exemplo gera texto para console, sem persistência, exportação, autorização de acesso ou validação clínica completa. A rejeição de entradas nulas cobre os objetos principais, não todos os campos internos. Não é adequado a dados clínicos reais.

#### 6. Análise do Memento de João Mota

##### Propósito e problema

O Memento captura o estado interno de um objeto para restaurá-lo posteriormente sem expor seus detalhes ao objeto que administra o histórico. No MediClinic, permite desfazer alterações no texto do prontuário.

##### Componentes reais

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

##### Avaliação da implementação

A validação de texto nulo ocorre antes de salvar uma versão, preservando tanto o estado quanto o histórico em caso de falha. A restauração verifica a identidade do prontuário antes de modificar o texto. O histórico usa `peek()` para restaurar e só então remove a versão com `pop()`, mantendo o snapshot disponível caso a restauração falhe. Como o conteúdo salvo é uma `String` imutável, edições posteriores não alteram snapshots existentes. Esses comportamentos são coerentes com o papel do Memento e foram conferidos sem modificar o código de João Mota.

Os dez testes foram executados novamente nesta entrega e passaram. O teste de texto nulo preserva o histórico; o de serviços separados verifica o isolamento; e o de origem diferente confirma que um snapshot não pode restaurar outro prontuário. O Template Method utiliza os modelos de consulta e prescrição e não depende do histórico, mantendo os dois padrões independentes.

##### Quando não utilizar

O Memento não é uma boa escolha isolada para uma trilha de auditoria clínica obrigatória, persistente e imutável: o histórico atual é volátil, guarda versões na memória e remove snapshots ao desfazer. Para auditoria, seriam necessários registros persistentes, controles de acesso e mecanismos apropriados de rastreabilidade. Também não é ideal para versões muito grandes sem estratégia de armazenamento.

#### Referências

- Repositório coletivo: https://github.com/jaoedu/av3
- Base do professor: https://github.com/viniciusjlc/projeto-padroes-comportamentais
- Enunciado AV3 — Padrões Comportamentais.
- Arquivos de implementação e testes citados nas seções acima.

## Log de evidências

A [transcrição completa da validação original](docs/evidencias-julio-template-method.log) permanece no arquivo de evidências próprio de Júlio César. Ela registra os comandos, as saídas, os códigos de retorno e as verificações de preservação realizados no recorte de 14 cenários do commit `57a833c`. O resumo dos 20 cenários da main `474394f` está na seção [Resultados atuais](#resultados-atuais); o log original não foi reescrito como se documentasse essa validação posterior.
