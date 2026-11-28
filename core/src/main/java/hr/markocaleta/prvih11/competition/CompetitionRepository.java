package hr.markocaleta.prvih11.competition;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CompetitionRepository extends JpaRepository<Competition, Long> {

    boolean existsByName(String name);
}
