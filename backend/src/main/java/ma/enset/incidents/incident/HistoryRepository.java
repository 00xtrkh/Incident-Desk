package ma.enset.incidents.incident;

import org.springframework.data.jpa.repository.*;
import java.util.List;

interface HistoryRepository extends JpaRepository<IncidentHistory, Long> {
    @EntityGraph(attributePaths = "author")
    List<IncidentHistory> findByIncidentIdOrderByCreatedAtAscIdAsc(long incidentId);
}
