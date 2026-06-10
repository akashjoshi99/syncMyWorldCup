package com.syncmyworldcup.auth;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private static final Logger log = LoggerFactory.getLogger(CustomOAuth2UserService.class);

    private final AuthUserPersistenceService authUserPersistenceService;

    public CustomOAuth2UserService(AuthUserPersistenceService authUserPersistenceService) {
        this.authUserPersistenceService = authUserPersistenceService;
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oauthUser = super.loadUser(userRequest);
        authUserPersistenceService.persistFromAttributes(oauthUser.getAttributes());
        log.info("OAuth2 user authenticated: {}", String.valueOf(oauthUser.getAttribute("email")));
        return oauthUser;
    }
}
