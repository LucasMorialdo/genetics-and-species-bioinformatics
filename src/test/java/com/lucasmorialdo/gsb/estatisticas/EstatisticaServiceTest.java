package com.lucasmorialdo.gsb.estatisticas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.lucasmorialdo.gsb.analise.AnaliseRepository;
import com.lucasmorialdo.gsb.especie.EspecieRepository;
import com.lucasmorialdo.gsb.estatisticas.EstatisticasService;
import com.lucasmorialdo.gsb.estatisticas.dto.ResumoEstatisticasResponse;
import com.lucasmorialdo.gsb.genoma.GenomaRepository;
import com.lucasmorialdo.gsb.sequencia.SequenciaRepository;

@ExtendWith(MockitoExtension.class)
public class EstatisticaServiceTest {
	
	@Mock
	private AnaliseRepository analiseRepository;
	@Mock
	private EspecieRepository especieRepository;
	@Mock
	private GenomaRepository genomaRepository;
	@Mock
	private SequenciaRepository sequenciaRepository;
	
	@InjectMocks
	private EstatisticasService service;
	
	@Test
	void obterResumo_comDados() {
		
		when(analiseRepository.count()).thenReturn(2L);
		when(especieRepository.count()).thenReturn(2L);
		when(genomaRepository.count()).thenReturn(2L);
		when(sequenciaRepository.count()).thenReturn(2L);
		when(genomaRepository.countByStatus(any())).thenReturn(3L);
		when(genomaRepository.calcularMediaTamanhoBp()).thenReturn(2500.5);
		when(genomaRepository.calcularMediaGcPercent()).thenReturn(42.5);
		
		ResumoEstatisticasResponse response = service.obterResumo();
		
		assertEquals(2L, response.totalAnalises());
		assertEquals(2L, response.totalEspecies());
		assertEquals(2L, response.totalGenomas());
		assertEquals(2L, response.totalSequencias());
		assertEquals(3L, response.genomasPorStatus().size());
		assertEquals(2500.5, response.mediaTamanhoGenomaBp());
		assertEquals(42.5, response.mediaConteudoGcPercent());
		
		verify(analiseRepository).count();
		verify(especieRepository).count();
		verify(genomaRepository).count();
		verify(sequenciaRepository).count();
		verify(genomaRepository, times(3)).countByStatus(any());
		verify(genomaRepository).calcularMediaTamanhoBp();
		verify(genomaRepository).calcularMediaGcPercent();
		
	}
	
	@Test
	void obterResumo_bancoVazio() {
		
		when(analiseRepository.count()).thenReturn(0L);
		when(especieRepository.count()).thenReturn(0L);
		when(genomaRepository.count()).thenReturn(0L);
		when(sequenciaRepository.count()).thenReturn(0L);
		when(genomaRepository.countByStatus(any())).thenReturn(0L);
		when(genomaRepository.calcularMediaTamanhoBp()).thenReturn(null);
		when(genomaRepository.calcularMediaGcPercent()).thenReturn(null);
		
		ResumoEstatisticasResponse response = service.obterResumo();
		
		assertEquals(0L, response.totalAnalises());
		assertEquals(0L, response.totalEspecies());
		assertEquals(0L, response.totalGenomas());
		assertEquals(0L, response.totalSequencias());
		assertEquals(3L, response.genomasPorStatus().size());
		assertNull(response.mediaTamanhoGenomaBp());
		assertNull(response.mediaConteudoGcPercent());
		
		verify(analiseRepository).count();
		verify(especieRepository).count();
		verify(genomaRepository).count();
		verify(sequenciaRepository).count();
		verify(genomaRepository, times(3)).countByStatus(any());
		verify(genomaRepository).calcularMediaTamanhoBp();
		verify(genomaRepository).calcularMediaGcPercent();
		
	}

}
