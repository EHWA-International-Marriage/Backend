package com.ewha.backend.api.user.service;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.ewha.backend._core.exception.BadRequestException;
import com.ewha.backend._core.infrastructure.converter.PhoneHasher;
import com.ewha.backend.api.admin.service.AdminLogService;
import com.ewha.backend.api.auth.dto.JwtAuthentication;
import com.ewha.backend.api.auth.service.TokenService;
import com.ewha.backend.api.user.dto.request.UpdateUserStatusReq;
import com.ewha.backend.api.user.dto.response.GetAdminUserListRes;
import com.ewha.backend.api.user.dto.response.GetAdminUserRes;
import com.ewha.backend.entity.admin.AdminAction;
import com.ewha.backend.entity.user.User;
import com.ewha.backend.entity.user.UserStatus;
import com.ewha.backend.entity.user.repository.UserQueryRepository;
import com.ewha.backend.entity.user.repository.UserRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminUserService {

    private final UserRepository      userRepository;
    private final UserQueryRepository userQueryRepository;
    private final PhoneHasher         phoneHasher;
    private final TokenService        tokenService;
    private final AdminLogService     adminLogService;

    /**
     * @param rawKeyword 아이디나 이름의 일부, 또는 휴대폰 번호 전체
     */
    public Page<GetAdminUserListRes> searchUsers(String rawKeyword, UserStatus status, Pageable pageable) {
        String keyword = StringUtils.hasText(rawKeyword) ? rawKeyword.strip() : null;
        String phoneHash = keyword == null ? null : phoneHasher.hash(keyword.replace("-", ""));
        return userQueryRepository.search(keyword, phoneHash, status, pageable).map(GetAdminUserListRes::from);
    }

    // 조회 기록을 저장하므로 쓰기 트랜잭션
    @Transactional
    public GetAdminUserRes getUser(long id) {
        User user = userRepository.getById(id);
        adminLogService.record(AdminAction.USER_READ, id);
        return GetAdminUserRes.from(user);
    }

    /**
     * 정지하면 모든 기기에서 바로 로그아웃된다.
     */
    @Transactional
    public void updateStatus(long id, UpdateUserStatusReq req) {
        User user = userRepository.getById(id);
        if (req.status() == UserStatus.WITHDRAWN || user.getStatus() == UserStatus.WITHDRAWN || id == JwtAuthentication
                .getUserId()) {
            throw new BadRequestException("상태를 바꿀 수 없는 회원입니다.");
        }
        user.changeStatus(req.status());
        if (req.status() == UserStatus.SUSPENDED) {
            tokenService.revokeAll(id);
        }
        adminLogService
                .record(
                        req.status() == UserStatus.SUSPENDED ? AdminAction.USER_SUSPEND : AdminAction.USER_ACTIVATE,
                        id
                );
    }
}
