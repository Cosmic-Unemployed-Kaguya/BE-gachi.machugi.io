package kaguya.user.domain.user.model.enums;

import lombok.Getter;

@Getter
public enum SocialProvider {
    GOOGLE (0, "구글"),
    NAVER (1, "네이버"),
    KAKAO (2, "카카오");

    private final int code;
    private final String label;

    SocialProvider(int code, String label) {
        this.code = code;
        this.label = label;
    }
}