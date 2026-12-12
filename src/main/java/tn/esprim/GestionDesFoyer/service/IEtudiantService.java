package tn.esprim.GestionDesFoyer.service;

import tn.esprim.GestionDesFoyer.dto.EtudiantRequestDto;
import tn.esprim.GestionDesFoyer.dto.EtudiantResponseDto;
import tn.esprim.GestionDesFoyer.entities.Etudiant;
import java.util.List;

public interface IEtudiantService {
    List<Etudiant> retrieveAllEtudiants();
    EtudiantResponseDto retrieveEtudiant(Long etudiantId);
    EtudiantResponseDto addEtudiant(EtudiantRequestDto dto);
    void removeEtudiant(Long etudiantId);
    Etudiant modifyEtudiant(Etudiant etudiant);
}