package com.hcl.expensetracker.security;

import com.hcl.expensetracker.entity.AuthProvider;
import com.hcl.expensetracker.entity.User;
import com.hcl.expensetracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oauth2User = super.loadUser(userRequest);
        
        return processOAuth2User(userRequest, oauth2User);
    }

    private OAuth2User processOAuth2User(OAuth2UserRequest userRequest, OAuth2User oauth2User) {
        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        String email = oauth2User.getAttribute("email");
        String name = oauth2User.getAttribute("name");
        String providerId = oauth2User.getAttribute("sub");

        if (email == null || email.isEmpty()) {
            throw new OAuth2AuthenticationException("Email not found from OAuth2 provider");
        }

        Optional<User> userOptional = userRepository.findByEmail(email);
        User user;

        if (userOptional.isPresent()) {
            user = userOptional.get();
            // Update user if provider changed
            if (!user.getProvider().name().equalsIgnoreCase(registrationId)) {
                user.setProvider(AuthProvider.valueOf(registrationId.toUpperCase()));
                user.setProviderId(providerId);
                userRepository.save(user);
            }
        } else {
            // Create new user
            user = User.builder()
                    .name(name != null ? name : email.split("@")[0])
                    .email(email)
                    .password(passwordEncoder.encode("OAUTH2_USER_" + System.currentTimeMillis()))
                    .role("USER")
                    .provider(AuthProvider.valueOf(registrationId.toUpperCase()))
                    .providerId(providerId)
                    .build();
            userRepository.save(user);
        }

        return new CustomOAuth2User(oauth2User, user);
    }
}
