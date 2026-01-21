package com.example.spring01.repositories;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.spring01.entities.Dipendente;
import com.example.spring01.entities.PermissionType;

/*
 * Il Repository è l’interfaccia con il database.
 * Estendere JpaRepository ti dà CRUD automatico e 
 * possibilità di query basate sul nome dei metodi.
 * Ti evita di scrivere manualmente INSERT, UPDATE, SELECT, DELETE.
 * */
@Repository
public interface DipendenteRepository extends JpaRepository<Dipendente, Long> {
	Dipendente findFirstByCf(String cf);

	List<Dipendente> findByNomeContainingAndCognomeContaining(String nome, String cognome);

	List<Dipendente> findByCfContaining(String cf);
	
	List<Dipendente> findByDataDiNascitaBefore(LocalDate dataDiNascita);
	
	List<Dipendente> findByStipendioGreaterThanEqual(Double stipendio);

	List<Dipendente> findByUser_Permission_PermissionType(PermissionType type);

}
