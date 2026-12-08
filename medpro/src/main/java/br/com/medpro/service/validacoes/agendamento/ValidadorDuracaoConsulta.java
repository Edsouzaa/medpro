package br.com.medpro.service.validacoes.agendamento;

import org.springframework.stereotype.Component;

import br.com.medpro.infra.exception.ValidacaoException;
import br.com.medpro.model.dto.DadosAgendamentoConsulta;
import br.com.medpro.model.entity.Consulta;

@Component
public class ValidadorDuracaoConsulta implements ValidadorAgendamentoDeConsulta {

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        var termino = dados.data().plusHours(Consulta.DURACAO_HORAS);
        if (!termino.toLocalDate().equals(dados.data().toLocalDate())
                || termino.toLocalTime().isAfter(ValidadorHorarioFuncionamentoClinica.FECHAMENTO)) {
            throw new ValidacaoException("A consulta tem duração de 1 hora e precisa terminar até as 19:00.");
        }
    }
}
