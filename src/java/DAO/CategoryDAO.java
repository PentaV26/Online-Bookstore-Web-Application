package DAO;

import DAL.DBContext;
import Models.Category;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO xử lý CRUD cho bảng Categories.
 * Author: Nhat Minh (book-management module)
 */
public class CategoryDAO extends DBContext {

    public CategoryDAO() {
        super();
    }

    // ============================================================
    // 1. LẤY DANH SÁCH THỂ LOẠI KÈM SỐ SÁCH
    // ============================================================

    /**
     * Lấy danh sách thể loại kèm số sách thuộc mỗi thể loại.
     * Dùng cho trang category-management.jsp.
     * Trả về mảng object: [0]=Category, [1]=Integer bookCount
     */
    public List<Object[]> getAllCategoriesWithBookCount() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT c.Id, c.Name, c.Slug, c.Description, "
                   + "COUNT(b.Id) AS BookCount "
                   + "FROM Categories c "
                   + "LEFT JOIN Books b ON b.CategoryId = c.Id "
                   + "GROUP BY c.Id, c.Name, c.Slug, c.Description "
                   + "ORDER BY c.Id ASC";
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Category cat = new Category();
                cat.setId(rs.getLong("Id"));
                cat.setName(rs.getNString("Name"));
                cat.setSlug(rs.getString("Slug"));
                cat.setDescription(rs.getNString("Description"));
                int bookCount = rs.getInt("BookCount");
                list.add(new Object[]{cat, bookCount});
            }
        } catch (SQLException e) {
            System.out.println("Lỗi CategoryDAO.getAllCategoriesWithBookCount: " + e.getMessage());
        }
        return list;
    }

    /**
     * Lấy danh sách thể loại đơn giản (dùng cho dropdown).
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
            System.out.println("Lỗi CategoryDAO.getAllCategories: " + e.getMessage());
        }
        return list;
    }

    // ============================================================
    // 2. ĐẾM SỐ SÁCH CỦA 1 THỂ LOẠI
    // ============================================================

    /**
     * Đếm số sách thuộc thể loại này. Dùng để kiểm tra trước khi xóa.
     */
    public int getCategoryBookCount(long categoryId) {
        String sql = "SELECT COUNT(*) FROM Books WHERE CategoryId = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.out.println("Lỗi CategoryDAO.getCategoryBookCount: " + e.getMessage());
        }
        return 0;
    }

    // ============================================================
    // 3. THÊM THỂ LOẠI MỚI
    // ============================================================

    /**
     * Thêm thể loại mới. Slug tự sinh từ tên.
     * @return true nếu thành công
     */
    public boolean insertCategory(String name) {
        String slug = generateSlug(name);
        String sql = "INSERT INTO Categories (Name, Slug, Description) VALUES (?, ?, N'')";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setNString(1, name);
            ps.setString(2, slug);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Lỗi CategoryDAO.insertCategory: " + e.getMessage());
        }
        return false;
    }

    // ============================================================
    // 4. CẬP NHẬT TÊN THỂ LOẠI
    // ============================================================

    /**
     * Sửa tên thể loại theo ID.
     * @return true nếu thành công
     */
    public boolean updateCategory(long id, String newName) {
        String newSlug = generateSlug(newName);
        String sql = "UPDATE Categories SET Name = ?, Slug = ? WHERE Id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setNString(1, newName);
            ps.setString(2, newSlug);
            ps.setLong(3, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Lỗi CategoryDAO.updateCategory: " + e.getMessage());
        }
        return false;
    }

    // ============================================================
    // 5. XÓA THỂ LOẠI
    // ============================================================

    /**
     * Xóa thể loại. Chỉ xóa được nếu không còn sách nào thuộc thể loại này.
     * @return 0 = thành công, -1 = thể loại còn sách, -2 = lỗi SQL
     */
    public int deleteCategory(long id) {
        if (getCategoryBookCount(id) > 0) {
            return -1; // Còn sách, không được xóa
        }
        String sql = "DELETE FROM Categories WHERE Id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0 ? 0 : -2;
        } catch (SQLException e) {
            System.out.println("Lỗi CategoryDAO.deleteCategory: " + e.getMessage());
        }
        return -2;
    }

    // ============================================================
    // PRIVATE HELPER
    // ============================================================

    /**
     * Tự sinh slug từ tên tiếng Việt (bỏ dấu, thay space = dấu gạch nối).
     * Đơn giản hóa: chỉ lowercase + replace khoảng trắng.
     */
    private String generateSlug(String name) {
        if (name == null) return "";
        return name.trim()
                   .toLowerCase()
                   .replaceAll("\\s+", "-")
                   .replaceAll("[^a-z0-9\\-]", "");
    }
}
