package br.edu.clinica;

import br.edu.clinica.service.ExpressaoIntervalo;

public class ExpressaoIntervaloTest {
    public static void main(String[] args) {
        var expressao = new ExpressaoIntervalo();
        igual(8, expressao.interpretar("8/8h"));
        igual(12, expressao.interpretar("12/12h"));
        rejeita(() -> expressao.interpretar("manhã"));
        rejeita(() -> expressao.interpretar(null));
        rejeita(() -> expressao.interpretar("8/12h"));
        System.out.println("5 testes ExpressaoIntervalo aprovados");
    }

    private static void igual(int esperado, int atual) {
        if (esperado != atual) {
            throw new AssertionError("Esperado " + esperado + ", obtido " + atual);
        }
    }

    private static void rejeita(Runnable acao) {
        try {
            acao.run();
        } catch (IllegalArgumentException esperado) {
            return;
        }
        throw new AssertionError("Trecho inválido deveria ser rejeitado");
    }
}
