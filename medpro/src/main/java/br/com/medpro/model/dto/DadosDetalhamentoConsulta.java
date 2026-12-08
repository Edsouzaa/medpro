package br.com.medpro.model.dto;

import java.time.LocalDateTime;

import br.com.medpro.enums.MotivoCancelamento;
import br.com.medpro.model.entity.Consulta;

public record DadosDetalhamentoConsulta(Long id, Long idMedico, String medico, Long idPaciente, String paciente,
        LocalDateTime data, MotivoCancelamento motivoCancelamento) {

    public DadosDetalhamentoConsulta(Consulta consulta) {
        this(consulta.getId(), consulta.getMedico().getId(), consulta.getMedico().getNome(),
                consulta.getPaciente().getId(), consulta.getPaciente().getNome(),
                consulta.getData(), consulta.getMotivoCancelamento());
    }
}
