package com.boxpark.app;

import java.util.UUID;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
class LoginController {
    private final ParkingService parking;

    LoginController(ParkingService parking) {
        this.parking = parking;
    }

    @GetMapping("/")
    String root() {
        return "redirect:/panel";
    }

    @GetMapping("/login")
    String login(HttpSession session) {
        if (session.getAttribute("employeeId") != null) {
            return "redirect:/panel";
        }
        if (session.getAttribute("csrf") == null) {
            session.setAttribute("csrf", UUID.randomUUID().toString());
        }
        return "login";
    }

    @PostMapping("/login")
    String authenticate(@RequestParam String username, @RequestParam String password,
                        HttpServletRequest request, Model model) {
        Long employee = parking.authenticate(username.strip(), password).orElse(null);
        if (employee == null) {
            model.addAttribute("error", "El usuario o la contraseña no coinciden.");
            return "login";
        }
        request.changeSessionId();
        HttpSession session = request.getSession();
        session.setAttribute("employeeId", employee);
        session.setAttribute("csrf", UUID.randomUUID().toString());
        return "redirect:/panel";
    }

    @PostMapping("/salir")
    String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
