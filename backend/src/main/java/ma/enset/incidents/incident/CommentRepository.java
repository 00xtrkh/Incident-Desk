package ma.enset.incidents.incident;

import org.springframework.data.jpa.repository.*;
import java.util.List;

interface CommentRepository extends JpaRepository<IncidentComment, Long> {
    @EntityGraph(attributePaths = "author")
    List<IncidentComment> findByIncidentIdOrderByCreatedAtAscIdAsc(long incidentId);
}
