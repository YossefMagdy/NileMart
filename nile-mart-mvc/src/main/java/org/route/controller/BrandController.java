package org.route.controller;

import jakarta.validation.Valid;
import org.route.model.Brand;
import org.route.service.BrandService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Controller
public class BrandController {
    private final BrandService brandService;
    public BrandController(BrandService  brandService) {
        this.brandService = brandService;
    }

    @GetMapping("/brands")
    public String brands(Model model) {
        List<Brand> brands = brandService.getAllBrands();
        model.addAttribute("brands", brands);
        return "brands";
    }
    @GetMapping("/brands/new")
    public String showForm(Model model) {
        model.addAttribute("brand", new Brand());
        return "brandform";
    }
    @PostMapping("/brands")
    public String saveBrand(@ModelAttribute("brand") @Valid Brand brand, BindingResult result) {
        if (!brandService.validate(brand, result)) {
            return "brandform";
        }
        brandService.save(brand);
        return "redirect:/brands";
    }
}
