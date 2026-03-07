import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import jakarta.servlet.ServletException;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

public class MinyDispatcherServlet extends HttpServlet {

    private Map<String, Method> routes = new HashMap<>();
    private Object controller = new MyController();

    @Override
    public void init() {
        System.out.println("Initializing MinyDispatcherServlet...");
        for (Method m : controller.getClass().getDeclaredMethods()) {
            if (m.isAnnotationPresent(Route.class)) {
                Route r = m.getAnnotation(Route.class);
                String key = r.method().toUpperCase() + " " + normalizePath(r.value());
                routes.put(key, m);
                System.out.println("Mapped: " + key + " -> " + m.getName());
            }
        }
    }

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String uri = req.getRequestURI();
        String contextPath = req.getContextPath();
        String path = uri.startsWith(contextPath) ? uri.substring(contextPath.length()) : uri;
        if (path.isEmpty()) {
            path = "/";
        }
        if (path.length() > 1 && path.endsWith("/")) {
            path = path.substring(0, path.length() - 1);
        }

        String methodName = req.getMethod().toUpperCase();
        String key = methodName + " " + normalizePath(path);

        System.out.println("Received request: " + methodName + " " + path);
        System.out.println("Available routes: " + routes.keySet());

        Method method = routes.get(key);

        if (method == null) {
            // If exact method+path not found, check if path exists for other methods -> 405
            boolean pathExists = false;
            for (String k : routes.keySet()) {
                if (k.endsWith(" " + normalizePath(path)) || k.endsWith(" " + path)) {
                    pathExists = true;
                    break;
                }
            }
            if (pathExists) {
                res.sendError(405, "Method Not Allowed");
            } else {
                res.sendError(404);
            }
            return;
        }

        try {
            // Support handlers that accept (HttpServletRequest, HttpServletResponse)
            Class<?>[] params = method.getParameterTypes();
            method.setAccessible(true);
            if (params.length == 2 && params[0].isAssignableFrom(HttpServletRequest.class) && params[1].isAssignableFrom(HttpServletResponse.class)) {
                method.invoke(controller, req, res);
            } else if (params.length == 0) {
                method.invoke(controller);
            } else {
                // Unsupported signature
                res.sendError(500, "Handler method has unsupported signature");
            }
        } catch (Exception e) {
            // Log root cause and return 500
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            System.err.println("Handler invocation failed: " + cause);
            cause.printStackTrace(System.err);
            res.sendError(500, "Internal Server Error: " + cause.getMessage());
        }
    }

    private String normalizePath(String p) {
        if (p == null || p.isEmpty()) {
            return "/";
        }
        if (!p.startsWith("/")) {
            p = "/" + p;
        }
        if (p.length() > 1 && p.endsWith("/")) {
            p = p.substring(0, p.length() - 1);
        }
        return p;
    }
}
