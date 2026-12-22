package com.lucasmorialdo.gsb.sequencia.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import com.lucasmorialdo.gsb.sequencia.Sequencia;

public record SequenciaResponse(
			Long id,
			Long genomaId,
			String identificador,
			String cabecalho,
			String sequenciaDna,
			Integer tamanhoBp,
			BigDecimal conteudoGcPercent,
			OffsetDateTime criadoEm
		) {
	
	public static SequenciaResponse from(Sequencia sequencia) {
		
		return new SequenciaResponse(
					sequencia.getId(),
					sequencia.getGenoma().getId(),
					sequencia.getIdentificador(),
					sequencia.getCabecalho(),
					sequencia.getSequenciaDna(),
					sequencia.getTamanhoBp(),
					sequencia.getConteudoGcPercent(),
					sequencia.getCriadoEm()
				);
		
	}

}
