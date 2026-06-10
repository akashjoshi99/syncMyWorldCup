package com.syncmyworldcup.auth;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

@Service
public class CustomOidcUserService extends OidcUserService {

    private static final Logger log = LoggerFactory.getLogger(CustomOidcUserService.class);

    private final AuthUserPersistenceService authUserPersistenceService;

    public CustomOidcUserService(AuthUserPersistenceService authUserPersistenceService) {
        this.authUserPersistenceService = authUserPersistenceService;
    }

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser oidcUser = super.loadUser(userRequest);
        authUserPersistenceService.persistFromAttributes(oidcUser.getAttributes());
        log.info("OIDC user authenticated: {}", oidcUser.getEmail());
        return oidcUser;
    }
}
