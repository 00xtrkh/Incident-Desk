package ma.enset.incidents.security;

import ma.enset.incidents.account.Role;

public record Actor(long id, String email, Role role) {}
