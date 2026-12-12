package tn.esprim.GestionDesFoyer.controller;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprim.GestionDesFoyer.entities.Etudiant;
import tn.esprim.GestionDesFoyer.service.IEtudiantService;
import tn.esprim.GestionDesFoyer.dto.EtudiantRequestDto;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/etudiant")
public class EtudiantRestController {

    private final IEtudiantService etudiantService;

    @GetMapping("/retrieve-all-etudiants")
    public List<Etudiant> getEtudiants() {
        return etudiantService.retrieveAllEtudiants();
    }



    @PostMapping("/add-etudiant")
    public Object addEtudiant(@RequestBody EtudiantRequestDto dto) {
        return etudiantService.addEtudiant(dto);
    }

    @DeleteMapping("/remove-etudiant/{id}")
    public void removeEtudiant(@PathVariable Long id) {
        etudiantService.removeEtudiant(id);
    }
}
