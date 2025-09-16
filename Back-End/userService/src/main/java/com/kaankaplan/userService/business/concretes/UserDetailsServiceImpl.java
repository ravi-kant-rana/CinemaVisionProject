package com.kaankaplan.userService.business.concretes;

import com.kaankaplan.userService.business.abstracts.UserService;
import com.kaankaplan.userService.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserService userService;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        log.debug("Attempting to load user by email={}", email);

        User user = userService.getUserByEmail(email);

        if (user == null) {
            log.error("User not found with email={}", email);
            throw new UsernameNotFoundException("Kullanıcı bulunamadı: " + email);
        }

        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        if (user.getClaim() != null && user.getClaim().getClaimName() != null) {
            String role = "ROLE_" + user.getClaim().getClaimName();
            authorities.add(new SimpleGrantedAuthority(role));
            log.info("Loaded user email={} with role={}", email, role);
        } else {
            log.warn("User email={} has no claim. Assigning default role=ROLE_CUSTOMER", email);
            authorities.add(new SimpleGrantedAuthority("ROLE_CUSTOMER"));
        }

        return new org.springframework.security.core.userdetails.User(
                user.getEmail(), user.getPassword(), authorities);
    }
}
