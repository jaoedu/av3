package br.edu.clinica;

import br.edu.clinica.model.Prescricao;
import br.edu.clinica.model.PrescricaoInterpretada;
import br.edu.clinica.service.PrescricaoService;

public class PrescricaoInterpreterTest {
    public static void main(String[] args) {
        var service = new PrescricaoService();

        igual(new PrescricaoInterpretada(1, 8, 5),
                service.interpretar(new Prescricao("1cp 8/8h por 5d")));
        igual(new PrescricaoInterpretada(2, 12, 10),
                service.interpretar(new Prescricao("  2cp\t12/12h  por  10d  ")));
        rejeita(() -> service.interpretar(new Prescricao("1cp 8/8h 5d")));
        rejeita(() -> service.interpretar(new Prescricao("1cp 8/8h durante 5d")));
        rejeita(() -> service.interpretar(new Prescricao("1cp 8/8h por 5d extra")));
        rejeita(() -> service.interpretar(new Prescricao("umcp 8/8h por 5d")));
        rejeita(() -> service.interpretar(new Prescricao("1cp manhã por 5d")));
        rejeita(() -> service.interpretar(new Prescricao("1cp 8/8h por cinco")));
        rejeita(() -> service.interpretar(new Prescricao("  ")));
        rejeita(() -> service.interpretar(new Prescricao(null)));
        rejeita(() -> service.interpretar(null));

        System.out.println("11 testes de integração do Interpreter aprovados");
    }

    private static void igual(PrescricaoInterpretada esperado, PrescricaoInterpretada atual) {
        if (!esperado.equals(atual)) {
            throw new AssertionError("Resultado esperado: " + esperado + ". Obtido: " + atual);
        }
    }

    private static void rejeita(Runnable acao) {
        try {
            acao.run();
        } catch (IllegalArgumentException esperado) {
            return;
        }
        throw new AssertionError("Prescrição inválida deveria ser rejeitada");
    }
}
