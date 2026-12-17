package com.lucasmorialdo.gsb.genoma.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record GenomaRequest (
		@NotNull Long especieId, 
		@NotBlank @Size(max = 60) String codigoAcesso, 
		@NotNull @Positive Long tamanhoBp, 
		@NotNull @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal conteudoGcPercent, 
		@Positive Long n50bp, 
		@Positive Integer quantidadeContigs, 
		@Min(1990) @Max(2100) Integer anoPublicacao, 
		@Size(max = 100) String fonte) {

}
