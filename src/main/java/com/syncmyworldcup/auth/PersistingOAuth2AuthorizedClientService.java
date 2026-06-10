package com.syncmyworldcup.auth;

import com.syncmyworldcup.calendar.TokenEncryptionService;
import com.syncmyworldcup.model.UserAccount;
import com.syncmyworldcup.repository.UserAccountRepository;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.InMemoryOAuth2AuthorizedClientService;
import org.springframework.security.oauth2.core.user.OAuth2User;

public class PersistingOAuth2AuthorizedClientService implements OAuth2AuthorizedClientService {

    private static final Logger log = LoggerFactory.getLogger(PersistingOAuth2AuthorizedClientService.class);

    private final OAuth2AuthorizedClientService delegate;
    private final UserAccountRepository userAccountRepository;
    private final AuthUserPersistenceService authUserPersistenceService;
    private final TokenEncryptionService encryptionService;

    public PersistingOAuth2AuthorizedClientService(
            ClientRegistrationRepository clientRegistrationRepository,
            UserAccountRepository userAccountRepository,
            AuthUserPersistenceService authUserPersistenceService,
            TokenEncryptionService encryptionService) {
        this.delegate = new InMemoryOAuth2AuthorizedClientService(clientRegistrationRepository);
        this.userAccountRepository = userAccountRepository;
        this.authUserPersistenceService = authUserPersistenceService;
        this.encryptionService = encryptionService;
    }

    @Override
    public void saveAuthorizedClient(OAuth2AuthorizedClient authorizedClient, Authentication principal) {
        delegate.saveAuthorizedClient(authorizedClient, principal);
        persistRefreshToken(authorizedClient, principal);
    }

    @Override
    public void removeAuthorizedClient(String clientRegistrationId, String principalName) {
        delegate.removeAuthorizedClient(clientRegistrationId, principalName);
    }

    @Override
    public OAuth2AuthorizedClient loadAuthorizedClient(String clientRegistrationId, String principalName) {
        return delegate.loadAuthorizedClient(clientRegistrationId, principalName);
    }

    private void persistRefreshToken(OAuth2AuthorizedClient client, Authentication principal) {
        if (client.getRefreshToken() == null) {
            log.warn("Google did not return a refresh token for {}. Revoke app access at "
                    + "https://myaccount.google.com/permissions and sign in again.", principal.getName());
            return;
        }

        String googleId = resolveGoogleId(principal);
        UserAccount account = userAccountRepository.findByGoogleId(googleId)
                .orElseGet(() -> {
                    if (principal instanceof OAuth2AuthenticationToken token) {
                        return authUserPersistenceService.persistFromAttributes(token.getPrincipal().getAttributes());
                    }
                    log.warn("Could not resolve user account for googleId {}", googleId);
                    return null;
                });

        if (account == null) {
            return;
        }

        account.setEncryptedRefreshToken(encryptionService.encrypt(client.getRefreshToken().getTokenValue()));
        account.setUpdatedAt(Instant.now());
        userAccountRepository.save(account);
        log.info("Persisted Google refresh token for {}", account.getEmail());
    }

    private String resolveGoogleId(Authentication principal) {
        if (principal instanceof OAuth2AuthenticationToken token) {
            OAuth2User user = token.getPrincipal();
            String sub = AuthUserPersistenceService.asString(user.getAttribute("sub"));
            if (sub != null && !sub.isBlank()) {
                return sub;
            }
            return token.getName();
        }
        return principal.getName();
    }
}
