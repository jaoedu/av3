package br.edu.clinica.service;

import br.edu.clinica.model.PrescricaoInterpretada;

final class ExpressaoPrescricao {
    private final ExpressaoQuantidade quantidade = new ExpressaoQuantidade();
    private final ExpressaoIntervalo intervalo = new ExpressaoIntervalo();
    private final ExpressaoDuracao duracao = new ExpressaoDuracao();

    PrescricaoInterpretada interpretar(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("Informe o texto da prescrição");
        }

        String[] trechos = texto.strip().split("\\s+");
        if (trechos.length != 4 || !"por".equals(trechos[2])) {
            throw new IllegalArgumentException("Use o formato 1cp 8/8h por 5d");
        }

        return new PrescricaoInterpretada(
                quantidade.interpretar(trechos[0]),
                intervalo.interpretar(trechos[1]),
                duracao.interpretar(trechos[3]));
    }
}
