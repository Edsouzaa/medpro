package br.com.medpro.service.validacoes.agendamento;

import java.time.Duration;
import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import br.com.medpro.infra.exception.ValidacaoException;
import br.com.medpro.model.dto.DadosAgendamentoConsulta;

@Component
public class ValidadorHorarioAntecedencia implements ValidadorAgendamentoDeConsulta {

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        if (Duration.between(LocalDateTime.now(), dados.data()).toMinutes() < 30) {
            throw new ValidacaoException("A consulta deve ser agendada com antecedência mínima de 30 minutos.");
        }
    }
}
