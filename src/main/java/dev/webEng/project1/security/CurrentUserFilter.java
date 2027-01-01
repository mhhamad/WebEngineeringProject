package dev.webEng.project1.security;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.filter.OncePerRequestFilter;

import dev.webEng.project1.Models.User;
import dev.webEng.project1.Repositories.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

/**
 * The session keeps the user as they were at sign-in. This filter reloads them on every request, so
 * - a blocked or deleted user is signed out immediately
 * - a new name or role is used immediately
 * It is added to the security chain in SecurityConfig (not a @Component, or it would run twice).
 */
@RequiredArgsConstructor
public class CurrentUserFilter extends OncePerRequestFilter {

    private final UserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof WebUserDetails principal) {
            User user = userRepository.findById(principal.getUser().getId()).orElse(null);
            if (user == null || user.isBlocked()) {
                new SecurityContextLogoutHandler().logout(request, response, authentication); // the request goes on as an anonymous one
            } else {
                refresh(new WebUserDetails(user));
            }
        }
        chain.doFilter(request, response);
    }

    /** The stylesheet is public, so it does not need the user. */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return request.getServletPath().startsWith("/css/");
    }

    private void refresh(WebUserDetails details) {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                details, null, details.getAuthorities()));
        SecurityContextHolder.setContext(context);
    }
}
