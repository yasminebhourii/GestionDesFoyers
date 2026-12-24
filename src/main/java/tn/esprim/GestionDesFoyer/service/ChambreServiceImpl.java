package tn.esprim.GestionDesFoyer.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import tn.esprim.GestionDesFoyer.entities.Bloc;
import tn.esprim.GestionDesFoyer.entities.Chambre;
import tn.esprim.GestionDesFoyer.entities.TypeChambre;
import tn.esprim.GestionDesFoyer.repositories.BlocRepository;
import tn.esprim.GestionDesFoyer.repositories.ChambreRepository;

import java.util.Date;
import java.util.List;

@Slf4j
@Service
public class ChambreServiceImpl implements IChambreService {
    @Autowired
    private ChambreRepository chambreRepository;
    @Autowired
    private BlocRepository blocRepository;

    @Override
    public List<Chambre> retrieveAllChambres() {
        return chambreRepository.findAll();
    }

    @Override
    public Chambre retrieveChambre(Long chambreId) {
        return chambreRepository.findById(chambreId).get();
    }

    @Override
    public Chambre addChambre(Chambre C) {
        return chambreRepository.save(C);
    }

    @Override
    public void removeChambre(Long chambreId) {
        chambreRepository.deleteById(chambreId);
    }

    @Override
    public Chambre modifyChambre(Chambre chambre) {
        return chambreRepository.save(chambre);
    }

    @Override
    public List<Chambre> getChambresParNomUniversite(String nomUniversite) {
        return chambreRepository.trouverChambreParNomUniversite(nomUniversite);
    }

    // ---------- 4ème service ----------
    @Override
    public List<Chambre> getChambresNonReserveParNomUniversiteEtTypeChambre(String nomUniversite, TypeChambre type) {
        Date now = new Date();   // année universitaire actuelle : 01/09 -> 31/08
        return chambreRepository.findNonReservees(
                nomUniversite, type,
                AnneeUniversitaireUtil.debut(now),
                AnneeUniversitaireUtil.fin(now));
    }

    // ---------- Service planifié : toutes les minutes ----------
    @Override
    @Scheduled(cron = "0 * * * * *")
    @Transactional(readOnly = true)   // garde la session ouverte pour lire les chambres (LAZY)
    public void listeChambresParBloc() {
        for (Bloc bloc : blocRepository.findAll()) {
            log.info("Bloc => {} ayant une capacité {}", bloc.getNomBloc(), bloc.getCapaciteBloc());
            if (bloc.getChambres().isEmpty()) {
                log.info("Pas de chambre disponible dans ce bloc");
            } else {
                log.info("La liste des chambres pour ce bloc:");
                for (Chambre chambre : bloc.getChambres()) {
                    log.info("NumChambre: {} type: {}", chambre.getNumeroChambre(), chambre.getTypeC());
                }
            }
            log.info("********************");
        }
    }

    // ---------- Service 02 : toutes les 5 minutes ----------
    @Override
    @Scheduled(cron = "0 */5 * * * *")
    public void pourcentageChambreParTypeChambre() {
        List<Chambre> chambres = chambreRepository.findAll();
        int total = chambres.size();
        log.info("Nombre total des chambre: {}", total);

        for (TypeChambre type : TypeChambre.values()) {
            long nb = chambres.stream().filter(c -> c.getTypeC() == type).count();
            double pourcentage = total == 0 ? 0 : nb * 100.0 / total;
            log.info("Le pourcentage des chambres pour le type {} est égale à {}", type, pourcentage);
        }
    }

    // ---------- Service 03 : toutes les 5 minutes ----------
    @Override
    @Scheduled(cron = "0 */5 * * * *")
    public void nbPlacesDisponibleParChambreAnneeEnCours() {
        Date now = new Date();
        Date debut = AnneeUniversitaireUtil.debut(now);
        Date fin = AnneeUniversitaireUtil.fin(now);

        for (Chambre c : chambreRepository.findAll()) {
            int capacite = switch (c.getTypeC()) {
                case SIMPLE -> 1;
                case DOUBLE -> 2;
                case TRIPLE -> 3;
            };
            long places = capacite - chambreRepository.countOccupants(c.getIdChambre(), debut, fin);

            if (places <= 0) {
                log.info("La chambre {} {} est complete", c.getTypeC(), c.getNumeroChambre());
            } else {
                log.info("Le nombre de place disponible pour la chambre {} {} est {}",
                        c.getTypeC(), c.getNumeroChambre(), places);
            }
        }
    }
}