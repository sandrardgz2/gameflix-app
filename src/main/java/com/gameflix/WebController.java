package com.gameflix;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Serves the Thymeleaf pages and handles their form submissions.
 *
 * @Controller (not @RestController) means the returned String is a template name
 * rather than response text. The JSON API in AuthController and GameController is
 * unchanged; browsers post to /web/* instead because HTML forms send form-encoded
 * data, not JSON.
 */
@Controller
public class WebController {

    private final UserService userService;
    private final GameService gameService;
    private final SubscriptionService subscriptionService;
    private final JwtService jwtService;
    private final long cookieMaxAgeSeconds;

    public WebController(UserService userService,
                         GameService gameService,
                         SubscriptionService subscriptionService,
                         JwtService jwtService,
                         org.springframework.core.env.Environment env) {
        this.userService = userService;
        this.gameService = gameService;
        this.subscriptionService = subscriptionService;
        this.jwtService = jwtService;
        this.cookieMaxAgeSeconds =
                Long.parseLong(env.getProperty("jwt.expiration-ms", "3600000")) / 1000;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    /**
     * Verifies the credentials, then stores the JWT in an HttpOnly cookie so the
     * browser sends it automatically on every following page request.
     */
    @PostMapping("/web/login")
    public String doLogin(@RequestParam String username,
                          @RequestParam String password,
                          HttpServletResponse response) {

        return userService.authenticate(username, password)
                .map(user -> {
                    Cookie cookie = new Cookie(JwtAuthenticationFilter.COOKIE_NAME,
                            jwtService.generateToken(user));
                    // HttpOnly keeps JavaScript from reading the token, which limits
                    // the damage of a cross-site scripting bug.
                    cookie.setHttpOnly(true);
                    cookie.setPath("/");
                    cookie.setMaxAge((int) cookieMaxAgeSeconds);
                    response.addCookie(cookie);
                    return "redirect:/catalog";
                })
                .orElse("redirect:/login?error");
    }

    @PostMapping("/web/register")
    public String doRegister(@RequestParam String username,
                             @RequestParam String password) {
        if (username.isBlank() || password.isBlank()) {
            return "redirect:/register?error";
        }
        if (!userService.register(username, password)) {
            return "redirect:/register?taken";
        }
        return "redirect:/login?registered";
    }

    /** Replacing the cookie with an expired one removes it from the browser. */
    @PostMapping("/web/logout")
    public String doLogout(HttpServletResponse response) {
        Cookie cookie = new Cookie(JwtAuthenticationFilter.COOKIE_NAME, "");
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
        return "redirect:/login?loggedOut";
    }

    /**
     * The catalog page. Requires a valid token; SecurityConfig redirects here to
     * /login when the cookie is missing or expired.
     */
    @GetMapping("/catalog")
    public String catalog(@RequestParam(required = false) String search,
                          Authentication authentication,
                          Model model) {

        model.addAttribute("games", gameService.findAll(search, null));
        model.addAttribute("search", search);
        model.addAttribute("username", authentication.getName());
        model.addAttribute("isAdmin", authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
        return "games";
    }

    /** The signed-in user's own subscription page. */
    @GetMapping("/subscriptions")
    public String subscriptions(Authentication authentication, Model model) {
        model.addAttribute("username", authentication.getName());
        model.addAttribute("subscription",
                subscriptionService.findForUser(authentication.getName()).orElse(null));
        model.addAttribute("plans", Plan.values());
        model.addAttribute("isAdmin", authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
        return "subscriptions";
    }

    @PostMapping("/web/subscriptions")
    public String subscribe(@RequestParam Plan plan, Authentication authentication) {
        subscriptionService.subscribe(authentication.getName(), plan);
        return "redirect:/subscriptions?subscribed";
    }

    @PostMapping("/web/subscriptions/cancel")
    public String cancelSubscription(Authentication authentication) {
        subscriptionService.cancel(authentication.getName());
        return "redirect:/subscriptions?cancelled";
    }

    /** The signed-in user's own account details. */
    @GetMapping("/account")
    public String account(Authentication authentication, Model model) {
        String username = authentication.getName();
        model.addAttribute("username", username);
        model.addAttribute("subscription", subscriptionService.findForUser(username).orElse(null));
        model.addAttribute("minLength", UserService.MIN_PASSWORD_LENGTH);
        model.addAttribute("isAdmin", authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
        return "account";
    }

    /**
     * Changes the signed-in user's password.
     *
     * The username comes from the token, never the form, so a user can only ever
     * change their own password. The confirmation field is checked here because it
     * is a form concern; the current-password check lives in UserService.
     */
    @PostMapping("/web/account/password")
    public String changePassword(@RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 Authentication authentication) {

        if (!newPassword.equals(confirmPassword)) {
            return "redirect:/account?mismatch";
        }
        if (newPassword.length() < UserService.MIN_PASSWORD_LENGTH) {
            return "redirect:/account?tooShort";
        }
        if (!userService.changePassword(authentication.getName(), currentPassword, newPassword)) {
            return "redirect:/account?wrong";
        }
        return "redirect:/account?changed";
    }
}
