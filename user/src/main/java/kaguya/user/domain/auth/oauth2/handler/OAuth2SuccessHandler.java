package kaguya.user.domain.auth.oauth2.handler;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kaguya.user.domain.auth.model.dto.response.LoginRes;
import kaguya.user.domain.auth.service.AuthService;
import kaguya.user.domain.auth.util.CookieUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {

    private static final long ACCESS_TOKEN_MAX_AGE = 60 * 10;  // 10분
    private static final long REFRESH_TOKEN_MAX_AGE = 60 * 60 * 24 * 14;  // 14일

    private final AuthService authService;

    @Value("${app.oauth2.success-redirect-uri}")
    private String successRedirectUri;

    @Value("${app.oauth2.profile-redirect-uri}")
    private String profileRedirectUri;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException {

        // loadUser에서 반환한 principal (카카오, 네이버: DefaultOAuth2User / 구글: DefaultOidcUser)
        OAuth2User principal = (OAuth2User) authentication.getPrincipal();
        Long userIdx = principal.getAttribute("userIdx");
        boolean newUser = Boolean.TRUE.equals(principal.getAttribute("newUser"));

        // 소셜 로그인
        LoginRes loginRes = authService.completeSocialLogin(userIdx);

        // 인증 토큰 쿠키로 전달
        CookieUtil.addCookie(response, "accessToken", loginRes.accessToken(), ACCESS_TOKEN_MAX_AGE);
        CookieUtil.addCookie(response, "refreshToken", loginRes.refreshToken(), REFRESH_TOKEN_MAX_AGE);

        // 이번에 새로 가입한 회원이면 추가 입력 페이지로 (건너뛰기 가능), 아니면 메인으로
        String redirectUri = newUser ? profileRedirectUri : successRedirectUri;

        log.info("[OAuth2] 로그인 성공 userIdx={}, newUser={}, redirect={}", userIdx, newUser, redirectUri);

        response.sendRedirect(redirectUri);
    }
}
