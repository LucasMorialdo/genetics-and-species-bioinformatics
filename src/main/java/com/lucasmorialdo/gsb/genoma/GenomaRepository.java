package com.lucasmorialdo.gsb.genoma;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface GenomaRepository extends JpaRepository<Genoma, Long>, JpaSpecificationExecutor<Genoma> {
	
	boolean existsByCodigoAcessoIgnoreCase(String codigoAcesso);
	boolean existsByCodigoAcessoIgnoreCaseAndIdNot(String codigoAcesso, Long id);

}
