package br.com.medpro.service.validacoes.agendamento;

import org.springframework.stereotype.Component;

import br.com.medpro.infra.exception.ValidacaoException;
import br.com.medpro.model.dto.DadosAgendamentoConsulta;
import br.com.medpro.repository.PacienteRepository;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ValidadorPacienteAtivo implements ValidadorAgendamentoDeConsulta {

    private final PacienteRepository pacienteRepository;

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        if (!Boolean.TRUE.equals(pacienteRepository.findAtivoById(dados.idPaciente()))) {
            throw new ValidacaoException("Consulta não pode ser agendada com paciente inativo.");
        }
    }
}
