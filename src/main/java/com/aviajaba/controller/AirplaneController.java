package com.aviajaba.controller;

import com.aviajaba.model.Airplane;
import com.aviajaba.service.AirplaneService;
import com.aviajaba.service.ManufacturerService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/airplanes")
public class AirplaneController {

    private final AirplaneService airplaneService;
    private final ManufacturerService manufacturerService;

    public AirplaneController(AirplaneService airplaneService, ManufacturerService manufacturerService) {
        this.airplaneService = airplaneService;
        this.manufacturerService = manufacturerService;
    }

    @GetMapping
    public String listAirplanes(Model model) {
        model.addAttribute("airplanes", airplaneService.findAll());
        return "airplanes";
    }

    @GetMapping("/form")
    public String createForm(Model model) {
        model.addAttribute("airplane", new Airplane());
        model.addAttribute("manufacturers", manufacturerService.findAll());
        return "airplane-form";
    }

    @GetMapping("/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("airplane", airplaneService.findById(id));
        model.addAttribute("manufacturers", manufacturerService.findAll());
        return "airplane-form";
    }

    @PostMapping("/save")
    public String saveAirplane(@Valid @ModelAttribute("airplane") Airplane airplane, BindingResult result, Model model) {
        if (result.hasErrors()) {
            System.err.println("BIND ERRORS: " + result.getAllErrors());
            model.addAttribute("manufacturers", manufacturerService.findAll());
            return "airplane-form";
        }
        if (airplane.getId() == null) {
            airplane.setCurrentFuel(airplane.getMaxFuel());
        }
        airplaneService.save(airplane);
        return "redirect:/airplanes";
    }

    @PostMapping("/{id}/fly")
    public String flyAirplane(@PathVariable Long id, @RequestParam double km) {
        airplaneService.fly(id, km);
        return "redirect:/airplanes";
    }

    @PostMapping("/{id}/refuel")
    public String refuelAirplane(@PathVariable Long id, @RequestParam double amount) {
        airplaneService.refuel(id, amount);
        return "redirect:/airplanes";
    }

    @GetMapping("/{id}/delete")
    public String deleteAirplane(@PathVariable Long id) {
        airplaneService.deleteById(id);
        return "redirect:/airplanes";
    }
}
