package com.sidbi.onlinepan.security.service;

import com.sidbi.onlinepan.security.dto.Users;
import com.sidbi.onlinepan.security.exception.ResourceAlreadyInUseException;
import com.sidbi.onlinepan.security.model.CustomUserDtls;
import com.sidbi.onlinepan.security.model.Role;
import com.sidbi.onlinepan.security.model.UserDtls;
import com.sidbi.onlinepan.security.repository.RolesRepo;
import com.sidbi.onlinepan.security.repository.UserDtlsRepo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Slf4j
@Service
public class CustomUserDetailsService implements UserDetailsService {


    private UserDtlsRepo userDtlsRepo;

    private RolesRepo rolesRepo;

    public CustomUserDetailsService(UserDtlsRepo userDtlsRepo, RolesRepo rolesRepo) {
        this.userDtlsRepo = userDtlsRepo;
        this.rolesRepo = rolesRepo;
    }


    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<UserDtls> dbUser = userDtlsRepo.findByUsername(username);
        log.info("Fetched user : " + dbUser + " by " + username);
        return dbUser.map(CustomUserDtls::new).orElseThrow(() -> new UsernameNotFoundException(
                "Couldn't find a matching username in the database for " + username));
    }

    public UserDetails loadUserById(Long id) {
        Optional<UserDtls> dbUser = userDtlsRepo.findById(id);
        log.info("Fetched user : " + dbUser + " by " + id);
        return dbUser.map(CustomUserDtls::new).orElseThrow(
                () -> new UsernameNotFoundException("Couldn't find a matching user id in the database for " + id));
    }

    public void createUser(Users users) {
        BCryptPasswordEncoder bCryptPasswordEncoder = new BCryptPasswordEncoder();
        if (Boolean.TRUE.equals(existsByClientId(users.getClientId()))) {
            log.error("clientId already exists: " + users.getClientId());
            throw new ResourceAlreadyInUseException("clientId", "Address", users.getClientId());
        }
        UserDtls userDtls = UserDtls.builder().username(users.getUserName()).pass(users.getPassword())
                .password(bCryptPasswordEncoder.encode(users.getPassword()))
                .clientId(users.getClientId()).roles(addRoles(false)).active(true)
                .build();
        saveUserDtls(userDtls);
    }

    private Set<Role> addRoles(Boolean isAdmin) {
        Set<Role> newRoles = new HashSet<>(rolesRepo.findAll());
        if (Boolean.FALSE.equals(isAdmin)) {
            newRoles.removeIf(Role::isAdminRole);
        }
        log.info("Setting user roles: " + newRoles);
        return newRoles;
    }

    private Boolean existsByClientId(String clientId) {
        return userDtlsRepo.existsByClientId(clientId);
    }

    private UserDtls saveUserDtls(UserDtls user) {
        return userDtlsRepo.save(user);
    }


}
