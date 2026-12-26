package tn.iit.stages.entites;

import static tn.iit.stages.exceptions.RegleMetierException.obligatoire;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

/**
 * Livrable déposé par l'étudiant (fichier PDF/DOCX ou lien externe).
 * Rattaché au {@link Stage} et optionnellement lié à un {@link Avancement}.
 */
@Entity
@Table(name = "livrable")
public class Livrable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "avancement_id")
    private Avancement avancement;

    @Column(nullable = false, length = 150)
    private String titre;

    @Column(length = 300)
    private String lien;

    @Column(name = "nom_fichier", length = 255)
    private String nomFichier;

    @Column(name = "chemin_stockage", length = 255)
    private String cheminStockage;

    @Column(name = "type_contenu", length = 120)
    private String typeContenu;

    @Column(name = "date_depot", nullable = false)
    private LocalDate dateDepot;

    /** Constructeur sans argument requis par JPA. */
    protected Livrable() {
    }

    public Livrable(Stage stage, String titre, String lien) {
        this.stage = stage;
        this.titre = titre;
        this.lien = lien;
        this.dateDepot = LocalDate.now();
    }

    public void associerAvancement(Avancement avancement) {
        this.avancement = avancement;
    }

    public void definirFichier(String nomFichier, String cheminStockage, String typeContenu) {
        this.nomFichier = nomFichier;
        this.cheminStockage = cheminStockage;
        this.typeContenu = typeContenu;
    }

    public void modifier(String titre, String lien) {
        this.titre = obligatoire(titre, "titre");
        this.lien = lien;
    }

    public Long getId() { return id; }
    public Stage getStage() { return stage; }
    public Avancement getAvancement() { return avancement; }
    public String getTitre() { return titre; }
    public String getLien() { return lien; }
    public String getNomFichier() { return nomFichier; }
    public String getCheminStockage() { return cheminStockage; }
    public String getTypeContenu() { return typeContenu; }
    public LocalDate getDateDepot() { return dateDepot; }
}
