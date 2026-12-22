package com.lucasmorialdo.gsb.sequencia;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import com.lucasmorialdo.gsb.genoma.Genoma;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "sequencias", uniqueConstraints = @UniqueConstraint(name = "uq_sequencias_genoma_identificador", columnNames = {
		"genoma_id", "identificador" }))
public class Sequencia {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "genoma_id", nullable = false)
	private Genoma genoma;
	@Column(length = 100, nullable = false)
	private String identificador;
	@Column(length = 255)
	private String cabecalho;
	@Column(name = "sequencia_dna", columnDefinition = "TEXT", nullable = false)
	private String sequenciaDna;
	@Column(name = "tamanho_bp", nullable = false)
	private Integer tamanhoBp;
	@Column(name = "conteudo_gc_percent", precision = 5, scale = 2, nullable = false)
	private BigDecimal conteudoGcPercent;
	@Column(name = "criado_em", nullable = false, updatable = false)
	private OffsetDateTime criadoEm;

	public Sequencia() {
		super();
	}

	public Sequencia(Genoma genoma, String identificador, String cabecalho, String sequenciaDna, Integer tamanhoBp,
			BigDecimal conteudoGcPercent) {
		super();
		this.genoma = genoma;
		this.identificador = identificador;
		this.cabecalho = cabecalho;
		this.sequenciaDna = sequenciaDna;
		this.tamanhoBp = tamanhoBp;
		this.conteudoGcPercent = conteudoGcPercent;
	}

	public Sequencia(Long id, Genoma genoma, String identificador, String cabecalho, String sequenciaDna,
			Integer tamanhoBp, BigDecimal conteudoGcPercent, OffsetDateTime criadoEm) {
		super();
		this.id = id;
		this.genoma = genoma;
		this.identificador = identificador;
		this.cabecalho = cabecalho;
		this.sequenciaDna = sequenciaDna;
		this.tamanhoBp = tamanhoBp;
		this.conteudoGcPercent = conteudoGcPercent;
		this.criadoEm = criadoEm;
	}

	@PrePersist
	private void beforePersist() {

		OffsetDateTime dateTime = OffsetDateTime.now();
		setCriadoEm(dateTime);

	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Genoma getGenoma() {
		return genoma;
	}

	public void setGenoma(Genoma genoma) {
		this.genoma = genoma;
	}

	public String getIdentificador() {
		return identificador;
	}

	public void setIdentificador(String identificador) {
		this.identificador = identificador;
	}

	public String getCabecalho() {
		return cabecalho;
	}

	public void setCabecalho(String cabecalho) {
		this.cabecalho = cabecalho;
	}

	public String getSequenciaDna() {
		return sequenciaDna;
	}

	public void setSequenciaDna(String sequenciaDna) {
		this.sequenciaDna = sequenciaDna;
	}

	public Integer getTamanhoBp() {
		return tamanhoBp;
	}

	public void setTamanhoBp(Integer tamanhoBp) {
		this.tamanhoBp = tamanhoBp;
	}

	public BigDecimal getConteudoGcPercent() {
		return conteudoGcPercent;
	}

	public void setConteudoGcPercent(BigDecimal conteudoGcPercent) {
		this.conteudoGcPercent = conteudoGcPercent;
	}

	public OffsetDateTime getCriadoEm() {
		return criadoEm;
	}

	public void setCriadoEm(OffsetDateTime criadoEm) {
		this.criadoEm = criadoEm;
	}

}
