package ar.edu.utn.frc.tup.ps.user_service.service;

import ar.edu.utn.frc.tup.ps.user_service.dto.CustomUserDetails;
import ar.edu.utn.frc.tup.ps.user_service.entities.User;
import ar.edu.utn.frc.tup.ps.user_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                user.getActivo(),
                true,
                true,
                true,
                List.of(new SimpleGrantedAuthority(user.getRol().getNombre()))
        );
    }
}

