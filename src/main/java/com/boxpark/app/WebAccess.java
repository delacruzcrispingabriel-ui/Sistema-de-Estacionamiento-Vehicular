package com.boxpark.app;

import java.util.Map;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
class WebAccess implements WebMvcConfigurer {
    private final ParkingService parking;

    WebAccess(ParkingService parking) {
        this.parking = parking;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
                    throws Exception {
                response.setHeader("Cache-Control", "no-store");
                HttpSession session = request.getSession(false);
                if ("POST".equals(request.getMethod()) && (session == null
                        || session.getAttribute("csrf") == null
                        || !session.getAttribute("csrf").equals(request.getParameter("_csrf")))) {
                    response.sendError(403, "La sesión del formulario expiró. Vuelve a abrir la página.");
                    return false;
                }
                String path = request.getServletPath();
                if ("/login".equals(path)) {
                    return true;
                }
                Long id = session == null ? null : (Long) session.getAttribute("employeeId");
                Map<String, Object> employee = id == null ? null : parking.account(id).orElse(null);
                if (employee == null) {
                    if (session != null) {
                        session.invalidate();
                    }
                    response.sendRedirect(request.getContextPath() + "/login");
                    return false;
                }
                boolean admin = "ADMIN".equals(employee.get("role"));
                if (!admin && (path.startsWith("/empleados")
                        || (path.startsWith("/tarifario") && "POST".equals(request.getMethod())))) {
                    response.sendError(403, "Esta acción requiere una cuenta de administración.");
                    return false;
                }
                request.setAttribute("employee", employee);
                request.setAttribute("admin", admin);
                return true;
            }
        }).excludePathPatterns("/assets/**", "/error", "/favicon.ico");
    }
}
