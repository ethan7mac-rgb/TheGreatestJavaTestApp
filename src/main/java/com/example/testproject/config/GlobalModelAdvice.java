package com.example.testproject.config;

// This file belongs to the com.example.testproject.config package.

import com.example.testproject.entity.UserAccount;
import com.example.testproject.repository.UserAccountRepository;
import com.example.testproject.security.BrowserSecurity;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Supplies the signed-in account and CSRF token to every Thymeleaf page.
 */
@ControllerAdvice
public class GlobalModelAdvice {

    // Stores user account repository used by this class.
    private final UserAccountRepository userAccountRepository;
    // Stores the shared browser security configuration.
    private final BrowserSecurity browserSecurity;

    public GlobalModelAdvice(
            UserAccountRepository userAccountRepository,
            BrowserSecurity browserSecurity) {
        this.userAccountRepository = userAccountRepository;
        this.browserSecurity = browserSecurity;
    }

    @ModelAttribute("currentUser")
    // Make the current session's account available to every Thymeleaf template.
    // Implement the current user operation.
    public UserAccount currentUser(HttpServletRequest request) {
        // Do not create a session just to render a page for a signed-out visitor.
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }

        // Session IDs are stored as Long values; ignore absent or malformed attributes.
        Object userId = session.getAttribute(BrowserSecurity.SESSION_USER_ID);
        if (!(userId instanceof Long)) {
            return null;
        }
        Long id = (Long) userId;
        // Resolve the ID to current database data; a deleted account yields no signed-in user.
        if (userAccountRepository.findById(id).isPresent()) {
            return userAccountRepository.findById(id).get();
        }
        return null;
    }

    @ModelAttribute("_csrf")
    // Supply the form token under the model key used by the shared Thymeleaf fragments.
    // Implement the csrf token operation.
    public String csrfToken(HttpServletRequest request) {
        return browserSecurity.getOrCreateToken(request);
    }
}
