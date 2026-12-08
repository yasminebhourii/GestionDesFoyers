package tn.esprim.GestionDesFoyer.service;

import tn.esprim.GestionDesFoyer.entities.Universite;
import java.util.List;

public interface IUniversiteService {
    List<Universite> retrieveAllUniversites();
    Universite retrieveUniversite(Long idUniversite);
    Universite addUniversite(Universite u);
    Universite modifyUniversite(Universite universite);
    void removeUniversite(Long idUniversite);

    Universite affecterFoyerAUniversite(Long idFoyer, String nomUniversite);
    Universite desaffecterFoyerUniversite(Long idUniversite);
}