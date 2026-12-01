# Evidências de validação

## Memento

Execução local em 30 de novembro de 2026, Windows e Temurin JDK 21.0.13.1+2
portátil, sem dependências de teste. Compilação com `--release 17`, UTF-8,
`-Xlint:all` e `-Werror`.

## TDD

1. Escrito teste de regressão que espera rejeição de texto nulo no serviço
   original. Compilou e falhou com `AssertionError: Texto nulo deve ser rejeitado
   antes de alterar o prontuario`.
2. Adicionada validação mínima antes da escrita; o teste passou.
3. Escritos os dez cenários da API Memento antes de criar as novas classes.
   A compilação falhou pela ausência de `Prontuario`, `HistoricoProntuario`
   e `getTextoAtual`, conforme esperado nesta etapa.
4. Implementados Originator, Snapshot e Caretaker e integrada a solução no
   serviço existente. Os dez cenários passaram.

## Comandos e resultados

Executados na raiz `av3`, com o diretório bin do JDK portátil no PATH:

```powershell
powershell -NoProfile -File scripts/verificar.ps1 -Modo Test
powershell -NoProfile -File scripts/verificar.ps1 -Modo Run
git diff --check
```

O comando Test compilou todos os fontes e testes sem warnings e terminou com
`10 testes aprovados`. Run compilou todos os fontes e executou `ClinicaMain`
com sucesso; a seção Memento restaurou Entrada 1 após a edição Entrada 2.
O diff não apresentou erros de whitespace.

## Revisão e limites

Revisão manual das alterações: validação de entrada antes de salvar versões,
snapshots com campos finais privados, histórico sem acesso ao conteúdo e
identidade de origem verificada antes da restauração. Não foram adicionadas
bibliotecas externas, persistência, rede ou autenticação ao programa.

Não há scanner de segurança automatizado configurado; sua ausência não é uma
varredura aprovada. Não houve validação clínica, teste concorrente ou de produção.
Os exemplos de dados do projeto-base são acadêmicos e não devem ser substituídos
por dados reais.

Para reverter a funcionalidade, restaurar `ProntuarioService.java` e o comentário
do controlador a partir do commit-base e remover as duas classes novas. Antes
disso, preservar alterações posteriores dos colegas. Nenhuma alteração de
banco ou dado persistente precisa ser revertida.

## Chain of Responsibility

Revisão e validação em 1º de dezembro de 2026, Linux e OpenJDK 21.0.13.1 do
sistema, sem dependências de teste. O PowerShell não está instalado nesta
máquina; os comandos abaixo replicam exatamente os modos de
`scripts/verificar.ps1`: compilação com `javac --release 17 -encoding UTF-8
-Xlint:all -Werror` sobre `src` e `tests`, seguida das classes principais de
teste e da demonstração.

```bash
javac --release 17 -encoding UTF-8 -Xlint:all -Werror -d out $(find src tests -name '*.java' | sort)
java -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp out br.edu.clinica.ProntuarioMementoTest
java -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp out br.edu.clinica.EncaminhamentoChainTest
java -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp out br.edu.clinica.main.ClinicaMain
git diff --check
```

Resultados reais: compilação concluída sem warnings; `10 testes aprovados` no
Memento e `6 testes de Chain of Responsibility aprovados`. Na demonstração, a
seção Chain of Responsibility imprimiu `Triagem atendeu: Bruno`,
`Clinico geral atendeu: Bruno`, `Especialista atendeu: Bruno` e
`Nenhum handler atendeu o tipo NAO_CLASSIFICADO`, confirmando atendimento por
tipo, passagem pela cadeia e fallback sem correspondente. `git diff --check`
não apontou erros de whitespace.

Revisão manual do commit `a727a96`: `EncaminhamentoHandler` usa o template
method (verifica `podeAtender`, atende ou delega ao próximo, com mensagem
quando a cadeia termina), `definirProximo` e `encaminhar` são finais e
rejeitam nulos, e `SolicitacaoEncaminhamento` é um record imutável que valida
paciente e tipo. Os três handlers concretos comparam o enum por identidade, o
`EncaminhamentoService` monta a sequência triagem → clínico geral →
especialista e `AtendimentoController.encaminharPaciente` exercita os quatro
tipos. Nenhum critério clínico é inferido e nenhum dado real é usado. Não há
scanner de segurança automatizado; não foi feita validação clínica nem de
produção.
