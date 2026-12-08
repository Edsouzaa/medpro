package br.com.medpro.model.dto;

import java.time.LocalDateTime;

import br.com.medpro.enums.MotivoCancelamento;
import br.com.medpro.model.entity.Consulta;

public record DadosListagemConsulta(Long id, String paciente, String medico, LocalDateTime data,
        boolean cancelada, MotivoCancelamento motivoCancelamento) {

    public DadosListagemConsulta(Consulta consulta) {
        this(consulta.getId(), consulta.getPaciente().getNome(), consulta.getMedico().getNome(), consulta.getData(),
                consulta.isCancelada(), consulta.getMotivoCancelamento());
    }
}
