package com.bai02.service;

import com.bai02.dto.ArtworkDTO;
import com.bai02.entity.Artwork;
import com.bai02.repository.ArtworkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ArtworkService {

    private final ArtworkRepository artworkRepository;

    @Transactional(readOnly = true)
    public List<ArtworkDTO> getFilteredArtworks() {
        // 1. Lấy thông tin tài khoản đang đăng nhập từ SecurityContext
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();

        List<String> authorities = SecurityContextHolder.getContext().getAuthentication().getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        boolean isAdmin = authorities.contains("ROLE_ADMIN");

        // 2. Lấy toàn bộ danh sách thô từ Database lên
        List<Artwork> allArtworks = artworkRepository.findAll();

        // 3. YÊU CẦU CHÍ MẠNG: Dùng stream().filter(...) phân lọc quyền động tuyệt đối
        return allArtworks.stream()
                .filter(artwork -> {
                    if (isAdmin) {
                        return true; // Quyền ADMIN: Xem được tất cả kể cả chưa public
                    } else {
                        // Quyền ARTIST hoặc User thường: Chỉ xem tác phẩm đã public HOẶC do chính mình sở hữu
                        return artwork.isPublished() || artwork.getOwner().getUsername().equals(currentUsername);
                    }
                })
                .map(artwork -> new ArtworkDTO(
                        artwork.getId(),
                        artwork.getTitle(),
                        artwork.getDescription(),
                        artwork.isPublished(),
                        artwork.getOwner().getUsername()
                ))
                .collect(Collectors.toList());
    }
}
