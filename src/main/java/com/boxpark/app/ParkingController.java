package com.boxpark.app;

import java.math.BigDecimal;
import java.util.Map;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
class ParkingController {
    private static final Map<String, String> RATE_IMAGES = Map.of(
            "Moto", "/assets/vehiculos/moto.png",
            "Auto", "/assets/vehiculos/auto.png",
            "Taxi", "/assets/vehiculos/taxi.png",
            "Miniván", "/assets/vehiculos/minivan.png",
            "Camioneta", "/assets/vehiculos/camioneta.png");
    private final ParkingService parking;

    ParkingController(ParkingService parking) {
        this.parking = parking;
    }

    @GetMapping("/panel")
    String dashboard(Model model) {
        model.addAttribute("summary", parking.summary());
        model.addAttribute("spots", parking.spots());
        model.addAttribute("stays", parking.active().stream().limit(5).toList());
        return page(model, "panel", "Panel operativo");
    }

    @GetMapping("/mapa")
    String map(@RequestParam(defaultValue = "") String plaza, Model model) {
        model.addAttribute("spots", parking.spots());
        model.addAttribute("stays", parking.active());
        model.addAttribute("vehicles", parking.availableVehicles());
        model.addAttribute("selectedSpot", plaza);
        return page(model, "mapa", "Mapa y estadías");
    }

    @PostMapping("/mapa/entrada")
    String enter(@RequestParam long vehicle, @RequestParam String spot, HttpSession session, RedirectAttributes flash) {
        return change("/mapa", "Entrada registrada.", flash, () -> parking.enter(vehicle, spot, employee(session)));
    }

    @GetMapping("/vehiculos")
    String vehicles(@RequestParam(defaultValue = "") String q, @RequestParam(defaultValue = "") String marca,
                    @RequestParam(defaultValue = "") String color, @RequestParam(defaultValue = "") String tipo,
                    @RequestParam(defaultValue = "") String estado, @RequestParam(defaultValue = "0") long editar,
                    Model model) {
        model.addAttribute("vehicles", parking.vehicles(q.strip(), marca, color, tipo, estado));
        model.addAttribute("makes", parking.vehicleMakes());
        model.addAttribute("colors", parking.vehicleColors());
        model.addAttribute("selectedMake", marca);
        model.addAttribute("selectedColor", color);
        model.addAttribute("selectedType", tipo);
        model.addAttribute("selectedStatus", estado);
        model.addAttribute("rates", parking.rates());
        model.addAttribute("q", q);
        if (editar != 0) {
            parking.vehicle(editar).ifPresent(row -> model.addAttribute("editing", row));
        }
        return page(model, "vehiculos", "Vehículos");
    }

    @PostMapping("/vehiculos/guardar")
    String saveVehicle(@RequestParam(defaultValue = "0") long id, @RequestParam String plate, @RequestParam String type,
                       @RequestParam String make, @RequestParam String model, @RequestParam String color,
                       @RequestParam(defaultValue = "") String notes, RedirectAttributes flash) {
        try {
            parking.saveVehicle(id, plate, type, make, model, color, notes);
            flash.addFlashAttribute("success", "Vehículo guardado.");
            return "redirect:/vehiculos";
        } catch (IllegalArgumentException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
            return id == 0 ? "redirect:/vehiculos" : "redirect:/vehiculos?editar=" + id;
        }
    }

    @PostMapping("/vehiculos/estado")
    String vehicleState(@RequestParam long id, @RequestParam boolean enabled, RedirectAttributes flash) {
        return change("/vehiculos", "Estado actualizado.", flash, () -> parking.setVehicleEnabled(id, enabled));
    }

    @GetMapping("/tarifario")
    String rates(Model model) {
        model.addAttribute("rates", parking.rates());
        model.addAttribute("rateImages", RATE_IMAGES);
        return page(model, "tarifario", "Tarifario");
    }

    @PostMapping("/tarifario")
    String rate(@RequestParam String type, @RequestParam BigDecimal hourly, RedirectAttributes flash) {
        return change("/tarifario", "Tarifa actualizada.", flash, () -> parking.updateRate(type, hourly));
    }

    @GetMapping("/cobros")
    String payments(@RequestParam(defaultValue = "0") long estadia, Model model) {
        model.addAttribute("selectedStay", estadia);
        model.addAttribute("stays", parking.active());
        model.addAttribute("payments", parking.payments());
        model.addAttribute("methods", ParkingService.METHODS);
        return page(model, "cobros", "Cobros y boletas");
    }

    @PostMapping("/cobros")
    String checkout(@RequestParam long stay, @RequestParam String method,
                    @RequestParam(required = false) BigDecimal tendered, HttpSession session, RedirectAttributes flash) {
        try {
            long receipt = parking.checkout(stay, method, tendered, employee(session));
            flash.addFlashAttribute("success", "Pago registrado y plaza liberada.");
            return "redirect:/boletas/" + receipt;
        } catch (IllegalArgumentException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
            return "redirect:/cobros";
        }
    }

    @GetMapping("/boletas/{id}")
    String receipt(@PathVariable long id, Model model, RedirectAttributes flash) {
        try {
            model.addAttribute("receipt", parking.receipt(id));
            return page(model, "boleta", "Boleta interna");
        } catch (IllegalArgumentException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
            return "redirect:/cobros";
        }
    }

    @GetMapping("/asistencia")
    String attendance(HttpSession session, @RequestAttribute boolean admin, Model model) {
        long employee = employee(session);
        model.addAttribute("onShift", parking.onShift(employee));
        model.addAttribute("shifts", parking.shifts(employee, admin));
        return page(model, "asistencia", "Asistencia");
    }

    @PostMapping("/asistencia")
    String attendance(@RequestParam boolean start, HttpSession session, RedirectAttributes flash) {
        return change("/asistencia", start ? "Entrada de jornada registrada." : "Salida de jornada registrada.",
                flash, () -> parking.shift(employee(session), start));
    }

    @GetMapping("/empleados")
    String employees(Model model) {
        model.addAttribute("employees", parking.employees());
        return page(model, "empleados", "Empleados");
    }

    @PostMapping("/empleados")
    String employee(@RequestParam String username, @RequestParam String name, @RequestParam String password,
                    @RequestParam String role, RedirectAttributes flash) {
        return change("/empleados", "Empleado registrado.", flash,
                () -> parking.createEmployee(username, name, password, role));
    }

    @PostMapping("/empleados/estado")
    String employeeState(@RequestParam long id, @RequestParam boolean enabled, HttpSession session,
                         RedirectAttributes flash) {
        return change("/empleados", "Estado actualizado.", flash,
                () -> parking.setEmployeeEnabled(id, employee(session), enabled));
    }

    @GetMapping("/historial")
    String history(@RequestParam(defaultValue = "") String q, Model model) {
        model.addAttribute("q", q);
        model.addAttribute("stays", parking.history(q.strip()));
        return page(model, "historial", "Historial");
    }

    private static long employee(HttpSession session) {
        return (Long) session.getAttribute("employeeId");
    }

    private static String page(Model model, String section, String title) {
        model.addAttribute("section", section);
        model.addAttribute("title", title);
        return "app";
    }

    private static String change(String destination, String success, RedirectAttributes flash, Runnable operation) {
        try {
            operation.run();
            flash.addFlashAttribute("success", success);
        } catch (IllegalArgumentException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:" + destination;
    }
}
