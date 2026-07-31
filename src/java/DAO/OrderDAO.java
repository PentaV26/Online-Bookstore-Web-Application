/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/**
 *
 * @author Tran Quang Tu
 */
package DAO;

import DAL.DBContext;
import Models.Cart;
import Models.Customer;
import Models.Item;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class OrderDAO extends DBContext {

    // Hàm lưu toàn bộ đơn hàng và giỏ hàng vào Database
    public void insertOrder(Customer customer, Cart cart, String note) {
        try {
            // Tắt tự động commit để làm Transaction
            connection.setAutoCommit(false);

            // 1. Chèn dữ liệu vào bảng Orders
            String sqlOrder = "INSERT INTO [Orders] (customer_id, total_money, note, created_at) VALUES (?, ?, ?, GETDATE())";
            PreparedStatement psOrder = connection.prepareStatement(sqlOrder, Statement.RETURN_GENERATED_KEYS);
            psOrder.setInt(1, customer.getId());
            psOrder.setDouble(2, cart.getTotalMoney());
            psOrder.setString(3, note);
            psOrder.executeUpdate();

            // Lấy ID tự sinh của Order vừa chèn thành công
            ResultSet rs = psOrder.getGeneratedKeys();
            int orderId = 0;
            if (rs.next()) {
                orderId = rs.getInt(1);
            }

            // 2. Chèn dữ liệu vào bảng OrderDetails & Trừ kho (nếu có)
            String sqlDetail = "INSERT INTO [OrderDetails] (order_id, product_id, quantity, price) VALUES (?, ?, ?, ?)";
            PreparedStatement psDetail = connection.prepareStatement(sqlDetail);

            for (Item item : cart.getItems()) {
                psDetail.setInt(1, orderId);
                psDetail.setInt(2, item.getProduct().getId());
                psDetail.setInt(3, item.getQuantity());
                psDetail.setDouble(4, item.getPrice());
                psDetail.addBatch(); // Gom lệnh lại
            }
            psDetail.executeBatch(); // Chạy đồng loạt các dòng chi tiết

            // Nếu chạy đến đây suôn sẻ, tiến hành lưu thật vào DB
            connection.commit();
        } catch (SQLException ex) {
            try {
                connection.rollback(); // Lỗi thì hủy bỏ toàn bộ tiến trình trên
            } catch (SQLException e) {
                e.printStackTrace();
            }
            ex.printStackTrace();
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}