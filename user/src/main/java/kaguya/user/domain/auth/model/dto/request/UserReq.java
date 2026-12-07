package kaguya.user.domain.auth.model.dto.request;

import jakarta.validation.constraints.*;
import kaguya.user.domain.user.model.enums.Gender;

import java.time.LocalDate;

public record UserReq(
        @Size(min = 2, max = 20, message = "이름은 2자 이상 20자 이하로 입력해주세요.")
        @Pattern(regexp = "^[가-힣a-zA-Z ]+$", message = "이름은 한글, 영문, 공백만 입력할 수 있습니다.")
        String name,

        @Past(message = "생년월일은 오늘 이전 날짜여야 합니다.")
        LocalDate birth,

        @Pattern(regexp = "^01[016789]\\d{7,8}$", message = "휴대폰 번호는 - 없이 숫자만 입력해주세요. (예: 01012345678)")
        String phone,

        Gender gender
) {
        // 빈 문자열, 공백만 있는 값은 입력하지 않은 것(null)으로 처리
        public UserReq {
                name = blankToNull(name);
                phone = blankToNull(phone);
        }

        private static String blankToNull(String value) {
                return (value == null || value.isBlank()) ? null : value.trim();
        }
}