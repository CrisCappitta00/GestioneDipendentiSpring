package com.example.spring01.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Data;
import jakarta.persistence.GenerationType;

@Entity
@Table(name = "users")
@Data
public class User {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "email", nullable = false, unique = true)
	private String email;
	@Column(name = "username", nullable = false, unique = true)
	private String username;
	@Column(name = "password", nullable = false)
	private String password;
	// Mapped by : mappo verso l'attributo user di dipendente, user -> user di
	// dipendente
	// Uso EAGER PERCHE' POTREBBE GENERARSI UN'ECCEZIONE CON LAZY LazyInitializationException
	@OneToOne(mappedBy = "user", fetch = FetchType.EAGER)
	private Dipendente dipendente;
//	EAGER → serve subito per controlli permessi
//    nullable=false → ogni user ha SEMPRE un permesso
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="permission_id", nullable=false)
	private Permission permission;
}
