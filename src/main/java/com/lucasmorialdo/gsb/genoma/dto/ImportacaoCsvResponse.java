package com.lucasmorialdo.gsb.genoma.dto;

import java.util.List;

public record ImportacaoCsvResponse(
		int totalLinhas, 
		int importados, 
		int totalErros, 
		List<ImportacaoErroLinha> erros
		) {

}
