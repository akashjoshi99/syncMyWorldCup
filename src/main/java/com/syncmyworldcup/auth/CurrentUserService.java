package com.syncmyworldcup.auth;

import com.syncmyworldcup.model.UserAccount;
import com.syncmyworldcup.repository.UserAccountRepository;
import java.util.Optional;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserService {

    private final UserAccountRepository userAccountRepository;
    private final AuthUserPersistenceService authUserPersistenceService;

    public CurrentUserService(
            UserAccountRepository userAccountRepository,
            AuthUserPersistenceService authUserPersistenceService) {
        this.userAccountRepository = userAccountRepository;
        this.authUserPersistenceService = authUserPersistenceService;
    }

    public Optional<UserAccount> findCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }

        if (authentication.getPrincipal() instanceof AppUserPrincipal principal) {
            return Optional.ofNullable(principal.getAccount());
        }

        if (authentication instanceof OAuth2AuthenticationToken
                && authentication.getPrincipal() instanceof OAuth2User oauthUser) {
            return resolveOAuthUser(oauthUser);
        }

        return Optional.empty();
    }

    private Optional<UserAccount> resolveOAuthUser(OAuth2User oauthUser) {
        String googleId = attributeAsString(oauthUser, "sub");
        if (googleId == null || googleId.isBlank()) {
            googleId = oauthUser.getName();
        }
        if (googleId == null || googleId.isBlank()) {
            return Optional.empty();
        }

        Optional<UserAccount> existing = userAccountRepository.findByGoogleId(googleId);
        if (existing.isPresent()) {
            return existing;
        }

        // Fallback: persist from live session if OIDC/OAuth path missed DB write
        if (oauthUser instanceof OidcUser oidcUser) {
            return Optional.of(authUserPersistenceService.persistFromAttributes(oidcUser.getAttributes()));
        }
        return Optional.of(authUserPersistenceService.persistFromAttributes(oauthUser.getAttributes()));
    }

    static String attributeAsString(OAuth2User oauthUser, String key) {
        return AuthUserPersistenceService.asString(oauthUser.getAttribute(key));
    }

    public UserAccount requireUser() {
        return findCurrentUser().orElseThrow(() -> new IllegalStateException("Not authenticated"));
    }

    public boolean isAuthenticated() {
        return findCurrentUser().isPresent();
    }
}
