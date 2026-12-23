package com.lucasmorialdo.gsb.analise;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.lucasmorialdo.gsb.analise.dto.ComparativoAnaliseResponse;

public interface AnaliseRepository extends JpaRepository<Analise, Long>, JpaSpecificationExecutor<Analise> {
	
	@Query("""
			SELECT new com.lucasmorialdo.gsb.analise.dto.ComparativoAnaliseResponse(
			a.ferramenta,
			a.tipoAnalise,
			e.estiloVida,
			COUNT(a),
			AVG(a.proporcaoAfetadaPercent),
			MIN(a.proporcaoAfetadaPercent),
			MAX(a.proporcaoAfetadaPercent)
			)
			FROM Analise a
			JOIN a.genoma g
			JOIN g.especie e
			WHERE a.statusAnalise = com.lucasmorialdo.gsb.analise.StatusAnalise.CONCLUIDA
				AND (:tipoAnalise IS NULL OR LOWER(a.tipoAnalise) = LOWER(CAST(:tipoAnalise AS string)))
				AND (:ferramenta IS NULL OR LOWER(a.ferramenta) = LOWER(CAST(:ferramenta AS string)))
			GROUP BY a.ferramenta, a.tipoAnalise, e.estiloVida
			ORDER BY a.ferramenta, a.tipoAnalise, e.estiloVida
			""")
	public List<ComparativoAnaliseResponse> buscarComparativo(@Param("tipoAnalise") String tipoAnalise, @Param("ferramenta") String ferramenta);

}
