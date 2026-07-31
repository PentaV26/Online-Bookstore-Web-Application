/**
 *
 * @author Tran Quang Tu
 */
package DAO;

import DAL.DBContext;
import Models.Product;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO extends DBContext {

    public ProductDAO() {
        super(); // Gọi hàm khởi tạo của DBContext
    }

    // Hàm tự động sửa lỗi: Nếu lớp cha không tạo được kết nối, hàm này sẽ tự liên kết thẳng đến SQL Server
    private void checkAndFixConnection() {
        try {
            if (this.connection == null || this.connection.isClosed()) {
                // Ép nạp Driver SQL Server
                Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
                
                // Cấu hình cứng thông số tài khoản giống hệt máy bạn để Tomcat gọi được
                String user = "sa"; 
                String pass = "123"; 
                String url = "jdbc:sqlserver://localhost:1433;databaseName=BookStore;trustServerCertificate=true";
                
                // Tự cấp cứu kết nối cho hệ thống
                this.connection = DriverManager.getConnection(url, user, pass);
            }
        } catch (ClassNotFoundException | SQLException e) {
            System.out.println("❌ Không thể thiết lập kết nối dự phòng: " + e.getMessage());
        }
    }

    // ==============================================================================
    // HÀM 1: TRUY VẤN SẢN PHẨM PHÂN TRANG + TÌM KIẾM + LỌC (Mỗi trang đúng 12 cuốn)
    // ==============================================================================
    public List<Product> searchProductsPaged(String txtSearch, String category, int pageIndex) {
        List<Product> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM Books WHERE 1=1");
        
        if (txtSearch != null && !txtSearch.trim().isEmpty()) {
            sql.append(" AND Title LIKE ?");
        }
        if (category != null && !category.trim().isEmpty()) {
            sql.append(" AND CategoryId = ?");
        }
        
        sql.append(" ORDER BY Id DESC OFFSET ? ROWS FETCH NEXT 12 ROWS ONLY");

        // Gọi hàm cứu trợ kết nối để chống lỗi gạch lỗi 500 Null Connection
        checkAndFixConnection();

        try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
            int index = 1;
            if (txtSearch != null && !txtSearch.trim().isEmpty()) {
                ps.setString(index++, "%" + txtSearch.trim() + "%");
            }
            if (category != null && !category.trim().isEmpty()) {
                ps.setString(index++, category);
            }
            
            ps.setInt(index++, (pageIndex - 1) * 12);
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Product p = new Product();
                    p.setId(rs.getInt("Id"));
                    p.setName(rs.getNString("Title"));
                    p.setPrice(rs.getDouble("Price"));
                    p.setImage(rs.getString("CoverUrl"));
                    p.setQuantity(rs.getInt("StockQty"));
                    list.add(p);
                }
            }
        } catch (SQLException e) {
            System.out.println("Lỗi hàm searchProductsPaged: " + e.getMessage());
        }
        return list;
    }

    // ==============================================================================
    // HÀM 2: TÍNH TỔNG SỐ ĐẦU SÁCH THEO ĐIỀU KIỆN ĐỂ TÍNH TỔNG SỐ TRANG
    // ==============================================================================
    public int getTotalProductsCount(String txtSearch, String category) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM Books WHERE 1=1");
        
        if (txtSearch != null && !txtSearch.trim().isEmpty()) {
            sql.append(" AND Title LIKE ?");
        }
        if (category != null && !category.trim().isEmpty()) {
            sql.append(" AND CategoryId = ?");
        }

        // Gọi hàm cứu trợ kết nối
        checkAndFixConnection();

        try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
            int index = 1;
            if (txtSearch != null && !txtSearch.trim().isEmpty()) {
                ps.setString(index++, "%" + txtSearch.trim() + "%");
            }
            if (category != null && !category.trim().isEmpty()) {
                ps.setString(index++, category);
            }
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.out.println("Lỗi hàm getTotalProductsCount: " + e.getMessage());
        }
        return 0;
    }

    // ==============================================================================
    // HÀM 3: LẤY SẢN PHẨM THEO ID (Đã map cột Description động)
    // ==============================================================================
    public Product getProductById(int id) {
        String sql = "SELECT * FROM Books WHERE Id = ?"; 
        
        // Gọi hàm cứu trợ kết nối
        checkAndFixConnection();

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Product p = new Product();
                    p.setId(rs.getInt("Id"));
                    p.setName(rs.getNString("Title"));
                    p.setPrice(rs.getDouble("Price"));
                    p.setImage(rs.getString("CoverUrl"));
                    p.setQuantity(rs.getInt("StockQty"));
                    p.setDescription(rs.getNString("Description"));
                    
                    // ĐÃ TÍCH HỢP: Đọc động cột tóm tắt nội dung từ cơ sở dữ liệu
                    
                    return p;
                }
            }
        } catch (SQLException e) {
            System.out.println("Lỗi getProductById: " + e.getMessage());
        }
        return null;
    }
}