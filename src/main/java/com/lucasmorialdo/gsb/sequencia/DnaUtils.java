package com.lucasmorialdo.gsb.sequencia;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import com.lucasmorialdo.gsb.common.exception.BadRequestException;
import com.lucasmorialdo.gsb.sequencia.dto.FastaRegistro;
import com.lucasmorialdo.gsb.sequencia.dto.MotivoOcorrencia;

public class DnaUtils {
	
	private static final Pattern DNA_VALIDO = Pattern.compile("^[ATCGNU]+$");
	
	private DnaUtils() {
		super();
	}
	
	public static String normalizarValidarDna(String sequencia) {
		
		if (sequencia == null) {
			throw new BadRequestException("Sequencia inválida!");
		}
		
		String sequenciaNormalizada = sequencia.replaceAll("\\s+", "").toUpperCase(Locale.ROOT);
		
		if (sequenciaNormalizada.isEmpty() || !DNA_VALIDO.matcher(sequenciaNormalizada).matches()) {
			throw new BadRequestException("Sequência inválida!");
		}
		
		return sequenciaNormalizada;
		
	}
	
	public static BigDecimal calcularConteudoGC(String sequencia) {
		
		String sequenciaNormalizada = normalizarValidarDna(sequencia);
		
		long gcCount = sequenciaNormalizada.chars().filter(ch -> ch == 'C' || ch == 'G').count();
		
		return BigDecimal.valueOf(gcCount * 100L).divide(BigDecimal.valueOf(sequenciaNormalizada.length()), 2, RoundingMode.HALF_UP);
		
	}
	
	public static String obterFitaComplementar(String sequencia, boolean paraRna) {
		
		String sequenciaNormalizada = normalizarValidarDna(sequencia);
		String fitaComplementar = "";
		StringBuilder sb = new StringBuilder();
		
		for (int i = sequenciaNormalizada.length() - 1; i >= 0; i--) {
			
			char ch = sequenciaNormalizada.charAt(i);
			
			switch (ch) {
				case 'A':
					char novaBase = paraRna ? 'U' : 'T';
					sb.append(novaBase);
					break;
				case 'T':
					sb.append('A');
					break;
				case 'C':
					sb.append('G');
					break;
				case 'G':
					sb.append('C');
					break;
				case 'N':
					sb.append('N');
					break;
				case 'U':
					sb.append('A');
					break;
				default:
					break;
			}
			
		}
		
		fitaComplementar = sb.toString();
		
		return fitaComplementar;
		
	}
	
	public static List<FastaRegistro> parseFasta(BufferedReader reader) {
		
		try {
			
			List<FastaRegistro> lstRegistros = new ArrayList<>(); 
			
			String linha;
			String identificadorAtual = null;
			String cabecalhoAtual = null;
			StringBuilder sequenciaAtual = new StringBuilder();
			
			while((linha = reader.readLine()) != null) {
				
				if (linha == null || linha.isBlank()) {
					continue;
				}
				
				if (linha.startsWith("\uFEFF")) {
					linha = linha.substring(1);
				}
				
				linha = linha.trim();
				
				if (linha.startsWith(">")) {
					
					if (identificadorAtual != null) {
						
						FastaRegistro reg = new FastaRegistro(identificadorAtual, cabecalhoAtual, normalizarValidarDna(sequenciaAtual.toString()));
						
						lstRegistros.add(reg);
						
					}
					
					cabecalhoAtual = linha.substring(1).trim();
					if (cabecalhoAtual.isEmpty()) {
						throw new BadRequestException("Erro ao extrair cabeçalho!");
					}
					identificadorAtual = cabecalhoAtual.split("\\s+")[0];
					
					sequenciaAtual.setLength(0);
					
				} else {
					
					if (identificadorAtual == null) {
						throw new BadRequestException("FASTA deve iniciar com '>'.");
					}
					
					sequenciaAtual.append(linha);
					
				}
				
			}
			
			if (identificadorAtual != null) {
				
				if (cabecalhoAtual.isEmpty()) {
					throw new BadRequestException("Erro ao extrair cabeçalho!");
				}
				identificadorAtual = cabecalhoAtual.split("\\s+")[0];
				
				FastaRegistro reg = new FastaRegistro(identificadorAtual, cabecalhoAtual, normalizarValidarDna(sequenciaAtual.toString()));
				
				lstRegistros.add(reg);
				
			}
			
			if (lstRegistros.isEmpty()) {
				throw new BadRequestException("Lista vazia após fazer parse de arquivo FASTA.");
			}
			
			return lstRegistros;
			
		} catch (IOException ex) {
			
			throw new BadRequestException("Erro ao converter FASTA");
		}
		
	}
	
	public static List<MotivoOcorrencia> buscarMotivo(String sequencia, String motivoRegex) {
		
		if (motivoRegex == null || motivoRegex.isBlank()) {
			throw new BadRequestException("Motivo inválido para buscar na sequência!");
		}
		
		List<MotivoOcorrencia> lstMotivos = new ArrayList<>();
		
		String sequenciaNormalizada = normalizarValidarDna(sequencia);
		
		try {
			Pattern pattern = Pattern.compile(motivoRegex.trim(), Pattern.CASE_INSENSITIVE);
			Matcher matcherMotivo = pattern.matcher(sequenciaNormalizada);
			
			while(matcherMotivo.find()) {
				
				int inicio = 0;
				int fim = 0;
				String trecho;
				
				if (matcherMotivo.start() == matcherMotivo.end()) {
					continue;
				}
				
				inicio = matcherMotivo.start() + 1;
				fim = matcherMotivo.end();
				trecho = matcherMotivo.group(); 
				
				MotivoOcorrencia motivo = new MotivoOcorrencia(inicio, fim, trecho);
				
				lstMotivos.add(motivo);
			}
			
			return lstMotivos;
			
		} catch (PatternSyntaxException e) {
			throw new BadRequestException("Erro ao compilar Pattern do motivo!");
		}
		
	}

}
