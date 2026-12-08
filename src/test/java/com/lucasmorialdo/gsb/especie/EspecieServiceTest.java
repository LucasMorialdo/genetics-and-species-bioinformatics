package com.lucasmorialdo.gsb.especie;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.OffsetDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.lucasmorialdo.gsb.common.exception.BusinessConflictException;
import com.lucasmorialdo.gsb.common.exception.ResourceNotFoundException;
import com.lucasmorialdo.gsb.especie.dto.EspecieRequest;
import com.lucasmorialdo.gsb.especie.dto.EspecieResponse;

@ExtendWith(MockitoExtension.class)
public class EspecieServiceTest {
	
	@Mock
	private EspecieRepository repository;
	
	@InjectMocks
	private EspecieService service;
	
	@Test
	void criarEspecie_nomeJaExistente() {
		EspecieRequest request = new EspecieRequest("Ascochyta koolunga", "Ascochyta", "Dothideomycetes", EstiloVida.PATOGENO, "Desc");
		
		when(repository.existsByNomeCientificoIgnoreCase("Ascochyta koolunga")).thenReturn(true);
		
		assertThrows(BusinessConflictException.class, () -> service.criarEspecie(request));
		verify(repository, never()).saveAndFlush(any());
	}
	
	@Test
	void criarEspecie_sucesso() {
		EspecieRequest request = new EspecieRequest("Ascochyta koolunga", "Ascochyta", "Dothideomycetes", EstiloVida.PATOGENO, "Desc");
		
		OffsetDateTime agora = OffsetDateTime.now();
		
		Especie salvaNoBanco = new Especie(1L, "Ascochyta koolunga", "Ascochyta", "Dothideomycetes", EstiloVida.PATOGENO, "Desc", agora, agora);
		
		when(repository.existsByNomeCientificoIgnoreCase("Ascochyta koolunga")).thenReturn(false);
		when(repository.saveAndFlush(any(Especie.class))).thenReturn(salvaNoBanco);
		
		EspecieResponse response = service.criarEspecie(request);
		
		assertEquals(1L, response.id());
		assertEquals("Ascochyta koolunga", response.nomeCientifico());
		assertEquals(EstiloVida.PATOGENO, response.estiloVida());
		verify(repository).saveAndFlush(any(Especie.class));
	}
	
	@Test
	void buscarPorIdNaoExistente() {
		
		when(repository.findById(99L)).thenReturn(Optional.empty());
		
		assertThrows(ResourceNotFoundException.class, () -> service.buscarPorId(99L));
		verify(repository).findById(99L);
		
	}
	
	@Test
	void buscarPorIdExistente() {
		OffsetDateTime agora = OffsetDateTime.now();
		Especie salvaNoBanco = new Especie(1L, "Ascochyta koolunga", "Ascochyta", "Dothideomycetes", EstiloVida.PATOGENO, "Desc", agora, agora);
		
		when(repository.findById(1L)).thenReturn(Optional.of(salvaNoBanco));
		
		EspecieResponse response = service.buscarPorId(1L);
		
		assertEquals(salvaNoBanco.getId(), response.id());
		assertEquals("Ascochyta koolunga", response.nomeCientifico());
		assertEquals(EstiloVida.PATOGENO, response.estiloVida());
		verify(repository).findById(1L);
	}
	
	@Test
	void atualizarComSucesso() {
		
		OffsetDateTime agora = OffsetDateTime.now();
		Especie existente = new Especie(1L, "Ascochyta koolunga", "Ascochyta", "Dothideomycetes", EstiloVida.PATOGENO, "Desc", agora, agora);
		EspecieRequest request = new EspecieRequest("Aaosphaeria arxii", "Aaosphaeria", "Dothideomycetes", EstiloVida.SAPROBIO, "Desc nova");
		
		when(repository.findById(1L)).thenReturn(Optional.of(existente));
		when(repository.existsByNomeCientificoIgnoreCaseAndIdNot(request.nomeCientifico(), existente.getId())).thenReturn(false);
		when(repository.saveAndFlush(existente)).thenReturn(existente);
		
		EspecieResponse response = service.atualizar(existente.getId(), request);
		
		assertEquals(existente.getId(), response.id());
		assertEquals(request.nomeCientifico(), response.nomeCientifico());
		assertEquals(request.genero(), response.genero());
		assertEquals(request.classeTaxonomica(), response.classeTaxonomica());
		assertEquals(request.estiloVida(), response.estiloVida());
		assertEquals(request.descricao(), response.descricao());
		verify(repository).saveAndFlush(existente);
		
	}
	
	@Test
	void atualizarConflito() {
		
		OffsetDateTime agora = OffsetDateTime.now();
		Especie existente = new Especie(1L, "Ascochyta koolunga", "Ascochyta", "Dothideomycetes", EstiloVida.PATOGENO, "Desc", agora, agora);
		EspecieRequest request = new EspecieRequest("Aaosphaeria arxii", "Aaosphaeria", "Dothideomycetes", EstiloVida.SAPROBIO, "Desc nova");
		
		when(repository.findById(1L)).thenReturn(Optional.of(existente));
		when(repository.existsByNomeCientificoIgnoreCaseAndIdNot(request.nomeCientifico(), existente.getId())).thenReturn(true);
		
		assertThrows(BusinessConflictException.class, () -> service.atualizar(1L, request));
		
		verify(repository, never()).saveAndFlush(any());
		
	}
	
	@Test
	void atualizarNaoExiste() {
		

		EspecieRequest request = new EspecieRequest("Aaosphaeria arxii", "Aaosphaeria", "Dothideomycetes", EstiloVida.SAPROBIO, "Desc nova");
		
		when(repository.findById(99L)).thenReturn(Optional.empty());
		
		assertThrows(ResourceNotFoundException.class, () -> service.atualizar(99L, request));
		
		verify(repository, never()).saveAndFlush(any());
		
	}
	
	@Test
	void deletarExistente() {
		
		OffsetDateTime agora = OffsetDateTime.now();
		Especie existente = new Especie(1L, "Ascochyta koolunga", "Ascochyta", "Dothideomycetes", EstiloVida.PATOGENO, "Desc", agora, agora);
		
		when(repository.findById(1L)).thenReturn(Optional.of(existente));
		
		service.deletar(1L);
		
		verify(repository).delete(existente);
		
	}
	
	@Test
	void deletarNaoExistente() {
		
		when(repository.findById(99L)).thenReturn(Optional.empty());
		
		assertThrows(ResourceNotFoundException.class, () -> service.deletar(99L));
		
		verify(repository, never()).delete(any(Especie.class));
		
	}

}
