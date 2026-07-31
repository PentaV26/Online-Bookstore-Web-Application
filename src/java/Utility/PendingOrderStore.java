package Utility;

import Models.PendingOrder;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Kho lưu tạm (in-memory) các đơn hàng đang chờ khách xác nhận qua email.
 *
 * Không tạo bảng Database mới: mỗi đơn hàng chỉ thật sự được ghi vào
 * Database (thông qua OrderDAO.insertOrder) SAU KHI khách bấm vào link
 * xác nhận được gửi tới Gmail của họ.
 *
 * Token hết hạn sau 30 phút để tránh rác bộ nhớ nếu khách không xác nhận.
 */
public class PendingOrderStore {

    private static final Map<String, PendingOrder> STORE = new ConcurrentHashMap<>();
    private static final long EXPIRE_MS = 30 * 60 * 1000L; // 30 phút

    private PendingOrderStore() {
    }

    /**
     * Lưu 1 đơn hàng đang chờ xác nhận và trả về token duy nhất dùng cho link email.
     */
    public static String save(PendingOrder order) {
        String token = UUID.randomUUID().toString().replace("-", "");
        order.setToken(token);
        order.setCreatedAt(System.currentTimeMillis());
        STORE.put(token, order);
        return token;
    }

    /**
     * Lấy đơn hàng theo token. Trả về null nếu token không tồn tại hoặc đã hết hạn.
     */
    public static PendingOrder get(String token) {
        if (token == null || token.isEmpty()) {
            return null;
        }
        PendingOrder order = STORE.get(token);
        if (order == null) {
            return null;
        }
        if (System.currentTimeMillis() - order.getCreatedAt() > EXPIRE_MS) {
            STORE.remove(token);
            return null;
        }
        return order;
    }

    /**
     * Xóa đơn hàng khỏi kho tạm (sau khi đã xác nhận thành công hoặc bị hủy).
     */
    public static void remove(String token) {
        if (token != null) {
            STORE.remove(token);
        }
    }
}
