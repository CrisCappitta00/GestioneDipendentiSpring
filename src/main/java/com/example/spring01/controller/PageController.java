package com.example.spring01.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.spring01.dto.Create;
import com.example.spring01.dto.DipendenteUserDTO;
import com.example.spring01.dto.Update;
import com.example.spring01.entities.Dipendente;
import com.example.spring01.entities.PermissionType;
import com.example.spring01.entities.Ruolo;
import com.example.spring01.services.DipendenteService;


import jakarta.validation.groups.Default;

// classe -> componente controller -> gestisce le richieste HTTP
// e le response 
@Controller

public class PageController {

	private final DipendenteService dipServ;

	public PageController(DipendenteService dipServ) {
		this.dipServ = dipServ;
	}

	@GetMapping("/")
	public String root() {
		return "redirect:/login";
	}

	@GetMapping("/login")
	public String login() {
		return "login"; // login.html in templates
	}

	@GetMapping("/logout")
	public String logout(Model model) {
		model.addAttribute("msg", "Logout effettuato con successo");
		return "login";
	}

	@GetMapping("/home")
	public String home(@AuthenticationPrincipal UserDetails userDetails, Model model) {
		model.addAttribute("user", userDetails);
		return "home"; // home.html in templates
	}

//	preparo il form di creazione
//
//	creo DTO vuoto
//
//	imposto permission di default
//
//	carico enum per select
//
//	passo isAdmin alla view per controllare i campi
	@GetMapping("/new")
	public String create(Model model, @AuthenticationPrincipal UserDetails userDetails) {
		if (userDetails == null)
			return "redirect:/login";

		boolean isAdmin = dipServ.isAdmin(userDetails);
		if (!isAdmin)
			return "errore";

		DipendenteUserDTO dto = new DipendenteUserDTO();
		dto.setPermission(PermissionType.GUEST);

		model.addAttribute("dto", dto);
		model.addAttribute("ruoli", Ruolo.values());
		model.addAttribute("isAdmin", isAdmin);
		return "form";
	}

	@GetMapping("/gestione")
	public String gestione(@RequestParam(required = false) PermissionType perm,
			@RequestParam(required = false) String cf, @RequestParam(required = false) String nome,
			@RequestParam(required = false) String cognome, @RequestParam(required = false) Integer etaMin,
			@RequestParam(required = false) Double stipendioMin, Model model,
			@AuthenticationPrincipal UserDetails userDetails) {
		if (userDetails == null)
			return "redirect:/login";

		boolean isAdmin = dipServ.isAdmin(userDetails);
		if (!isAdmin)
			return "errore";

		List<Dipendente> dipendenti = (perm != null) ? dipServ.findByPermission(perm) : dipServ.getAllDipendenti();
		if (cf != null && !cf.isEmpty())
			dipendenti = dipServ.findByCf(cf);
		if (nome != null && !nome.isEmpty())
			dipendenti = dipServ.findByNomeECognome(nome, cognome);
		if (etaMin != null)
			dipendenti = dipServ.findByEtaMinima(etaMin);
		if (stipendioMin != null)
			dipendenti = dipServ.findByStipendioMinimo(stipendioMin);
		model.addAttribute("dipendenti", dipendenti);
		model.addAttribute("permessi", PermissionType.values());
		model.addAttribute("isAdmin", isAdmin);
		model.addAttribute("username", userDetails.getUsername());
		return "gestione";
	}

	@GetMapping("/elimina/{id}")
	public String delete(@PathVariable Long id, RedirectAttributes ra,
			@AuthenticationPrincipal UserDetails userDetails) {
		if (userDetails == null)
			return "redirect:/login";

		boolean isAdmin = dipServ.isAdmin(userDetails);
		if (!isAdmin)
			return "errore";

		dipServ.deleteDipendente(id);
		ra.addFlashAttribute("msg", "Dipendente eliminato correttamente");
		return "redirect:/home";
	}

	@GetMapping("/profilo")
	public String profilo(@AuthenticationPrincipal UserDetails userDetails, Model model, CsrfToken token) {
		Dipendente d = dipServ.getDipendenteByUsername(userDetails.getUsername());
		DipendenteUserDTO dto = dipServ.toDTO(d);

		model.addAttribute("dto", dto);
		model.addAttribute("isAdmin", dipServ.isAdmin(userDetails));
		model.addAttribute("_csrf", token); // necessario per Thymeleaf
		return "profilo";
	}

//	carico dati esistenti nel form
//
//	controllo esistenza
//
//	controllo autorizzazione
//
//	mappo Entity → DTO manualmente (bene)
//
//	stesso form di /new
	@GetMapping("/modifica/{id}")
	public String editForm(@PathVariable Long id, Model model, @AuthenticationPrincipal UserDetails userDetails) {
		if (userDetails == null)
			return "redirect:/login";

		Dipendente d = dipServ.getDipendenteById(id);
		if (d == null) {
			model.addAttribute("errorMsg", "Dipendente non trovato");
			return "errore";
		}

		boolean isAdmin = dipServ.isAdmin(userDetails);
		boolean isGuest = !isAdmin;

		if (isGuest && !d.getUser().getUsername().equals(userDetails.getUsername()))
			return "errore";

		DipendenteUserDTO dto = new DipendenteUserDTO();
		dto.setId(d.getId());
		dto.setNome(d.getNome());
		dto.setCognome(d.getCognome());
		dto.setCf(d.getCf());
		dto.setDataDiNascita(d.getDataDiNascita());
		dto.setStipendio(d.getStipendio());
		dto.setDataDiAssunzione(d.getDataDiAssunzione());
		dto.setTipoRuolo(d.getTipoRuolo());
		dto.setPermission(d.getUser().getPermission().getPermissionType());
		dto.setEmail(d.getUser().getEmail());
		dto.setUsername(d.getUser().getUsername());

		model.addAttribute("dto", dto);
		model.addAttribute("ruoli", Ruolo.values());
		model.addAttribute("isAdmin", isAdmin);
		return "form";
	}

//	salvo nuovo dipendente
//
//	validazione implicita nel service
//
//	in caso di errore → torno al form
//
//	in caso di successo → redirect + flash message
	@PostMapping("/new")
	public String save(
			@Validated({Create.class, Default.class}) @ModelAttribute("dto") DipendenteUserDTO dto, BindingResult br, RedirectAttributes ra,
			Model model, @AuthenticationPrincipal UserDetails userDetails) {

//		@Valid → dice a Spring di validare il DTO secondo le annotazioni (@NotBlank, @Email, ecc).
//
//		BindingResult → contiene eventuali errori di validazione.
//
//		Se ci sono errori (result.hasErrors()), ritorni al template del form e Thymeleaf mostrerà automaticamente i messaggi con th:errors.
		if (userDetails == null)
			return "redirect:/login";
		if (!dipServ.isAdmin(userDetails))
			return "errore";
		if (br.hasErrors()) {
			model.addAttribute("ruoli", Ruolo.values());
			model.addAttribute("isAdmin", true);
			return "form";
		}
		try {
			dipServ.saveFromDTO(dto);
			ra.addFlashAttribute("msg", "Dipendente inserito con successo");
			return "redirect:/home";
		} catch (Exception e) {
			model.addAttribute("errorMsg", e.getMessage());
			model.addAttribute("dto", dto);
			model.addAttribute("ruoli", Ruolo.values());
			return "form";
		}
	}

//	salvo modifica
//
//	delega al service con flag isAdmin
//
//	service decide cosa è modificabile
//
//	redirect diverso in base al ruolo
	@PostMapping("/modifica")
	public String modificaSalvata(
			@Validated({Update.class, Default.class}) @ModelAttribute("dto") DipendenteUserDTO dto, BindingResult br,
			RedirectAttributes ra, Model model, @AuthenticationPrincipal UserDetails userDetails) {
		if (userDetails == null)
			return "redirect:/login";

		boolean isAdmin = dipServ.isAdmin(userDetails);
		if (br.hasErrors()) {
			model.addAttribute("ruoli", Ruolo.values());
			model.addAttribute("isAdmin", dipServ.isAdmin(userDetails));
			return "form";
		}
		try {
			dipServ.updateFromDTO(dto, isAdmin);
			ra.addFlashAttribute("msg", "Operazione completata con successo");
			// Se admin -> torna a gestione
			if (isAdmin) {
				return "redirect:/gestione";
			} else {
				return "redirect:/profilo"; // guest resta sul proprio profilo
			}

		} catch (Exception e) {
			model.addAttribute("errorMsg", e.getMessage());
			model.addAttribute("dto", dto);
			model.addAttribute("ruoli", Ruolo.values());
			model.addAttribute("isAdmin", isAdmin);
			// Form corretto in base al ruolo
			return isAdmin ? "form" : "profilo";
		}
	}

}
