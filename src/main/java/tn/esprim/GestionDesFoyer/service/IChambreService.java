package tn.esprim.GestionDesFoyer.service;

import tn.esprim.GestionDesFoyer.entities.Chambre;
import tn.esprim.GestionDesFoyer.entities.TypeChambre;

import java.util.List;

public interface IChambreService {
    public List<Chambre> retrieveAllChambres();
    public Chambre retrieveChambre(Long chambreId);
    public Chambre addChambre(Chambre C);
    public void removeChambre(Long chambreId);
    public Chambre modifyChambre(Chambre chambre);
    public List<Chambre> getChambresParNomUniversite(String nomUniversite);

    List<Chambre> getChambresNonReserveParNomUniversiteEtTypeChambre(String nomUniversite, TypeChambre type);

    void listeChambresParBloc();

    void pourcentageChambreParTypeChambre();

    void nbPlacesDisponibleParChambreAnneeEnCours();
}