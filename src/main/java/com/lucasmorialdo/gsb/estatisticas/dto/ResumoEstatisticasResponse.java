package com.lucasmorialdo.gsb.estatisticas.dto;

import java.util.Map;

import com.lucasmorialdo.gsb.genoma.StatusGenoma;

public record ResumoEstatisticasResponse(
			long totalEspecies,
			long totalGenomas,
			Map<StatusGenoma, Long> genomasPorStatus,
			Double mediaTamanhoGenomaBp,
			Double mediaConteudoGcPercent,
			long totalSequencias,
			long totalAnalises
		) {

}
