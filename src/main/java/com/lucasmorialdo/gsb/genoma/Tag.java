package com.lucasmorialdo.gsb.genoma;

import java.util.Locale;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "tags")
public class Tag {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(unique = true, length = 60, nullable = false)
	private String nome;
	@Column(length = 255)
	private String descricao;

	public Tag() {
		super();
	}

	public Tag(Long id, String nome, String descricao) {
		super();
		this.id = id;
		this.nome = nome;
		this.descricao = descricao;
	}
	
	public Tag(String nome, String descricao) {
		super();
		this.nome = nome;
		this.descricao = descricao;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}
	
	private static String normalizar(String valor) {
		if (valor == null) {
			return null;
		}
		
		return valor.trim().toLowerCase(Locale.ROOT);
	}
	
	@Override
	public boolean equals(Object o) {
		
		if (o == this) {
			return true;
		}
		
		if (!(o instanceof Tag other)) {
			return false;
		}
		
		return Objects.equals(normalizar(this.getNome()), normalizar(other.getNome()));
		
	}
	
	@Override
	public int hashCode() {
		
		return Objects.hashCode(normalizar(this.getNome()));
	}

}
