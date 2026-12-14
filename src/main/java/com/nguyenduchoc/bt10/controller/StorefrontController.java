package com.nguyenduchoc.bt10.controller;

import com.nguyenduchoc.bt10.catalog.ShopCatalog;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
class StorefrontController {
    private final ShopCatalog catalog;

    StorefrontController(ShopCatalog catalog) { this.catalog = catalog; }

    @GetMapping({"/", "/home"})
    String home(Model model) {
        model.addAttribute("featuredProducts", catalog.featured());
        return "storefront/home";
    }

    @GetMapping({"/catalog", "/products"})
    String catalog(@RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "") String category, Model model) {
        model.addAttribute("items", catalog.search(q, category));
        model.addAttribute("categories", catalog.categories());
        model.addAttribute("selectedCategory", category);
        model.addAttribute("q", q);
        return "storefront/catalog";
    }

    @GetMapping({"/catalog/detail", "/products/detail"})
    String detail(@RequestParam int id, Model model) {
        model.addAttribute("product", catalog.find(id));
        return "storefront/catalog-detail";
    }
}
