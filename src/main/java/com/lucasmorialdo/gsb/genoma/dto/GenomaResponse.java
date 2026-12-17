package com.lucasmorialdo.gsb.genoma.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import com.lucasmorialdo.gsb.genoma.Genoma;
import com.lucasmorialdo.gsb.genoma.StatusGenoma;

public record GenomaResponse(
		Long id,
		Long especieId,
		String especieNomeCientifico,
		List<TagResponse> tags,
		String codigoAcesso,
		Long tamanhoBp,
		BigDecimal conteudoGcPercent,
		Long n50bp,
		Integer quantidadeContigs,
		Integer anoPublicacao, 
		String fonte,
		StatusGenoma status,
		OffsetDateTime criadoEm,
		OffsetDateTime atualizadoEm) {
	
	public static GenomaResponse from(Genoma genoma) {
		
		List<TagResponse> tags = genoma.getTags().stream().map(t -> new TagResponse(t.getId(), t.getNome(), t.getDescricao())).toList();
		return new GenomaResponse(
					genoma.getId(),
					genoma.getEspecie().getId(),
					genoma.getEspecie().getNomeCientifico(),
					tags,
					genoma.getCodigoAcesso(),
					genoma.getTamanhoBp(),
					genoma.getConteudoGcPercent(),
					genoma.getN50bp(),
					genoma.getQuantidadeContigs(),
					genoma.getAnoPublicacao(),
					genoma.getFonte(),
					genoma.getStatus(),
					genoma.getCriadoEm(),
					genoma.getAtualizadoEm()
				);
	}

}
