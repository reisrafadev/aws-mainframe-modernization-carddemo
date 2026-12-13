package com.carddemo.repository;

import com.carddemo.domain.UserSecurity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserSecurityRepository extends JpaRepository<UserSecurity, String> {

    /** COUSR00C: STARTBR at SEC-USR-ID (GTEQ) then READNEXT. */
    Page<UserSecurity> findByUsrIdGreaterThanEqualOrderByUsrId(String usrId, Pageable pageable);
}
