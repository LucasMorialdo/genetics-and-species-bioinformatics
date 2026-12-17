package com.lucasmorialdo.gsb.genoma;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TagRepository extends JpaRepository<Tag, Long> {
	
	Optional<Tag> findByNomeIgnoreCase(String nome);

}
