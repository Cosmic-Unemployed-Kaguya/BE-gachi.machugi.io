package kaguya.user.domain.auth.repository;

import kaguya.user.domain.user.model.entity.SocialAccountEntity;
import kaguya.user.domain.auth.model.enums.SocialProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SocialAccountRepository extends JpaRepository<SocialAccountEntity, Long> {

    Optional<SocialAccountEntity> findByProviderAndProviderId(SocialProvider provider, String providerId);

}
