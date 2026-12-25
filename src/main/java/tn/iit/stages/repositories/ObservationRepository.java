package tn.iit.stages.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.entites.Observation;

public interface ObservationRepository extends JpaRepository<Observation, Long> {
}
