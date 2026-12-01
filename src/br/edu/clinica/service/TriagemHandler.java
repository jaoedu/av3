package br.edu.clinica.service;

import br.edu.clinica.model.SolicitacaoEncaminhamento;
import br.edu.clinica.model.TipoEncaminhamento;

public class TriagemHandler extends EncaminhamentoHandler {
    @Override
    protected boolean podeAtender(SolicitacaoEncaminhamento solicitacao) {
        return solicitacao.tipo() == TipoEncaminhamento.TRIAGEM;
    }

    @Override
    protected void atender(SolicitacaoEncaminhamento solicitacao) {
        System.out.println("[Chain] Triagem atendeu: " + solicitacao.paciente().getNome());
    }
}
