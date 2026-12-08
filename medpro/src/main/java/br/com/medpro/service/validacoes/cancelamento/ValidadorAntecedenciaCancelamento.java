package br.com.medpro.service.validacoes.cancelamento;

import java.time.Duration;
import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import br.com.medpro.infra.exception.ValidacaoException;
import br.com.medpro.model.entity.Consulta;

@Component
public class ValidadorAntecedenciaCancelamento implements ValidadorCancelamentoDeConsulta {

    @Override
    public void validar(Consulta consulta) {
        if (Duration.between(LocalDateTime.now(), consulta.getData()).toHours() < 24) {
            throw new ValidacaoException("Consulta somente pode ser cancelada com antecedência mínima de 24 horas.");
        }
    }
}
