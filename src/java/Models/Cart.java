/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Models;

/**
 *
 * @author Tran Quang Tu
 */
import java.util.ArrayList;
import java.util.List;

public class Cart {
    private List<Item> items;

    public Cart() {
        items = new ArrayList<>();
    }

    public List<Item> getItems() {
        return items;
    }

    // Lấy 1 item từ giỏ bằng ID sản phẩm
    private Item getItemById(int id) {
        for (Item i : items) {
            if (i.getProduct().getId() == id) {
                return i;
            }
        }
        return null;
    }

    // Thêm sản phẩm vào giỏ
    public void addItem(Item t) {
        Item m = getItemById(t.getProduct().getId());
        if (m != null) {
            m.setQuantity(m.getQuantity() + t.getQuantity());
        } else {
            items.add(t);
        }
    }

    // Sửa số lượng sản phẩm
    public void updateQuantity(int id, int quantity) {
        Item m = getItemById(id);
        if (m != null) {
            if (quantity <= 0) {
                items.remove(m);
            } else {
                m.setQuantity(quantity);
            }
        }
    }

    // Xóa sản phẩm khỏi giỏ
    public void removeItem(int id) {
        Item m = getItemById(id);
        if (m != null) {
            items.remove(m);
        }
    }

    // Tính tổng tiền giỏ hàng
    public double getTotalMoney() {
        double total = 0;
        for (Item i : items) {
            total += (i.getQuantity() * i.getPrice());
        }
        return total;
    }
}
