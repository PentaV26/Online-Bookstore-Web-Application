package Utility;

import jakarta.activation.DataHandler;
import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.util.ByteArrayDataSource;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.util.Random;

public class EmailUtils {

    // 🛠️ SỬA LỖI FONT: Ép toàn bộ JavaMail trong ứng dụng mặc định dùng charset UTF-8
    // cho mọi phần không khai báo charset rõ ràng (lớp an toàn phụ, phòng trường hợp code
    // khác trong dự án gọi JavaMail mà quên truyền charset).
    static {
        System.setProperty("mail.mime.charset", "UTF-8");
    }

    // 🌟 ĐIỀN CHÍNH XÁC THÔNG TIN GMAIL TỔNG ĐÀI CỦA BẠN VÀO ĐÂY (Chỉ cần điền 1 nơi duy nhất này thôi)
    private static final String FROM_EMAIL = "dangtrieulmht@gmail.com";
    private static final String APP_PASSWORD = "rlvlpxzsppiptxpg"; // Mật khẩu ứng dụng 16 ký tự viết liền không dấu cách

    // Hàm sinh mã ngẫu nhiên 6 chữ số
    public static String generateOTP() {
        Random random = new Random();
        int number = 100000 + random.nextInt(900000);
        return String.valueOf(number);
    }

    // 🛠️ SỬA LỖI FONT TẬN GỐC: Thay vì gọi message.setContent(String, String) và để cho
    // JavaMail tự đoán/convert charset lúc gửi (đôi khi bị lỗi dùng nhầm charset mặc định
    // của hệ điều hành/server thay vì UTF-8, làm ký tự có dấu tiếng Việt vỡ thành "?"),
    // ta TỰ TAY chuyển chuỗi HTML thành mảng byte UTF-8 trước, rồi đóng gói vào
    // ByteArrayDataSource với charset khai báo rõ ràng. Cách này loại bỏ hoàn toàn khả năng
    // JavaMail dùng sai charset vì ta đã kiểm soát toàn bộ luồng byte ngay từ đầu.
    private static void setHtmlContentUtf8(MimeMessage message, String htmlContent) throws MessagingException {
        byte[] contentBytes = htmlContent.getBytes(StandardCharsets.UTF_8);
        ByteArrayDataSource dataSource = new ByteArrayDataSource(contentBytes, "text/html; charset=UTF-8");
        message.setDataHandler(new DataHandler(dataSource));
        // Base64 là mã hóa an toàn tuyệt đối cho dữ liệu 8-bit (tiếng Việt có dấu) khi truyền qua SMTP.
        message.setHeader("Content-Transfer-Encoding", "base64");
    }

    // Hàm xử lý kết nối server Google và gửi mail chứa OTP đến biến động 'toEmail'
    public static void sendOTP(String toEmail, String otp) throws MessagingException {
        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");

        Authenticator auth = new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(FROM_EMAIL, APP_PASSWORD);
            }
        };

        Session session = Session.getInstance(props, auth);

        try {
            // Sử dụng MimeMessage chuẩn của jakarta.mail
            MimeMessage message = new MimeMessage(session);

            // 🛠️ SỬA LỖI FONT NGƯỜI GỬI: Thêm hẳn mã hóa "UTF-8" vào đây
            message.setFrom(new InternetAddress(FROM_EMAIL, "HỆ THỐNG BOOKSTORE", "UTF-8"));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));

            // 🛠️ SỬA LỖI FONT TIÊU ĐỀ: Ép mã hóa UTF-8 cho tiêu đề thư
            message.setSubject("Mã Xác Thực OTP Cấp Lại Mật Khẩu", "UTF-8");

            // ✨ THIẾT KẾ LẠI GIAO DIỆN EMAIL (Đẹp, hiện đại, bo góc chuẩn UI)
            String htmlContent = "<div style=\"max-width: 500px; margin: 20px auto; font-family: 'Segoe UI', Arial, sans-serif; border-radius: 12px; overflow: hidden; box-shadow: 0 4px 15px rgba(0,0,0,0.1); border: 1px solid #e1e8ed;\">"
                    + "  <div style=\"background-color: #007bff; padding: 25px; text-align: center;\">"
                    + "    <h2 style=\"color: #ffffff; margin: 0; font-size: 22px; font-weight: 600; letter-spacing: 0.5px;\">Khôi Phục Mật Khẩu</h2>"
                    + "  </div>"
                    + "  <div style=\"padding: 30px; background-color: #ffffff; color: #333333; line-height: 1.6;\">"
                    + "    <p style=\"font-size: 15px; margin-top: 0;\">Xin chào,</p>"
                    + "    <p style=\"font-size: 15px;\">Chúng tôi nhận được yêu cầu cấp lại mật khẩu cho tài khoản của bạn. Vui lòng sử dụng mã mã OTP dưới đây để xác thực:</p>"
                    + "    "
                    + "    <div style=\"text-align: center; margin: 30px 0;\">"
                    + "      <div style=\"display: inline-block; background-color: #f8f9fa; border: 2px dashed #007bff; padding: 12px 30px; font-size: 32px; font-weight: bold; color: #dc3545; letter-spacing: 6px; border-radius: 8px; text-shadow: 1px 1px 0px #fff;\">"
                    + otp
                    + "      </div>"
                    + "    </div>"
                    + "    "
                    + "    <p style=\"font-size: 13px; color: #6c757d; margin-bottom: 0; background-color: #fff3cd; color: #856404; padding: 10px; border-radius: 6px; border-left: 4px solid #ffeeba;\">"
                    + "      ⚠️ <strong>Lưu ý:</strong> Mã này có hiệu lực trong vòng 5 phút. Tuyệt đối không chia sẻ mã này với bất kỳ ai để đảm bảo an toàn tài khoản."
                    + "    </p>"
                    + "  </div>"
                    + "  <div style=\"background-color: #f8f9fa; padding: 15px; text-align: center; font-size: 12px; color: #6c757d; border-top: 1px solid #e1e8ed;\">"
                    + "    © 2026 Bookstore System. All rights reserved."
                    + "  </div>"
                    + "</div>";

            // 🛠️ CHỐNG LỖI FONT NỘI DUNG: Tự tay ép byte UTF-8, không cho JavaMail tự đoán charset
            setHtmlContentUtf8(message, htmlContent);

            Transport.send(message);
            System.out.println("👉 Đã gửi OTP thành công với giao diện mới!");

        } catch (Exception e) {
            e.printStackTrace();
            throw new MessagingException("Lỗi gửi mail: " + e.getMessage());
        }
    }

    // Hàm gửi email yêu cầu xác nhận đơn hàng trước khi chốt đơn thật sự vào hệ thống
    public static void sendOrderConfirmation(String toEmail, String customerName, String orderSummary,
            double totalMoney, String confirmUrl) throws MessagingException {
        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");

        Authenticator auth = new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(FROM_EMAIL, APP_PASSWORD);
            }
        };

        Session session = Session.getInstance(props, auth);

        try {
            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(FROM_EMAIL, "MEWABOOKS BOOKSTORE", "UTF-8"));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject("Xác Nhận Đơn Hàng MewaBooks", "UTF-8");

            String formattedMoney = String.format("%,.0f", totalMoney) + " đ";

            String htmlContent = "<div style=\"max-width: 550px; margin: 20px auto; font-family: 'Segoe UI', Arial, sans-serif; border-radius: 12px; overflow: hidden; box-shadow: 0 4px 15px rgba(0,0,0,0.1); border: 1px solid #e1e8ed;\">"
                    + "  <div style=\"background-color: #007bff; padding: 25px; text-align: center;\">"
                    + "    <h2 style=\"color: #ffffff; margin: 0; font-size: 22px; font-weight: 600;\">Xác Nhận Đơn Hàng</h2>"
                    + "  </div>"
                    + "  <div style=\"padding: 30px; background-color: #ffffff; color: #333333; line-height: 1.6;\">"
                    + "    <p style=\"font-size: 15px; margin-top: 0;\">Xin chào " + (customerName != null ? customerName : "") + ",</p>"
                    + "    <p style=\"font-size: 15px;\">Bạn vừa đặt một đơn hàng tại MewaBooks. Vui lòng bấm vào nút bên dưới để xác nhận và hoàn tất đơn hàng:</p>"
                    + "    <div style=\"background-color: #f8f9fa; border-radius: 8px; padding: 15px; margin: 20px 0; font-size: 14px;\">"
                    + (orderSummary != null ? orderSummary : "")
                    + "      <p style=\"margin: 10px 0 0 0; font-weight: bold;\">Tổng tiền: <span style=\"color: #dc3545;\">" + formattedMoney + "</span></p>"
                    + "    </div>"
                    + "    <div style=\"text-align: center; margin: 30px 0;\">"
                    + "      <a href=\"" + confirmUrl + "\" style=\"display: inline-block; background-color: #28a745; color: #ffffff; text-decoration: none; padding: 14px 36px; font-size: 16px; font-weight: bold; border-radius: 8px;\">XÁC NHẬN ĐẶT HÀNG</a>"
                    + "    </div>"
                    + "    <p style=\"font-size: 13px; color: #6c757d; margin-bottom: 0; background-color: #fff3cd; color: #856404; padding: 10px; border-radius: 6px; border-left: 4px solid #ffeeba;\">"
                    + "      ⚠️ <strong>Lưu ý:</strong> Link xác nhận có hiệu lực trong vòng 30 phút. Đơn hàng chỉ được ghi nhận vào hệ thống sau khi bạn xác nhận qua email này. Nếu không phải bạn thực hiện thao tác đặt hàng này, vui lòng bỏ qua email."
                    + "    </p>"
                    + "  </div>"
                    + "  <div style=\"background-color: #f8f9fa; padding: 15px; text-align: center; font-size: 12px; color: #6c757d; border-top: 1px solid #e1e8ed;\">"
                    + "    © 2026 MewaBooks Bookstore. All rights reserved."
                    + "  </div>"
                    + "</div>";

            // 🛠️ CHỐNG LỖI FONT NỘI DUNG: Tự tay ép byte UTF-8, không cho JavaMail tự đoán charset
            setHtmlContentUtf8(message, htmlContent);

            Transport.send(message);
            System.out.println("👉 Đã gửi email xác nhận đơn hàng thành công!");

        } catch (Exception e) {
            e.printStackTrace();
            throw new MessagingException("Lỗi gửi mail xác nhận đơn hàng: " + e.getMessage());
        }
    }
}
