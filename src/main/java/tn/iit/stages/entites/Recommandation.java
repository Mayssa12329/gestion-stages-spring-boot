package tn.iit.stages.entites;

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
 * Recommandation associée à une observation de l'enseignant encadrant.
 * Côté maître de la relation N-1 vers {@link Observation}.
 */
@Entity
@Table(name = "recommandation")
public class Recommandation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "observation_id", nullable = false)
    private Observation observation;

    @Column(nullable = false, length = 300)
    private String texte;

    @Column(nullable = false)
    private LocalDate date;

    /** Constructeur sans argument requis par JPA. */
    protected Recommandation() {
    }

    Recommandation(Observation observation, String texte, LocalDate date) {
        this.observation = observation;
        this.texte = texte;
        this.date = date;
    }

    public Long getId() { return id; }
    public Observation getObservation() { return observation; }
    public String getTexte() { return texte; }
    public LocalDate getDate() { return date; }
}
