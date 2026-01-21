package com.example.spring01.services;

import java.time.LocalDate;
import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.spring01.dto.DipendenteUserDTO;
import com.example.spring01.entities.Dipendente;
import com.example.spring01.entities.Permission;
import com.example.spring01.entities.PermissionType;
import com.example.spring01.entities.User;
import org.springframework.security.core.userdetails.UserDetails;
import com.example.spring01.repositories.DipendenteRepository;
import com.example.spring01.repositories.PermissionRepository;
import com.example.spring01.repositories.UserRepository;

@Service
/*
 * @Service indica che è il livello business. Qui puoi aggiungere qualsiasi
 * logica extra prima o dopo il salvataggio, per esempio validazioni.
 * 
 */
public class DipendenteService {

	private DipendenteRepository repo;
	private UserRepository userRepo;
	private PermissionRepository permissionRepo;
	private PasswordEncoder passwordEncoder;

	public DipendenteService(DipendenteRepository repo, UserRepository userRepo, PasswordEncoder passwordEncoder,
			PermissionRepository permissionRepo) {
		this.passwordEncoder = passwordEncoder;
		this.repo = repo;
		this.userRepo = userRepo;
		this.permissionRepo = permissionRepo;
	}

	// Trova User da username
	public User findUserByUsername(String username) {
		User user = userRepo.findByUsername(username);
		if (user == null)
			throw new IllegalArgumentException("User non trovato");
		return user;
	}

	// Controllo ruolo admin
	public boolean isAdmin(UserDetails userDetails) {
		User user = findUserByUsername(userDetails.getUsername());
		return user.getPermission().getPermissionType() == PermissionType.ADMIN;
	}

	// 🔹 Login manuale (se necessario)
	public User login(String login, String password) {
		User user = userRepo.findByUsername(login);
		if (user == null)
			user = userRepo.findByEmail(login);
		if (user == null)
			throw new IllegalArgumentException("Utente non trovato");

		if (!passwordEncoder.matches(password, user.getPassword())) {
			throw new IllegalArgumentException("Password errata");
		}
		return user;
	}

	public Dipendente insert(Dipendente d) throws Exception {
		if (repo.findFirstByCf(d.getCf()) != null) {
			throw new IllegalArgumentException("Errore: il codice fiscale '" + d.getCf() + "' è già presente.");
		}
		return repo.save(d);
	}

	public Dipendente updateDipendente(Dipendente d) {
		Dipendente dip;
		try {
			dip = repo.save(d);
		} catch (DataIntegrityViolationException e) {
			throw new IllegalArgumentException("Il codice fiscale è già presente");
		}
		return dip;
	}

	public void deleteDipendente(Long id) {
		repo.deleteById(id);
	}

	public List<Dipendente> getAllDipendenti() {
		return repo.findAll();
	}

	// ricerca per cf
	public List<Dipendente> findByCf(String cf) {
		return repo.findByCfContaining(cf);
	}

	// ricerca per nome e cognome
	public List<Dipendente> findByNomeECognome(String nome, String cognome) {
		return repo.findByNomeContainingAndCognomeContaining(nome, cognome);
	}

	/*
	 * Non uso direttamente l'età perché non esiste come dato. Ho quindi convertito
	 * l’età minima in una data limite, sottraendo gli anni alla data corrente, e ho
	 * usato un JPA Query Method findByDataDiNascitaBefore. infatti se oggi è
	 * 2026-01-15 , l'età minima sarà 50, se ho dipendenti con età pari a 49 viene
	 * escluso
	 */
	public List<Dipendente> findByEtaMinima(int etaMinima) {
		LocalDate dataLimite = LocalDate.now().minusYears(etaMinima);
		return repo.findByDataDiNascitaBefore(dataLimite);
	}

	// Per il filtro sullo stipendio ho usato findByStipendioGreaterThanEqual
	// se inserisco 2000 ottengo tutti quelli con stipendio >= 2000
	public List<Dipendente> findByStipendioMinimo(Double stipendioMin) {
		return repo.findByStipendioGreaterThanEqual(stipendioMin);
	}

	// ricerca per email
	public Dipendente findDipendenteByEmail(String email) {
		User us = userRepo.findByEmail(email);
		if (us == null || us.getDipendente() == null) {
			throw new IllegalArgumentException("Nessun dipendente associato a questa email");
		}
		return us.getDipendente();
	}

	// 🔹 Ricerca per permission
	public List<Dipendente> findByPermission(PermissionType type) {
		return repo.findByUser_Permission_PermissionType(type);
	}

	public Dipendente getDipendenteById(Long id) {
		return repo.findById(id).orElse(null);
	}

//	Questo usa userRepo per trovare l’utente loggato
//
//	Poi restituisce il Dipendente associato
	public Dipendente getDipendenteByUsername(String username) {
	    User u = userRepo.findByUsername(username);
	    if (u == null) {
	        throw new IllegalArgumentException("Utente non trovato");
	    }
	    if (u.getDipendente() == null) {
	        // invece di crashare, puoi creare un DTO vuoto o ritornare errore più chiaro
	        throw new IllegalArgumentException("Dipendente non associato a questo utente");
	    }
	    return u.getDipendente();
	}

	public DipendenteUserDTO toDTO(Dipendente d) {
	    DipendenteUserDTO dto = new DipendenteUserDTO();

	    dto.setId(d.getId());
	    dto.setNome(d.getNome());
	    dto.setCognome(d.getCognome());
	    dto.setCf(d.getCf());
	    dto.setDataDiNascita(d.getDataDiNascita());
	    dto.setDataDiAssunzione(d.getDataDiAssunzione());
	    dto.setStipendio(d.getStipendio());
	    dto.setTipoRuolo(d.getTipoRuolo());

	    User u = d.getUser();
	    dto.setEmail(u.getEmail());
	    dto.setUsername(u.getUsername());
	    dto.setPermission(u.getPermission().getPermissionType());

	    return dto;
	}


//	Non servono due save, il CascadeType.PERSIST sul Dipendente.user 
//  salva automaticamente l’utente associato.
//
//	MERGE permette update se modifichi il dipendente insieme al suo user.
	public Dipendente saveFromDTO(DipendenteUserDTO dto) throws Exception {
		
		// validazioni prima del save
		if (userRepo.findByEmail(dto.getEmail()) != null)
			throw new IllegalArgumentException("Email già utilizzata");
		if (userRepo.findByUsername(dto.getUsername()) != null)
			throw new IllegalArgumentException("Username già utilizzato");
		if (dto.getPermission() == null)
			throw new IllegalArgumentException("Permission obbligatoria");

		Permission permission = permissionRepo.findByPermissionType(dto.getPermission());
		if (permission == null)
			throw new IllegalStateException("Permission non valida");

		User user = new User();
		user.setEmail(dto.getEmail());
		user.setUsername(dto.getUsername());
		user.setPassword(passwordEncoder.encode(dto.getPassword()));
		user.setPermission(permission);

		Dipendente dip = Dipendente.builder().nome(dto.getNome()).cognome(dto.getCognome()).cf(dto.getCf())
				.dataDiNascita(dto.getDataDiNascita()).stipendio(dto.getStipendio())
				.dataDiAssunzione(dto.getDataDiAssunzione()).tipoRuolo(dto.getTipoRuolo()).user(user).build();

		return repo.save(dip); // grazie a cascade salva anche user
	}

	// Aggiornamento dipendente
	public Dipendente updateFromDTO(DipendenteUserDTO dto, boolean isAdmin) {
		Dipendente dip = repo.findById(dto.getId())
				.orElseThrow(() -> new IllegalArgumentException("Dipendente non trovato"));

		User user = dip.getUser();
		
		// 🔹 CONTROLLI DUPLICATI (PRIMA DI MODIFICARE)
	    if (userRepo.existsByEmailAndIdNot(dto.getEmail(), user.getId())) {
	        throw new IllegalArgumentException("Email già utilizzata da un altro utente");
	    }

	    if (userRepo.existsByUsernameAndIdNot(dto.getUsername(), user.getId())) {
	        throw new IllegalArgumentException("Username già utilizzato da un altro utente");
	    }

		// Campi comuni modificabili da tutti
		dip.setNome(dto.getNome());
		dip.setCognome(dto.getCognome());
		dip.setDataDiNascita(dto.getDataDiNascita());
		user.setEmail(dto.getEmail());
		user.setUsername(dto.getUsername());
		if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
			user.setPassword(passwordEncoder.encode(dto.getPassword()));
		}

		// Solo admin può modificare cf, stipendio, ruolo, permesso
		if (isAdmin) {
			dip.setCf(dto.getCf());
			dip.setStipendio(dto.getStipendio());
			dip.setTipoRuolo(dto.getTipoRuolo());
			dip.setDataDiAssunzione(dto.getDataDiAssunzione());

			Permission permission = permissionRepo.findByPermissionType(dto.getPermission());
			user.setPermission(permission);
		}

		return repo.save(dip);
	}

}
