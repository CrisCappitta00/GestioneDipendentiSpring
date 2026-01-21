package com.example.spring01.exceptions;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice  // creo un componente globale in grado di gestire le eccezioni a livello globale
public class GlobalExceptionHandler  {
	
	
	
	@ExceptionHandler(IllegalArgumentException.class)
	public String handlerIllegalArgumentException(IllegalArgumentException e, Model model) {
		model.addAttribute("msg", e.getMessage());
		return "errore";
	}
}
