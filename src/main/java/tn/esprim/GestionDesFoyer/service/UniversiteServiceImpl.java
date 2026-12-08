package tn.esprim.GestionDesFoyer.service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tn.esprim.GestionDesFoyer.entities.Foyer;
import tn.esprim.GestionDesFoyer.entities.Universite;
import tn.esprim.GestionDesFoyer.repositories.UniversiteRepository;
import tn.esprim.GestionDesFoyer.repositories.FoyerRepository;
import java.util.List;

@Service
public class UniversiteServiceImpl implements IUniversiteService {
    @Autowired
    private UniversiteRepository universiteRepository;

    @Autowired
    private FoyerRepository foyerRepository;

    @Override
    public List<Universite> retrieveAllUniversites() {
        return universiteRepository.findAll();
    }

    @Override
    public Universite retrieveUniversite(Long idUniversite) {
        return universiteRepository.findById(idUniversite).orElse(null);
    }

    @Override
    public Universite addUniversite(Universite u) {
        return universiteRepository.save(u);
    }

    @Override
    public void removeUniversite(Long idUniversite) {
        universiteRepository.deleteById(idUniversite);
    }

    @Override
    public Universite modifyUniversite(Universite universite) {
        return universiteRepository.save(universite);
    }

    @Override
    @Transactional
    public Universite affecterFoyerAUniversite(Long idFoyer, String nomUniversite) {
        Foyer foyer = foyerRepository.findById(idFoyer)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Foyer introuvable avec l'ID : " + idFoyer));

        Universite universite = universiteRepository.findByNomUniversite(nomUniversite)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Université introuvable avec le nom : " + nomUniversite));

        universite.setFoyer(foyer);
        return universiteRepository.save(universite);
    }


    @Override
    @Transactional
    public Universite desaffecterFoyerUniversite(Long idUniversite) {
        Universite universite = universiteRepository.findById(idUniversite)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Université introuvable avec l'ID : " + idUniversite));

        if (universite.getFoyer() == null) {
            throw new IllegalStateException(
                    "Aucun foyer n'est actuellement associé à l'université : " + idUniversite);
        }

        universite.setFoyer(null);
        return universiteRepository.save(universite);
    }
}