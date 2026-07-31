package Controllers;

import DAO.BookDAO;
import DAO.CategoryDAO;
import Models.Book;
import Models.Category;
import Models.User;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Servlet xử lý các yêu cầu cho module Quản lý Kho Sách & Thể Loại.
 * URL pattern: /admin/book/*
 * Author: Nhat Minh (book-management module)
 */
@WebServlet(name = "BookServlet", urlPatterns = { "/admin/book/*" })
public class BookServlet extends HttpServlet {

    private static final int PAGE_SIZE = 30; // số sách tối đa mỗi trang (dự phòng)

    // ============================================================
    // GET: hiển thị trang / xóa
    // ============================================================
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        HttpSession session = req.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("currentUser") : null;

        if (currentUser == null
                || (!currentUser.getRole().equalsIgnoreCase("ADMIN")
                        && !currentUser.getRole().equalsIgnoreCase("MANAGER"))) {
            req.setAttribute("error", "Vui lòng đăng nhập bằng tài khoản quản lý!");
            req.getRequestDispatcher("/login.jsp").forward(req, resp);
            return;
        }

        String path = req.getPathInfo();
        if (path == null) path = "/list";

        switch (path) {
            case "/list":   handleBookList(req, resp);      break;
            case "/add":    handleShowAddForm(req, resp);   break;
            case "/edit":   handleShowEditForm(req, resp);  break;
            case "/delete": handleDeleteBook(req, resp);    break;
            default:        resp.sendError(HttpServletResponse.SC_NOT_FOUND); break;
        }
    }

    // ============================================================
    // POST: lưu dữ liệu
    // ============================================================
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        HttpSession session = req.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("currentUser") : null;
        if (currentUser == null
                || (!currentUser.getRole().equalsIgnoreCase("ADMIN")
                        && !currentUser.getRole().equalsIgnoreCase("MANAGER"))) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        String path = req.getPathInfo();
        if (path == null) path = "";

        switch (path) {
            case "/add":  handleInsertBook(req, resp); break;
            case "/edit": handleUpdateBook(req, resp); break;
            default:      resp.sendError(HttpServletResponse.SC_NOT_FOUND); break;
        }
    }

    // ============================================================
    // HANDLER: HIỂN THỊ DANH SÁCH (TẤT CẢ SÁCH)
    // ============================================================
    private void handleBookList(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String search     = req.getParameter("search");
        String categoryId = req.getParameter("category");
        String status     = req.getParameter("status");

        BookDAO bookDAO = new BookDAO();
        List<Book> bookList        = bookDAO.getBooks(search, categoryId, status);
        int filteredCount          = bookList.size();
        List<Category> categories  = bookDAO.getAllCategories();
        int totalBooks             = bookDAO.getTotalBooks();
        int totalCategories        = bookDAO.getTotalCategories();
        int lowStockCount          = bookDAO.getLowStockCount();
        int inactiveCount          = bookDAO.getInactiveCount();

        req.setAttribute("bookList",        bookList);
        req.setAttribute("filteredCount",   filteredCount);
        req.setAttribute("categories",      categories);
        req.setAttribute("totalBooks",      totalBooks);
        req.setAttribute("totalCategories", totalCategories);
        req.setAttribute("lowStockCount",   lowStockCount);
        req.setAttribute("inactiveCount",   inactiveCount);
        req.setAttribute("currentSearch",   search     != null ? search     : "");
        req.setAttribute("currentStatus",   status     != null ? status     : "");

        if (categoryId != null && !categoryId.trim().isEmpty()) {
            try { req.setAttribute("currentCategory", Long.parseLong(categoryId.trim())); }
            catch (NumberFormatException e) { req.setAttribute("currentCategory", 0L); }
        } else {
            req.setAttribute("currentCategory", 0L);
        }

        req.getRequestDispatcher("/book-management.jsp").forward(req, resp);
    }

    // ============================================================
    // HANDLER: HIỂN THỊ FORM THÊM SÁCH
    // ============================================================
    private void handleShowAddForm(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        CategoryDAO catDAO = new CategoryDAO();
        req.setAttribute("categories", catDAO.getAllCategories());
        req.getRequestDispatcher("/book-add.jsp").forward(req, resp);
    }

    // ============================================================
    // HANDLER: LƯU SÁCH MỚI (POST /add)
    // ============================================================
    private void handleInsertBook(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        BookDAO bookDAO    = new BookDAO();
        CategoryDAO catDAO = new CategoryDAO();

        try {
            // Lấy và validate mã sách do người dùng nhập
            String code = req.getParameter("code");
            if (code == null || code.trim().isEmpty()) {
                req.setAttribute("error", "Mã sách không được để trống!");
                req.setAttribute("categories", catDAO.getAllCategories());
                req.getRequestDispatcher("/book-add.jsp").forward(req, resp);
                return;
            }
            if (bookDAO.isCodeExists(code.trim())) {
                req.setAttribute("error", "Mã sách \"" + code.trim() + "\" đã tồn tại trong hệ thống!");
                req.setAttribute("categories", catDAO.getAllCategories());
                req.getRequestDispatcher("/book-add.jsp").forward(req, resp);
                return;
            }

            Book book = new Book();
            book.setCode(code.trim().toUpperCase());
            book.setTitle(req.getParameter("title"));
            book.setIsbn(req.getParameter("isbn"));
            book.setPrice(new BigDecimal(req.getParameter("price").trim().replaceAll(",", "")));
            book.setStockQty(Integer.parseInt(req.getParameter("stockQty").trim()));
            book.setMinStock(0);
            book.setCoverUrl(req.getParameter("coverUrl"));
            book.setDescription(req.getParameter("description"));
            book.setStatus(req.getParameter("status"));
            book.setCategoryId(Long.parseLong(req.getParameter("categoryId").trim()));

            String authorInput = req.getParameter("authorNames");
            boolean success = bookDAO.insertBook(book, authorInput);

            if (success) {
                resp.sendRedirect(req.getContextPath() + "/admin/book/list?msg=add_success");
            } else {
                req.setAttribute("error", "Thêm sách thất bại. Vui lòng thử lại!");
                req.setAttribute("categories", catDAO.getAllCategories());
                req.getRequestDispatcher("/book-add.jsp").forward(req, resp);
            }
        } catch (Exception e) {
            req.setAttribute("error", "Dữ liệu không hợp lệ: " + e.getMessage());
            req.setAttribute("categories", catDAO.getAllCategories());
            req.getRequestDispatcher("/book-add.jsp").forward(req, resp);
        }
    }

    // ============================================================
    // HANDLER: HIỂN THỊ FORM SỬA SÁCH (GET /edit?id=X)
    // ============================================================
    private void handleShowEditForm(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String idParam = req.getParameter("id");
        if (idParam == null) {
            resp.sendRedirect(req.getContextPath() + "/admin/book/list");
            return;
        }
        try {
            long id = Long.parseLong(idParam.trim());
            BookDAO bookDAO    = new BookDAO();
            CategoryDAO catDAO = new CategoryDAO();
            Book book = bookDAO.getBookById(id);
            if (book == null) {
                resp.sendRedirect(req.getContextPath() + "/admin/book/list?msg=not_found");
                return;
            }
            req.setAttribute("book",       book);
            req.setAttribute("categories", catDAO.getAllCategories());
            req.getRequestDispatcher("/book-edit.jsp").forward(req, resp);
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/admin/book/list");
        }
    }

    // ============================================================
    // HANDLER: LƯU CHỈNH SỬA SÁCH (POST /edit)
    // ============================================================
    private void handleUpdateBook(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        BookDAO bookDAO    = new BookDAO();
        CategoryDAO catDAO = new CategoryDAO();

        try {
            Book book = new Book();
            book.setId(Long.parseLong(req.getParameter("id").trim()));
            book.setTitle(req.getParameter("title"));
            book.setIsbn(req.getParameter("isbn"));
            book.setPrice(new BigDecimal(req.getParameter("price").trim().replaceAll(",", "")));
            book.setStockQty(Integer.parseInt(req.getParameter("stockQty").trim()));
            book.setMinStock(0);
            book.setCoverUrl(req.getParameter("coverUrl"));
            book.setDescription(req.getParameter("description"));
            book.setStatus(req.getParameter("status"));
            book.setCategoryId(Long.parseLong(req.getParameter("categoryId").trim()));

            String authorInput = req.getParameter("authorNames");
            boolean success = bookDAO.updateBook(book, authorInput);

            if (success) {
                resp.sendRedirect(req.getContextPath() + "/admin/book/list?msg=edit_success");
            } else {
                req.setAttribute("error", "Cập nhật thất bại. Vui lòng thử lại!");
                req.setAttribute("book",       bookDAO.getBookById(book.getId()));
                req.setAttribute("categories", catDAO.getAllCategories());
                req.getRequestDispatcher("/book-edit.jsp").forward(req, resp);
            }
        } catch (Exception e) {
            req.setAttribute("error", "Dữ liệu không hợp lệ: " + e.getMessage());
            req.setAttribute("categories", catDAO.getAllCategories());
            req.getRequestDispatcher("/book-edit.jsp").forward(req, resp);
        }
    }

    // ============================================================
    // HANDLER: XÓA SÁCH (GET /delete?id=X)
    // ============================================================
    private void handleDeleteBook(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String idParam = req.getParameter("id");
        if (idParam == null) {
            resp.sendRedirect(req.getContextPath() + "/admin/book/list");
            return;
        }
        try {
            long id = Long.parseLong(idParam.trim());
            BookDAO bookDAO = new BookDAO();
            boolean success = bookDAO.deleteBook(id);
            resp.sendRedirect(req.getContextPath() + "/admin/book/list?msg="
                    + (success ? "delete_success" : "delete_fail"));
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/admin/book/list");
        }
    }
}
