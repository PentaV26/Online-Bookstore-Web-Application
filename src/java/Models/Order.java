
/**
 *
 * @author Tran Quang Tu
 */
package Models;

import java.sql.Timestamp;

public class Order {
    private int id;
    private int customerId; // Liên kết với bảng Customer
    private double totalMoney;
    private String note;
    private Timestamp createdAt;

    public Order() {
    }

    public Order(int customerId, double totalMoney, String note) {
        this.customerId = customerId;
        this.totalMoney = totalMoney;
        this.note = note;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }
    public double getTotalMoney() { return totalMoney; }
    public void setTotalMoney(double totalMoney) { this.totalMoney = totalMoney; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}