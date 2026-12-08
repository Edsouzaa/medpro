package br.com.medpro.service.validacoes.agendamento;

import java.time.LocalTime;

import org.springframework.stereotype.Component;

import br.com.medpro.infra.exception.ValidacaoException;
import br.com.medpro.model.dto.DadosAgendamentoConsulta;
import br.com.medpro.repository.ConsultaRepository;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ValidadorPacienteSemOutraConsultaNoDia implements ValidadorAgendamentoDeConsulta {

    private final ConsultaRepository consultaRepository;

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        var dia = dados.data().toLocalDate();
        if (consultaRepository.existsByPacienteIdAndDataBetweenAndMotivoCancelamentoIsNull(
                dados.idPaciente(), dia.atStartOfDay(), dia.atTime(LocalTime.MAX))) {
            throw new ValidacaoException("Paciente já possui uma consulta agendada nesse dia.");
        }
    }
}
