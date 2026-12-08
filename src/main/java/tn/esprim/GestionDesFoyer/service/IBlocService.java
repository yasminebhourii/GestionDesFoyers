package tn.esprim.GestionDesFoyer.service;

import jakarta.transaction.Transactional;
import org.springframework.scheduling.annotation.Scheduled;
import tn.esprim.GestionDesFoyer.entities.Bloc;
import java.util.List;

public interface IBlocService {
    List<Bloc> retrieveAllBlocs();
    Bloc modifyBloc(Bloc bloc);
    Bloc addBloc(Bloc b);
    Bloc retrieveBloc(Long blocId);
    void removeBloc(Long blocId);
    Bloc affecterChambresABloc(List<Long> numChambres, Long idBloc);

    @Transactional
    @Scheduled(cron = "*/15 * * * * *")
    void listeChambresParBloc();
}