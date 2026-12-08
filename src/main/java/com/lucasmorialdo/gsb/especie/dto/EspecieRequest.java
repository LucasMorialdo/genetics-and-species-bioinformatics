package com.lucasmorialdo.gsb.especie.dto;

import com.lucasmorialdo.gsb.especie.EstiloVida;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EspecieRequest(
		@NotBlank @Size(max = 150) String nomeCientifico, 
		@NotBlank @Size(max = 100) String genero, 
		@NotBlank @Size(max = 100) String classeTaxonomica, 
		@NotNull EstiloVida estiloVida, 
		String descricao) {
	

}
