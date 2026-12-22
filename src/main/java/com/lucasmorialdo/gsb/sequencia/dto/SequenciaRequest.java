package com.lucasmorialdo.gsb.sequencia.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SequenciaRequest(
			@NotBlank @Size(max = 100) String identificador,
			@Size(max = 255) String cabecalho,
			@NotBlank String sequenciaDna
		) {

}
