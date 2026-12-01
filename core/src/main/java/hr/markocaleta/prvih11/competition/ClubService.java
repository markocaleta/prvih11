package hr.markocaleta.prvih11.competition;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClubService {

    private final ClubRepository clubRepository;

    @Transactional(readOnly = true)
    public List<ClubResponse> findAll() {
        return clubRepository.findAll(Sort.by("name")).stream()
                .map(ClubResponse::from)
                .toList();
    }
}
