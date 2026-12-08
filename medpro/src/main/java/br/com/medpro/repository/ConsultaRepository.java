package br.com.medpro.repository;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import br.com.medpro.model.entity.Consulta;

public interface ConsultaRepository extends JpaRepository<Consulta, Long> {

    @Override
    @EntityGraph(attributePaths = {"medico", "paciente"})
    Page<Consulta> findAll(Pageable paginacao);

    boolean existsByPacienteIdAndDataBetweenAndMotivoCancelamentoIsNull(Long idPaciente, LocalDateTime inicio, LocalDateTime fim);

    // consultas de 1h se sobrepõem quando começam a menos de 1h de distância
    boolean existsByMedicoIdAndDataGreaterThanAndDataLessThanAndMotivoCancelamentoIsNull(Long idMedico, LocalDateTime inicio, LocalDateTime fim);
}
