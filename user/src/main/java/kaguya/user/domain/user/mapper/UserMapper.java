package kaguya.user.domain.user.mapper;

import kaguya.user.domain.user.model.dto.response.MyPageRes;
import kaguya.user.domain.user.model.dto.response.ProfileRes;
import kaguya.user.domain.user.model.entity.UserEntity;
import kaguya.user.domain.user.model.entity.UserProfileEntity;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    // Entity -> MyPageRes
    public MyPageRes entityToMyPageRes(UserEntity entity) {
        return new MyPageRes(
//                entity.getUsername(),
                entity.getEmail(),
                entity.getNickname(),
                entity.getJoinDate()
        );
    }

    // Entity -> ProfileRes
    public ProfileRes entityToProfileRes(UserProfileEntity entity) {
        return new ProfileRes(
                entity.getName(),
                entity.getGender() != null ? entity.getGender().name() : null,
                entity.getBirth(),
                entity.getPhone()
        );
    }
}