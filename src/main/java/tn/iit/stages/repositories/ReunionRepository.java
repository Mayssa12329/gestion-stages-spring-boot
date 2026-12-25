package tn.iit.stages.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.entites.Reunion;

public interface ReunionRepository extends JpaRepository<Reunion, Long> {
}
