package com.example.spring01.entities;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "dipendenti")
@Getter
@Setter
@NoArgsConstructor
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
public class Dipendente extends Persona {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(name = "stipendio", nullable = false)
	private double stipendio;
	@Column(name = "data_di_assunzione", nullable = false)
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	private LocalDate dataDiAssunzione;
	@Enumerated(EnumType.STRING)
	@Column(name = "ruolo", nullable = false)
	private Ruolo tipoRuolo;
	// gestione cascading e fetching
	// FETCHTYPE -> Lazy l'entità correlata viene caricata solo quando la sto
	// eseguendo
	// EAGER -> immediatamente carica l'entità correlata oltre la principale
	// PERSIST Se inserisco dipendente avviene in automatico l'inserimento per user
	// se dipendente viene eliminato anche user deve esserlo e uso REMOVE
	@OneToOne(fetch = FetchType.LAZY, cascade = { CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REMOVE })
	// devo creare la foreign key verso la tabella user
	// integrità refenziale da rispettare: se ho un valore all'interno della tab
	// deve esistere nella tab collegata
	// l'ultimo campo foreign key fa riferimento all'oggetto user legato a questo tipo di relazione
	// RELAZIONE SEMPRE BIDIREZIONALE
	@JoinColumn(unique = true, name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_dipendente_user"))
	private User user;
	
}
