package com.lucasmorialdo.gsb.genoma.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TagRequest(
		@NotBlank @Size(max = 60) String nome,
		@Size(max = 255) String descricao) {

}
