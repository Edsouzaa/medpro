package br.com.medpro.service.validacoes.agendamento;

import java.time.DayOfWeek;
import java.time.LocalTime;

import org.springframework.stereotype.Component;

import br.com.medpro.infra.exception.ValidacaoException;
import br.com.medpro.model.dto.DadosAgendamentoConsulta;

@Component
public class ValidadorHorarioFuncionamentoClinica implements ValidadorAgendamentoDeConsulta {

    public static final LocalTime ABERTURA = LocalTime.of(7, 0);
    public static final LocalTime FECHAMENTO = LocalTime.of(19, 0);

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        var data = dados.data();
        var domingo = data.getDayOfWeek() == DayOfWeek.SUNDAY;
        var foraDoHorario = data.toLocalTime().isBefore(ABERTURA) || !data.toLocalTime().isBefore(FECHAMENTO);
        if (domingo || foraDoHorario) {
            throw new ValidacaoException("Consulta fora do horário de funcionamento da clínica (segunda a sábado, das 07:00 às 19:00).");
        }
    }
}
