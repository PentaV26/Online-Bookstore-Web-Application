package Controllers;

import DAO.ProductDAO;
import Models.Cart;
import Models.Item;
import Models.Product;
import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet(name = "CartServlet", urlPatterns = {"/cart"})
public class CartServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        
        // NẾU CÓ HÀNH ĐỘNG (Thêm/Sửa/Xóa): Đẩy ngay sang hàm doPost xử lý tính toán dữ liệu
        if (action != null && !action.isEmpty()) {
            doPost(request, response);
        } else {
            // NẾU CHỈ LÀ XEM GIỎ HÀNG THÔNG THƯỜNG: Chuyển tiếp ra trang giao diện sạch
            request.getRequestDispatcher("cart.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Cart cart = (Cart) session.getAttribute("cart");
        if (cart == null) {
            cart = new Cart();
        }

        String action = request.getParameter("action");
        
        try {
            if (request.getParameter("id") != null) {
                int productId = Integer.parseInt(request.getParameter("id"));

                if (action != null && action.equals("add")) {
                    int quantity = 1;
                    try {
                        if (request.getParameter("quantity") != null) {
                            quantity = Integer.parseInt(request.getParameter("quantity"));
                        }
                    } catch (NumberFormatException e) {
                        // Giữ nguyên quantity = 1 nếu lỗi
                    }

                    ProductDAO pdao = new ProductDAO(); 
                    Product p = pdao.getProductById(productId); 

                    if (p != null) {
                        Item item = new Item(p, quantity, p.getPrice());
                        cart.addItem(item);
                        
                        // Gài thông báo thành công vào session để hiển thị ở trang chủ
                        session.setAttribute("cartSuccessMessage", "🎉 Bạn đã thêm sản phẩm '" + p.getName() + "' vào giỏ hàng thành công!");
                    }
                    
                } else if (action != null && action.equals("update")) {
                    try {
                        int quantity = Integer.parseInt(request.getParameter("quantity"));
                        cart.updateQuantity(productId, quantity);
                    } catch (NumberFormatException e) {
                        // Xử lý lỗi số lượng không hợp lệ
                    }
                    
                } else if (action != null && action.equals("delete")) {
                    cart.removeItem(productId);
                }
            }
        } catch (NumberFormatException e) {
            // Xử lý lỗi format ID sản phẩm
        }

        session.setAttribute("cart", cart);
        
        // CHỐT HẠ: Thay vì nhảy luôn sang trang cart, đá ngược lại trang cũ (hoặc trang chủ) để khách mua tiếp
        String referer = request.getHeader("Referer");
        if (referer != null && !referer.isEmpty()) {
            response.sendRedirect(referer);
        } else {
            response.sendRedirect(request.getContextPath() + "/products/home");
        }
    }
}