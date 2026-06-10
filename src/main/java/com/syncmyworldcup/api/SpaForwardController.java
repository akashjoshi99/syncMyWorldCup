package com.syncmyworldcup.api;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaForwardController {

    @GetMapping(value = {"/app", "/app/**"})
    public String forwardApp() {
        return "forward:/index.html";
    }
}
