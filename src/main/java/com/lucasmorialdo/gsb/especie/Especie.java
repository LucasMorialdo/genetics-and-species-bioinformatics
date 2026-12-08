package com.lucasmorialdo.gsb.especie;

import java.time.OffsetDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "especies")
public class Especie {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "nome_cientifico", nullable = false, length = 150, unique = true)
	private String nomeCientifico;
	@Column(nullable = false, length = 100)
	private String genero;
	@Column(name = "classe_taxonomica", nullable = false, length = 100)
	private String classeTaxonomica;
	@Column(name = "estilo_vida", nullable = false, length = 30)
	@Enumerated(EnumType.STRING)
	private EstiloVida estiloVida;
	@Column(columnDefinition = "TEXT")
	private String descricao;
	@Column(updatable = false, name = "criado_em", nullable = false)
	private OffsetDateTime criadoEm;
	@Column(name = "atualizado_em", nullable = false)
	private OffsetDateTime atualizadoEm;
	
	public Especie(Long id, String nomeCientifico, String genero, String classeTaxonomica, EstiloVida estiloVida,
			String descricao, OffsetDateTime criadoEm, OffsetDateTime atualizadoEm) {
		super();
		this.id = id;
		this.nomeCientifico = nomeCientifico;
		this.genero = genero;
		this.classeTaxonomica = classeTaxonomica;
		this.estiloVida = estiloVida;
		this.descricao = descricao;
		this.criadoEm = criadoEm;
		this.atualizadoEm = atualizadoEm;
	}
	
	public Especie(String nomeCientifico, String genero, String classeTaxonomica, EstiloVida estiloVida,
			String descricao) {
		super();
		this.nomeCientifico = nomeCientifico;
		this.genero = genero;
		this.classeTaxonomica = classeTaxonomica;
		this.estiloVida = estiloVida;
		this.descricao = descricao;
	}
	
	public Especie() {
		super();
	}

	@PrePersist
	private void beforePersist() {

		OffsetDateTime dateTime = OffsetDateTime.now();
		setCriadoEm(dateTime);
		setAtualizadoEm(dateTime);

	}

	@PreUpdate
	private void beforeUpdate() {
		OffsetDateTime dateTime = OffsetDateTime.now();
		setAtualizadoEm(dateTime);
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNomeCientifico() {
		return nomeCientifico;
	}

	public void setNomeCientifico(String nomeCientifico) {
		this.nomeCientifico = nomeCientifico;
	}

	public String getGenero() {
		return genero;
	}

	public void setGenero(String genero) {
		this.genero = genero;
	}

	public String getClasseTaxonomica() {
		return classeTaxonomica;
	}

	public void setClasseTaxonomica(String classeTaxonomica) {
		this.classeTaxonomica = classeTaxonomica;
	}

	public EstiloVida getEstiloVida() {
		return estiloVida;
	}

	public void setEstiloVida(EstiloVida estiloVida) {
		this.estiloVida = estiloVida;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public OffsetDateTime getCriadoEm() {
		return criadoEm;
	}

	public void setCriadoEm(OffsetDateTime criadoEm) {
		this.criadoEm = criadoEm;
	}

	public OffsetDateTime getAtualizadoEm() {
		return atualizadoEm;
	}

	public void setAtualizadoEm(OffsetDateTime atualizadoEm) {
		this.atualizadoEm = atualizadoEm;
	}

}
