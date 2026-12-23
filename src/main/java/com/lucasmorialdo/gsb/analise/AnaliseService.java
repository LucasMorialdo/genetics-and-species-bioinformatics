package com.lucasmorialdo.gsb.analise;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lucasmorialdo.gsb.analise.dto.AnaliseRequest;
import com.lucasmorialdo.gsb.analise.dto.AnaliseResponse;
import com.lucasmorialdo.gsb.analise.dto.ComparativoAnaliseResponse;
import com.lucasmorialdo.gsb.common.exception.BadRequestException;
import com.lucasmorialdo.gsb.common.exception.ResourceNotFoundException;
import com.lucasmorialdo.gsb.genoma.Genoma;
import com.lucasmorialdo.gsb.genoma.GenomaRepository;

@Service
public class AnaliseService {
	
	private final AnaliseRepository analiseRepository;
	private final GenomaRepository genomaRepository;
	
	public AnaliseService(AnaliseRepository analiseRepository, GenomaRepository genomaRepository) {
		this.analiseRepository = analiseRepository;
		this.genomaRepository = genomaRepository;
	}
	
	private Analise buscarEntidadePorId(Long id) {
		return analiseRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Recurso não encontrado!"));
	}
	
	@Transactional
	public AnaliseResponse criarAnalise(Long genomaId, AnaliseRequest request) {
		
		Genoma genoma = genomaRepository.findById(genomaId).orElseThrow(() -> new ResourceNotFoundException("Recurso não encontrado!"));
		
		Integer janelasInvestigadas = request.janelasInvestigadas();
		Integer janelasAfetadas = request.janelasAfetadas();
		BigDecimal proporcaoAfetadaPercent = request.proporcaoAfetadaPercent();
		
		if (janelasInvestigadas != null && janelasAfetadas != null && janelasAfetadas > janelasInvestigadas) {
			throw new BadRequestException("O número de janelas afetadas é maior do que o número de janelas investigadas!");
		}
		
		if (proporcaoAfetadaPercent == null && janelasInvestigadas != null && janelasAfetadas != null) {
			if (janelasInvestigadas == 0) {
				proporcaoAfetadaPercent = new BigDecimal("0.000");
			} else {
				proporcaoAfetadaPercent = BigDecimal.valueOf(janelasAfetadas * 100L).divide(BigDecimal.valueOf(janelasInvestigadas), 3, RoundingMode.HALF_UP);
			}
		}
		
		StatusAnalise status = request.status() != null ? request.status() : StatusAnalise.CONCLUIDA;
		
		Map<String, Object> parametros = request.parametros() != null ? request.parametros() : new HashMap<>();
		
		Analise nova = new Analise(genoma, request.ferramenta(), request.versaoFerramenta(), request.tipoAnalise(), status, janelasInvestigadas, janelasAfetadas, proporcaoAfetadaPercent, parametros);
		
		Analise salva = analiseRepository.saveAndFlush(nova);
		
		return AnaliseResponse.from(salva);
		
	}
	
	@Transactional(readOnly = true)
	public Page<AnaliseResponse> listar(Long genomaId, String ferramenta, String tipoAnalise, StatusAnalise status, Pageable pageable) {
		
		Specification<Analise> spec = Specification.unrestricted();
		
		if (genomaId != null) {
			spec = spec.and((root, _, cb) -> cb.equal(root.get("genoma").get("id"), genomaId));
		}
		
		if (ferramenta != null && !ferramenta.isBlank()) {
			spec = spec.and((root, _, cb) -> cb.equal(cb.lower(root.get("ferramenta")), ferramenta.trim().toLowerCase(Locale.ROOT)));
		}
		
		if (tipoAnalise != null && !tipoAnalise.isBlank()) {
			spec = spec.and((root, _, cb) -> cb.equal(cb.lower(root.get("tipoAnalise")), tipoAnalise.trim().toLowerCase(Locale.ROOT)));
		}
		
		if (status != null) {
			spec = spec.and((root, _, cb) -> cb.equal(root.get("statusAnalise"), status));
		}
		
		return analiseRepository.findAll(spec, pageable).map(AnaliseResponse::from);
		
	}
	
	@Transactional(readOnly = true) 
	public AnaliseResponse buscarPorId(Long id) {
		return AnaliseResponse.from(buscarEntidadePorId(id));
	}
	
	@Transactional
	public void deletar(Long id) {
		
		Analise deletar = buscarEntidadePorId(id);
		
		analiseRepository.delete(deletar);
		
	}
	
	@Transactional(readOnly = true)
	public List<ComparativoAnaliseResponse> buscarComparativo(String tipoAnalise, String ferramenta) {
		
		String tipoAnaliseNormalizado = (tipoAnalise == null || tipoAnalise.isBlank()) ? null : tipoAnalise.trim();
		
		String ferramentaNormalizada = (ferramenta == null || ferramenta.isBlank()) ? null : ferramenta.trim();
		
		return analiseRepository.buscarComparativo(tipoAnaliseNormalizado, ferramentaNormalizada);
		
	}

}
