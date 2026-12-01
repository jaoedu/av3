# AV3 MediClinic — Interpreter (parte do Kevin)

**Grupo 10**

Implemente as três expressões que leem os trechos de uma prescrição fictícia. Em `1cp 8/8h por 5d`, a quantidade é `1` comprimido, o intervalo é `8` horas e a duração é `5` dias.

## Arquivos para criar

Coloque os três arquivos em `src/br/edu/clinica/service/`, no pacote `br.edu.clinica.service`.

| Arquivo | Trecho esperado | Exemplos de retorno | Exemplo inválido |
| --- | --- | --- | --- |
| `ExpressaoQuantidade.java` | Número de comprimidos seguido de `cp` | `1cp` → `1`, `2cp` → `2` | `umcp` |
| `ExpressaoIntervalo.java` | Intervalo em horas no formato `N/Nh` | `8/8h` → `8`, `12/12h` → `12` | `manhã` |
| `ExpressaoDuracao.java` | Número de dias seguido de `d` | `5d` → `5`, `10d` → `10` | `cinco` |

Cada classe deve poder ser criada sem argumentos e oferecer o método `int interpretar(String trecho)`. Para um trecho inválido, lance `IllegalArgumentException`.

## Como as duas partes se encaixam

`ExpressaoPrescricao` recebe o texto completo, verifica a palavra `por` e chama os métodos da tabela com `1cp`, `8/8h` e `5d`, respectivamente. A integração reúne os três números em `PrescricaoInterpretada` e mostra o resultado no console.

## Testes e entrega

1. Teste cada expressão com as duas entradas válidas da tabela e com a entrada inválida. Nas válidas, confira o número retornado. Na inválida, confira a exceção.
2. Passe os três arquivos Java e os testes para juntar com a parte de integração.
3. Com os dois conjuntos de arquivos na mesma cópia do projeto e o JDK 21 no `PATH`, rode na raiz do MediClinic:

   ```powershell
   powershell -NoProfile -File scripts/verificar.ps1 -Modo Test
   powershell -NoProfile -File scripts/verificar.ps1 -Modo Run
   ```

   O modo `Test` deve exibir `11 testes de integração do Interpreter aprovados`. No modo `Run`, a seção Interpreter deve mostrar `Comprimidos = 1, intervalo (horas) = 8, duração (dias) = 5`.
