package kaguya.user.domain.auth.model.dto.response;

public record SocialLoginRes (
    Long userIdx,
    boolean isNewUser
) {}
