package kaguya.user.domain.auth.oauth2.service;

import kaguya.user.domain.auth.model.dto.response.SocialLoginRes;
import kaguya.user.domain.user.model.enums.SocialProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.OidcUserInfo;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Google, Kakao (OIDC)
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomOidcUserService extends OidcUserService {

    private final SocialLoginService socialLoginService;

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {

        /*
            OidcUserRequest  ──(super.loadUser: 검증된 ID Token + 필요 시 UserInfo 호출)──>  OidcUser
            ID Token의 서명, iss, aud, exp 검증은 이 메서드가 호출되기 전에 Spring이 끝낸 상태
        */
        OidcUser oidcUser = super.loadUser(userRequest);

        String registrationId = userRequest.getClientRegistration().getRegistrationId();  // google, kakao
        SocialProvider provider = SocialProvider.valueOf(registrationId.toUpperCase());  // ex. "kakao" → KAKAO

        // 표준 claim이라 provider별 파싱 없이 바로 꺼낼 수 있음
        String providerId = oidcUser.getSubject();  // provider 계정 고유 id (sub)
        String email = oidcUser.getEmail();
        boolean emailVerified;
        String nickname;

        // provider마다 제공하는 claim이 달라서 분기
        switch (registrationId) {
            case "google" -> {
                emailVerified = Boolean.TRUE.equals(oidcUser.getEmailVerified());
                nickname = oidcUser.getFullName();  // name claim
            }
            case "kakao" -> {
                emailVerified = Boolean.TRUE.equals(oidcUser.getEmailVerified());  // ID Token에는 없고 userinfo에서 받음
                nickname = oidcUser.getNickName();  // nickname claim
            }
            default -> throw new OAuth2AuthenticationException("지원하지 않는 provider: " + registrationId);
        }

        log.info("[OIDC] provider={}, providerId={}, email={}, nickname={}", provider, providerId, email, nickname);

        // 유저 찾기 or 회원가입
        SocialLoginRes result = socialLoginService.findOrRegister(provider, providerId, email, emailVerified, nickname);

        // claims는 수정 불가. 복사한 뒤 회원 idx 추가
        Map<String, Object> claims = new HashMap<>(oidcUser.getClaims());
        claims.put("userIdx", result.userIdx());
        claims.put("newUser", result.isNewUser());

        // 성공 핸들러에 넘길 데이터
        return new DefaultOidcUser(
                List.of(new SimpleGrantedAuthority("ROLE_USER")),
                oidcUser.getIdToken(),
                new OidcUserInfo(claims),
                "userIdx"
        );
    }
}