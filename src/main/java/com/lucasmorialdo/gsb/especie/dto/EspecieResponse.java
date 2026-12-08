package com.lucasmorialdo.gsb.especie.dto;

import java.time.OffsetDateTime;

import com.lucasmorialdo.gsb.especie.Especie;
import com.lucasmorialdo.gsb.especie.EstiloVida;

public record EspecieResponse(
		Long id,
		String nomeCientifico,
		String genero,
		String classeTaxonomica,
		EstiloVida estiloVida,
		String descricao,
		OffsetDateTime criadoEm,
		OffsetDateTime atualizadoEm) {
	
	public static EspecieResponse from(Especie especie) {
		return new EspecieResponse(
					especie.getId(),
					especie.getNomeCientifico(),
					especie.getGenero(),
					especie.getClasseTaxonomica(),
					especie.getEstiloVida(),
					especie.getDescricao(),
					especie.getCriadoEm(),
					especie.getAtualizadoEm()
				);
	}
}
