package com.spacecontext.crm.repository;

import com.spacecontext.crm.model.CrmUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CrmUserRepository extends JpaRepository<CrmUser, Long> {
    Optional<CrmUser> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
}