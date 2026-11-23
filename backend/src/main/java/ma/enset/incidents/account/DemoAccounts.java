package ma.enset.incidents.account;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

@Configuration
@Profile("demo")
public class DemoAccounts implements CommandLineRunner {
    private final UserRepository users;
    private final BCryptPasswordEncoder passwords;
    public DemoAccounts(UserRepository users, BCryptPasswordEncoder passwords) {
        this.users = users;
        this.passwords = passwords;
    }

    @Override @Transactional
    public void run(String... args) {
        create("Salma Idrissi", "salma", Role.EMPLOYEE);
        create("Yanis Amrani", "yanis", Role.EMPLOYEE);
        create("Lina Berrada", "lina", Role.TECHNICIAN);
        create("Administration", "admin", Role.ADMIN);
    }

    private void create(String name, String login, Role role) {
        String email = login + "@demo.test";
        if (!users.existsByEmail(email)) {
            users.save(new User(name, email, passwords.encode("Atelier-2026!"), role));
        }
    }
}
