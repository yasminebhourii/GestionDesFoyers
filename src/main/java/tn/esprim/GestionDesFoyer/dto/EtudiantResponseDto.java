package tn.esprim.GestionDesFoyer.dto;

public record EtudiantResponseDto(
        Long idEtudiant,
        String nomEt,
        String prenomEt,
        String ecole
) {}