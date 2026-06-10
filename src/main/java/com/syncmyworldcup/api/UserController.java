package com.syncmyworldcup.api;

import com.syncmyworldcup.auth.CurrentUserService;
import com.syncmyworldcup.model.UserDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class UserController {

    private final CurrentUserService currentUserService;

    public UserController(CurrentUserService currentUserService) {
        this.currentUserService = currentUserService;
    }

    @GetMapping("/me")
    public UserDto me() {
        return currentUserService.findCurrentUser()
                .map(account -> new UserDto(true, account.getEmail(), account.getName(), account.getPictureUrl()))
                .orElseGet(() -> new UserDto(false, null, null, null));
    }
}
