package tn.esprim.GestionDesFoyer.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tn.esprim.GestionDesFoyer.entities.Reservation;
import java.util.Date;
import java.util.List;


@Repository
public interface ReservationRepository extends JpaRepository< Reservation, String> {
    @Query("""
            select r from Reservation r join r.etudiants e
            where e.cin = :cin and r.estValide = true
            """)
    Reservation findReservationValideByCin(@Param("cin") long cin);

    @Query("""
            select r from Chambre c join c.reservations r
            where c.bloc.foyer.universite.nomUniversite = :nom
              and r.anneeUniversitaire between :debut and :fin
            """)
    List<Reservation> findByAnneeEtUniversite(@Param("debut") Date debut,
                                              @Param("fin") Date fin,
                                              @Param("nom") String nom);

    Reservation findByEtudiantsCinAndEstValideTrue(long cinEtudiant);
}
