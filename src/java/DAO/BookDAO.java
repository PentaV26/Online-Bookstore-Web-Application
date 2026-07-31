package DAO;

import DAL.DBContext;
import Models.Book;
import Models.Category;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Lớp truy xuất dữ liệu cho module Quản lý Kho Sách.
 * Kế thừa DBContext để tái sử dụng kết nối database của nhóm.
 * Author: Nhat Minh (book-management module)
 */
public class BookDAO extends DBContext {

    public BookDAO() {
        super();
    }

    // ============================================================
    // 1. LẤY DANH SÁCH SÁCH (CÓ HỖ TRỢ LỌC/TÌM KIẾM)
    // ============================================================

    /**
     * Lấy danh sách sách từ DB với các điều kiện lọc tùy chọn.
     * Sử dụng PreparedStatement để chống SQL Injection.
     *
     * @param search     Từ khóa tìm kiếm theo tên sách hoặc tác giả (null để bỏ
     *                   qua)
     * @param categoryId ID thể loại cần lọc (null để lấy tất cả)
     * @param status     Trạng thái tồn kho: "IN_STOCK", "LOW_STOCK", "OUT_OF_STOCK"
     *                   (null để lấy tất cả)
     * @return Danh sách sách thỏa điều kiện
     */
    public List<Book> getBooks(String search, String categoryId, String status) {
        List<Book> list = new ArrayList<>();
        List<Object> params = new ArrayList<>();

        // Dùng correlated subquery để lấy AuthorNames — tránh vấn đề GROUP BY làm mất
        // tác giả
        StringBuilder sql = new StringBuilder(
                "SELECT b.Id, b.Code, b.Title, b.ISBN, b.Price, b.StockQty, b.MinStock, " +
                        "       b.CoverUrl, b.Description, b.Status, b.CategoryId, " +
                        "       c.Name AS CategoryName, " +
                        "       (SELECT STRING_AGG(a.Name, N', ') " +
                        "        FROM BookAuthors ba INNER JOIN Authors a ON ba.AuthorId = a.Id " +
                        "        WHERE ba.BookId = b.Id) AS AuthorNames " +
                        "FROM Books b " +
                        "LEFT JOIN Categories c ON b.CategoryId = c.Id " +
                        "WHERE 1=1 ");

        // --- Điều kiện lọc theo từ khóa tìm kiếm (tên sách HOẶC tên tác giả) ---
        if (search != null && !search.trim().isEmpty()) {
            sql.append(
                    "AND (b.Title LIKE ? " +
                            "     OR EXISTS (SELECT 1 FROM BookAuthors ba2 " +
                            "                INNER JOIN Authors a2 ON ba2.AuthorId = a2.Id " +
                            "                WHERE ba2.BookId = b.Id AND a2.Name LIKE ?)) ");
            String keyword = "%" + search.trim() + "%";
            params.add(keyword);
            params.add(keyword);
        }

        // --- Điều kiện lọc theo thể loại ---
        if (categoryId != null && !categoryId.trim().isEmpty()) {
            try {
                sql.append("AND b.CategoryId = ? ");
                params.add(Long.parseLong(categoryId.trim()));
            } catch (NumberFormatException e) {
                System.out.println("BookDAO: categoryId không hợp lệ - " + categoryId);
            }
        }

        // --- Điều kiện lọc theo trạng thái tồn kho ---
        if (status != null && !status.trim().isEmpty()) {
            switch (status.trim()) {
                case "IN_STOCK":
                    sql.append("AND b.StockQty > b.MinStock ");
                    break;
                case "LOW_STOCK":
                    sql.append("AND b.StockQty > 0 AND b.StockQty <= b.MinStock ");
                    break;
                case "OUT_OF_STOCK":
                    sql.append("AND b.StockQty = 0 ");
                    break;
            }
        }

        sql.append("ORDER BY b.Id ASC");

        try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
            // Gán tham số theo thứ tự
            for (int i = 0; i < params.size(); i++) {
                Object param = params.get(i);
                if (param instanceof String) {
                    ps.setString(i + 1, (String) param);
                } else if (param instanceof Long) {
                    ps.setLong(i + 1, (Long) param);
                }
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Book book = new Book();
                    book.setId(rs.getLong("Id"));
                    book.setCode(rs.getString("Code"));
                    book.setTitle(rs.getNString("Title"));
                    book.setIsbn(rs.getString("ISBN"));
                    book.setPrice(rs.getBigDecimal("Price"));
                    book.setStockQty(rs.getInt("StockQty"));
                    book.setMinStock(rs.getInt("MinStock"));
                    book.setCoverUrl(rs.getString("CoverUrl"));
                    book.setDescription(rs.getNString("Description"));
                    book.setStatus(rs.getString("Status"));
                    book.setCategoryId(rs.getLong("CategoryId"));
                    book.setCategoryName(rs.getNString("CategoryName"));
                    book.setAuthorNames(rs.getNString("AuthorNames"));
                    list.add(book);
                }
            }
        } catch (SQLException e) {
            System.out.println("Lỗi BookDAO.getBooks: " + e.getMessage());
        }

        return list;
    }

    // ============================================================
    // 1b. KIỂM TRA MÃ SÁCH ĐÃ TỒN TẠI CHƯA
    // ============================================================

    /**
     * Kiểm tra mã sách đã có trong DB chưa.
     * @param code Mã sách cần kiểm tra (ví dụ: "BK-051")
     * @return true nếu đã tồn tại
     */
    public boolean isCodeExists(String code) {
        String sql = "SELECT COUNT(*) FROM Books WHERE UPPER(Code) = UPPER(?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, code.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Lỗi BookDAO.isCodeExists: " + e.getMessage());
        }
        return false;
    }

    // ============================================================
    // 2. LẤY DANH SÁCH TẤT CẢ THỂ LOẠI (CHO DROPDOWN LỌC)
    // ============================================================

    /**
     * Lấy toàn bộ danh sách thể loại để đổ vào thẻ <select> trong form lọc.
     */
    public List<Category> getAllCategories() {
        List<Category> list = new ArrayList<>();
        String sql = "SELECT Id, Name, Slug, Description FROM Categories ORDER BY Name ASC";

        try (Statement st = connection.createStatement();
                ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Category cat = new Category();
                cat.setId(rs.getLong("Id"));
                cat.setName(rs.getNString("Name"));
                cat.setSlug(rs.getString("Slug"));
                cat.setDescription(rs.getNString("Description"));
                list.add(cat);
            }
        } catch (SQLException e) {
            System.out.println("Lỗi BookDAO.getAllCategories: " + e.getMessage());
        }

        return list;
    }

    // ============================================================
    // 3. CÁC HÀM ĐẾM SỐ LIỆU THỐNG KÊ (CHO METRICS CARDS)
    // ============================================================

    /**
     * Đếm tổng số sách đang kinh doanh (Status = 'ACTIVE').
     */
    public int getTotalBooks() {
        String sql = "SELECT COUNT(*) FROM Books WHERE Status = 'ACTIVE'";
        return executeCount(sql);
    }

    /**
     * Đếm tổng số thể loại.
     */
    public int getTotalCategories() {
        String sql = "SELECT COUNT(*) FROM Categories";
        return executeCount(sql);
    }

    /**
     * Đếm sách sắp hết hàng: StockQty > 0 AND StockQty <= MinStock.
     */
    public int getLowStockCount() {
        String sql = "SELECT COUNT(*) FROM Books WHERE StockQty > 0 AND StockQty <= MinStock AND Status = 'ACTIVE'";
        return executeCount(sql);
    }

    /**
     * Đếm sách ngừng kinh doanh: Status != 'ACTIVE'.
     */
    public int getInactiveCount() {
        String sql = "SELECT COUNT(*) FROM Books WHERE Status <> 'ACTIVE'";
        return executeCount(sql);
    }

    // ============================================================
    // PRIVATE HELPER
    // ============================================================

    /**
     * Hàm nội bộ thực thi câu lệnh COUNT và trả về kết quả.
     */
    private int executeCount(String sql) {
        try (Statement st = connection.createStatement();
                ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.out.println("Lỗi BookDAO.executeCount [" + sql + "]: " + e.getMessage());
        }
        return 0;
    }

    // ============================================================
    // 4. LẤY 1 SÁCH THEO ID (DÙNG CHO TRANG EDIT)
    // ============================================================

    /**
     * Lấy thông tin đầy đủ của 1 cuốn sách theo Id.
     * @param id Id sách cần lấy
     * @return Book nếu tìm thấy, null nếu không
     */
    public Book getBookById(long id) {
        String sql = "SELECT b.Id, b.Code, b.Title, b.ISBN, b.Price, b.StockQty, b.MinStock, "
                + "b.CoverUrl, b.Description, b.Status, b.CategoryId, "
                + "c.Name AS CategoryName, "
                + "(SELECT STRING_AGG(a.Name, N', ') "
                + " FROM BookAuthors ba INNER JOIN Authors a ON ba.AuthorId = a.Id "
                + " WHERE ba.BookId = b.Id) AS AuthorNames "
                + "FROM Books b "
                + "LEFT JOIN Categories c ON b.CategoryId = c.Id "
                + "WHERE b.Id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Book book = new Book();
                    book.setId(rs.getLong("Id"));
                    book.setCode(rs.getString("Code"));
                    book.setTitle(rs.getNString("Title"));
                    book.setIsbn(rs.getString("ISBN"));
                    book.setPrice(rs.getBigDecimal("Price"));
                    book.setStockQty(rs.getInt("StockQty"));
                    book.setMinStock(rs.getInt("MinStock"));
                    book.setCoverUrl(rs.getString("CoverUrl"));
                    book.setDescription(rs.getNString("Description"));
                    book.setStatus(rs.getString("Status"));
                    book.setCategoryId(rs.getLong("CategoryId"));
                    book.setCategoryName(rs.getNString("CategoryName"));
                    book.setAuthorNames(rs.getNString("AuthorNames"));
                    return book;
                }
            }
        } catch (SQLException e) {
            System.out.println("Lỗi BookDAO.getBookById: " + e.getMessage());
        }
        return null;
    }

    // ============================================================
    // 5. AUTO-GENERATE MÃ SÁCH (FORMAT BK-XXX)
    // ============================================================

    /**
     * Tự sinh mã sách tiếp theo theo format BK-001, BK-002 ...
     * Lấy mã lớn nhất hiện có và tăng lên 1.
     */
    public String generateNextBookCode() {
        String sql = "SELECT MAX(CAST(SUBSTRING(Code, 4, LEN(Code)) AS INT)) FROM Books WHERE Code LIKE 'BK-%'";
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                int maxNum = rs.getInt(1);
                return String.format("BK-%03d", maxNum + 1);
            }
        } catch (SQLException e) {
            System.out.println("Lỗi BookDAO.generateNextBookCode: " + e.getMessage());
        }
        return "BK-001";
    }

    // ============================================================
    // 6. THÊM SÁCH MỚI
    // ============================================================

    /**
     * Thêm sách mới vào DB. Tự động xử lý Author (tạo mới nếu chưa có).
     * @param book      Đối tượng Book đã điền thông tin
     * @param authorInput Chuỗi tên tác giả cách nhau bằng dấu phẩy
     * @return true nếu thành công
     */
    public boolean insertBook(Book book, String authorInput) {
        String sql = "INSERT INTO Books (Code, Title, ISBN, Price, StockQty, MinStock, CoverUrl, Description, Status, CategoryId, PublisherId, Version, CreatedAt, UpdatedAt) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1, 0, GETDATE(), GETDATE())";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, book.getCode());
            ps.setNString(2, book.getTitle());
            ps.setString(3, book.getIsbn() != null ? book.getIsbn() : "");
            ps.setBigDecimal(4, book.getPrice());
            ps.setInt(5, book.getStockQty());
            ps.setInt(6, book.getMinStock());
            ps.setString(7, book.getCoverUrl());
            ps.setNString(8, book.getDescription() != null ? book.getDescription() : "");
            ps.setString(9, book.getStatus());
            ps.setLong(10, book.getCategoryId());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        long newBookId = keys.getLong(1);
                        saveAuthors(newBookId, authorInput);
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.out.println("Lỗi BookDAO.insertBook: " + e.getMessage());
        }
        return false;
    }

    // ============================================================
    // 7. CẬP NHẬT SÁCH
    // ============================================================

    /**
     * Cập nhật thông tin sách. Cũng cập nhật lại danh sách tác giả.
     * @return true nếu thành công
     */
    public boolean updateBook(Book book, String authorInput) {
        String sql = "UPDATE Books SET Title=?, ISBN=?, Price=?, StockQty=?, MinStock=?, "
                   + "CoverUrl=?, Description=?, Status=?, CategoryId=?, UpdatedAt=GETDATE() "
                   + "WHERE Id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setNString(1, book.getTitle());
            ps.setString(2, book.getIsbn() != null ? book.getIsbn() : "");
            ps.setBigDecimal(3, book.getPrice());
            ps.setInt(4, book.getStockQty());
            ps.setInt(5, book.getMinStock());
            ps.setString(6, book.getCoverUrl());
            ps.setNString(7, book.getDescription() != null ? book.getDescription() : "");
            ps.setString(8, book.getStatus());
            ps.setLong(9, book.getCategoryId());
            ps.setLong(10, book.getId());

            boolean ok = ps.executeUpdate() > 0;
            if (ok) {
                // Xóa liên kết author cũ rồi tạo lại
                deleteBookAuthors(book.getId());
                saveAuthors(book.getId(), authorInput);
            }
            return ok;
        } catch (SQLException e) {
            System.out.println("Lỗi BookDAO.updateBook: " + e.getMessage());
        }
        return false;
    }

    // ============================================================
    // 8. XÓA SÁCH
    // ============================================================

    /**
     * Xóa sách theo Id. Xóa BookAuthors liên quan trước để tránh lỗi FK.
     * @return true nếu thành công
     */
    public boolean deleteBook(long id) {
        deleteBookAuthors(id);
        String sql = "DELETE FROM Books WHERE Id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Lỗi BookDAO.deleteBook: " + e.getMessage());
        }
        return false;
    }

    // ============================================================
    // PRIVATE HELPERS CHO AUTHOR
    // ============================================================

    /** Xóa tất cả liên kết author của 1 cuốn sách. */
    private void deleteBookAuthors(long bookId) {
        String sql = "DELETE FROM BookAuthors WHERE BookId = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, bookId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Lỗi BookDAO.deleteBookAuthors: " + e.getMessage());
        }
    }

    /**
     * Lưu tác giả: nếu chưa có trong bảng Authors thì INSERT mới,
     * sau đó tạo liên kết trong BookAuthors.
     */
    private void saveAuthors(long bookId, String authorInput) {
        if (authorInput == null || authorInput.trim().isEmpty()) return;
        String[] names = authorInput.split(",");
        for (String rawName : names) {
            String name = rawName.trim();
            if (name.isEmpty()) continue;
            long authorId = findOrCreateAuthor(name);
            if (authorId > 0) {
                linkBookAuthor(bookId, authorId);
            }
        }
    }

    /** Tìm Author theo tên. Nếu chưa có thì INSERT và trả về Id mới. */
    private long findOrCreateAuthor(String name) {
        String findSql = "SELECT Id FROM Authors WHERE Name = ?";
        try (PreparedStatement ps = connection.prepareStatement(findSql)) {
            ps.setNString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getLong("Id");
            }
        } catch (SQLException e) {
            System.out.println("Lỗi BookDAO.findOrCreateAuthor (find): " + e.getMessage());
            return -1;
        }
        // Chưa có → INSERT mới
        String insertSql = "INSERT INTO Authors (Name, CreatedAt, UpdatedAt) VALUES (?, GETDATE(), GETDATE())";
        try (PreparedStatement ps = connection.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setNString(1, name);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
            }
        } catch (SQLException e) {
            System.out.println("Lỗi BookDAO.findOrCreateAuthor (insert): " + e.getMessage());
        }
        return -1;
    }

    /** Tạo liên kết BookAuthors. */
    private void linkBookAuthor(long bookId, long authorId) {
        String sql = "INSERT INTO BookAuthors (BookId, AuthorId) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, bookId);
            ps.setLong(2, authorId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Lỗi BookDAO.linkBookAuthor: " + e.getMessage());
        }
    }
}

