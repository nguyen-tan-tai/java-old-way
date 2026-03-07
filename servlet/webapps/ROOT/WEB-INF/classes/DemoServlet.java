import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Enumeration;

public class DemoServlet extends HttpServlet {

    private String appName;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);

        ServletContext ctx = config.getServletContext();
        appName = ctx.getInitParameter("appName");

        if (appName == null) {
            appName = "DemoServletApp";
        }

        System.out.println("Servlet initialized: " + appName);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        processRequest("GET", req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        processRequest("POST", req, resp);
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        processRequest("PUT", req, resp);
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        processRequest("DELETE", req, resp);
    }

    private void processRequest(String method,
                                HttpServletRequest req,
                                HttpServletResponse resp)
            throws IOException {

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        PrintWriter out = resp.getWriter();

        // Query parameter
        String name = req.getParameter("name");
        if (name == null) name = "guest";

        // Session usage
        HttpSession session = req.getSession();
        Integer count = (Integer) session.getAttribute("count");
        if (count == null) count = 0;
        session.setAttribute("count", ++count);

        // Cookies
        Cookie visit = new Cookie("visitCount", String.valueOf(count));
        visit.setPath("/");
        visit.setMaxAge(3600);
        resp.addCookie(visit);

        // Headers
        String userAgent = req.getHeader("User-Agent");

        // Request body
        StringBuilder body = new StringBuilder();
        BufferedReader reader = req.getReader();
        String line;
        while ((line = reader.readLine()) != null) {
            body.append(line);
        }

        // Header listing
        StringBuilder headers = new StringBuilder();
        Enumeration<String> headerNames = req.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String h = headerNames.nextElement();
            headers.append(h).append(": ").append(req.getHeader(h)).append("\\n");
        }

        // JSON response
        out.println("{");
        out.println("\"method\": \"" + method + "\",");
        out.println("\"name\": \"" + name + "\",");
        out.println("\"sessionCount\": " + count + ",");
        out.println("\"userAgent\": \"" + userAgent + "\",");
        out.println("\"body\": \"" + body + "\",");
        out.println("\"headers\": \"" + headers.toString().replace("\"","'") + "\"");
        out.println("}");
    }

    @Override
    public void destroy() {
        System.out.println("Servlet destroyed");
    }
}