package Models;

import java.util.List;

/**
 * Đại diện cho 1 đơn hàng đang chờ khách xác nhận qua email trước khi
 * được ghi chính thức vào Database (bảng Orders / OrderDetails).
 *
 * Đối tượng này chỉ được lưu tạm trong bộ nhớ (xem Utility.PendingOrderStore),
 * không đụng chạm tới cấu trúc Database hiện có.
 */
public class PendingOrder {

    private String token;
    private int customerId;
    private String checkoutType; // "CART" hoặc "BUYNONG"
    private List<Item> items;

    private String fullName;
    private String phone;
    private String address;
    private String paymentMethod;
    private double totalMoney;

    private long createdAt;

    // Thông tin QR / chuyển khoản (chỉ có khi paymentMethod = BANKING) để hiển thị lại
    // sau khi khách xác nhận thành công qua email.
    private String qrCodeUrl;
    private String bankId;
    private String accountNo;
    private String accountName;
    private String description;

    public PendingOrder() {
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public String getCheckoutType() {
        return checkoutType;
    }

    public void setCheckoutType(String checkoutType) {
        this.checkoutType = checkoutType;
    }

    public List<Item> getItems() {
        return items;
    }

    public void setItems(List<Item> items) {
        this.items = items;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public double getTotalMoney() {
        return totalMoney;
    }

    public void setTotalMoney(double totalMoney) {
        this.totalMoney = totalMoney;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public String getQrCodeUrl() {
        return qrCodeUrl;
    }

    public void setQrCodeUrl(String qrCodeUrl) {
        this.qrCodeUrl = qrCodeUrl;
    }

    public String getBankId() {
        return bankId;
    }

    public void setBankId(String bankId) {
        this.bankId = bankId;
    }

    public String getAccountNo() {
        return accountNo;
    }

    public void setAccountNo(String accountNo) {
        this.accountNo = accountNo;
    }

    public String getAccountName() {
        return accountName;
    }

    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
