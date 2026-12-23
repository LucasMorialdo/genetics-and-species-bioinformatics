package com.lucasmorialdo.gsb.analise;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.lucasmorialdo.gsb.genoma.Genoma;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "analises")
public class Analise {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "genoma_id", nullable = false)
	private Genoma genoma;
	@Column(length = 100, nullable = false)
	private String ferramenta;
	@Column(name = "versao_ferramenta", length = 40)
	private String versaoFerramenta;
	@Column(name = "tipo_analise", length = 60, nullable = false)
	private String tipoAnalise;
	@Enumerated(EnumType.STRING)
	@Column(name = "status", length = 20, nullable = false)
	private StatusAnalise statusAnalise = StatusAnalise.CONCLUIDA;
	@Column(name = "janelas_investigadas")
	private Integer janelasInvestigadas;
	@Column(name = "janelas_afetadas")
	private Integer janelasAfetadas;
	@Column(name = "proporcao_afetada_percent", precision = 6, scale = 3)
	private BigDecimal proporcaoAfetadaPercent;
	@JdbcTypeCode(SqlTypes.JSON)
	@Column(name = "parametros", columnDefinition = "jsonb", nullable = false)
	private Map<String, Object> parametros = new HashMap<>();
	@Column(name = "executado_em", nullable = false, updatable = false)
	private OffsetDateTime executadoEm;

	public Analise() {
		super();
	}

	public Analise(Genoma genoma, String ferramenta, String versaoFerramenta, String tipoAnalise,
			StatusAnalise statusAnalise, Integer janelasInvestigadas, Integer janelasAfetadas,
			BigDecimal proporcaoAfetadaPercent, Map<String, Object> parametros) {
		super();
		this.genoma = genoma;
		this.ferramenta = ferramenta;
		this.versaoFerramenta = versaoFerramenta;
		this.tipoAnalise = tipoAnalise;
		this.statusAnalise = statusAnalise;
		this.janelasInvestigadas = janelasInvestigadas;
		this.janelasAfetadas = janelasAfetadas;
		this.proporcaoAfetadaPercent = proporcaoAfetadaPercent;
		this.parametros = parametros;
	}

	public Analise(Long id, Genoma genoma, String ferramenta, String versaoFerramenta, String tipoAnalise,
			StatusAnalise statusAnalise, Integer janelasInvestigadas, Integer janelasAfetadas,
			BigDecimal proporcaoAfetadaPercent, Map<String, Object> parametros, OffsetDateTime executadoEm) {
		super();
		this.id = id;
		this.genoma = genoma;
		this.ferramenta = ferramenta;
		this.versaoFerramenta = versaoFerramenta;
		this.tipoAnalise = tipoAnalise;
		this.statusAnalise = statusAnalise;
		this.janelasInvestigadas = janelasInvestigadas;
		this.janelasAfetadas = janelasAfetadas;
		this.proporcaoAfetadaPercent = proporcaoAfetadaPercent;
		this.parametros = parametros;
		this.executadoEm = executadoEm;
	}
	
	@PrePersist
	private void beforePersist() {
		
		OffsetDateTime dateTime = OffsetDateTime.now();
		setExecutadoEm(dateTime);
		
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

	public String getFerramenta() {
		return ferramenta;
	}

	public void setFerramenta(String ferramenta) {
		this.ferramenta = ferramenta;
	}

	public String getVersaoFerramenta() {
		return versaoFerramenta;
	}

	public void setVersaoFerramenta(String versaoFerramenta) {
		this.versaoFerramenta = versaoFerramenta;
	}

	public String getTipoAnalise() {
		return tipoAnalise;
	}

	public void setTipoAnalise(String tipoAnalise) {
		this.tipoAnalise = tipoAnalise;
	}

	public StatusAnalise getStatusAnalise() {
		return statusAnalise;
	}

	public void setStatusAnalise(StatusAnalise statusAnalise) {
		this.statusAnalise = statusAnalise;
	}

	public Integer getJanelasInvestigadas() {
		return janelasInvestigadas;
	}

	public void setJanelasInvestigadas(Integer janelasInvestigadas) {
		this.janelasInvestigadas = janelasInvestigadas;
	}

	public Integer getJanelasAfetadas() {
		return janelasAfetadas;
	}

	public void setJanelasAfetadas(Integer janelasAfetadas) {
		this.janelasAfetadas = janelasAfetadas;
	}

	public BigDecimal getProporcaoAfetadaPercent() {
		return proporcaoAfetadaPercent;
	}

	public void setProporcaoAfetadaPercent(BigDecimal proporcaoAfetadaPercent) {
		this.proporcaoAfetadaPercent = proporcaoAfetadaPercent;
	}

	public Map<String, Object> getParametros() {
		return parametros;
	}

	public void setParametros(Map<String, Object> parametros) {
		this.parametros = parametros;
	}

	public OffsetDateTime getExecutadoEm() {
		return executadoEm;
	}

	public void setExecutadoEm(OffsetDateTime executadoEm) {
		this.executadoEm = executadoEm;
	}

}
