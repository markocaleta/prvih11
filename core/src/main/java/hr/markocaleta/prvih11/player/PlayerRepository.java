package hr.markocaleta.prvih11.player;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;

public interface PlayerRepository extends JpaRepository<Player, Long>, JpaSpecificationExecutor<Player> {

    @Override
    @EntityGraph(attributePaths = "club")
    Page<Player> findAll(Specification<Player> spec, Pageable pageable);

    @EntityGraph(attributePaths = "club")
    List<Player> findByIdInAndClubCompetitionId(Collection<Long> ids, Long competitionId);
}