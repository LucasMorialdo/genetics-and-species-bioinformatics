package com.lucasmorialdo.gsb.sequencia;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface SequenciaRepository extends JpaRepository<Sequencia, Long>, JpaSpecificationExecutor<Sequencia> {

	boolean existsByGenomaIdAndIdentificadorIgnoreCase(Long genomaId, String identificador);
	Page<Sequencia> findByGenomaId(Long genomaId, Pageable pageable);
	
}
