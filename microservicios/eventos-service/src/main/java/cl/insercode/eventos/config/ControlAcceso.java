package cl.insercode.eventos.config;

import java.util.Set;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class ControlAcceso implements HandlerInterceptor {

    private static final Set<String> TODOS = Set.of("ADMIN", "SUPERVISOR", "OPERADOR", "GUARDIAN");

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String rol = request.getHeader("X-Usuario-Rol");
        if (rol == null || !TODOS.contains(rol.trim().toUpperCase())) {
            responder(response, 401, "Falta el rol del usuario o no es válido");
            return false;
        }
        if (!permitidos(request.getMethod()).contains(rol.trim().toUpperCase())) {
            responder(response, 403, "Tu rol no tiene permiso para esta operación");
            return false;
        }
        return true;
    }

    private Set<String> permitidos(String metodo) {
        return switch (metodo.toUpperCase()) {
            case "GET" -> TODOS;
            case "POST" -> Set.of("ADMIN", "OPERADOR", "GUARDIAN");
            case "PUT" -> Set.of("ADMIN", "SUPERVISOR");
            case "PATCH" -> Set.of("ADMIN", "OPERADOR");
            case "DELETE" -> Set.of("ADMIN");
            default -> Set.of();
        };
    }

    private void responder(HttpServletResponse response, int codigo, String mensaje) throws Exception {
        response.setStatus(codigo);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"status\":" + codigo + ",\"error\":\"" + mensaje + "\"}");
    }
}
