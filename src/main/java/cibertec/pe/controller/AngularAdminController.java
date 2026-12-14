package cibertec.pe.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AngularAdminController {

    @GetMapping({"/admin/angular", "/admin/angular/"})
    public String index() {
        return "forward:/admin/angular/index.html";
    }
}