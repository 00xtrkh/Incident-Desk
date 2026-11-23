package ma.enset.incidents.account;

import jakarta.validation.constraints.*;
import java.time.Instant;

public final class AccountData {
    private AccountData() {}

    public record Register(@NotBlank @Size(max = 100) String fullName,
                           @NotBlank @Email @Size(max = 254) String email,
                           @NotBlank @Size(min = 10, max = 72) String password) {}
    public record Login(@NotBlank @Email @Size(max = 254) String email,
                        @NotBlank @Size(max = 72) String password) {}
    public record Profile(@NotBlank @Size(max = 100) String fullName,
                          @NotBlank @Email @Size(max = 254) String email) {}
    public record Password(@NotBlank @Size(max = 72) String oldPassword,
                           @NotBlank @Size(min = 10, max = 72) String newPassword,
                           @NotBlank @Size(max = 72) String confirmation) {}

    public record View(long id, String fullName, String email, Role role,
                       boolean enabled, Instant createdAt) {
        public static View of(User user) {
            return new View(user.getId(), user.getFullName(), user.getEmail(),
                    user.getRole(), user.isEnabled(), user.getCreatedAt());
        }
    }
    public record Session(String token, Role role, String fullName, String email) {}
}
