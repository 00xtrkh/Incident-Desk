package ma.enset.incidents.account;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "app_user")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 100)
    private String fullName;
    @Column(nullable = false, unique = true, length = 254)
    private String email;
    @Column(nullable = false)
    private String password;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private Role role;
    private boolean enabled = true;
    private long tokenVersion;
    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected User() {}

    User(String fullName, String email, String password, Role role) {
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    void updateProfile(String name, String address) {
        if (!email.equals(address)) tokenVersion++;
        fullName = name;
        email = address;
    }

    void changePassword(String hash) {
        password = hash;
        tokenVersion++;
    }

    void setEnabled(boolean value) {
        if (enabled != value) tokenVersion++;
        enabled = value;
    }

    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public Role getRole() { return role; }
    public boolean isEnabled() { return enabled; }
    public long getTokenVersion() { return tokenVersion; }
    public Instant getCreatedAt() { return createdAt; }
    String passwordHash() { return password; }
}
