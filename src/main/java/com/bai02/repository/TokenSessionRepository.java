package com.bai02.repository;

import com.bai02.entity.TokenSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TokenSessionRepository extends JpaRepository<TokenSession, Long> {
    Optional<TokenSession> findByRefreshTokenValue(String tokenValue);
    List<TokenSession> findAllByAccount_IdAndIsRevokedFalse(Long accountId);
}
