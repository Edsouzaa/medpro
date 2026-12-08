package br.com.medpro.service.validacoes.agendamento;

import org.springframework.stereotype.Component;

import br.com.medpro.infra.exception.ValidacaoException;
import br.com.medpro.model.dto.DadosAgendamentoConsulta;
import br.com.medpro.model.entity.Consulta;
import br.com.medpro.repository.ConsultaRepository;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ValidadorMedicoComOutraConsultaNoMesmoHorario implements ValidadorAgendamentoDeConsulta {

    private final ConsultaRepository consultaRepository;

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        if (dados.idMedico() == null) {
            return;
        }
        var data = dados.data();
        if (consultaRepository.existsByMedicoIdAndDataGreaterThanAndDataLessThanAndMotivoCancelamentoIsNull(
                dados.idMedico(), data.minusHours(Consulta.DURACAO_HORAS), data.plusHours(Consulta.DURACAO_HORAS))) {
            throw new ValidacaoException("Médico já possui outra consulta agendada nesse horário.");
        }
    }
}
