package com.example.PetParadise.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;

import java.io.IOException;
import java.util.Map;
import java.util.Set;

/**
 * Role and ownership rules. They are matched against the route Spring picked,
 * not the raw URL, so a differently written URL cannot slip past them.
 */
@Component
public class RoleAccessInterceptor implements HandlerInterceptor {

    private static final Set<String> STAFF_ONLY = Set.of(
            "POST /animals/animals",
            "DELETE /animals/{id}",
            "POST /products/products",
            "PUT /products/{id}",
            "DELETE /products/{id}",
            "GET /customers/customers",
            "POST /customers/customers",
            "GET /appointments/appointments",
            "GET /orders",
            "PUT /orders/{id}",
            "PUT /orders/{id}/ship",
            "GET /report/adoptions-by-breed",
            "GET /api/audit");

    /** Routes a customer may use for their own id, mapped to where that id is found. */
    private static final Map<String, String> OWNER_OR_STAFF = Map.of(
            "GET /customers/{id}", "id",
            "PUT /customers/{id}", "id",
            "DELETE /customers/{id}", "id",
            "GET /orders/customer/{customerId}", "customerId",
            "POST /orders", "customerId");

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        if ("STAFF".equals(request.getAttribute("role"))) {
            return true;
        }

        String method = "HEAD".equals(request.getMethod()) ? "GET" : request.getMethod();
        String route = method + " " + request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);

        if (STAFF_ONLY.contains(route)) {
            return deny(response, "Staff role required");
        }

        String idName = OWNER_OR_STAFF.get(route);
        if (idName != null && !isOwnId(request, idName)) {
            return deny(response, "You can only access your own account");
        }
        return true;
    }

    private boolean isOwnId(HttpServletRequest request, String idName) {
        Map<?, ?> pathVariables =
                (Map<?, ?>) request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
        Object requested = pathVariables != null && pathVariables.containsKey(idName)
                ? pathVariables.get(idName)
                : request.getParameter(idName);
        Object own = request.getAttribute("customerId");
        return own != null && own.toString().equals(String.valueOf(requested));
    }

    private boolean deny(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json");
        response.getWriter().write("{\"message\":\"" + message + "\"}");
        return false;
    }
}
