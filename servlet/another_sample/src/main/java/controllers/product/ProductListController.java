package controllers.product;

import controllers.BaseController;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import models.Product;

@WebServlet(description = "ProductList", urlPatterns = {"/products"})
public class ProductListController extends BaseController {

    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Product p1 = new Product();
        p1.setCode("S01");
        p1.setName("SHIRT");
        p1.setDesc("Lorem Ipsum is simply dummy text of the printing and typesetting industry.");
        p1.setStock(20000);

        Product p2 = new Product();
        p2.setCode("P02");
        p2.setName("PANT");
        p2.setDesc("Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book");
        p2.setStock(40000);

        Product p3 = new Product();
        p3.setCode("H01");
        p3.setName("HAT");
        p3.setDesc("It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged");
        p3.setStock(1000);

        Product p4 = new Product();
        p4.setCode("S01");
        p4.setName("SOCK");
        p4.setDesc("Contrary to popular belief, Lorem Ipsum is not simply random text");
        p4.setStock(100);

        request.setAttribute("products", Arrays.asList(p1, p2, p3, p4));
        this.render(request, response, "product/productList.jsp");
    }
}
