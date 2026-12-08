package com.electronicstore.controller;

import com.electronicstore.model.Product;
import com.electronicstore.model.ProductForm;
import com.electronicstore.model.UserSession;
import com.electronicstore.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Arrays;
import java.util.List;

/**
 * Controller quan tri san pham - pham vi Y4 (Create) va danh sach Read/Search/Filter.
 */
@Controller
@RequestMapping("/admin/products")
public class AdminProductController {

    private final ProductService productService;
    private final MessageSource messageSource;

    public AdminProductController(ProductService productService, MessageSource messageSource) {
        this.productService = productService;
        this.messageSource = messageSource;
    }

    @GetMapping
    public String list(@RequestParam(name = "category", required = false) String category,
                       @RequestParam(name = "keyword", required = false) String keyword,
                       HttpServletRequest request,
                       Model model) {
        List<Product> products = productService.searchProducts(category, keyword);

        model.addAttribute("products", products);
        model.addAttribute("categories", productService.getAllCategories());
        model.addAttribute("selectedCategory", category != null ? category.trim() : "");
        model.addAttribute("keyword", keyword != null ? keyword.trim() : "");
        model.addAttribute("totalProducts", products.size());
        model.addAttribute("loggedInUser", getSessionUser(request));
        return "admin/product-list";
    }

    @GetMapping("/create")
    public String showCreateForm(HttpServletRequest request, Model model) {
        if (!model.containsAttribute("productForm")) {
            model.addAttribute("productForm", new ProductForm());
        }
        model.addAttribute("categories", productService.getAllCategories());
        model.addAttribute("loggedInUser", getSessionUser(request));
        return "admin/product-form";
    }

    @PostMapping("/create")
    public String processCreate(@Valid @ModelAttribute("productForm") ProductForm productForm,
                                BindingResult bindingResult,
                                HttpServletRequest request,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", productService.getAllCategories());
            model.addAttribute("loggedInUser", getSessionUser(request));
            model.addAttribute("errorMessage", getMessage("validation.summary"));
            return "admin/product-form";
        }

        Product product = new Product();
        product.setName(productForm.getName().trim());
        product.setCategory(productForm.getCategory().trim());
        product.setBrand(productForm.getBrand().trim());
        product.setPrice(productForm.getPrice());
        product.setOriginalPrice(productForm.getOriginalPrice());
        product.setImageUrl(productForm.getImageUrl() != null ? productForm.getImageUrl().trim() : "");
        product.setShortDescription(productForm.getShortDescription().trim());
        product.setDescription(productForm.getDescription().trim());
        product.setSpecs(parseSpecs(productForm.getSpecsText()));
        product.setFeatured(productForm.isFeatured());
        product.setInStock(productForm.isInStock());

        productService.create(product);

        redirectAttributes.addFlashAttribute("successMessage", getMessage("admin.product.create.success"));
        return "redirect:/admin/products";
    }

    private List<String> parseSpecs(String specsText) {
        if (specsText == null || specsText.isBlank()) {
            return List.of();
        }
        return Arrays.stream(specsText.split("\\R"))
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .toList();
    }

    private UserSession getSessionUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object attr = session.getAttribute(HomeController.SESSION_USER_KEY);
        return attr instanceof UserSession userSession ? userSession : null;
    }

    private String getMessage(String code) {
        return messageSource.getMessage(code, null, code, LocaleContextHolder.getLocale());
    }
}
