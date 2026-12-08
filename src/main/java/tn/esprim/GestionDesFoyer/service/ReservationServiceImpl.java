package tn.esprim.GestionDesFoyer.service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tn.esprim.GestionDesFoyer.entities.*;
import tn.esprim.GestionDesFoyer.repositories.*;
import java.util.*;


import static tn.esprim.GestionDesFoyer.entities.TypeChambre.SIMPLE;

@Service
public class ReservationServiceImpl implements IReservationService {
    @Autowired
    private ReservationRepository reservationRepository;
    @Autowired
    private  ChambreRepository chambreRepository;
    @Autowired
    private  BlocRepository blocRepository;
    @Autowired
    private  EtudiantRepository etudiantRepository;

    private static int capacite(TypeChambre t) {
        return switch (t) { case SIMPLE -> 1; case DOUBLE -> 2; case TRIPLE -> 3; };
    }

    @Override
    public List<Reservation> retrieveAllReservations() {
        return reservationRepository.findAll();
    }

    @Override
    public Reservation retrieveReservation(String reservationId) {
        return reservationRepository.findById(reservationId).orElse(null);
    }

    public Reservation addReservation(Reservation r) {
        return reservationRepository.save(r);
    }

    @Override
    public void removeReservation(String reservationId) {
        reservationRepository.deleteById(reservationId);
    }

    @Override
    public Reservation modifyReservation(Reservation reservation) {
        return reservationRepository.save(reservation);
    }



    @Override
    @Transactional
    public Reservation ajouterReservation(long idBloc, long cinEtudiant) {
        Bloc bloc = blocRepository.findById(idBloc)
                .orElseThrow(() -> new IllegalArgumentException("Bloc introuvable : " + idBloc));
        Etudiant etudiant = etudiantRepository.findByCin(cinEtudiant);
        if (etudiant == null)
            throw new IllegalArgumentException("Étudiant introuvable : " + cinEtudiant);
        if (reservationRepository.findByEtudiantsCinAndEstValideTrue(cinEtudiant) != null)
            throw new IllegalStateException("L'étudiant possède déjà une réservation valide");
        // final String anneeUniversitaire =
              // calculerAnneseUniversitaire(LocalDate.now());
        // List<Chambre> chambresBloc = chambre.Repository.trouverParBloc(idBloc);


        Date now = new Date();
        Date debut = AnneeUniversitaireUtil.debut(now);
        Date fin = AnneeUniversitaireUtil.fin(now);

        // Première chambre du bloc dont la capacité maximale n'est pas atteinte
        Chambre chambre = bloc.getChambres().stream()
                .filter(c -> chambreRepository.countOccupants(c.getIdChambre(), debut, fin)
                        < capacite(c.getTypeC()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Capacité maximale atteinte pour le bloc " + bloc.getNomBloc()));

        // numChambre-nomBloc-anneeUniversitaire
        String numReservation = chambre.getNumeroChambre() + "-" + bloc.getNomBloc()
                + "-" + AnneeUniversitaireUtil.libelle(now);

        Reservation r = reservationRepository.findById(numReservation).orElse(null);
        if (r == null) {                       // 1er occupant de la chambre
            r = new Reservation();
            r.setIdReservation(numReservation);
            r.setAnneeUniversitaire(debut);
            r.setEstValide(true);
            r.getEtudiants().add(etudiant);
            r = reservationRepository.save(r);
            chambre.getReservations().add(r);  // affectation à la chambre
            chambreRepository.save(chambre);
        } else {                               // chambre DOUBLE/TRIPLE déjà entamée
            r.setEstValide(true);
            r.getEtudiants().add(etudiant);
            r = reservationRepository.save(r);
        }
        return r;
    }

    // ---------- 2ème service ----------
    @Override
    @Transactional
    public Reservation annulerReservation(long cinEtudiant) {
        Reservation r = reservationRepository.findByEtudiantsCinAndEstValideTrue(cinEtudiant);
        if (r == null)
            throw new EntityNotFoundException("Aucune réservation valide pour le CIN " + cinEtudiant);

        // Désaffecter l'étudiant
        r.getEtudiants().removeIf(e -> e.getCin() == cinEtudiant);

        // Dernier occupant parti : la réservation devient invalide et la chambre est libérée
        if (r.getEtudiants().isEmpty()) {
            r.setEstValide(false);
            Chambre chambre = chambreRepository.findByReservationId(r.getIdReservation());
            if (chambre != null) {
                chambre.getReservations().remove(r);
                chambreRepository.save(chambre);
            }
        }
        // La capacité se recalcule via countOccupants : la place est libérée
        return reservationRepository.save(r);
    }

    // ---------- 3ème service ----------
    @Override
    public List<Reservation> getReservationParAnneeUniversitaireEtNomUniversite(
            Date anneeUniversite, String nomUniversite) {
        return reservationRepository.findByAnneeEtUniversite(
                AnneeUniversitaireUtil.debut(anneeUniversite),
                AnneeUniversitaireUtil.fin(anneeUniversite),
                nomUniversite);
    }
}



