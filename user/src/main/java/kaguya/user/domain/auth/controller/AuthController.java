package kaguya.user.domain.auth.controller;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import kaguya.user.domain.auth.model.dto.request.GuestReq;
import kaguya.user.domain.auth.model.dto.request.ReactivateAccountReq;
import kaguya.user.domain.auth.model.dto.request.LoginReq;
import kaguya.user.domain.auth.model.dto.request.RegisterReq;
import kaguya.user.domain.auth.model.dto.response.GuestRes;
import kaguya.user.domain.auth.model.dto.response.LoginRes;
import kaguya.user.domain.auth.service.AuthService;
import kaguya.user.domain.auth.util.CookieUtil;
import kaguya.user.domain.common.model.dto.BaseRes;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    @Value("${custom.jwt.access-token-expiration}")
    private Duration accessTokenExpiration;
    @Value("${custom.jwt.refresh-token-expiration}")
    private Duration refreshTokenExpiration;
    @Value("${custom.jwt.guest-token-expiration}")
    private Duration guestTokenExpiration;

    /**
     * 회원가입
     * @param request: 회원가입 요청 DTO (계정 정보, 사용자 정보)
     * @return BaseRes<void>: HTTP 201 생성
     */
    @PostMapping("/register")
    public ResponseEntity<BaseRes<Void>> register(
            @RequestBody @Valid RegisterReq request
    ) {

        authService.register(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                new BaseRes<>("201", "회원가입 성공", null)
        );
    }

    /**
     * 로그인
     * @param request: 로그인 요청 DTO (Id/Password)
     * @return BaseRes<String>: HTTP 200 성공, nickname 전달
     */
    @PostMapping("/login")
    public ResponseEntity<BaseRes<String>> login(
            @RequestBody @Valid LoginReq request,
            HttpServletResponse response
    ) {

        LoginRes data = authService.login(request);

        // Access Cookie 설정 (key: accessToken, value: AccessToken) - 10분
        CookieUtil.addCookie(response, "accessToken", data.accessToken(), accessTokenExpiration.toSeconds());
        // Refresh Cookie 설정 (key: refreshToken, value: RefreshToken) - 14일
        CookieUtil.addCookie(response, "refreshToken", data.refreshToken(), refreshTokenExpiration.toSeconds());

        // cookie 세팅
        return ResponseEntity.ok()
                .body(new BaseRes<>("200", "로그인 성공", data.nickname()));  // 닉네임만 전달
    }

    /**
     * 휴면상태 해제
     * @param request: 휴면상태 유저 해제 요청 DTO (oneTimeAuthCode)
     * @return BaseRes<String>: HTTP 200 성공, nickname 전달
     */
    @PostMapping("/login/reactivate")
    public ResponseEntity<BaseRes<Void>> reactivateAccountReq(
            @RequestBody @Valid ReactivateAccountReq request
    ) {

        authService.reactivateAccount(request);

        return ResponseEntity.ok()
                .body(new BaseRes<>("200", "휴면 상태가 해제되었습니다. 다시 로그인해 주세요.", null));
    }

    /**
     * 로그아웃
     * @param accessToken: 접근 토큰
     * @param refreshToken: 갱신 토큰
     * @return <BaseRes<void>: HTTP 200 성공
     */
    @PostMapping("/logout")
    public ResponseEntity<BaseRes<Void>> logout(
            @CookieValue(name = "accessToken", required = false) String accessToken,
            @CookieValue(name = "refreshToken", required = false) String refreshToken,
            HttpServletResponse response
    ) {

        authService.logout(accessToken, refreshToken);

        // 인증 쿠키 삭제
        CookieUtil.deleteCookie(response, "accessToken");
        CookieUtil.deleteCookie(response, "refreshToken");

        return ResponseEntity.ok()
                .body(new BaseRes<>("200", "로그아웃 성공", null));
    }

    /**
     * 토큰 갱신
     * @param refreshToken: 갱신 토큰
     * @return <BaseRes<void>: HTTP 200 성공
     */
    @PostMapping("/reissue")
    public ResponseEntity<BaseRes<Void>> renewToken(
            @CookieValue(name = "refreshToken", required = false) String refreshToken,
            HttpServletResponse response
    ) {

        String accessToken = authService.renewToken(refreshToken);

        // 인증 쿠키 설정
        CookieUtil.addCookie(response, "accessToken", accessToken, accessTokenExpiration.toSeconds());

        return ResponseEntity.ok()
                .body(new BaseRes<>("200", "토큰 갱신", null));
    }

    /**
     * 게스트 로그인
     * @param request: 닉네임
     */
    @PostMapping("/guests")
    public ResponseEntity<BaseRes<String>> guest(
            @RequestBody @Valid GuestReq request,
            HttpServletResponse response
    ) {

        GuestRes data = authService.guest(request);

        // 게스트 쿠키 설정
        CookieUtil.addCookie(response, "guestIdx", data.guestId(), guestTokenExpiration.toSeconds());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new BaseRes<>("201", "게스트 유저 생성", data.nickname()));
    }
}