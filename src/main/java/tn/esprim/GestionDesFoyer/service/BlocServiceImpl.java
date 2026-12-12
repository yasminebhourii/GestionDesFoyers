package tn.esprim.GestionDesFoyer.service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tn.esprim.GestionDesFoyer.entities.Bloc;
import tn.esprim.GestionDesFoyer.entities.Chambre;
import tn.esprim.GestionDesFoyer.repositories.BlocRepository;
import tn.esprim.GestionDesFoyer.repositories.ChambreRepository;

import java.util.HashSet;
import java.util.List;

@Slf4j
@Service
public class BlocServiceImpl implements IBlocService {
    @Autowired
    private BlocRepository blocRepository;
    @Autowired
    private ChambreRepository chambreRepository;

    @Override
    public List<Bloc> retrieveAllBlocs() {
        return blocRepository.findAll();
    }

    @Override
    public Bloc retrieveBloc(Long blocId) {
        return blocRepository.findById(blocId).orElse(null);
    }

    @Override
    public Bloc addBloc(Bloc b) {
        return blocRepository.save(b);
    }

    @Override
    public void removeBloc(Long blocId) {
        blocRepository.deleteById(blocId);
    }

    @Override
    public Bloc modifyBloc(Bloc bloc) {
        return blocRepository.save(bloc);
    }


    @Override
    @Transactional
    public Bloc affecterChambresABloc(List<Long> numChambres, Long idBloc){

        Bloc bloc = blocRepository.findById(idBloc).orElseThrow(() -> new EntityNotFoundException("Bloc introuvable :" + idBloc));
        List<Chambre> chambres = chambreRepository.findAllByNumeroChambreIn(numChambres);

        if (chambres.size() != new HashSet<>(numChambres).size())
            throw new IllegalStateException("Une ou plusieurs chambres sont introuvables.");

        for (Chambre chambre : chambres) {
            if (chambre.getBloc() !=null && !chambre.getBloc().getIdBloc().equals(idBloc))
                throw new IllegalStateException(
                        "La chambre " + chambre.getNumeroChambre() + "est deja affecté a un autre bloc.");
        }
        for (Chambre chambre : chambres) {
            chambre.setBloc(bloc);
        }
        return bloc;
    }

    @Override
    @Transactional
    @Scheduled(cron = "*/15 * * * * *")
    public void listeChambresParBloc() {
        List<Bloc> blocs = blocRepository.findAll();
        if(!blocs.isEmpty())
            for (Bloc bloc : blocs) {
                log.info("Bloc => " + bloc.getNomBloc() + " ayant une capacité " + bloc.getCapaciteBloc());
                if (bloc.getChambres()==null || bloc.getChambres().isEmpty())
                    log.info("Pas de chambre disponible dans ce bloc");
                else {
                    log.info("La liste des chambres pour ce bloc:");
                    bloc.getChambres().forEach(chambre -> {
                        log.info("NumChambre : " +chambre.getNumeroChambre() +"type: " + chambre.getTypeC());
                    });
                }
                log.info("********************");
            }
        else {
            log.info("Aucun bloc enregistré dans la base de données");
        }
    }


}