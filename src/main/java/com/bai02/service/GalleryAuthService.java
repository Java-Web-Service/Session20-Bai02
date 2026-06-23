package com.bai02.service;

import com.bai02.entity.Account;
import com.bai02.entity.TokenSession;
import com.bai02.repository.AccountRepository;
import com.bai02.repository.TokenSessionRepository;
import com.bai02.security.JwtTokenProvider;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class GalleryAuthService {

    private final AccountRepository accountRepository;
    private final TokenSessionRepository tokenSessionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    @Transactional
    public TokenResponse login(String username, String password) {
        Account account = accountRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Sai thông tin đăng nhập!"));

        if (!passwordEncoder.matches(password, account.getPassword())) {
            throw new IllegalArgumentException("Sai thông tin đăng nhập!");
        }

        String accessToken = tokenProvider.generateAccessToken(account.getUsername(), account.getRoles());
        String refreshToken = tokenProvider.generateRefreshToken(account.getUsername());

        TokenSession session = new TokenSession();
        session.setAccount(account);
        session.setRefreshTokenValue(refreshToken);
        session.setRevoked(false);
        session.setExpired(false);
        tokenSessionRepository.save(session);

        return new TokenResponse(accessToken, refreshToken);
    }

    @Transactional
    public Map<String, String> refresh(String refreshToken) {
        TokenSession session = tokenSessionRepository.findByRefreshTokenValue(refreshToken)
                .orElseThrow(() -> new IllegalArgumentException("Phiên làm việc không tồn tại!"));

        if (session.isRevoked() || session.isExpired() || !tokenProvider.validateToken(refreshToken)) {
            throw new IllegalArgumentException("Refresh Token không hợp lệ hoặc bị thu hồi!");
        }

        String newAccessToken = tokenProvider.generateAccessToken(session.getAccount().getUsername(), session.getAccount().getRoles());
        return Map.of("accessToken", newAccessToken);
    }

    @Transactional
    public void logout(String username) {
        Account account = accountRepository.findByUsername(username).orElse(null);
        if (account != null) {
            List<TokenSession> activeSessions = tokenSessionRepository.findAllByAccount_IdAndIsRevokedFalse(account.getId());
            // YÊU CẦU: Dùng Stream API duyệt qua danh sách lật cờ thu hồi
            activeSessions.stream().forEach(session -> {
                session.setRevoked(true);
                session.setExpired(true);
            });
            tokenSessionRepository.saveAll(activeSessions);
        }
    }

    @Data
    @AllArgsConstructor
    public static class TokenResponse {
        private String accessToken;
        private String refreshToken;
    }
}
