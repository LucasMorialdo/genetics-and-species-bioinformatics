package com.lucasmorialdo.gsb.genoma;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.Set;

import com.lucasmorialdo.gsb.especie.Especie;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "genomas")
public class Genoma {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "especie_id", nullable = false)
	private Especie especie;
	@Column(name = "codigo_acesso", length = 60, nullable = false, unique = true)
	private String codigoAcesso;
	@Column(name = "tamanho_bp", nullable = false)
	private Long tamanhoBp;
	@Column(name = "conteudo_gc_percent", precision = 5, scale = 2, nullable = false)
	private BigDecimal conteudoGcPercent;
	@Column(name = "n50_bp")
	private Long n50bp;
	@Column(name = "quantidade_contigs")
	private Integer quantidadeContigs;
	@Column(name = "ano_publicacao")
	private Integer anoPublicacao;
	@Column(name = "fonte", length = 100)
	private String fonte;
	@Column(name = "status", length = 20, nullable = false)
	@Enumerated(EnumType.STRING)
	private StatusGenoma status = StatusGenoma.BRUTO;
	@Column(updatable = false, name = "criado_em", nullable = false)
	private OffsetDateTime criadoEm;
	@Column(name = "atualizado_em", nullable = false)
	private OffsetDateTime atualizadoEm;

	@ManyToMany
	@JoinTable(name = "genoma_tags", joinColumns = @JoinColumn(name = "genoma_id"), inverseJoinColumns = @JoinColumn(name = "tag_id"))
	private Set<Tag> tags = new HashSet<>();

	public Genoma() {
		super();
	}
	
	public Genoma(Long id, Especie especie, String codigoAcesso, Long tamanhoBp, BigDecimal conteudoGcPercent,
			Long n50bp, Integer quantidadeContigs, Integer anoPublicacao, String fonte, OffsetDateTime criadoEm,
			OffsetDateTime atualizadoEm) {
		super();
		this.id = id;
		this.especie = especie;
		this.codigoAcesso = codigoAcesso;
		this.tamanhoBp = tamanhoBp;
		this.conteudoGcPercent = conteudoGcPercent;
		this.n50bp = n50bp;
		this.quantidadeContigs = quantidadeContigs;
		this.anoPublicacao = anoPublicacao;
		this.fonte = fonte;
		this.criadoEm = criadoEm;
		this.atualizadoEm = atualizadoEm;
	}

	public Genoma(Long id, Especie especie, String codigoAcesso, Long tamanhoBp, BigDecimal conteudoGcPercent,
			Long n50bp, Integer quantidadeContigs, Integer anoPublicacao, String fonte, StatusGenoma status,
			OffsetDateTime criadoEm, OffsetDateTime atualizadoEm, Set<Tag> tags) {
		super();
		this.id = id;
		this.especie = especie;
		this.codigoAcesso = codigoAcesso;
		this.tamanhoBp = tamanhoBp;
		this.conteudoGcPercent = conteudoGcPercent;
		this.n50bp = n50bp;
		this.quantidadeContigs = quantidadeContigs;
		this.anoPublicacao = anoPublicacao;
		this.fonte = fonte;
		this.status = status;
		this.criadoEm = criadoEm;
		this.atualizadoEm = atualizadoEm;
		this.tags = tags;
	}
	
	public Genoma(Especie especie, String codigoAcesso, Long tamanhoBp, BigDecimal conteudoGcPercent, Long n50bp,
			Integer quantidadeContigs, Integer anoPublicacao, String fonte) {
		super();
		this.especie = especie;
		this.codigoAcesso = codigoAcesso;
		this.tamanhoBp = tamanhoBp;
		this.conteudoGcPercent = conteudoGcPercent;
		this.n50bp = n50bp;
		this.quantidadeContigs = quantidadeContigs;
		this.anoPublicacao = anoPublicacao;
		this.fonte = fonte;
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

	public Especie getEspecie() {
		return especie;
	}

	public void setEspecie(Especie especie) {
		this.especie = especie;
	}

	public String getCodigoAcesso() {
		return codigoAcesso;
	}

	public void setCodigoAcesso(String codigoAcesso) {
		this.codigoAcesso = codigoAcesso;
	}

	public Long getTamanhoBp() {
		return tamanhoBp;
	}

	public void setTamanhoBp(Long tamanhoBp) {
		this.tamanhoBp = tamanhoBp;
	}

	public BigDecimal getConteudoGcPercent() {
		return conteudoGcPercent;
	}

	public void setConteudoGcPercent(BigDecimal conteudoGcPercent) {
		this.conteudoGcPercent = conteudoGcPercent;
	}

	public Long getN50bp() {
		return n50bp;
	}

	public void setN50bp(Long n50bp) {
		this.n50bp = n50bp;
	}

	public Integer getQuantidadeContigs() {
		return quantidadeContigs;
	}

	public void setQuantidadeContigs(Integer quantidadeContigs) {
		this.quantidadeContigs = quantidadeContigs;
	}

	public Integer getAnoPublicacao() {
		return anoPublicacao;
	}

	public void setAnoPublicacao(Integer anoPublicacao) {
		this.anoPublicacao = anoPublicacao;
	}

	public String getFonte() {
		return fonte;
	}

	public void setFonte(String fonte) {
		this.fonte = fonte;
	}

	public StatusGenoma getStatus() {
		return status;
	}

	public void setStatus(StatusGenoma status) {
		this.status = status;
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

	public Set<Tag> getTags() {
		return tags;
	}

	public void setTags(Set<Tag> tags) {
		this.tags = tags;
	}

}
