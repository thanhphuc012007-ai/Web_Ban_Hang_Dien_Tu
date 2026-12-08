package com.electronicstore.controller;

import com.electronicstore.model.Product;
import com.electronicstore.model.UserSession;
import com.electronicstore.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

/**
 * Controller xu ly trang chi tiet san pham dien tu.
 */
@Controller
public class ProductController {

    private final ProductService productService;
    private final MessageSource messageSource;

    public ProductController(ProductService productService, MessageSource messageSource) {
        this.productService = productService;
        this.messageSource = messageSource;
    }

    @GetMapping({"/products/{id}", "/product/{id}"})
    public String detail(@PathVariable("id") Long id,
                         HttpServletRequest request,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        Optional<Product> productOpt = productService.findById(id);
        if (productOpt.isEmpty()) {
            String msg = messageSource.getMessage(
                    "product.notfound", null, LocaleContextHolder.getLocale());
            redirectAttributes.addFlashAttribute("errorMessage", msg);
            return "redirect:/";
        }

        Product product = productOpt.get();
        model.addAttribute("product", product);
        model.addAttribute("relatedProducts", productService.findRelatedProducts(product, 4));
        model.addAttribute("categories", productService.getAllCategories());
        model.addAttribute("loggedInUser", getSessionUser(request));
        return "product-detail";
    }

    private UserSession getSessionUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object attr = session.getAttribute(HomeController.SESSION_USER_KEY);
        return attr instanceof UserSession userSession ? userSession : null;
    }
}
