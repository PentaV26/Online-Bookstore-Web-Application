package Controllers;

import DAO.ProductDAO;
import Models.Product;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet(name = "ProductServlet", urlPatterns = {"/products/*"})
public class ProductServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String path = req.getPathInfo();
        if (path == null || path.equals("/")) {
            path = "/home";
        }

        ProductDAO pDao = new ProductDAO();

        switch (path) {
            case "/home":
                String txtSearch = req.getParameter("txt");
                String category = req.getParameter("category");
                
                int pageIndex = 1;
                String pageParam = req.getParameter("page");
                if (pageParam != null && !pageParam.isEmpty()) {
                    try {
                        pageIndex = Integer.parseInt(pageParam);
                    } catch (NumberFormatException e) {
                        pageIndex = 1;
                    }
                }
                
                boolean isHomePage = (txtSearch == null || txtSearch.isEmpty()) && (category == null || category.isEmpty());
                
                // 1. LẤY DANH SÁCH PHÂN TRANG CHÍNH (Đã nâng cấp lên cấu hình 12 cuốn/trang trong DAO)
                List<Product> list = pDao.searchProductsPaged(txtSearch, category, pageIndex);
                
                // 2. KHỐI NỔI BẬT: Chỉ hiển thị cố định ở trang đầu tiên của trang chủ
                if (isHomePage && pageIndex == 1) {
                    // Gọi hàm phân trang để lấy dữ liệu trang đầu làm hàng nổi bật
                    List<Product> featuredList = pDao.searchProductsPaged(null, null, 1); 
                    
                    // Khóa chặt chỉ lấy đúng 8 phần tử để hiển thị theo layout 8 sản phẩm nổi bật
                    if (featuredList != null && featuredList.size() > 8) {
                        featuredList = featuredList.subList(0, 8);
                    }
                    req.setAttribute("featuredProducts", featuredList);
                }
                
                // 3. TÍNH TOÁN SỐ TRANG THEO CƠ SỐ 12
                int totalProducts = pDao.getTotalProductsCount(txtSearch, category);
                int endPage = totalProducts / 12; // Chia 12 để full hàng 4 cột
                if (totalProducts % 12 != 0) {
                    endPage++; // Nếu dư cuốn nào (trang cuối còn 2 cuốn) thì nhảy thêm 1 trang gánh đuôi
                }
                
                req.setAttribute("productsData", list);
                req.setAttribute("searchValue", txtSearch);
                req.setAttribute("selectedCat", category);
                req.setAttribute("isHomePage", isHomePage);
                req.setAttribute("currentPage", pageIndex);
                req.setAttribute("endPage", endPage);
                
                req.getRequestDispatcher("/HomeProduct.jsp").forward(req, resp);
                break;

            case "/detail":
                try {
                    int id = Integer.parseInt(req.getParameter("id"));
                    Product p = pDao.getProductById(id);
                    if (p != null) {
                        req.setAttribute("singleProduct", p);
                        req.getRequestDispatcher("/ProductDetail.jsp").forward(req, resp);
                    } else {
                        resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    }
                } catch (NumberFormatException e) {
                    resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
                }
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doGet(req, resp);
    }
}