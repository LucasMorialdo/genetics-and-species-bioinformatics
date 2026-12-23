package com.lucasmorialdo.gsb.analise.dto;

import java.math.BigDecimal;

import com.lucasmorialdo.gsb.especie.EstiloVida;

public record ComparativoAnaliseResponse(
			String ferramenta,
			String tipoAnalise,
			EstiloVida estiloVida,
			Long totalAnalises,
			Double mediaProporcaoAfetada,
			BigDecimal minProporcaoAfetada,
			BigDecimal maxProporcaoAfetada
		) {

}
