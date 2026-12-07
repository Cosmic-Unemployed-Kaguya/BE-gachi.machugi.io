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
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    private static final long ACCESS_TOKEN_MAX_AGE = 60 * 10;  // 10분
    private static final long REFRESH_TOKEN_MAX_AGE = 60 * 60 * 24 * 14;  // 14일
    private static final long GUEST_TOKEN_MAX_AGE = 60 * 60 * 5;  // 5시간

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
        CookieUtil.addCookie(response, "accessToken", data.accessToken(), ACCESS_TOKEN_MAX_AGE);
        // Refresh Cookie 설정 (key: refreshToken, value: RefreshToken) - 14일
        CookieUtil.addCookie(response, "refreshToken", data.refreshToken(), REFRESH_TOKEN_MAX_AGE);

        // cookie 세팅
        return ResponseEntity.ok()
                .body(new BaseRes<>("200", "로그인 성공", data.nickname()));  // 닉네임만 전달
    }

    /**
     * 휴면상태 유저 로그인
     * @param request: 휴면상태 유저 로그인 요청 DTO (oneTimeAuthCode)
     * @return BaseRes<String>: HTTP 200 성공, nickname 전달
     */
    @PostMapping("/login/reactivate")
    public ResponseEntity<BaseRes<String>> reactivateAccountReq(
            @RequestBody @Valid ReactivateAccountReq request,
            HttpServletResponse response
    ) {

        LoginRes data = authService.reactivateAccount(request);

        // 인증 쿠키 설정
        CookieUtil.addCookie(response, "accessToken", data.accessToken(), ACCESS_TOKEN_MAX_AGE);
        CookieUtil.addCookie(response, "refreshToken", data.refreshToken(), REFRESH_TOKEN_MAX_AGE);

        return ResponseEntity.ok()
                .body(new BaseRes<>("200", "로그인 성공", data.nickname()));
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
        CookieUtil.addCookie(response, "accessToken", accessToken, ACCESS_TOKEN_MAX_AGE);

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
        CookieUtil.addCookie(response, "guestIdx", data.guestId(), GUEST_TOKEN_MAX_AGE);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new BaseRes<>("201", "게스트 유저 생성", data.nickname()));
    }
}