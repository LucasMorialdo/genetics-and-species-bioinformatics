package com.lucasmorialdo.gsb.sequencia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.StringReader;
import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.lucasmorialdo.gsb.common.exception.BadRequestException;
import com.lucasmorialdo.gsb.sequencia.dto.FastaRegistro;
import com.lucasmorialdo.gsb.sequencia.dto.MotivoOcorrencia;

public class DnaUtilsTest {
	
	@Test
	void normalizarValidar_sucesso() {
		
		assertEquals("ATGCN", DnaUtils.normalizarValidarDna(" at gc\n n"));
		
	}
	
	@Test
	void normalizarValidar_caractereInvalido() {
		
		assertThrows(BadRequestException.class, () -> DnaUtils.normalizarValidarDna(null));
		
		assertThrows(BadRequestException.class, () -> DnaUtils.normalizarValidarDna("ATGX"));
	}
	
	@Test
	void calcularConteudoGC_sucesso() {
		
		assertEquals(new BigDecimal("33.33"), DnaUtils.calcularConteudoGC("ATG"));
		
		assertEquals(new BigDecimal("50.00"), DnaUtils.calcularConteudoGC("ATGC"));
		
		assertEquals(new BigDecimal("100.00"), DnaUtils.calcularConteudoGC("GCGC"));
		
	}
	
	@Test
	void calcularConteudoGC_arredondamento() {
		
		assertEquals(new BigDecimal("00.00"), DnaUtils.calcularConteudoGC("AAT"));
		
		assertEquals(new BigDecimal("33.33"), DnaUtils.calcularConteudoGC("ATG"));
		
	}
	
	@Test
	void obterFitaComplementar_sucesso() {
		
		assertEquals("GCAT", DnaUtils.obterFitaComplementar("ATGC", false));
		
	}
	
	@Test
	void obterFitaComplementar_sucessoRna() {
		
		assertEquals("GCAU", DnaUtils.obterFitaComplementar("ATGC", true));
		
	}
	
	@Test
	void parseFasta_sucesso() {
		
		String fasta = """
				>scaffold_1 Ascochyta koolunga chr1
		        ATGCGATC
		        GATC
		
		        >scaffold_2 contig 2
		        GGCC
				""";
		
		List<FastaRegistro> registros = DnaUtils.parseFasta(new BufferedReader(new StringReader(fasta)));
		
		assertEquals(2, registros.size());
		assertEquals("scaffold_1", registros.get(0).identificador());
		assertEquals("scaffold_2", registros.get(1).identificador());
		assertEquals("ATGCGATCGATC", registros.get(0).sequenciaDna());
		
	}
	
	@Test
	void parseFasta_inicioInvalido() {
		
		String fasta = """
				ATGCGATC
		        GATC
		
		        >scaffold_2 contig 2
		        GGCC
				""";
		
		assertThrows(BadRequestException.class, () -> DnaUtils.parseFasta(new BufferedReader(new StringReader(fasta))));
		
	}
	
	@Test
	void parseFasta_cabecalhoSemSequencia() {
		
		String fasta = """
				>scaffold_1 Ascochyta koolunga chr1\n>scaffold_2 contig 2\nATGC
				""";
		
		assertThrows(BadRequestException.class, () -> DnaUtils.parseFasta(new BufferedReader(new StringReader(fasta))));
		
	}
	
	@Test
	void buscarMotivos_sucesso() {
		
		List<MotivoOcorrencia> lstOcorrencias = DnaUtils.buscarMotivo("ATGAATTCGG", "GAATTC");
		
		assertEquals(1, lstOcorrencias.size());
		assertEquals(3, lstOcorrencias.getFirst().inicio());
		assertEquals(8, lstOcorrencias.getFirst().fim());
		
		assertEquals("GAATTC", lstOcorrencias.getFirst().trecho());
		
		List<MotivoOcorrencia> lstOcorrenciasRegEx = DnaUtils.buscarMotivo("CCATGAAATAAAGG", "ATG[ACGT]{3}TAA");
		
		assertEquals(1, lstOcorrenciasRegEx.size());
		assertEquals(3, lstOcorrenciasRegEx.getFirst().inicio());
		assertEquals(11, lstOcorrenciasRegEx.getFirst().fim());
		
		assertEquals("ATGAAATAA", lstOcorrenciasRegEx.getFirst().trecho());
		
	}
	
	@Test
	void buscarMotivos_semOcorrencias() { 
		
		assertTrue(DnaUtils.buscarMotivo("AAAAAA", "GAATTC").isEmpty());
		
	}

	@Test
	void buscarMotivos_motivoInvalido() {
		
		assertThrows(BadRequestException.class, () -> DnaUtils.buscarMotivo("ATGC", "[ATG"));
		assertThrows(BadRequestException.class, () -> DnaUtils.buscarMotivo("ATGC", ""));
		assertThrows(BadRequestException.class, () -> DnaUtils.buscarMotivo("ATGC", null));
		
	}
}
