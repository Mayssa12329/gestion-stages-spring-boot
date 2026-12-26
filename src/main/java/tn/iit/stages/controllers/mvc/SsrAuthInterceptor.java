package tn.iit.stages.controllers.mvc;

import io.jsonwebtoken.Claims;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import tn.iit.stages.securite.JwtService;

@Component
public class SsrAuthInterceptor implements HandlerInterceptor {

    private final JwtService jwtService;

    public SsrAuthInterceptor(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String token = lireCookieJwt(request);
        if (token == null) {
            response.sendRedirect("/login");
            return false;
        }
        try {
            Claims claims = jwtService.verifierEtLire(token);
            String role = claims.get("role", String.class);
            String uri = request.getRequestURI();

            if (uri.startsWith("/admin") && !"ADMIN".equalsIgnoreCase(role) && !"Administrateur".equalsIgnoreCase(role)) {
                response.sendRedirect("/login");
                return false;
            }
            if (uri.startsWith("/enseignant") && !"ENSEIGNANT".equalsIgnoreCase(role)) {
                response.sendRedirect("/login");
                return false;
            }
            if (uri.startsWith("/etudiant") && !"ETUDIANT".equalsIgnoreCase(role)) {
                response.sendRedirect("/login");
                return false;
            }
            request.setAttribute("userEmail", claims.getSubject());
            return true;
        } catch (Exception e) {
            response.sendRedirect("/login");
            return false;
        }
    }

    private String lireCookieJwt(HttpServletRequest request) {
        if (request.getCookies() == null) return null;
        for (Cookie cookie : request.getCookies()) {
            if ("JWT_TOKEN".equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }
}