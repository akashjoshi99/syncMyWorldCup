package com.syncmyworldcup.auth;

import com.syncmyworldcup.model.UserAccount;
import com.syncmyworldcup.repository.UserAccountRepository;
import java.time.Instant;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class AuthUserPersistenceService {

    private final UserAccountRepository userAccountRepository;

    public AuthUserPersistenceService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    public UserAccount persistFromAttributes(Map<String, Object> attributes) {
        String googleId = asString(attributes.get("sub"));
        String email = asString(attributes.get("email"));
        String name = asString(attributes.get("name"));
        if (name == null || name.isBlank()) {
            name = email;
        }
        String picture = asString(attributes.get("picture"));

        UserAccount account = userAccountRepository.findByGoogleId(googleId)
                .orElseGet(UserAccount::new);
        account.setGoogleId(googleId);
        account.setEmail(email);
        account.setName(name);
        account.setPictureUrl(picture);
        if (account.getCreatedAt() == null) {
            account.setCreatedAt(Instant.now());
        }
        account.setUpdatedAt(Instant.now());
        return userAccountRepository.save(account);
    }

    static String asString(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof String text) {
            return text;
        }
        if (value instanceof CharSequence sequence) {
            return sequence.toString();
        }
        return String.valueOf(value);
    }
}
