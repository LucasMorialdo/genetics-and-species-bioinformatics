package com.lucasmorialdo.gsb.analise.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Map;

import com.lucasmorialdo.gsb.analise.Analise;
import com.lucasmorialdo.gsb.analise.StatusAnalise;

public record AnaliseResponse(
			Long id,
			Long genomaId,
			String genomaCodigoAcesso,
			String ferramenta,
			String versaoFerramenta, 
			String tipoAnalise,
			StatusAnalise status,
			Integer janelasInvestigadas,
			Integer janelasAfetadas,
			BigDecimal proporcaoAfetadaPercent,
			Map<String, Object> parametros,
			OffsetDateTime executadoEm
		) {
	
	public static AnaliseResponse from(Analise analise) {
		
		return new AnaliseResponse(
					analise.getId(),
					analise.getGenoma().getId(),
					analise.getGenoma().getCodigoAcesso(),
					analise.getFerramenta(),
					analise.getVersaoFerramenta(),
					analise.getTipoAnalise(),
					analise.getStatusAnalise(),
					analise.getJanelasInvestigadas(),
					analise.getJanelasAfetadas(),
					analise.getProporcaoAfetadaPercent(),
					analise.getParametros(),
					analise.getExecutadoEm()
				);
		
	}

}
