package ma.enset.incidents.incident;

import jakarta.validation.constraints.*;
import ma.enset.incidents.account.User;
import java.time.Instant;
import java.util.List;

public final class IncidentData {
    private IncidentData() {}
    public record Create(@NotBlank @Size(max = 150) String title,
                         @NotBlank @Size(max = 4000) String description,
                         @NotNull Category category, @NotNull Priority priority) {}
    public record Change(@NotNull Status status) {}
    public record Note(@NotBlank @Size(max = 2000) String body) {}
    public record Person(long id, String fullName) {
        static Person of(User user) { return new Person(user.getId(), user.getFullName()); }
    }
    public record Summary(long id, String title, Category category, Priority priority,
                          Status status, Instant createdAt, Instant updatedAt, Person createdBy, Person assignedTo) {
        static Summary of(Incident i) {
            return new Summary(i.id, i.title, i.category, i.priority, i.status, i.createdAt, i.updatedAt,
                    Person.of(i.createdBy), i.assignedTo == null ? null : Person.of(i.assignedTo));
        }
    }
    public record Entry(long id, Instant createdAt, Person author, String text) {}
    public record Detail(Summary incident, String description, List<Entry> history, List<Entry> comments) {}
}
