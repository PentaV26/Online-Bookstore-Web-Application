package DAO;

import DAL.DBContext;
import Models.Customer;
import Models.User;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDAO extends DBContext {

    public UserDAO() {
        super();
    }

    // 1. Lấy danh sách toàn bộ Users hệ thống
    public List<User> getUsers() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM Users";

        try (Statement st = connection.createStatement(); ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                User u = new User();
                u.setId(rs.getInt("Id"));
                u.setUsername(rs.getString("Username"));
                u.setPasswordHash(rs.getString("PasswordHash"));
                u.setFullName(rs.getNString("FullName"));
                u.setRole(rs.getString("Role"));
                u.setActive(rs.getInt("Active"));
                u.setCreatedAt(rs.getTimestamp("CreatedAt"));
                u.setUpdatedAt(rs.getTimestamp("UpdatedAt"));

                list.add(u);
            }
        } catch (SQLException e) {
            System.out.println("Lỗi getUsers: " + e.getMessage());
        }
        return list;
    }

    // 2. Hàm chèn tài khoản hệ thống mới (Mặc định tự tăng Id, tự sinh thời gian)
    public boolean insertUser(User u) {
        String sql = "INSERT INTO Users (Username, PasswordHash, FullName, Role, Active, CreatedAt, UpdatedAt) "
                + "VALUES (?, ?, ?, ?, ?, GETDATE(), GETDATE())";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPasswordHash()); // Lưu mật khẩu đã mã hóa mã hóa
            ps.setNString(3, u.getFullName());
            ps.setString(4, u.getRole());
            ps.setInt(5, u.getActive());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Lỗi insertUser: " + e.getMessage());
        }
        return false;
    }

    // 3. Hàm Đăng Nhập so khớp Username và mật khẩu (Dùng cho nội bộ ADMIN, MANAGER, STAFF)
    public User checkLogin(String username, String password) {
        String sql = "SELECT * FROM Users WHERE Username = ? AND PasswordHash = ? AND Active = 1";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User u = new User();
                    u.setId(rs.getInt("Id"));
                    u.setUsername(rs.getString("Username"));
                    u.setPasswordHash(rs.getString("PasswordHash"));
                    u.setFullName(rs.getNString("FullName"));
                    u.setRole(rs.getString("Role")); // Lấy giá trị: ADMIN, MANAGER, STAFF
                    u.setActive(rs.getInt("Active"));
                    return u;
                }
            }
        } catch (SQLException e) {
            System.out.println("Lỗi checkLogin: " + e.getMessage());
        }
        return null;
    }

    // Hàm đăng ký dành riêng cho khách hàng mua sách (Lưu vào bảng Customers)
    public boolean registerCustomer(Customer c) {
        String sql = "INSERT INTO Customers (FullName, Phone, Email, Username, PasswordHash, Active, CreatedAt, UpdatedAt) "
                + "VALUES (?, ?, ?, ?, ?, ?, GETDATE(), GETDATE())";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setNString(1, c.getFullName());
            ps.setString(2, c.getPhone());
            ps.setString(3, c.getEmail());
            ps.setString(4, c.getUsername());
            ps.setString(5, c.getPasswordHash()); // Lưu chuỗi mật khẩu
            ps.setInt(6, c.getActive()); // Mặc định truyền vào 1 (Active)

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Lỗi registerCustomer: " + e.getMessage());
        }
        return false;
    }

    // Hàm đăng nhập dành riêng cho Khách hàng (Quét bảng Customers)
    public Customer checkLoginCustomer(String username, String password) {
        String sql = "SELECT * FROM Customers WHERE Username = ? AND PasswordHash = ? AND Active = 1";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Customer c = new Customer();
                    c.setId(rs.getInt("Id"));
                    c.setFullName(rs.getNString("FullName"));
                    c.setPhone(rs.getString("Phone"));
                    c.setEmail(rs.getString("Email"));
                    c.setUsername(rs.getString("Username"));
                    c.setPasswordHash(rs.getString("PasswordHash"));
                    c.setActive(rs.getInt("Active"));
                    return c;
                }
            }
        } catch (SQLException e) {
            System.out.println("Lỗi checkLoginCustomer: " + e.getMessage());
        }
        return null;
    }

    // Hàm thay đổi trạng thái hoạt động (Dùng chung cho bảng Users hoặc Customers tùy bạn truyền table)
    public boolean toggleUserStatus(int id, int newStatus, String tableName) {
        if (!tableName.equals("Users") && !tableName.equals("Customers")) {
            return false;
        }

        String sql = "UPDATE " + tableName + " SET Active = ?, UpdatedAt = GETDATE() WHERE Id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, newStatus); // Truyền số 0 để Khóa, số 1 để Kích hoạt lại
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Lỗi toggleUserStatus: " + e.getMessage());
        }
        return false;
    }

    // Hàm lấy danh sách người dùng
    public List<Customer> getCustomers() {
        List<Customer> list = new java.util.ArrayList<>();
        String sql = "SELECT * FROM Customers";

        try (PreparedStatement ps = connection.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Customer c = new Customer();
                c.setId(rs.getInt("Id"));
                c.setFullName(rs.getNString("FullName"));
                c.setPhone(rs.getString("Phone"));
                c.setEmail(rs.getString("Email"));
                c.setUsername(rs.getString("Username"));
                c.setActive(rs.getInt("Active"));
                list.add(c);
            }
        } catch (SQLException e) {
            System.out.println("Lỗi getCustomers: " + e.getMessage());
        }
        return list;
    }

    // Hàm filter user
    public List<User> getUsersAdvanced(String searchName, String status, String role) {
        List<User> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM Users WHERE 1=1");
        
        if (searchName != null && !searchName.trim().isEmpty()) {
            sql.append(" AND FullName LIKE ?");
        }
        if (status != null && !status.isEmpty()) {
            sql.append(" AND Active = ?");
        }
        if (role != null && !role.isEmpty()) {
            sql.append(" AND Role = ?");
        }

        try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
            int paramIndex = 1;
            
            if (searchName != null && !searchName.trim().isEmpty()) {
                ps.setNString(paramIndex++, "%" + searchName.trim() + "%");
            }
            if (status != null && !status.isEmpty()) {
                ps.setInt(paramIndex++, Integer.parseInt(status));
            }
            if (role != null && !role.isEmpty()) {
                ps.setString(paramIndex++, role);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    User u = new User();
                    u.setId(rs.getInt("Id"));
                    u.setUsername(rs.getString("Username"));
                    u.setFullName(rs.getNString("FullName"));
                    u.setRole(rs.getString("Role"));
                    u.setActive(rs.getInt("Active"));
                    list.add(u);
                }
            }
        } catch (SQLException e) {
            System.out.println("Lỗi getUsersAdvanced: " + e.getMessage());
        }
        return list;
    }

    // Hàm filter theo customer
    public List<Customer> getCustomersAdvanced(String searchName, String status) {
        List<Customer> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM Customers WHERE 1=1");
        
        if (searchName != null && !searchName.trim().isEmpty()) {
            sql.append(" AND FullName LIKE ?");
        }
        if (status != null && !status.isEmpty()) {
            sql.append(" AND Active = ?");
        }

        try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
            int paramIndex = 1;
            
            if (searchName != null && !searchName.trim().isEmpty()) {
                ps.setNString(paramIndex++, "%" + searchName.trim() + "%");
            }
            if (status != null && !status.isEmpty()) {
                ps.setInt(paramIndex++, Integer.parseInt(status));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Customer c = new Customer();
                    c.setId(rs.getInt("Id"));
                    c.setFullName(rs.getNString("FullName"));
                    c.setPhone(rs.getString("Phone"));
                    c.setEmail(rs.getString("Email"));
                    c.setUsername(rs.getString("Username"));
                    c.setActive(rs.getInt("Active"));
                    list.add(c);
                }
            }
        } catch (SQLException e) {
            System.out.println("Lỗi getCustomersAdvanced: " + e.getMessage());
        }
        return list;
    }

    // Check email customer
    public Customer checkEmailCustomerExist(String email) {
        String sql = "SELECT * FROM Customers WHERE email = ?";
        try (PreparedStatement stm = connection.prepareStatement(sql)) { 
            stm.setString(1, email);
            try (ResultSet rs = stm.executeQuery()) {
                if (rs.next()) {
                    Customer c = new Customer();
                    c.setId(rs.getInt("Id")); 
                    c.setFullName(rs.getString("FullName")); 
                    c.setEmail(rs.getString("Email"));
                    c.setUsername(rs.getString("Username"));
                    c.setPhone(rs.getString("Phone"));
                    c.setActive(rs.getInt("Active")); 
                    return c;
                }
            }
        } catch (SQLException e) {
            System.out.println("Lỗi checkEmailCustomerExist: " + e.getMessage());
        }
        return null; 
    }

    // Kiểm tra xem có tài khoản nào khớp cả Username và Email không
    public Customer checkUsernameAndEmailExist(String username, String email) {
        String sql = "SELECT * FROM Customers WHERE Username = ? AND Email = ?";
        try (PreparedStatement stm = connection.prepareStatement(sql)) {
            stm.setString(1, username);
            stm.setString(2, email);
            try (ResultSet rs = stm.executeQuery()) {
                if (rs.next()) {
                    Customer c = new Customer();
                    c.setId(rs.getInt("Id"));
                    c.setFullName(rs.getString("FullName"));
                    c.setEmail(rs.getString("Email"));
                    c.setUsername(rs.getString("Username"));
                    c.setActive(rs.getInt("Active"));
                    return c;
                }
            }
        } catch (SQLException e) {
            System.out.println("Lỗi checkUsernameAndEmailExist: " + e.getMessage());
        }
        return null;
    }

    // Hàm cập nhật mật khẩu mới
    public boolean updatePasswordByEmail(String email, String newPassword) {
        String sql = "UPDATE Customers SET PasswordHash = ? WHERE Email = ?";
        try (PreparedStatement stm = connection.prepareStatement(sql)) {
            stm.setString(1, newPassword);
            stm.setString(2, email);
            return stm.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Lỗi updatePasswordByEmail: " + e.getMessage());
        }
        return false;
    }

    // =========================================================================
    // 🔥 ĐOẠN BỔ SUNG MỚI: LẤY THÔNG TIN KHÁCH HÀNG THEO ID ĐỂ TỰ ĐỘNG ĐIỀN FORM
    // =========================================================================
    public Customer getCustomerById(int userId) {
        String sql = "SELECT * FROM Customers WHERE Id = ?";
        try (PreparedStatement st = connection.prepareStatement(sql)) {
            st.setInt(1, userId);
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) {
                    Customer c = new Customer();
                    c.setId(rs.getInt("Id"));
                    c.setFullName(rs.getNString("FullName"));
                    c.setPhone(rs.getString("Phone"));
                    c.setEmail(rs.getString("Email"));
                    c.setUsername(rs.getString("Username"));
                    c.setActive(rs.getInt("Active"));
                    return c;
                }
            }
        } catch (SQLException e) {
            System.out.println("Lỗi getCustomerById: " + e.getMessage());
        }
        return null;
    }
}