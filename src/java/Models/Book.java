package Models;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Model ánh xạ bảng Books trong Database.
 * Bổ sung thêm các thuộc tính JOIN (categoryName, authorNames)
 * và các hàm tiện ích để hiển thị trạng thái tồn kho trên JSP.
 * Author: Nhat Minh (book-management module)
 */
public class Book {

    // ==================== Thuộc tính ánh xạ từ bảng Books ====================
    private long id;
    private String code;
    private String title;
    private String isbn;
    private BigDecimal price;
    private int stockQty;
    private int minStock;
    private String coverUrl;
    private String description;
    private String status; // Trạng thái kinh doanh: 'ACTIVE' hoặc khác
    private long categoryId;

    // ==================== Thuộc tính bổ sung (từ JOIN) ====================
    private String categoryName; // JOIN từ bảng Categories
    private String authorNames; // STRING_AGG từ bảng Authors (ví dụ: "Robert C. Martin, Kent Beck")

    // ==================== Constructors ====================

    public Book() {
    }

    public Book(long id, String code, String title, BigDecimal price, int stockQty,
            int minStock, String coverUrl, String status, long categoryId,
            String categoryName, String authorNames) {
        this.id = id;
        this.code = code;
        this.title = title;
        this.price = price;
        this.stockQty = stockQty;
        this.minStock = minStock;
        this.coverUrl = coverUrl;
        this.status = status;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.authorNames = authorNames;
    }

    // ==================== Hàm tiện ích (dùng trong JSP) ====================

    /**
     * Tính trạng thái tồn kho dựa trên StockQty và MinStock.
     * 
     * @return "OUT_OF_STOCK" | "LOW_STOCK" | "IN_STOCK"
     */
    public String getStockStatus() {
        if (stockQty == 0) {
            return "OUT_OF_STOCK";
        } else if (stockQty <= minStock) {
            return "LOW_STOCK";
        } else {
            return "IN_STOCK";
        }
    }

    /**
     * Nhãn tiếng Việt cho trạng thái tồn kho (hiển thị trong Badge).
     */
    public String getStockStatusLabel() {
        switch (getStockStatus()) {
            case "OUT_OF_STOCK":
                return "Hết hàng";
            case "LOW_STOCK":
                return "Sắp hết";
            default:
                return "Còn hàng";
        }
    }

    /**
     * CSS class cho Badge tương ứng với trạng thái tồn kho.
     * Khớp với class đã định nghĩa trong book-management.css.
     */
    public String getStockBadgeClass() {
        switch (getStockStatus()) {
            case "OUT_OF_STOCK":
                return "badge-danger";
            case "LOW_STOCK":
                return "badge-warning";
            default:
                return "badge-success";
        }
    }

    /**
     * Giá tiền được format theo định dạng Việt Nam (ví dụ: "450,000 đ").
     */
    public String getFormattedPrice() {
        if (price == null)
            return "0 đ";
        NumberFormat formatter = NumberFormat.getInstance(new Locale("vi", "VN"));
        return formatter.format(price) + " đ";
    }

    // ==================== Getters & Setters ====================

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getStockQty() {
        return stockQty;
    }

    public void setStockQty(int stockQty) {
        this.stockQty = stockQty;
    }

    public int getMinStock() {
        return minStock;
    }

    public void setMinStock(int minStock) {
        this.minStock = minStock;
    }

    public String getCoverUrl() {
        return coverUrl;
    }

    public void setCoverUrl(String coverUrl) {
        this.coverUrl = coverUrl;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(long categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getAuthorNames() {
        return authorNames;
    }

    public void setAuthorNames(String authorNames) {
        this.authorNames = authorNames;
    }

    @Override
    public String toString() {
        return "Book{id=" + id + ", code='" + code + "', title='" + title + "'}";
    }
}
