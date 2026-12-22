package com.lucasmorialdo.gsb.sequencia.dto;

import java.util.List;

public record ImportacaoFastaResponse(
			int totalSequencias,
			int importados,
			int totalErros,
			List<ImportacaoFastaErro> erros
		) {

}
