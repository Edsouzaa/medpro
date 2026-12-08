package br.com.medpro.service.validacoes.cancelamento;

import org.springframework.stereotype.Component;

import br.com.medpro.infra.exception.ValidacaoException;
import br.com.medpro.model.entity.Consulta;

@Component
public class ValidadorConsultaJaCancelada implements ValidadorCancelamentoDeConsulta {

    @Override
    public void validar(Consulta consulta) {
        if (consulta.isCancelada()) {
            throw new ValidacaoException("Consulta já está cancelada.");
        }
    }
}
