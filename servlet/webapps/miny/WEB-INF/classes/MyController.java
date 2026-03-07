import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public class MyController {

    @Route("/hello")
    public void hello(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.getWriter().println("Hello World");
    }

    // Example: POST handler for same path
    @Route(value = "/hello", method = "POST")
    public void helloPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.getWriter().println("Hello POST");
    }

    // Example: no-arg handler for root
    @Route("/")
    public void index(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.getWriter().println("Welcome to Miny");
    }
}