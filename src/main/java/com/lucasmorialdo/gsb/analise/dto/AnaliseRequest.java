package com.lucasmorialdo.gsb.analise.dto;

import java.math.BigDecimal;
import java.util.Map;

import com.lucasmorialdo.gsb.analise.StatusAnalise;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record AnaliseRequest(
			@NotBlank @Size(max = 100) String ferramenta,
			@Size(max = 40) String versaoFerramenta,
			@NotBlank @Size(max = 60) String tipoAnalise,
			StatusAnalise status,
			@PositiveOrZero Integer janelasInvestigadas,
			@PositiveOrZero Integer janelasAfetadas,
			@DecimalMin("0.000") @DecimalMax("100.000") BigDecimal proporcaoAfetadaPercent,
			Map<String, Object> parametros
		) {

}
