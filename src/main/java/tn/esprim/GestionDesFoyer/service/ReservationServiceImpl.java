package tn.esprim.GestionDesFoyer.service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tn.esprim.GestionDesFoyer.entities.*;
import tn.esprim.GestionDesFoyer.repositories.*;

import java.util.Date;
import java.util.List;

@Service
public class ReservationServiceImpl implements IReservationService {
    @Autowired
    private ReservationRepository reservationRepository;
    @Autowired
    private ChambreRepository chambreRepository;
    @Autowired
    private BlocRepository blocRepository;
    @Autowired
    private EtudiantRepository etudiantRepository;

    private static int capacite(TypeChambre t) {
        return switch (t) {
            case SIMPLE -> 1;
            case DOUBLE -> 2;
            case TRIPLE -> 3;
        };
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

    // ---------- 1er service ----------
    @Override
    @Transactional
    public Reservation ajouterReservation(long idBloc, long cinEtudiant) {
        Bloc bloc = blocRepository.findById(idBloc)
                .orElseThrow(() -> new EntityNotFoundException("Bloc introuvable : " + idBloc));

        Etudiant etudiant = etudiantRepository.findByCin(cinEtudiant);
        if (etudiant == null)
            throw new EntityNotFoundException("Étudiant introuvable : " + cinEtudiant);

        if (reservationRepository.findByEtudiantsCinAndEstValideTrue(cinEtudiant) != null)
            throw new IllegalStateException("L'étudiant possède déjà une réservation valide");

        if (bloc.getChambres() == null || bloc.getChambres().isEmpty())
            throw new IllegalStateException("Le bloc " + bloc.getNomBloc() + " ne contient aucune chambre");

        Date now = new Date();
        Date debut = AnneeUniversitaireUtil.debut(now);
        Date fin = AnneeUniversitaireUtil.fin(now);

        // Première chambre du bloc dont la capacité maximale (SIMPLE=1, DOUBLE=2, TRIPLE=3) n'est pas atteinte
        Chambre chambre = bloc.getChambres().stream()
                .filter(c -> chambreRepository.countOccupants(c.getIdChambre(), debut, fin)
                        < capacite(c.getTypeC()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Capacité maximale atteinte pour le bloc " + bloc.getNomBloc()));

        // numReservation = numChambre-nomBloc-anneeUniversitaire
        String numReservation = chambre.getNumeroChambre() + "-" + bloc.getNomBloc()
                + "-" + AnneeUniversitaireUtil.libelle(now);

        // Chambre DOUBLE/TRIPLE déjà entamée : on réutilise la même réservation
        Reservation r = reservationRepository.findById(numReservation).orElseGet(Reservation::new);
        if (r.getIdReservation() == null) {
            r.setIdReservation(numReservation);
            r.setAnneeUniversitaire(debut);
        }
        r.setEstValide(true);
        r.setChambre(chambre);                 // affectation à la chambre (côté propriétaire)
        r = reservationRepository.save(r);

        // affectation à l'étudiant (Etudiant est le côté propriétaire du ManyToMany)
        if (etudiant.getReservations().stream()
                .noneMatch(x -> x.getIdReservation().equals(numReservation)))
            etudiant.getReservations().add(r);
        if (!r.getEtudiants().contains(etudiant))
            r.getEtudiants().add(etudiant);
        etudiantRepository.save(etudiant);

        return r;
    }

    // ---------- 2ème service ----------
    @Override
    @Transactional
    public Reservation annulerReservation(long cinEtudiant) {
        Reservation r = reservationRepository.findByEtudiantsCinAndEstValideTrue(cinEtudiant);
        if (r == null)
            throw new EntityNotFoundException("Aucune réservation valide pour le CIN " + cinEtudiant);

        Etudiant etudiant = etudiantRepository.findByCin(cinEtudiant);

        // Désaffecter l'étudiant (des deux côtés)
        etudiant.getReservations().removeIf(x -> x.getIdReservation().equals(r.getIdReservation()));
        r.getEtudiants().removeIf(e -> e.getCin().equals(cinEtudiant));
        etudiantRepository.save(etudiant);

        // Plus aucun occupant : réservation invalide + chambre désaffectée (la place est libérée)
        if (r.getEtudiants().isEmpty()) {
            r.setEstValide(false);
            Chambre chambre = r.getChambre();
            if (chambre != null && chambre.getReservations() != null)
                chambre.getReservations().remove(r);
            r.setChambre(null);
        }
        // Sinon (chambre DOUBLE/TRIPLE partagée) : la réservation reste valide pour les autres occupants.
        // Dans tous les cas la capacité se recalcule via countOccupants.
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
