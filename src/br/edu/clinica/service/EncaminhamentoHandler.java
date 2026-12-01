package br.edu.clinica.service;

import br.edu.clinica.model.SolicitacaoEncaminhamento;

import java.util.Objects;

/** Handler base que atende uma solicitacao ou a repassa ao proximo handler. */
public abstract class EncaminhamentoHandler {
    private EncaminhamentoHandler proximo;

    public final void definirProximo(EncaminhamentoHandler proximoHandler) {
        this.proximo = Objects.requireNonNull(proximoHandler, "Proximo handler obrigatorio");
    }

    public final void encaminhar(SolicitacaoEncaminhamento solicitacao) {
        Objects.requireNonNull(solicitacao, "Solicitacao obrigatoria");
        if (podeAtender(solicitacao)) {
            atender(solicitacao);
        } else if (proximo != null) {
            proximo.encaminhar(solicitacao);
        } else {
            System.out.println("[Chain] Nenhum handler atendeu o tipo " + solicitacao.tipo());
        }
    }

    protected abstract boolean podeAtender(SolicitacaoEncaminhamento solicitacao);

    protected abstract void atender(SolicitacaoEncaminhamento solicitacao);
}
