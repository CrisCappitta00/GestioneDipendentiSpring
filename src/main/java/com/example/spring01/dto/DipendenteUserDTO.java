package com.example.spring01.dto;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import com.example.spring01.entities.PermissionType;
import com.example.spring01.entities.Ruolo;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

//DTO SOLO UN CONTENITORE DI DATI

@Data
public class DipendenteUserDTO {

	// INFO DIPENDENTE
	private Long id;
	@NotBlank(message = "Il nome è obbligatorio")
	private String nome;
	@NotBlank(message = "Il cognome è obbligatorio")
	private String cognome;
	@NotBlank(message = "Il codice fiscale è obbligatorio")
	private String cf;
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	@NotNull(message = "La data di nascita è obbligatoria")
	private LocalDate dataDiNascita;
	@NotNull(message = "Lo stipendio è obbligatorio")
	@Positive(message = "Lo stipendio deve essere positivo")
	private Double stipendio;
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	private LocalDate dataDiAssunzione;
	@NotNull(message = "Il ruolo è obbligatorio")
	private Ruolo tipoRuolo;

	// INFO USER
	@Email(message = "Email non valida")
	@NotBlank(message = "Email obbligatoria")
	private String email;
	@NotBlank(message = "Username obbligatorio")
	private String username;
	@NotBlank(message = "Password obbligatoria", groups = Create.class)
	private String password;
	@NotNull(message = "La permission è obbligatoria")
	private PermissionType permission;

//    Serve perché Thymeleaf fa il binding dei campi via getter/setter.
//
//    Anche se hai già l’entity Permission, il DTO deve contenere PermissionType (l’enum) per gestire il form.
	public PermissionType getPermission() {
		return permission;
	}

	public void setPermission(PermissionType permission) {
		this.permission = permission;
	}

}
