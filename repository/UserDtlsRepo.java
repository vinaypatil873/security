package com.sidbi.onlinepan.security.repository;


import com.sidbi.onlinepan.security.model.UserDtls;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserDtlsRepo extends JpaRepository<UserDtls, Long> {

    Optional<UserDtls> findByUsername(String username);

    Boolean existsByUsername(String username);

    Boolean existsByClientId(String clientId);
}
