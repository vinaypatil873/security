package com.sidbi.onlinepan.security.repository;


import com.sidbi.onlinepan.security.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RolesRepo extends JpaRepository<Role, Long> {
}
