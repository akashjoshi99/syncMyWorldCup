package com.syncmyworldcup.auth;

import com.syncmyworldcup.model.UserAccount;
import java.util.Collection;
import java.util.Map;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.user.OAuth2User;

public class AppUserPrincipal implements OAuth2User {

    private final UserAccount account;
    private final Map<String, Object> attributes;

    public AppUserPrincipal(UserAccount account, Map<String, Object> attributes) {
        this.account = account;
        this.attributes = attributes;
    }

    public UserAccount getAccount() {
        return account;
    }

    @Override
    public Map<String, Object> getAttributes() {
        return attributes;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return java.util.List.of(new SimpleGrantedAuthority("ROLE_USER"));
    }

    @Override
    public String getName() {
        return account.getGoogleId();
    }
}
