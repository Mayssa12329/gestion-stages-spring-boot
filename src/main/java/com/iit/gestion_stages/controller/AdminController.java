package com.iit.gestion_stages.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @GetMapping({"", "/", "/dashboard"})
    public String dashboard() {
        return "admin/dashboard";
    }

    @GetMapping("/etudiants")
    public String etudiants() {
        return "admin/etudiants";
    }

    @GetMapping("/enseignants")
    public String enseignants() {
        return "admin/enseignants";
    }

    @GetMapping("/entreprises")
    public String entreprises() {
        return "admin/entreprises";
    }

    @GetMapping("/stages")
    public String stages() {
        return "admin/stages";
    }

    @GetMapping("/statistiques")
    public String statistiques() {
        return "admin/statistiques";
    }

    @GetMapping("/affectations/nouvelle")
    public String nouvelleAffectation() {
        return "admin/affectation-form";
    }
}