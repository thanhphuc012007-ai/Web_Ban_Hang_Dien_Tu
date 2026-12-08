package com.electronicstore.controller;

import com.electronicstore.model.LoginForm;
import com.electronicstore.model.RegisterForm;
import com.electronicstore.model.UserSession;
import com.electronicstore.service.AuthService;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

/**
 * Controller quan ly dang ky, dang nhap va dang xuat voi HttpSession.
 */
@Controller
public class AuthController {

    private final AuthService authService;
    private final ProductService productService;
    private final MessageSource messageSource;

    public AuthController(AuthService authService,
                          ProductService productService,
                          MessageSource messageSource) {
        this.authService = authService;
        this.productService = productService;
        this.messageSource = messageSource;
    }

    @GetMapping("/register")
    public String showRegisterPage(HttpServletRequest request, Model model) {
        if (getSessionUser(request) != null) {
            return "redirect:/";
        }
        if (!model.containsAttribute("registerForm")) {
            model.addAttribute("registerForm", new RegisterForm());
        }
        model.addAttribute("categories", productService.getAllCategories());
        model.addAttribute("loggedInUser", null);
        return "register";
    }

    @PostMapping("/register")
    public String processRegister(@Valid @ModelAttribute("registerForm") RegisterForm registerForm,
                                  BindingResult bindingResult,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        authService.validateRegistration(registerForm, bindingResult);

        if (bindingResult.hasErrors()) {
            // Xoa mat khau khi render lai form loi nhung giu nguyen ho ten, email, username
            registerForm.setPassword("");
            registerForm.setConfirmPassword("");
            model.addAttribute("categories", productService.getAllCategories());
            model.addAttribute("loggedInUser", null);
            model.addAttribute("errorMessage", getMessage("validation.summary"));
            return "register";
        }

        try {
            authService.register(registerForm);
        } catch (IllegalArgumentException ex) {
            registerForm.setPassword("");
            registerForm.setConfirmPassword("");
            model.addAttribute("categories", productService.getAllCategories());
            model.addAttribute("loggedInUser", null);
            model.addAttribute("errorMessage", ex.getMessage());
            return "register";
        }

        redirectAttributes.addFlashAttribute("successMessage", getMessage("auth.register.success"));
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String showLoginPage(HttpServletRequest request, Model model) {
        if (getSessionUser(request) != null) {
            return "redirect:/";
        }
        if (!model.containsAttribute("loginForm")) {
            model.addAttribute("loginForm", new LoginForm());
        }
        model.addAttribute("categories", productService.getAllCategories());
        model.addAttribute("loggedInUser", null);
        return "login";
    }

    @PostMapping("/login")
    public String processLogin(@Valid @ModelAttribute("loginForm") LoginForm loginForm,
                               BindingResult bindingResult,
                               HttpServletRequest request,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            loginForm.setPassword("");
            model.addAttribute("categories", productService.getAllCategories());
            model.addAttribute("loggedInUser", null);
            model.addAttribute("errorMessage", getMessage("validation.summary"));
            return "login";
        }

        Optional<UserSession> authenticatedUser = authService.authenticate(
                loginForm.getUsernameOrEmail(),
                loginForm.getPassword()
        );

        if (authenticatedUser.isEmpty()) {
            loginForm.setPassword("");
            model.addAttribute("categories", productService.getAllCategories());
            model.addAttribute("loggedInUser", null);
            model.addAttribute("errorMessage", getMessage("auth.login.failed"));
            return "login";
        }

        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        HttpSession newSession = request.getSession(true);
        UserSession userSession = authenticatedUser.get();
        newSession.setAttribute(HomeController.SESSION_USER_KEY, userSession);

        String welcomeMessage = messageSource.getMessage(
                "auth.login.success",
                new Object[]{userSession.getFullName()},
                LocaleContextHolder.getLocale()
        );
        redirectAttributes.addFlashAttribute("successMessage", welcomeMessage);
        return "redirect:/";
    }

    @PostMapping("/logout")
    public String logoutPost(HttpServletRequest request, RedirectAttributes redirectAttributes) {
        return performLogout(request, redirectAttributes);
    }

    @GetMapping("/logout")
    public String logoutGet(HttpServletRequest request, RedirectAttributes redirectAttributes) {
        return performLogout(request, redirectAttributes);
    }

    private String performLogout(HttpServletRequest request, RedirectAttributes redirectAttributes) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        redirectAttributes.addFlashAttribute("successMessage", getMessage("auth.logout.success"));
        return "redirect:/";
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
