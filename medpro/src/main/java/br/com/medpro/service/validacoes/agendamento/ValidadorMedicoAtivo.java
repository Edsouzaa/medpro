package br.com.medpro.service.validacoes.agendamento;

import org.springframework.stereotype.Component;

import br.com.medpro.infra.exception.ValidacaoException;
import br.com.medpro.model.dto.DadosAgendamentoConsulta;
import br.com.medpro.repository.MedicoRepository;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ValidadorMedicoAtivo implements ValidadorAgendamentoDeConsulta {

    private final MedicoRepository medicoRepository;

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        if (dados.idMedico() == null) {
            return;
        }
        if (!Boolean.TRUE.equals(medicoRepository.findAtivoById(dados.idMedico()))) {
            throw new ValidacaoException("Consulta não pode ser agendada com médico inativo.");
        }
    }
}
