package kaguya.user.domain.auth.oauth2.service;

import kaguya.user.domain.auth.model.dto.response.SocialLoginRes;
import kaguya.user.domain.user.model.enums.SocialProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

// 네이버 (일반 OAuth2)
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final SocialLoginService socialLoginService;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {

        /*
            OAuth2UserRequest  ──(super.loadUser: user-info-uri 호출)──>  OAuth2User
            "어디에, 어떤 열쇠로 물어볼까"                                "물어봐서 받은 답"
        */

        // OAuth2UserRequest: 사용자 정보를 조회하기 전에 Spring이 가진 정보(어느 provider에, 어떤 토큰으로 물어볼지)
        String registrationId = userRequest.getClientRegistration().getRegistrationId();  // naver

        // OAuth2User: 조회한 결과(그 사용자가 누구인지)
        OAuth2User oAuth2User = super.loadUser(userRequest);
        Map<String, Object> attributes = oAuth2User.getAttributes();

        // provider별로 필요한 값 꺼내기
        SocialProvider provider = SocialProvider.valueOf(registrationId.toUpperCase());  // ex. "naver" → NAVER
        String providerId;
        String email;
        boolean emailVerified;
        String nickname;

        switch (registrationId) {
            case "naver" -> {
                // { "resultcode": "00", "response": { "id": "...", "email": "...", "nickname": "..." } }
                Map<String, Object> response = (Map<String, Object>) attributes.get("response");

                providerId = (String) response.get("id");
                email = (String) response.get("email");
                emailVerified = true;  // 네이버는 인증 여부를 주지 않음 (인증된 것으로 간주)
                nickname = (String) response.get("nickname");
            }
/*
            // [미사용] 카카오 OAuth2 방식, OIDC 전환 전 비교용으로 보관
            case "kakao" -> {
                // { "id": 123, "kakao_account": { "email": "...", "profile": { "nickname": "..." }, "is_email_verified": "..." } }
                Map<String, Object> account = (Map<String, Object>) attributes.get("kakao_account");
                Map<String, Object> profile = (Map<String, Object>) account.get("profile");

                providerId = String.valueOf(attributes.get("id"));
                email = (String) account.get("email");
                emailVerified = Boolean.TRUE.equals(account.get("is_email_verified"));
                nickname = (String) profile.get("nickname");
            }
*/
            default -> throw new OAuth2AuthenticationException("지원하지 않는 provider: " + registrationId);
        }

        log.info("[OAuth2] providerId={}, email={}, nickname={}", providerId, email, nickname);

        // 유저 찾기 or 회원가입
        SocialLoginRes result = socialLoginService.findOrRegister(provider, providerId, email, emailVerified, nickname);

        // 성공 핸들러에 넘길 데이터
        return new DefaultOAuth2User(
                List.of(new SimpleGrantedAuthority("ROLE_USER")),
                Map.of("userIdx", result.userIdx(), "newUser", result.isNewUser()),
                "userIdx"
        );
    }
}