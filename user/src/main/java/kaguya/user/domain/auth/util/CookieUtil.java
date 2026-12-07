package kaguya.user.domain.auth.util;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;

public final class CookieUtil {

    private CookieUtil() {}

    public static void addCookie(HttpServletResponse response, String name, String value, long maxAgeSeconds) {

        ResponseCookie cookie  = ResponseCookie.from(name, value)
                .httpOnly(true)  // JavaScript로 쿠키 접근 차단
                .secure(false)  // todo. 로컬 테스트용 (나중에 HTTPS 서버 배포 시 반드시 true로)
                .path("/")  // 서비스의 모든 URL에서 이 쿠키를 사용
                .sameSite("Lax")  // CSRF 공격 방어를 위한 설정 (Lax or Strict)
                .maxAge(maxAgeSeconds)
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    public static void deleteCookie(HttpServletResponse response, String name) {

        ResponseCookie cookie = ResponseCookie.from("accessToken", "")
                .httpOnly(true)
                .secure(false)
                .path("/")
                .maxAge(0)  // 0으로 설정 (브라우저에서 삭제)
                .sameSite("Lax")
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
