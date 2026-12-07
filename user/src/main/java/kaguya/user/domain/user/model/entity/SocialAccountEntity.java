package kaguya.user.domain.user.model.entity;

import jakarta.persistence.*;
import kaguya.user.domain.auth.model.enums.SocialProvider;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Getter
@Entity
@NoArgsConstructor
@Table(
        name = "social_accounts",
        uniqueConstraints = {
                // 같은 provider 계정은 한 번만 연결 가능 (동시 콜백으로 인한 중복 저장 방지)
                @UniqueConstraint(name = "uk_social_provider_provider_id", columnNames = {"provider", "provider_id"}),
                // 한 회원은 provider별로 계정 하나만 연결 가능 (카카오 2개 연결 금지)
                @UniqueConstraint(name = "uk_social_user_provider", columnNames = {"user_idx", "provider"})
        }
)
public class SocialAccountEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idx;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_idx", nullable = false)
    private UserEntity user;

    @Enumerated(EnumType.STRING)
    @Column(name = "provider", nullable = false)
    private SocialProvider provider;

    @Column(name = "provider_id", nullable = false)
    private String providerId;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Builder
    public SocialAccountEntity(UserEntity user, SocialProvider provider, String providerId) {
        this.user = user;
        this.provider = provider;
        this.providerId = providerId;
    }
}
