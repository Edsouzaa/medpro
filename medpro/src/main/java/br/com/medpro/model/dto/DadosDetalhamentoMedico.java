package br.com.medpro.model.dto;

import br.com.medpro.enums.Especialidade;
import br.com.medpro.model.entity.Endereco;
import br.com.medpro.model.entity.Medico;

public record DadosDetalhamentoMedico(Long id, String nome, String email, String telefone, String crm, Especialidade especialidade, Endereco endereco, Boolean ativo) {

    public DadosDetalhamentoMedico(Medico medico) {
        this(medico.getId(), medico.getNome(), medico.getEmail(), medico.getTelefone(), medico.getCrm(),
                medico.getEspecialidade(), medico.getEndereco(), medico.getAtivo());
    }
}
