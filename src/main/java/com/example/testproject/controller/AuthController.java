package com.example.testproject.controller;

// This file belongs to the com.example.testproject.controller package.

import com.example.testproject.entity.UserAccount;
import com.example.testproject.form.LoginForm;
import com.example.testproject.form.RegistrationForm;
import com.example.testproject.security.CsrfTokenService;
import com.example.testproject.security.SessionAuthInterceptor;
import com.example.testproject.service.AccountService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Objects;

/**
 * Browser registration/login uses session cookies; API clients use JWTs instead.
 */
@Controller
public class AuthController {

    // Stores account service used by this class.
    private final AccountService accountService;

    public AuthController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/login")
    // Process a login form submission.
    public String loginPage(Model model) {
        model.addAttribute("loginForm", new LoginForm());
        return "auth/login";
    }

    @PostMapping("/login")
    // Process a login form submission.
    public String login(
            @Valid @ModelAttribute("loginForm") LoginForm form,
            BindingResult bindingResult,
            HttpServletRequest request,
            Model model) {
        if (bindingResult.hasErrors()) {
            return "auth/login";
        }

        var account = accountService.authenticate(form.getUsername(), form.getPassword());
        if (account.isEmpty()) {
            // The same message is used for unknown accounts, incorrect passwords,
            // and temporarily locked accounts to avoid leaking account status.
            model.addAttribute("loginError", "Login failed. Check your details or try again later.");
            return "auth/login";
        }

        startFreshSession(request, account.get());
        return "redirect:/tickets";
    }

    @GetMapping("/register")
    // Implement the registration page operation.
    public String registrationPage(Model model) {
        model.addAttribute("registrationForm", new RegistrationForm());
        return "auth/register";
    }

    @PostMapping("/register")
    // Create a new user account.
    public String register(
            @Valid @ModelAttribute("registrationForm") RegistrationForm form,
            BindingResult bindingResult,
            HttpServletRequest request,
            Model model) {
        // Check password confirmation only after field validation has ensured
        // both values exist; invalid blank submissions must remain form errors.
        if (!bindingResult.hasErrors()
                && !Objects.equals(form.getPassword(), form.getPasswordConfirmation())) {
            bindingResult.rejectValue("passwordConfirmation", "password.mismatch",
                    "The passwords do not match.");
        }
        if (bindingResult.hasErrors()) {
            return "auth/register";
        }

        try {
            UserAccount account = accountService.register(
                    form.getUsername(), form.getEmail(), form.getPassword());
            startFreshSession(request, account);
            return "redirect:/tickets";
        } catch (IllegalArgumentException exception) {
            // A concurrent registration can win after the availability check, so
            // handle the database's unique-key result as a normal form error too.
            bindingResult.rejectValue("username", "account.exists", exception.getMessage());
            return "auth/register";
        } catch (DataIntegrityViolationException exception) {
            bindingResult.reject("account.exists", "That username or email is already registered.");
            return "auth/register";
        }
    }

    @PostMapping("/logout")
    // End the current user session.
    public String logout(HttpServletRequest request, RedirectAttributes redirectAttributes) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        redirectAttributes.addFlashAttribute("notice", "You have been signed out.");
        return "redirect:/";
    }

    // Implement the start fresh session operation.
    private void startFreshSession(HttpServletRequest request, UserAccount account) {
        // Replacing the session ID after authentication prevents session fixation.
        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        HttpSession newSession = request.getSession(true);
        newSession.setAttribute(SessionAuthInterceptor.SESSION_USER_ID, account.getId());
        newSession.setAttribute(CsrfTokenService.SESSION_ATTRIBUTE,
                java.util.UUID.randomUUID().toString());
    }
}
