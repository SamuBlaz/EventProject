package com.EventProject.service;

import com.EventProject.entity.UserEntity;
import com.EventProject.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * Implementación de UserDetailsService para Spring Security.
 * Carga el usuario por nombre de usuario desde la BD y lo convierte en UserDetails
 * con autoridades según su rol (ROLE_USER, ROLE_ADMIN).
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    @Autowired
    private UserRepository userRepository;

    /**
     * Carga un usuario por nombre de usuario para la autenticación.
     * Convierte el ERole del usuario en una autoridad (ROLE_USER o ROLE_ADMIN).
     * Si no tiene rol, se asigna ROLE_USER por defecto.
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        UserEntity userEntity =  userRepository.findFirstByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));

        Collection<? extends GrantedAuthority> authorities = userEntity.getRole() == null
        ? List.of(new SimpleGrantedAuthority("ROLE_USER"))
        : List.of(new SimpleGrantedAuthority("ROLE_" + userEntity.getRole().name()));

        return new User(userEntity.getUsername(), userEntity.getPassword(),
                true,
                true,
                true,
                true,
                authorities);
    }
}
