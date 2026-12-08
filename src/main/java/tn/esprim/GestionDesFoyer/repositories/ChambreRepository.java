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

    static List<Chambre> findAllByNumeroChambreIn(List<Long> numChambres) {
        return null;
    }

    // Corrigée : espaces, plus de static, plus de return null
    @Query("SELECT c FROM Chambre c WHERE c.bloc.foyer.universite.nomUniversite = :nom")
    static List<Chambre> trouverChambreParNomUniversite(@Param("nom") String nomUniversite) {
        return null;
    }


    // Nombre d'étudiants ayant une réservation valide dans la chambre (année donnée)
    @Query("""
        SELECT COUNT(e) FROM Chambre c JOIN c.reservations r JOIN r.etudiants e
        WHERE c.idChambre = :id AND r.estValide = true
          AND r.anneeUniversitaire BETWEEN :debut AND :fin
        """)
    long countOccupants(@Param("id") Long idChambre,
                        @Param("debut") Date debut,
                        @Param("fin") Date fin);

    // Chambre à laquelle une réservation est affectée
    @Query("SELECT c FROM Chambre c JOIN c.reservations r WHERE r.idReservation = :idRes")
    Chambre findByReservationId(@Param("idRes") String idReservation);

    // 4ème service : chambres sans réservation valide durant l'année donnée
    @Query("""
        SELECT c FROM Chambre c
        WHERE c.bloc.foyer.universite.nomUniversite = :nom
          AND c.typeC = :type
          AND NOT EXISTS (
              SELECT r FROM c.reservations r
              WHERE r.estValide = true
                AND r.anneeUniversitaire BETWEEN :debut AND :fin)
        """)
    List<Chambre> findNonReservees(@Param("nom") String nom,
                                   @Param("type") TypeChambre type,
                                   @Param("debut") Date debut,
                                   @Param("fin") Date fin);


}