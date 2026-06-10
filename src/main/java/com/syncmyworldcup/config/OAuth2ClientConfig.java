package com.syncmyworldcup.config;

import com.syncmyworldcup.auth.AuthUserPersistenceService;
import com.syncmyworldcup.auth.PersistingOAuth2AuthorizedClientService;
import com.syncmyworldcup.calendar.TokenEncryptionService;
import com.syncmyworldcup.repository.UserAccountRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;

@Configuration
public class OAuth2ClientConfig {

    @Bean
    @Primary
    OAuth2AuthorizedClientService authorizedClientService(
            ClientRegistrationRepository clientRegistrationRepository,
            UserAccountRepository userAccountRepository,
            AuthUserPersistenceService authUserPersistenceService,
            TokenEncryptionService encryptionService) {
        return new PersistingOAuth2AuthorizedClientService(
                clientRegistrationRepository,
                userAccountRepository,
                authUserPersistenceService,
                encryptionService);
    }
}
