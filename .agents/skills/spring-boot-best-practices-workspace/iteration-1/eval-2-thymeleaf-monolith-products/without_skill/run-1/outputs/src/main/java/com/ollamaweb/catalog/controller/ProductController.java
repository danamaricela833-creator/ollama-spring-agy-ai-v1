package com.ollamaweb.catalog.controller;

import com.ollamaweb.catalog.dto.ProductRequestDto;
import com.ollamaweb.catalog.dto.ProductResponseDto;
import com.ollamaweb.catalog.exception.ProductNotFoundException;
import com.ollamaweb.catalog.mapper.ProductMapper;
import com.ollamaweb.catalog.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping
public class ProductController {

    private final ProductService productService;
    private final ProductMapper productMapper;

    public ProductController(ProductService productService, ProductMapper productMapper) {
        this.productService = productService;
        this.productMapper = productMapper;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/products";
    }

    @GetMapping("/products")
    public String listProducts(@RequestParam(name = "q", required = false) String query, Model model) {
        List<ProductResponseDto> products = productService.findAll(query);
        int totalStock = products.stream()
                .mapToInt(p -> p.stock() != null ? p.stock() : 0)
                .sum();

        model.addAttribute("products", products);
        model.addAttribute("query", query == null ? "" : query);
        model.addAttribute("totalProducts", products.size());
        model.addAttribute("totalStock", totalStock);
        model.addAttribute("activeNav", "catalog");
        return "products/list";
    }

    @GetMapping("/products/{id}")
    public String viewProduct(@PathVariable Long id, Model model) {
        ProductResponseDto product = productService.findById(id);
        model.addAttribute("product", product);
        model.addAttribute("activeNav", "catalog");
        return "products/detail";
    }

    @GetMapping("/products/new")
    public String showCreateForm(Model model) {
        model.addAttribute("productForm", new ProductRequestDto());
        model.addAttribute("isEdit", false);
        model.addAttribute("formAction", "/products");
        model.addAttribute("pageHeading", "Nuevo producto");
        model.addAttribute("activeNav", "new");
        return "products/form";
    }

    @PostMapping("/products")
    public String createProduct(
            @Valid @ModelAttribute("productForm") ProductRequestDto productForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", false);
            model.addAttribute("formAction", "/products");
            model.addAttribute("pageHeading", "Nuevo producto");
            model.addAttribute("activeNav", "new");
            return "products/form";
        }

        ProductResponseDto created = productService.create(productForm);
        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Producto \"" + created.name() + "\" creado correctamente."
        );
        return "redirect:/products";
    }

    @GetMapping("/products/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        ProductResponseDto existing = productService.findById(id);
        model.addAttribute("productForm", productMapper.toRequestDto(existing));
        model.addAttribute("productId", id);
        model.addAttribute("isEdit", true);
        model.addAttribute("formAction", "/products/" + id);
        model.addAttribute("pageHeading", "Editar producto");
        model.addAttribute("activeNav", "catalog");
        return "products/form";
    }

    @PostMapping("/products/{id}")
    public String updateProduct(
            @PathVariable Long id,
            @Valid @ModelAttribute("productForm") ProductRequestDto productForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("productId", id);
            model.addAttribute("isEdit", true);
            model.addAttribute("formAction", "/products/" + id);
            model.addAttribute("pageHeading", "Editar producto");
            model.addAttribute("activeNav", "catalog");
            return "products/form";
        }

        ProductResponseDto updated = productService.update(id, productForm);
        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Producto \"" + updated.name() + "\" actualizado correctamente."
        );
        return "redirect:/products/" + id;
    }

    @PostMapping("/products/{id}/delete")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        productService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Producto eliminado correctamente.");
        return "redirect:/products";
    }

    @ExceptionHandler(ProductNotFoundException.class)
    public String handleProductNotFound(ProductNotFoundException ex, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        return "redirect:/products";
    }
}
