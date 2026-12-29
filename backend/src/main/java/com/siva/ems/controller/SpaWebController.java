package com.siva.ems.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaWebController {

    @GetMapping(value = {"/login", "/register", "/dashboard", "/employees", "/departments"})
    public String forwardSpaRoutes() {
        return "forward:/index.html";
    }
}
