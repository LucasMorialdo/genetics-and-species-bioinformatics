package com.lucasmorialdo.gsb.genoma;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface GenomaRepository extends JpaRepository<Genoma, Long>, JpaSpecificationExecutor<Genoma> {
	
	boolean existsByCodigoAcessoIgnoreCase(String codigoAcesso);
	boolean existsByCodigoAcessoIgnoreCaseAndIdNot(String codigoAcesso, Long id);
	
	long countByStatus(StatusGenoma status);
	@Query("SELECT AVG(g.tamanhoBp) FROM Genoma g")
	Double calcularMediaTamanhoBp();
	@Query("SELECT AVG(g.conteudoGcPercent) FROM Genoma g")
	Double calcularMediaGcPercent();

}
