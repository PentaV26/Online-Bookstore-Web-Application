package Controllers;

import DAO.OrderDAO;
import DAO.ProductDAO;
import DAO.UserDAO;
import Models.Cart;
import Models.Customer;
import Models.Item;
import Models.PendingOrder;
import Models.Product;
import Models.User;
import Utility.EmailUtils;
import Utility.PendingOrderStore;
import jakarta.mail.MessagingException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet(name = "CheckoutServlet", urlPatterns = {"/checkout/*"})
public class CheckoutServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        // 1. KIỂM TRA ĐĂNG NHẬP
        HttpSession session = req.getSession(); // Lấy hoặc tạo session để giữ thông tin chuyển hướng
        User currentUser = (User) session.getAttribute("currentUser");

        if (currentUser == null) {
            // --- ĐOẠN ĐỔI LUỒNG: Lưu lại trang thanh toán dở dang kèm tham số ---
            String currentUrl = req.getContextPath() + "/checkout";
            String pathInfo = req.getPathInfo();
            if (pathInfo != null) {
                currentUrl += pathInfo;
            }
            if (req.getQueryString() != null) {
                currentUrl += "?" + req.getQueryString();
            }
            session.setAttribute("redirectUrl", currentUrl);

            req.setAttribute("error", "Bạn cần đăng nhập trước khi tiến hành thanh toán!");
            req.getRequestDispatcher("/login.jsp").forward(req, resp);
            return;
        }

        // 2. PHÂN TÍCH ĐƯỜNG DẪN URL
        String path = req.getPathInfo();
        if (path == null || path.equals("/")) {
            path = "/view";
        }

        // 3. XỬ LÝ KHI KHÁCH BẤM VÀO LINK XÁC NHẬN ĐƠN HÀNG TỪ GMAIL
        if (path.equals("/confirm")) {
            handleConfirm(req, resp, session, currentUser);
            return;
        }

        // 4. XỬ LÝ KHI VÀO TRANG XEM HÓA ĐƠN THANH TOÁN
        if (path.equals("/view")) {
            ProductDAO pDao = new ProductDAO();
            UserDAO userDao = new UserDAO();
            double totalMoney = 0;

            try {
                Customer customerInfo = userDao.getCustomerById(currentUser.getId());
                req.setAttribute("customerInfo", customerInfo);
            } catch (Exception e) {
                System.out.println("Lỗi lấy thông tin khách hàng auto-fill: " + e.getMessage());
            }

            // Trường hợp 1: Luồng "Mua Ngay"
            String buyNowIdParam = req.getParameter("buyNowId");
            String buyNowQtyParam = req.getParameter("buyNowQty");

            if (buyNowIdParam != null && buyNowQtyParam != null) {
                try {
                    int pId = Integer.parseInt(buyNowIdParam);
                    int qty = Integer.parseInt(buyNowQtyParam);
                    Product prod = pDao.getProductById(pId);

                    if (prod != null) {
                        req.setAttribute("checkoutType", "BUYNONG");
                        req.setAttribute("singleProdName", prod.getName());
                        req.setAttribute("singleProdQty", qty);
                        totalMoney = prod.getPrice() * qty;
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Lỗi parse dữ liệu mua ngay: " + e.getMessage());
                }
            } else {
                // Trường hợp 2: Luồng đi từ trang Giỏ hàng
                Object cartObj = session.getAttribute("cart");
                if (cartObj != null) {
                    req.setAttribute("checkoutType", "CART");
                    try {
                        java.lang.reflect.Method method = cartObj.getClass().getMethod("getTotalMoney");
                        Object res = method.invoke(cartObj);
                        if (res instanceof Number) {
                            totalMoney = ((Number) res).doubleValue();
                        }
                    } catch (Exception e) {
                        System.out.println("Lấy tổng tiền từ Cart Session thất bại: " + e.getMessage());
                    }
                }
            }

            req.setAttribute("totalCheckoutMoney", totalMoney);
            req.getRequestDispatcher("/checkout.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        HttpSession session = req.getSession();
        User currentUser = (User) session.getAttribute("currentUser");

        if (currentUser == null) {
            req.setAttribute("error", "Bạn cần đăng nhập trước khi tiến hành thanh toán!");
            req.getRequestDispatcher("/login.jsp").forward(req, resp);
            return;
        }

        String fullName = req.getParameter("fullName");
        String phone = req.getParameter("phone");
        String address = req.getParameter("address");
        String paymentMethod = req.getParameter("paymentMethod");
        String checkoutType = req.getParameter("typeCheckout");

        double finalPrice = 0;
        List<Item> orderItems = new ArrayList<>();

        if ("BUYNONG".equals(checkoutType)) {
            String buyNowIdParam = req.getParameter("buyNowId");
            String buyNowQtyParam = req.getParameter("buyNowQty");
            if (buyNowIdParam != null && buyNowQtyParam != null) {
                try {
                    int pId = Integer.parseInt(buyNowIdParam);
                    int qty = Integer.parseInt(buyNowQtyParam);
                    ProductDAO pDao = new ProductDAO();
                    Product prod = pDao.getProductById(pId);
                    if (prod != null) {
                        finalPrice = prod.getPrice() * qty;
                        orderItems.add(new Item(prod, qty, prod.getPrice()));
                    }
                } catch (Exception e) {
                    System.out.println("Lỗi tính tiền mua ngay ở doPost: " + e.getMessage());
                }
            }
        } else {
            Object cartObj = session.getAttribute("cart");
            if (cartObj instanceof Cart) {
                Cart cart = (Cart) cartObj;
                finalPrice = cart.getTotalMoney();
                orderItems.addAll(cart.getItems());
            }
        }

        // Đẩy giá trị tổng tiền và phương thức thanh toán sang cho file JSP xử lý hiển thị giao diện phù hợp
        req.setAttribute("totalCheckoutMoney", finalPrice);
        req.setAttribute("paymentMethod", paymentMethod);

        if (orderItems.isEmpty()) {
            req.setAttribute("confirmError", "Không tìm thấy sản phẩm nào để đặt hàng. Vui lòng thử lại.");
            req.getRequestDispatcher("/checkout.jsp").forward(req, resp);
            return;
        }

        // Đóng gói đơn hàng lại thành PendingOrder, CHƯA ghi vào Database vội
        PendingOrder pending = new PendingOrder();
        pending.setCustomerId(currentUser.getId());
        pending.setCheckoutType(checkoutType);
        pending.setItems(orderItems);
        pending.setFullName(fullName);
        pending.setPhone(phone);
        pending.setAddress(address);
        pending.setPaymentMethod(paymentMethod);
        pending.setTotalMoney(finalPrice);

        // NẾU CHỌN THANH TOÁN CHUYỂN KHOẢN THÌ GENERATE MÃ QR ĐỂ HIỂN THỊ LẠI SAU KHI XÁC NHẬN
        if ("BANKING".equals(paymentMethod)) {
            String orderIdText = String.valueOf(System.currentTimeMillis() % 100000);
            String bankId = "tpb";
            String accountNo = "66868287005";
            String accountName = "TRAN QUANG TU";
            String description = "MewaBooks thanh toan don hang " + orderIdText;

            try {
                String encodedDesc = java.net.URLEncoder.encode(description, "UTF-8");
                String encodedName = java.net.URLEncoder.encode(accountName, "UTF-8");

                String qrCodeUrl = "https://img.vietqr.io/image/" + bankId + "-" + accountNo + "-compact.jpg"
                        + "?amount=" + (long) finalPrice
                        + "&addInfo=" + encodedDesc
                        + "&accountName=" + encodedName;

                pending.setQrCodeUrl(qrCodeUrl);
                pending.setBankId(bankId.toUpperCase());
                pending.setAccountNo("6686 8287 005");
                pending.setAccountName(accountName);
                pending.setDescription(description);

                req.setAttribute("qrCodeUrl", qrCodeUrl);
                req.setAttribute("bankId", bankId.toUpperCase());
                req.setAttribute("accountNo", "6686 8287 005");
                req.setAttribute("accountName", accountName);
                req.setAttribute("description", description);

            } catch (java.io.UnsupportedEncodingException e) {
                System.out.println("Lỗi tạo mã QR VietQR: " + e.getMessage());
            }
        }

        // Lấy email Gmail của khách để gửi thư xác nhận
        UserDAO userDao = new UserDAO();
        Customer customerInfo = null;
        try {
            customerInfo = userDao.getCustomerById(currentUser.getId());
        } catch (Exception e) {
            System.out.println("Lỗi lấy thông tin khách hàng để gửi mail: " + e.getMessage());
        }

        if (customerInfo == null || customerInfo.getEmail() == null || customerInfo.getEmail().isBlank()) {
            req.setAttribute("confirmError", "Tài khoản của bạn chưa có Email hợp lệ để gửi xác nhận đơn hàng. Vui lòng cập nhật Email trong hồ sơ cá nhân trước khi đặt hàng.");
            req.getRequestDispatcher("/checkout.jsp").forward(req, resp);
            return;
        }

        String token = PendingOrderStore.save(pending);

        String confirmUrl = req.getScheme() + "://" + req.getServerName() + ":" + req.getServerPort()
                + req.getContextPath() + "/checkout/confirm?token=" + token;

        StringBuilder summary = new StringBuilder();
        summary.append("<p style=\"margin:0;\">Người nhận: ").append(fullName).append("</p>");
        summary.append("<p style=\"margin:4px 0 0 0;\">SĐT: ").append(phone).append("</p>");
        summary.append("<p style=\"margin:4px 0 0 0;\">Địa chỉ: ").append(address).append("</p>");

        try {
            EmailUtils.sendOrderConfirmation(customerInfo.getEmail(), customerInfo.getFullName(),
                    summary.toString(), finalPrice, confirmUrl);
        } catch (MessagingException e) {
            System.out.println("Lỗi gửi mail xác nhận đơn hàng: " + e.getMessage());
            PendingOrderStore.remove(token);
            req.setAttribute("confirmError", "Gửi email xác nhận thất bại. Vui lòng thử lại sau.");
            req.getRequestDispatcher("/checkout.jsp").forward(req, resp);
            return;
        }

        // Chưa đặt hàng thành công - chỉ mới gửi mail chờ khách xác nhận
        req.setAttribute("awaitingConfirmation", true);
        req.setAttribute("confirmEmail", maskEmail(customerInfo.getEmail()));
        req.getRequestDispatcher("/checkout.jsp").forward(req, resp);
    }

    // Xử lý khi khách bấm vào link "XÁC NHẬN ĐẶT HÀNG" trong Gmail
    private void handleConfirm(HttpServletRequest req, HttpServletResponse resp, HttpSession session, User currentUser)
            throws ServletException, IOException {

        String token = req.getParameter("token");
        PendingOrder pending = PendingOrderStore.get(token);

        if (pending == null) {
            req.setAttribute("confirmError", "Link xác nhận không hợp lệ hoặc đã hết hạn (quá 30 phút). Vui lòng đặt hàng lại.");
            req.getRequestDispatcher("/checkout.jsp").forward(req, resp);
            return;
        }

        if (pending.getCustomerId() != currentUser.getId()) {
            req.setAttribute("confirmError", "Bạn không có quyền xác nhận đơn hàng này. Vui lòng đăng nhập đúng tài khoản đã đặt hàng.");
            req.getRequestDispatcher("/checkout.jsp").forward(req, resp);
            return;
        }

        try {
            UserDAO userDao = new UserDAO();
            Customer customer = userDao.getCustomerById(pending.getCustomerId());

            Cart cart = new Cart();
            for (Item item : pending.getItems()) {
                cart.addItem(item);
            }

            String note = "Người nhận: " + pending.getFullName()
                    + " | SĐT: " + pending.getPhone()
                    + " | Địa chỉ: " + pending.getAddress()
                    + " | Thanh toán: " + pending.getPaymentMethod();

            OrderDAO orderDao = new OrderDAO();
            orderDao.insertOrder(customer, cart, note);

        } catch (Exception e) {
            System.out.println("Lỗi ghi nhận đơn hàng sau khi xác nhận: " + e.getMessage());
            req.setAttribute("confirmError", "Có lỗi xảy ra khi ghi nhận đơn hàng. Vui lòng thử lại hoặc liên hệ hỗ trợ.");
            req.getRequestDispatcher("/checkout.jsp").forward(req, resp);
            return;
        }

        PendingOrderStore.remove(token);

        if ("CART".equals(pending.getCheckoutType())) {
            session.removeAttribute("cart");
        }

        req.setAttribute("orderSuccess", true);
        req.setAttribute("totalCheckoutMoney", pending.getTotalMoney());
        req.setAttribute("paymentMethod", pending.getPaymentMethod());

        if (pending.getQrCodeUrl() != null) {
            req.setAttribute("qrCodeUrl", pending.getQrCodeUrl());
            req.setAttribute("bankId", pending.getBankId());
            req.setAttribute("accountNo", pending.getAccountNo());
            req.setAttribute("accountName", pending.getAccountName());
            req.setAttribute("description", pending.getDescription());
        }

        req.getRequestDispatcher("/checkout.jsp").forward(req, resp);
    }

    // Che bớt email khi hiển thị lên giao diện cho an toàn, ví dụ: ab***@gmail.com
    private String maskEmail(String email) {
        if (email == null || !email.contains("@")) {
            return email;
        }
        String[] parts = email.split("@", 2);
        String namePart = parts[0];
        if (namePart.length() <= 2) {
            return namePart + "***@" + parts[1];
        }
        return namePart.substring(0, 2) + "***@" + parts[1];
    }
}
