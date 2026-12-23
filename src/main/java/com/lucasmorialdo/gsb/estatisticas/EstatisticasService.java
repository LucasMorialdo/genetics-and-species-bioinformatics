package com.lucasmorialdo.gsb.estatisticas;

import java.util.EnumMap;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lucasmorialdo.gsb.analise.AnaliseRepository;
import com.lucasmorialdo.gsb.especie.EspecieRepository;
import com.lucasmorialdo.gsb.estatisticas.dto.ResumoEstatisticasResponse;
import com.lucasmorialdo.gsb.genoma.GenomaRepository;
import com.lucasmorialdo.gsb.genoma.StatusGenoma;
import com.lucasmorialdo.gsb.sequencia.SequenciaRepository;

@Service
public class EstatisticasService {
	
	private final AnaliseRepository analiseRepository;
	private final EspecieRepository especieRepository;
	private final GenomaRepository genomaRepository;
	private final SequenciaRepository sequenciaRepository;
	
	public EstatisticasService(AnaliseRepository analiseRepository, EspecieRepository especieRepository, GenomaRepository genomaRepository, SequenciaRepository sequenciaRepository) {
		this.analiseRepository = analiseRepository;
		this.especieRepository = especieRepository;
		this.genomaRepository = genomaRepository;
		this.sequenciaRepository = sequenciaRepository;
	}
	
	@Transactional(readOnly = true)
	public ResumoEstatisticasResponse obterResumo() {
		
		long totalAnalises = analiseRepository.count();
		long totalEspecies = especieRepository.count();
		long totalGenomas = genomaRepository.count();
		long totalSequencias = sequenciaRepository.count();
		
		Map<StatusGenoma, Long> genomasPorStatus = new EnumMap<>(StatusGenoma.class);
		for (StatusGenoma status : StatusGenoma.values()) {
			genomasPorStatus.put(status, genomaRepository.countByStatus(status));
		}
		
		Double mediaTamanho = genomaRepository.calcularMediaTamanhoBp();
		Double mediaGc = genomaRepository.calcularMediaGcPercent();
		
		return new ResumoEstatisticasResponse(totalEspecies, totalGenomas, genomasPorStatus, mediaTamanho, mediaGc, totalSequencias, totalAnalises);
		
	}

}
