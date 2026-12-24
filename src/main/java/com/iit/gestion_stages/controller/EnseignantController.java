package com.iit.gestion_stages.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/enseignant")
public class EnseignantController {

    @GetMapping({"", "/", "/dashboard"})
    public String dashboard() {
        return "enseignant/dashboard";
    }

    @GetMapping("/etudiants")
    public String etudiants() {
        return "enseignant/etudiants";
    }

    @GetMapping("/reunions")
    public String reunions() {
        return "enseignant/reunions";
    }

    @GetMapping("/observations")
    public String observations() {
        return "enseignant/observations";
    }

    @GetMapping("/validations")
    public String validations() {
        return "enseignant/validations";
    }
}