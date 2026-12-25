package tn.iit.stages.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.entites.EtapeProgression;

public interface EtapeProgressionRepository extends JpaRepository<EtapeProgression, Long> {
}
