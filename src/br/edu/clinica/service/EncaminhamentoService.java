package br.edu.clinica.service;

import br.edu.clinica.model.Paciente;
import br.edu.clinica.model.SolicitacaoEncaminhamento;
import br.edu.clinica.model.TipoEncaminhamento;

public class EncaminhamentoService {
    private final EncaminhamentoHandler cadeia;

    public EncaminhamentoService() {
        var triagem = new TriagemHandler();
        var clinicoGeral = new ClinicoGeralHandler();
        var especialista = new EspecialistaHandler();

        triagem.definirProximo(clinicoGeral);
        clinicoGeral.definirProximo(especialista);
        this.cadeia = triagem;
    }

    public void encaminhar(Paciente paciente, TipoEncaminhamento tipo) {
        cadeia.encaminhar(new SolicitacaoEncaminhamento(paciente, tipo));
    }
}
