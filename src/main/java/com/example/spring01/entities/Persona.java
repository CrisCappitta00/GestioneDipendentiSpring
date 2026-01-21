package com.example.spring01.entities;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;


@MappedSuperclass
@Getter
@Setter
@NoArgsConstructor
@ToString
@EqualsAndHashCode
@SuperBuilder
public class Persona {

	@Column(name = "nome", nullable = false) // setto la colonna nome, non può essere nullo
	private String nome;
	@Column(name = "cognome", nullable = false)
	private String cognome;
	@Column(name = "codice_fiscale", unique = true)
	private String cf;
	@Column(name = "data_di_nascita", nullable = false)
	 @DateTimeFormat(iso = ISO.DATE)// o cosi
	// o devo finire un pattern
	//@DateTimeFormat(pattern = "dd-MM-yyyy")
	private LocalDate dataDiNascita;

}
