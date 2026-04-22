package com.doanforces.modules.auth.service;

import com.doanforces.common.enums.UserErrorCode;
import com.doanforces.common.enums.UserRoleEnum;
import com.doanforces.common.exception.BusinessException;
import com.doanforces.modules.auth.entity.OAuthAccount;
import com.doanforces.modules.auth.repository.OAuthAccountRepository;
import com.doanforces.modules.user.entity.Role;
import com.doanforces.modules.user.entity.User;
import com.doanforces.modules.user.repository.RoleRepository;
import com.doanforces.modules.user.repository.UserRepository;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import java.util.Optional;
import java.util.Set;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final OAuthAccountRepository oAuthAccountRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    public CustomOAuth2UserService(OAuthAccountRepository oAuthAccountRepository, UserRepository userRepository, RoleRepository roleRepository) {
        this.oAuthAccountRepository = oAuthAccountRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest request) {

        OAuth2User oAuthUser = super.loadUser(request);
        String provider = request.getClientRegistration().getRegistrationId();

        String providerUserId = oAuthUser.getAttribute("sub");
        String email = oAuthUser.getAttribute("email");

        User user = findOrCreateUser(provider, providerUserId, email);

        return oAuthUser;
    }

    @Transactional
    public User findOrCreateUser(String provider, String providerUserId, String email) {

        Optional<OAuthAccount> oAuthAccount = oAuthAccountRepository
                .findByProviderAndProviderUserId(provider, providerUserId);

        if (oAuthAccount.isPresent()) {
            return userRepository.findById(oAuthAccount.get().getUser().getId())
                    .orElseThrow(() -> new BusinessException(UserErrorCode.USER_NOT_FOUND));
        }

        User user = userRepository.findByEmail(email)
                .orElse(null);

        if (ObjectUtils.isEmpty(user)) {

            Role role = roleRepository.findByRole(UserRoleEnum.USER);

            user = User.builder()
                    .username(email.split("@")[0])
                    .email(email)
                    .activated(true)
                    .roles(Set.of(role))
                    .build();
        }

        OAuthAccount account = OAuthAccount.builder()
                .user(user)
                .provider(provider)
                .providerUserId(providerUserId)
                .build();

        if (!user.getActivated()) user.setActivated(true);

        userRepository.save(user);
        oAuthAccountRepository.save(account);

        return user;
    }
}
