package br.com.medpro.model.dto;

import br.com.medpro.enums.MotivoCancelamento;
import jakarta.validation.constraints.NotNull;

public record DadosCancelamentoConsulta(@NotNull MotivoCancelamento motivo) {
}
