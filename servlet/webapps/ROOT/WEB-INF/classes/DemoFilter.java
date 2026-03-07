import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class DemoFilter implements Filter {

    private ServletContext context;

    @Override
    public void init(FilterConfig config) throws ServletException {
        context = config.getServletContext();
        context.log("DemoFilter initialized");
    }

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain)
            throws IOException, ServletException {

        long start = System.currentTimeMillis();

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        // Read request info
        String method = req.getMethod();
        String uri = req.getRequestURI();
        String ip = req.getRemoteAddr();
        String userAgent = req.getHeader("User-Agent");

        context.log("Incoming request: "
                + method + " "
                + uri
                + " from " + ip
                + " UA=" + userAgent);

        // Modify response header
        resp.setHeader("X-Demo-Filter", "active");

        // Continue chain
        chain.doFilter(request, response);

        // After servlet executed
        long time = System.currentTimeMillis() - start;

        context.log("Request processed in " + time + " ms");
    }

    @Override
    public void destroy() {
        context.log("DemoFilter destroyed");
    }
}