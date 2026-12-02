package br.edu.clinica;

import br.edu.clinica.service.ExpressaoDuracao;

public class ExpressaoDuracaoTest {
    public static void main(String[] args) {
        var expressao = new ExpressaoDuracao();
        igual(5, expressao.interpretar("5d"));
        igual(10, expressao.interpretar("10d"));
        rejeita(() -> expressao.interpretar("cinco"));
        rejeita(() -> expressao.interpretar(null));
        rejeita(() -> expressao.interpretar("0d"));
        System.out.println("5 testes ExpressaoDuracao aprovados");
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
