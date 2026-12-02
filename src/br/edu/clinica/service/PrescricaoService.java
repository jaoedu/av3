package br.edu.clinica.service;

import br.edu.clinica.model.Prescricao;
import br.edu.clinica.model.PrescricaoInterpretada;

public class PrescricaoService {
    private final ExpressaoPrescricao expressao = new ExpressaoPrescricao();

    public PrescricaoInterpretada interpretar(Prescricao prescricao) {
        if (prescricao == null) {
            throw new IllegalArgumentException("Informe a prescrição");
        }
        return expressao.interpretar(prescricao.getTextoPadronizado());
    }
}
