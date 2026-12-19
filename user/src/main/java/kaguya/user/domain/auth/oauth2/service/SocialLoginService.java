package kaguya.user.domain.auth.oauth2.service;

import kaguya.user.domain.auth.model.dto.response.SocialLoginRes;
import kaguya.user.domain.user.model.entity.SocialAccountEntity;
import kaguya.user.domain.user.model.enums.Gender;
import kaguya.user.domain.user.model.enums.SocialProvider;
import kaguya.user.domain.user.repository.SocialAccountRepository;
import kaguya.user.domain.user.model.entity.UserEntity;
import kaguya.user.domain.user.model.entity.UserProfileEntity;
import kaguya.user.domain.user.repository.UserProfileRepository;
import kaguya.user.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SocialLoginService {

    private final SocialAccountRepository socialAccountRepository;
    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;

    /**
     * 소셜 로그인 회원 처리
     * - provider가 인증한 사용자를 우리 서비스 회원으로 확정 (조회 / 연결 / 가입)
     * - 토큰 발급은 하지 않음 (성공 핸들러에서 AuthService.completeSocialLogin으로 처리)
     */
    @Transactional
    public SocialLoginRes findOrRegister(
            SocialProvider provider, String providerId,
            String email, boolean emailVerified,
            String nickname
    ) {

        /**
         * 1. 기존 회원
         * - 이미 연결된 소셜 계정 (provider + providerId로 조회)
         * - 같은 이메일의 회원에 소셜 계정 연결 (이메일 인증된 경우만)
         */
        // 이미 연결된 소셜 계정
        SocialAccountEntity linked = socialAccountRepository
                .findByProviderAndProviderId(provider, providerId)
                .orElse(null);

        if (linked != null) {
            return new SocialLoginRes(linked.getUser().getIdx(), false);
        }

        // 같은 이메일의 회원이 있고, provider가 이메일 소유를 확인함 (기존 회원에 소셜 계정 연결)
        UserEntity sameEmail = (email != null)
                ? userRepository.findByEmail(email).orElse(null)
                : null;

        if (sameEmail != null && emailVerified) {
            socialAccountRepository.save(
                    SocialAccountEntity.builder()
                            .user(sameEmail)
                            .provider(provider)
                            .providerId(providerId)
                            .build()
            );

            return new SocialLoginRes(sameEmail.getIdx(), false);
        }

        // 같은 이메일 회원은 있지만 이메일 인증이 안 된 경우 (연결도 가입도 하지 않고 거절)
        if (sameEmail != null) {
            // 실패 핸들러로
            throw new OAuth2AuthenticationException(new OAuth2Error("EMAIL_NOT_VERIFIED"), "인증되지 않은 이메일");
        }

        /**
         * 2. 처음 온 회원
         * - 회원가입 (유저 상세정보는 빈값)
         */
        UserEntity userEntity = registerSocialUser(email, nickname, provider, providerId);
        return new SocialLoginRes(userEntity.getIdx(), true);
    }

    // 소셜 신규 회원 가입: 회원 + 빈 프로필 + 소셜 계정 연결 생성
    private UserEntity registerSocialUser(String email, String nickname, SocialProvider provider, String providerId) {

        // UserEntity 생성
        UserEntity userEntity = userRepository.save(UserEntity.builder()
                .email(email)
                .password(null)  // 소셜 전용 회원은 비밀번호 없음
                .nickname(makeUniqueNickname(nickname))  // 중복이면 숫자를 붙여 회피
                .point(0L)
                .build());

        // 선택 항목, 추가 입력 페이지나 마이페이지에서 입력
        userProfileRepository.save(UserProfileEntity.builder()
                .userIdx(userEntity.getIdx())
                .name(null)
                .gender(Gender.NONE)
                .birth(null)
                .phone(null)
                .build());

        // 소셜 계정 연결
        socialAccountRepository.save(SocialAccountEntity.builder()
                .user(userEntity)
                .provider(provider)
                .providerId(providerId)
                .build());

        return userEntity;
    }

    // provider 닉네임을 로컬 가입 규칙(2~10자, 영문·숫자·한글만)에 맞추고, 중복이면 뒤에 숫자 4자리를 붙여 회피
    private String makeUniqueNickname(String base) {

        final int NICKNAME_MAX_LENGTH = 10;
        final int NICKNAME_SUFFIX_LENGTH = 4;

        // 허용하지 않는 문자(공백, 특수문자, 이모지 등) 제거
        String nickname = (base == null) ? "" : base.replaceAll("[^a-zA-Z0-9가-힣]", "");

        // 남은 글자가 2자 미만이면 기본값
        if (nickname.length() < 2) {
            nickname = "user";
        }

        // 10자를 넘으면 자름
        if (nickname.length() > NICKNAME_MAX_LENGTH) {
            nickname = nickname.substring(0, NICKNAME_MAX_LENGTH);
        }

        // 숫자를 붙여도 10자를 넘지 않게 앞부분을 6자로 자른 뒤 4자리 숫자를 붙임
        String prefix = nickname.substring(0, Math.min(nickname.length(), NICKNAME_MAX_LENGTH - NICKNAME_SUFFIX_LENGTH));
        String candidate = nickname;
        while (userRepository.existsByNickname(candidate)) {
            candidate = prefix + String.format("%04d", (int) (Math.random() * 10000));
        }
        return candidate;
    }
}