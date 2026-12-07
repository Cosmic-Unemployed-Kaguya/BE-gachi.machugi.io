package kaguya.user.domain.auth.oauth2.handler;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class OAuth2FailureHandler implements AuthenticationFailureHandler {

    @Value("${app.oauth2.failure-redirect-uri}")
    private String failureRedirectUri;

    @Override
    public void onAuthenticationFailure(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception
    ) throws IOException {

        // OAuth2AuthenticationException이면 에러 코드 사용 (EMAIL_NOT_VERIFIED, access_denied 등)
        String errorCode = (exception instanceof OAuth2AuthenticationException oAuth2Exception)
                ? oAuth2Exception.getError().getErrorCode()
                : "LOGIN_FAILED";

        log.warn("[OAuth2] 로그인 실패 errorCode={}, message={}", errorCode, exception.getMessage());

        // 에러 메시지 문구는 프론트에서 코드로 결정, 백엔드는 코드만 전달
        String redirectUri = UriComponentsBuilder.fromUriString(failureRedirectUri)
                .queryParam("error", errorCode)
                .build()
                .encode()
                .toUriString();

        response.sendRedirect(redirectUri);
    }
}