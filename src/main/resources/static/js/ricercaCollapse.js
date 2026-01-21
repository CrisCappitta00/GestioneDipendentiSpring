document.addEventListener('DOMContentLoaded', () => {

	const boxes = [
		'cfBox',
		'nomeBox',
		'etaBox',
		'stipendioBox'
	].map(id => document.getElementById(id));

	// seleziono tutti i button collapse in modo generico
	document.querySelectorAll('[data-bs-toggle="collapse"]').forEach(button => {

		button.addEventListener('click', () => {

			const targetId = button.getAttribute('data-bs-target').replace('#', '');
			// Logica DRY -> DON'T REPEAT YOURSELF, 
			// più leggibile 0 ripetizioni
			boxes.forEach(box => {
				// Bootstrap riusa l’istanza esistente se già creata
				// Se non esiste, la crea una sola volta
				if (box.id !== targetId && box.classList.contains('show')) {
					bootstrap.Collapse.getOrCreateInstance(box).hide();
				}
			});

		});

	});

});
