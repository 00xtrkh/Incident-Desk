package ma.enset.incidents.security;

import ma.enset.incidents.account.*;
import io.jsonwebtoken.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.*;

public class JwtFilter extends OncePerRequestFilter {
    private final Tokens tokens;
    private final UserRepository users;
    public JwtFilter(Tokens tokens, UserRepository users) {
        this.tokens = tokens;
        this.users = users;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws IOException, ServletException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            try {
                Claims claims = tokens.verify(header.substring(7));
                users.findByEmail(claims.getSubject())
                        .filter(User::isEnabled)
                        .filter(u -> u.getId().equals(claims.get("uid", Long.class)))
                        .filter(u -> Objects.equals(u.getTokenVersion(), claims.get("ver", Long.class)))
                        .filter(u -> u.getRole().name().equals(claims.get("role")))
                        .ifPresent(this::authenticate);
            } catch (JwtException | IllegalArgumentException ex) {
                SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(request, response);
    }

    private void authenticate(User user) {
        var actor = new Actor(user.getId(), user.getEmail(), user.getRole());
        var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + actor.role()));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(actor, null, authorities));
    }
}
