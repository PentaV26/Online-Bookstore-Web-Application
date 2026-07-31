package Controllers;

import DAO.CategoryDAO;
import Models.User;
import java.io.IOException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Servlet xử lý CRUD cho module Quản lý Thể Loại.
 * URL pattern: /admin/category/*
 * Author: Nhat Minh (book-management module)
 */
@WebServlet(name = "CategoryServlet", urlPatterns = { "/admin/category/*" })
public class CategoryServlet extends HttpServlet {

    // ============================================================
    // GET: hiển thị danh sách / xóa thể loại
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
            req.getRequestDispatcher("/login.jsp").forward(req, resp);
            return;
        }

        String path = req.getPathInfo();
        if (path == null) path = "/list";

        switch (path) {
            case "/list":
                handleCategoryList(req, resp, null, null);
                break;
            case "/delete":
                handleDeleteCategory(req, resp);
                break;
            default:
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    // ============================================================
    // POST: thêm mới / sửa thể loại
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
            case "/add":
                handleAddCategory(req, resp);
                break;
            case "/edit":
                handleEditCategory(req, resp);
                break;
            default:
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    // ============================================================
    // HANDLER: HIỂN THỊ DANH SÁCH
    // ============================================================
    private void handleCategoryList(HttpServletRequest req, HttpServletResponse resp,
                                    String successMsg, String errorMsg)
            throws ServletException, IOException {

        CategoryDAO dao = new CategoryDAO();
        List<Object[]> list = dao.getAllCategoriesWithBookCount();

        req.setAttribute("categoryList",  list);
        if (successMsg != null) req.setAttribute("successMsg", successMsg);
        if (errorMsg   != null) req.setAttribute("errorMsg",   errorMsg);

        // Giữ lại thông báo từ redirect (msg param)
        String msgParam = req.getParameter("msg");
        if (msgParam != null) {
            switch (msgParam) {
                case "add_ok":    req.setAttribute("successMsg", "Đã thêm thể loại thành công!"); break;
                case "edit_ok":   req.setAttribute("successMsg", "Đã cập nhật thể loại thành công!"); break;
                case "del_ok":    req.setAttribute("successMsg", "Đã xóa thể loại thành công!"); break;
                case "del_fail":  req.setAttribute("errorMsg",   "Xóa thất bại. Vui lòng thử lại!"); break;
                case "del_books": req.setAttribute("errorMsg",   "Không thể xóa — thể loại này vẫn còn sách!"); break;
            }
        }

        req.getRequestDispatcher("/category-management.jsp").forward(req, resp);
    }

    // ============================================================
    // HANDLER: THÊM THỂ LOẠI MỚI (POST /add)
    // ============================================================
    private void handleAddCategory(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String name = req.getParameter("name");
        if (name == null || name.trim().isEmpty()) {
            handleCategoryList(req, resp, null, "Tên thể loại không được để trống!");
            return;
        }

        CategoryDAO dao = new CategoryDAO();
        boolean ok = dao.insertCategory(name.trim());
        resp.sendRedirect(req.getContextPath() + "/admin/category/list?msg=" + (ok ? "add_ok" : "del_fail"));
    }

    // ============================================================
    // HANDLER: SỬA TÊN THỂ LOẠI (POST /edit)
    // ============================================================
    private void handleEditCategory(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String idParam = req.getParameter("id");
        String name    = req.getParameter("name");

        if (idParam == null || name == null || name.trim().isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/admin/category/list");
            return;
        }

        try {
            long id = Long.parseLong(idParam.trim());
            CategoryDAO dao = new CategoryDAO();
            boolean ok = dao.updateCategory(id, name.trim());
            resp.sendRedirect(req.getContextPath() + "/admin/category/list?msg=" + (ok ? "edit_ok" : "del_fail"));
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/admin/category/list");
        }
    }

    // ============================================================
    // HANDLER: XÓA THỂ LOẠI (GET /delete?id=X)
    // ============================================================
    private void handleDeleteCategory(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String idParam = req.getParameter("id");
        if (idParam == null) {
            resp.sendRedirect(req.getContextPath() + "/admin/category/list");
            return;
        }

        try {
            long id = Long.parseLong(idParam.trim());
            CategoryDAO dao = new CategoryDAO();
            int result = dao.deleteCategory(id);

            String msg;
            switch (result) {
                case  0:  msg = "del_ok";    break;
                case -1:  msg = "del_books"; break;  // còn sách
                default:  msg = "del_fail";  break;
            }
            resp.sendRedirect(req.getContextPath() + "/admin/category/list?msg=" + msg);
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/admin/category/list");
        }
    }
}
