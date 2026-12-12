package tn.esprim.GestionDesFoyer.entities;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class Etudiant implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idEtudiant;
    private String nomEt;
    private String prenomEt;
    private String ecole;
    private Long cin;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date dateNaissance;

    // Etudiant est le côté PROPRIÉTAIRE de la relation (c'est lui qui écrit la table de jointure)
    @JsonIgnore
    @ManyToMany
    private List<Reservation> reservations = new ArrayList<>();
}
