package tn.esprim.GestionDesFoyer.controller;
import lombok.AllArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import tn.esprim.GestionDesFoyer.entities.Reservation;
import tn.esprim.GestionDesFoyer.service.IReservationService;

import java.util.Date;
import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/reservation")
public class ReservationRestController {

    private final IReservationService reservationService;

    // POST /reservations/ajouter/1/12345678
    @PostMapping("/ajouter/{idBloc}/{cin}")
    public Reservation ajouterReservation(@PathVariable long idBloc, @PathVariable long cin) {
        return reservationService.ajouterReservation(idBloc, cin);
    }

    // PUT /reservations/annuler/12345678
    @PutMapping("/annuler/{cin}")
    public Reservation annulerReservation(@PathVariable long cin) {
        return reservationService.annulerReservation(cin);
    }

    // GET /reservations/annee?anneeUniversite=2026-10-15&nomUniversite=ESPRIT
    @GetMapping("/annee")
    public List<Reservation> getReservations(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date anneeUniversite,
            @RequestParam String nomUniversite) {
        return reservationService
                .getReservationParAnneeUniversitaireEtNomUniversite(anneeUniversite, nomUniversite);
    }
}

