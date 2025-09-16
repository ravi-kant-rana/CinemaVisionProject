package com.kaankaplan.userService.business.concretes;

import com.kaankaplan.userService.business.abstracts.ClaimService;
import com.kaankaplan.userService.business.abstracts.UserService;
import com.kaankaplan.userService.dao.UserDao;
import com.kaankaplan.userService.entity.Claim;
import com.kaankaplan.userService.entity.User;
import com.kaankaplan.userService.entity.dto.UserRegisterRequestDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserDao userDao;
    private final ClaimService claimService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Boolean isUserExist(String userId) {
        log.debug("Checking if user exists with userId={}", userId);
        User user = userDao.findUserByUserId(userId);
        boolean exists = (user != null);
        log.info("User existence check for userId={} -> {}", userId, exists);
        return exists;
    }

    @Override
    public void addUser(UserRegisterRequestDto userRegisterRequestDto) {
        log.info("Attempting to add new user with email={}", userRegisterRequestDto.getEmail());

            Claim claim = claimService.getClaimByClaimName("ADMIN");
        if (claim == null) {
            log.error("No claim found for CUSTOMER. Cannot create user email={}", userRegisterRequestDto.getEmail());
            throw new RuntimeException("Claim CUSTOMER not found");
        }

        User user = User.builder()
                .email(userRegisterRequestDto.getEmail())
                .password(passwordEncoder.encode(userRegisterRequestDto.getPassword()))
                .fullName(userRegisterRequestDto.getCustomerName())
                .claim(claim)
                .build();

        userDao.insert(user);
        log.info("User successfully created with email={} and claim={}", user.getEmail(), user.getClaim().getClaimName());
    }

    @Override
    public User getUserByEmail(String email) {
        log.debug("Fetching user by email={}", email);
        User user = userDao.findUserByEmail(email);
        if (user == null) {
            log.warn("No user found with email={}", email);
        } else {
            log.info("User fetched successfully with email={}", email);
        }
        return user;
    }

    @Override
    public boolean isUserCustomer() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        boolean result = authentication.getAuthorities().stream()
                .allMatch(a -> a.getAuthority().equals("ROLE_CUSTOMER"));
        log.debug("Checking if current user is CUSTOMER -> {}", result);
        return result;
    }

    @Override
    public boolean isUserAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        boolean result = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ROLE_ADMIN"));
        log.debug("Checking if current user is ADMIN -> {}", result);
        return result;
    }
}
