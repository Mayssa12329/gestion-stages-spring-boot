package com.iit.gestion_stages.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/etudiant")
public class EtudiantController {

    @GetMapping({"", "/", "/dashboard"})
    public String dashboard() {
        return "etudiant/dashboard";
    }

    @GetMapping("/stage")
    public String stage() {
        return "etudiant/stage";
    }

    @GetMapping("/avancement")
    public String avancement() {
        return "etudiant/avancement";
    }

    @GetMapping("/livrables")
    public String livrables() {
        return "etudiant/livrables";
    }

    @GetMapping("/observations")
    public String observations() {
        return "etudiant/observations";
    }
}