package br.com.medpro.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.com.medpro.model.entity.Medico;

public interface MedicoRepository extends JpaRepository<Medico, Long>{

    Page<Medico> findAllByAtivoTrue(Pageable paginacao);

    @Query("select m.ativo from Medico m where m.id = :id")
    Boolean findAtivoById(Long id);

    @Query("""
            select m from Medico m
            where m.ativo = true
            and m.id not in (
                select c.medico.id from Consulta c
                where c.motivoCancelamento is null
                and c.data > :inicio and c.data < :fim
            )
            """)
    List<Medico> findLivresNoHorario(LocalDateTime inicio, LocalDateTime fim);
}
