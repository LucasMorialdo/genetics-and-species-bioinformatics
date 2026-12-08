package com.lucasmorialdo.gsb.especie;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface EspecieRepository extends JpaRepository<Especie, Long>, JpaSpecificationExecutor<Especie> {
	
	boolean existsByNomeCientificoIgnoreCase(String nomeCientifico);
	boolean existsByNomeCientificoIgnoreCaseAndIdNot(String nomeCientifico, Long id);

}
