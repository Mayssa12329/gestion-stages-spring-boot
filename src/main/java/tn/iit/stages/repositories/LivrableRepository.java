package tn.iit.stages.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.entites.Livrable;

public interface LivrableRepository extends JpaRepository<Livrable, Long> {
}
