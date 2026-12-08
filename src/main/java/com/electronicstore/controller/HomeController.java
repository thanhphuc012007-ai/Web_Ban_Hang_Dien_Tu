package com.electronicstore.controller;

import com.electronicstore.model.Product;
import com.electronicstore.model.UserSession;
import com.electronicstore.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Controller xu ly trang chu va tim kiem/loc san pham.
 */
@Controller
public class HomeController {

    public static final String SESSION_USER_KEY = "loggedInUser";

    private final ProductService productService;

    public HomeController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping({"/", "/home", "/home/index"})
    public String home(@RequestParam(name = "category", required = false) String category,
                       @RequestParam(name = "keyword", required = false) String keyword,
                       HttpServletRequest request,
                       Model model) {
        List<Product> products = productService.searchProducts(category, keyword);

        model.addAttribute("categories", productService.getAllCategories());
        model.addAttribute("products", products);
        model.addAttribute("selectedCategory", category != null ? category.trim() : "");
        model.addAttribute("keyword", keyword != null ? keyword.trim() : "");
        model.addAttribute("totalProducts", products.size());
        model.addAttribute("loggedInUser", getSessionUser(request));
        return "index";
    }

    private UserSession getSessionUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object attr = session.getAttribute(SESSION_USER_KEY);
        return attr instanceof UserSession userSession ? userSession : null;
    }
}
