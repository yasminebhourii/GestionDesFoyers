package tn.esprim.GestionDesFoyer.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tn.esprim.GestionDesFoyer.entities.Chambre;
import tn.esprim.GestionDesFoyer.entities.TypeChambre;

import java.util.Date;
import java.util.List;

@Repository
public interface ChambreRepository extends JpaRepository<Chambre, Long> {

    // plus de "static" : une méthode static n'est jamais implémentée par Spring Data (elle renvoyait null)
    List<Chambre> findAllByNumeroChambreIn(List<Long> numChambres);

    @Query("SELECT c FROM Chambre c WHERE c.bloc.foyer.universite.nomUniversite = :nom")
    List<Chambre> trouverChambreParNomUniversite(@Param("nom") String nomUniversite);

    // Nombre d'étudiants ayant une réservation valide dans la chambre (année donnée)
    @Query("""
        SELECT COUNT(e) FROM Chambre c JOIN c.reservations r JOIN r.etudiants e
        WHERE c.idChambre = :id AND r.estValide = true
          AND r.anneeUniversitaire BETWEEN :debut AND :fin
        """)
    long countOccupants(@Param("id") Long idChambre,
                        @Param("debut") Date debut,
                        @Param("fin") Date fin);

    // 4ème service : chambres d'une université, d'un type donné, sans réservation valide sur l'année
    @Query("""
        SELECT c FROM Chambre c
        WHERE c.bloc.foyer.universite.nomUniversite = :nom
          AND c.typeC = :type
          AND NOT EXISTS (
              SELECT r.idReservation FROM Reservation r
              WHERE r.chambre = c
                AND r.estValide = true
                AND r.anneeUniversitaire BETWEEN :debut AND :fin)
        """)
    List<Chambre> findNonReservees(@Param("nom") String nom,
                                   @Param("type") TypeChambre type,
                                   @Param("debut") Date debut,
                                   @Param("fin") Date fin);
}
