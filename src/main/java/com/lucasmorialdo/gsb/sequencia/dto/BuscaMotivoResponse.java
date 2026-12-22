package com.lucasmorialdo.gsb.sequencia.dto;

import java.util.List;

public record BuscaMotivoResponse(
			Long sequenciaId,
			String identificador,
			String motivo,
			int totalOcorrencias,
			List<MotivoOcorrencia> lstOcorrencias
		) {

}
