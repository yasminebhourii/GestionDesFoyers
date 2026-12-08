package tn.esprim.GestionDesFoyer.service;

import jakarta.transaction.Transactional;
import tn.esprim.GestionDesFoyer.entities.Foyer;
import java.util.List;

public interface IFoyerService {
    List<Foyer> retrieveAllFoyers();
    Foyer retrieveFoyer(Long foyerId);
    Foyer addFoyer(Foyer f);
    void removeFoyer(Long foyerId);
    Foyer modifyFoyer(Foyer foyer);

    @Transactional
    Foyer ajouterFoyerEtAffecterAUniversite(Foyer foyer, Long idUniversite);
}