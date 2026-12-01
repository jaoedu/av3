package br.edu.clinica.service;

import br.edu.clinica.model.SolicitacaoEncaminhamento;
import br.edu.clinica.model.TipoEncaminhamento;

public class EspecialistaHandler extends EncaminhamentoHandler {
    @Override
    protected boolean podeAtender(SolicitacaoEncaminhamento solicitacao) {
        return solicitacao.tipo() == TipoEncaminhamento.ESPECIALISTA;
    }

    @Override
    protected void atender(SolicitacaoEncaminhamento solicitacao) {
        System.out.println("[Chain] Especialista atendeu: " + solicitacao.paciente().getNome());
    }
}
