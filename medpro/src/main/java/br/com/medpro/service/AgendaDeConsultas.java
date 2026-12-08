package br.com.medpro.service;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.medpro.infra.exception.ValidacaoException;
import br.com.medpro.model.dto.DadosAgendamentoConsulta;
import br.com.medpro.model.dto.DadosCancelamentoConsulta;
import br.com.medpro.model.dto.DadosDetalhamentoConsulta;
import br.com.medpro.model.entity.Consulta;
import br.com.medpro.model.entity.Medico;
import br.com.medpro.repository.ConsultaRepository;
import br.com.medpro.repository.MedicoRepository;
import br.com.medpro.repository.PacienteRepository;
import br.com.medpro.service.validacoes.agendamento.ValidadorAgendamentoDeConsulta;
import br.com.medpro.service.validacoes.cancelamento.ValidadorCancelamentoDeConsulta;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AgendaDeConsultas {

    private final ConsultaRepository consultaRepository;
    private final MedicoRepository medicoRepository;
    private final PacienteRepository pacienteRepository;
    private final List<ValidadorAgendamentoDeConsulta> validadoresAgendamento;
    private final List<ValidadorCancelamentoDeConsulta> validadoresCancelamento;

    @Transactional
    public DadosDetalhamentoConsulta agendar(DadosAgendamentoConsulta dados) {
        if (!pacienteRepository.existsById(dados.idPaciente())) {
            throw new ValidacaoException("Id do paciente informado não existe.");
        }
        if (dados.idMedico() != null && !medicoRepository.existsById(dados.idMedico())) {
            throw new ValidacaoException("Id do médico informado não existe.");
        }

        validadoresAgendamento.forEach(v -> v.validar(dados));

        var paciente = pacienteRepository.getReferenceById(dados.idPaciente());
        var medico = escolherMedico(dados);
        var consulta = consultaRepository.save(new Consulta(medico, paciente, dados.data()));
        return new DadosDetalhamentoConsulta(consulta);
    }

    @Transactional
    public void cancelar(Long id, DadosCancelamentoConsulta dados) {
        var consulta = consultaRepository.findById(id).orElseThrow(EntityNotFoundException::new);
        validadoresCancelamento.forEach(v -> v.validar(consulta));
        consulta.cancelar(dados.motivo());
    }

    private Medico escolherMedico(DadosAgendamentoConsulta dados) {
        if (dados.idMedico() != null) {
            return medicoRepository.getReferenceById(dados.idMedico());
        }
        var livres = medicoRepository.findLivresNoHorario(
                dados.data().minusHours(Consulta.DURACAO_HORAS), dados.data().plusHours(Consulta.DURACAO_HORAS));
        if (livres.isEmpty()) {
            throw new ValidacaoException("Nenhum médico disponível nessa data/hora.");
        }
        return livres.get(ThreadLocalRandom.current().nextInt(livres.size()));
    }
}
