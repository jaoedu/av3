package br.edu.clinica.service;

import br.edu.clinica.model.SolicitacaoEncaminhamento;
import br.edu.clinica.model.TipoEncaminhamento;

public class ClinicoGeralHandler extends EncaminhamentoHandler {
    @Override
    protected boolean podeAtender(SolicitacaoEncaminhamento solicitacao) {
        return solicitacao.tipo() == TipoEncaminhamento.CLINICO_GERAL;
    }

    @Override
    protected void atender(SolicitacaoEncaminhamento solicitacao) {
        System.out.println("[Chain] Clinico geral atendeu: " + solicitacao.paciente().getNome());
    }
}
