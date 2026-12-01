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
