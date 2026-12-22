package com.lucasmorialdo.gsb.sequencia.dto;

import java.math.BigDecimal;

public record FitaComplementarResponse(
			Long sequenciaId,
			String identificador,
			boolean paraRna,
			String sequenciaOriginal,
			String fitaComplementar,
			Integer tamanhoBp,
			BigDecimal conteudoGcPercent
		) {

}
