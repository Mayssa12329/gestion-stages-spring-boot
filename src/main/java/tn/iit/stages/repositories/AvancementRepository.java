package tn.iit.stages.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.entites.Avancement;

public interface AvancementRepository extends JpaRepository<Avancement, Long> {
}
