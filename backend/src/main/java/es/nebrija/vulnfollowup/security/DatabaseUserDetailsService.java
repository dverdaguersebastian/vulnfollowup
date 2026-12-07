package es.nebrija.vulnfollowup.security;

import es.nebrija.vulnfollowup.model.entity.User;
import es.nebrija.vulnfollowup.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DatabaseUserDetailsService implements UserDetailsService {

    private final UserRepository users;

    public DatabaseUserDetailsService(UserRepository users) {
        this.users = users;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User entity = users.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Credenciales desconocidas: " + username));
        boolean enabled = Boolean.TRUE.equals(entity.getIsActive());
        return new org.springframework.security.core.userdetails.User(
                entity.getUsername(),
                entity.getPasswordHash(),
                enabled,
                true,
                true,
                true,
                List.of(new SimpleGrantedAuthority("ROLE_" + entity.getRole().name()))
        );
    }
}
