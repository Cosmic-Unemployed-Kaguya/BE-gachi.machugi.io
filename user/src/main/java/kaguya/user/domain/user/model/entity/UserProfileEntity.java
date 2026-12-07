package kaguya.user.domain.user.model.entity;

import jakarta.persistence.*;
import kaguya.user.domain.user.model.enums.Gender;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Getter
@NoArgsConstructor
@Table(name = "user_profiles")
public class UserProfileEntity {

    @Id
    private Long userIdx;  // 직접 주입

    private String name;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    private LocalDate birth;
    private String phone;


    @Builder
    public UserProfileEntity (Long userIdx, String name, LocalDate birth, String phone, Gender gender) {
        this.userIdx = userIdx;
        this.name = name;
        this.gender = gender;
        this.birth = birth;
        this.phone = phone;
    }

    public void updateProfile(String name, Gender gender, LocalDate birth, String phone) {
        this.name = name;
        this.gender = gender;
        this.birth = birth;
        this.phone = phone;
    }
}