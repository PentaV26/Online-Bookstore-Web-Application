<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Thanh Toán Đơn Hàng - MEWABOOKS</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
        <style>
            body {
                background-color: #121212;
                color: #e0e0e0;
                font-family: 'Segoe UI', sans-serif;
            }
            .navbar {
                background-color: #1e1e1e !important;
                border-bottom: 1px solid #2d2d2d;
                height: 70px;
            }
            .navbar-brand {
                font-weight: 800;
                color: #ffc107 !important;
            }
            .checkout-card {
                background-color: #1e1e1e;
                border: 1px solid #2d2d2d;
                border-radius: 15px;
            }
            
            /* Ép chữ hiển thị màu trắng rõ ràng khi gõ vào ô nhập liệu trên nền đen */
            .form-control, .form-select {
                background-color: #2d2d2d !important;
                border: 1px solid #3d3d3d !important;
                color: #ffffff !important;
            }
            
            /* Đảm bảo khi bấm chuột vào (focus) nền và chữ không bị đổi màu lỗi */
            .form-control:focus, .form-select:focus {
                background-color: #333333 !important;
                color: #ffffff !important;
                border-color: #ffc107 !important;
                box-shadow: none !important;
            }
            
            /* Giữ cho chữ gợi ý (placeholder) có màu xám mờ vừa phải, dễ nhìn */
            .form-control::placeholder {
                color: #888888 !important;
            }
            
            .btn-order {
                background-color: #ffc107;
                color: #121212;
                font-weight: 700;
                transition: all 0.2s;
            }
            .btn-order:hover {
                background-color: #e0a800;
                color: #121212;
            }
            .back-link {
                color: #aaa;
                transition: color 0.2s;
                text-decoration: none;
                font-weight: 600;
            }
            .back-link:hover {
                color: #ffc107;
            }
            .invoice-box {
                background-color: #1a1a1a;
                border: 1px solid #2d2d2d;
                border-radius: 10px;
            }

            /* CSS khung chứa QR và Thông tin chuyển khoản - ĐÃ CHUYỂN THÀNH CĂN GIỮA */
            .payment-info-box {
                background-color: #151515;
                border: 1px solid #28a745;
                border-radius: 12px;
                padding: 24px;
                margin-top: 25px;
                text-align: center;
            }
            .qr-container img {
                border: 6px solid #fff;
                border-radius: 10px;
                max-width: 190px;
                box-shadow: 0 4px 15px rgba(0,0,0,0.6);
            }
            /* Định dạng ô hiển thị phương thức thanh toán cố định */
            .static-payment-method {
                background-color: #2d2d2d;
                border: 1px solid #3d3d3d;
                color: #ffffff;
                border-radius: 0.375rem;
            }
            .text-muted {
                color: #e0e0e0 !important;
            }
        </style>
    </head>
    <body>

        <nav class="navbar navbar-expand-lg navbar-dark shadow-sm">
            <div class="container">
                <a class="navbar-brand" href="${pageContext.request.contextPath}/products/home">📚 MEWABOOKS</a>
                <a href="${pageContext.request.contextPath}/products/home" class="back-link"><i class="fa-solid fa-arrow-left me-2"></i>Hủy thanh toán</a>
            </div>
        </nav>

        <div class="container my-5" style="max-width: 850px;">

            <% if (request.getAttribute("awaitingConfirmation") != null && (Boolean)request.getAttribute("awaitingConfirmation")) { %>
            <div class="card checkout-card p-4 p-md-5 text-center shadow-lg border-warning">
                <div class="mb-3">
                    <i class="fa-solid fa-envelope-circle-check text-warning" style="font-size: 60px;"></i>
                </div>
                <h4 class="fw-bold text-white mb-3">Vui lòng kiểm tra Gmail để xác nhận đơn hàng</h4>
                <p class="text-light mb-1">Chúng tôi đã gửi một email xác nhận tới <span class="text-warning fw-bold"><%= request.getAttribute("confirmEmail") %></span></p>
                <p class="text-light">Đơn hàng của bạn <u>chưa được ghi nhận</u> vào hệ thống. Vui lòng mở Gmail và bấm vào nút <b>"XÁC NHẬN ĐẶT HÀNG"</b> trong email để hoàn tất. Link xác nhận có hiệu lực trong 30 phút.</p>
                <div class="mt-4 border-top border-secondary pt-3 d-flex justify-content-center gap-2 flex-wrap">
                    <a href="https://mail.google.com/" target="_blank" class="btn btn-order px-4 py-2 rounded-pill">
                        <i class="fa-brands fa-google me-2"></i>Mở Gmail
                    </a>
                    <a href="${pageContext.request.contextPath}/products/home" class="btn btn-outline-light px-4 py-2 rounded-pill">Tiếp tục mua hàng</a>
                </div>
            </div>
            <% } else if (request.getAttribute("confirmError") != null) { %>
            <div class="card checkout-card p-4 p-md-5 text-center shadow-lg border-danger">
                <div class="mb-3">
                    <i class="fa-solid fa-circle-exclamation text-danger" style="font-size: 60px;"></i>
                </div>
                <h4 class="fw-bold text-white mb-3">Không thể xử lý đơn hàng</h4>
                <p class="text-light"><%= request.getAttribute("confirmError") %></p>
                <div class="mt-4 border-top border-secondary pt-3">
                    <a href="${pageContext.request.contextPath}/products/home" class="btn btn-warning fw-bold px-4 py-2 rounded-pill">Quay về trang chủ</a>
                </div>
            </div>
            <% } else if (request.getAttribute("orderSuccess") != null && (Boolean)request.getAttribute("orderSuccess")) { %>
            <div class="card checkout-card p-4 p-md-5 text-center shadow-lg border-success">
                
                <p class="text-light mt-2">Đơn hàng của bạn đã được ghi nhận vào hệ thống BookStore. Nhân viên sẽ liên hệ sớm nhất!</p>

                <% 
                    // Nhận biết phương thức thanh toán từ request gửi sang
                    String currentMethod = request.getParameter("paymentMethod");
                    if (currentMethod == null) {
                        currentMethod = (String) request.getAttribute("paymentMethod");
                    }
                    
                    if ("BANKING".equals(currentMethod)) { 
                %>
                <%-- GIAO DIỆN CHUYỂN KHOẢN NGÂN HÀNG (BANKING) --%>
                <% if (request.getAttribute("qrCodeUrl") != null) { %>
                <div class="payment-info-box mx-auto" style="max-width: 700px;">
                    <h5 class="text-warning fw-bold text-center mb-4 text-uppercase" style="letter-spacing: 1px;">
                        <i class="fa-solid fa-qrcode me-2"></i>Thông Tin Chuyển Khoản Thanh Toán
                    </h5>

                    <div class="row g-4 align-items-center justify-content-center">
                        <div class="col-md-6 text-light text-md-start text-center" style="font-size: 15.5px; line-height: 1.9; padding-left: 25px;">
                            <p class="mb-2"><strong>Ngân hàng:</strong> <%= request.getAttribute("bankId") %> (TPBank)</p>
                            <p class="mb-2"><strong>Số tài khoản:</strong> <span class="text-warning fw-bold fs-5"><%= request.getAttribute("accountNo") %></span></p>
                            <p class="mb-2"><strong>Chủ tài khoản:</strong> <span class="text-white fw-semibold"><%= request.getAttribute("accountName") %></span></p>
                            <p class="mb-2"><strong>Số tiền cần gạt:</strong> 
                                <span class="text-danger fw-bold fs-5">
                                    <%= String.format("%,.0f", request.getAttribute("totalCheckoutMoney")) %> đ
                                </span>
                            </p>
                            <p class="mb-0"><strong>Nội dung chuyển:</strong> <span class="text-primary fw-bold d-inline-block text-break"><%= request.getAttribute("description") %></span></p>
                        </div>

                        <div class="col-md-5 text-center qr-container">
                            <span class="d-block small text-success fw-bold mb-2"><i class="fa-solid fa-bolt me-1"></i> Quét tự động điền tiền:</span>
                            <img src="<%= request.getAttribute("qrCodeUrl") %>" alt="Mã QR Chuyển Khoản MewaBooks">
                        </div>
                    </div>

                    <div class="mt-4 text-center border-top border-secondary pt-3">
                        <small class="text-white fst-italic fw-semibold" style="font-size: 14.5px; line-height: 1.6; display: block;">
                            <i class="fa-solid fa-circle-exclamation text-warning me-1"></i> 
                            CHÚ Ý: Vui lòng giữ nguyên chính xác hệ thống tự động sinh nội dung chuyển khoản ở trên để hóa đơn được kích hoạt nhanh nhất. Đơn hàng sẽ bị lỗi hoặc tự động hủy nếu điền sai nội dung hoặc chuyển khoản sai số tiền!
                        </small>
                    </div>
                </div>
                <% } %>
                <% } else { %>
                <%-- GIAO DIỆN SHIP COD --%>
                <div class="payment-info-box mx-auto" style="max-width: 650px; border-color: #28a745 !important;">
                    
                    <div class="text-center text-light" style="font-size: 16px; line-height: 2;">
                        <p class="mb-2">Trạng thái đơn hàng: <span class="badge bg-warning text-dark fw-bold px-3 py-1 fs-6">Đang chờ xử lý</span></p>
                        <p class="mb-2">Tổng số tiền bạn cần chuẩn bị khi shipper giao tới: 
                            <span class="text-danger fw-bold fs-4">
                                <%= String.format("%,.0f", request.getAttribute("totalCheckoutMoney")) %> đ
                            </span>
                        </p>
                        
                        <div class="mt-3 border-top border-secondary pt-3">
                            <p class="text-white small fw-semibold fst-italic mb-0" style="line-height: 1.6; font-size: 14.5px;">
                                <i class="fa-solid fa-phone-volume text-warning me-1"></i>
                                LƯU Ý: Nhân viên MEWABOOKS sẽ gọi điện trực tiếp qua số điện thoại bạn đã cung cấp để xác nhận chính xác thông tin và địa chỉ giao hàng trước khi gửi đơn đi. Vui lòng chú ý điện thoại!
                            </p>
                        </div>
                    </div>
                </div>
                <% } %>

                <div class="mt-4 border-top border-secondary pt-3">
                    <a href="${pageContext.request.contextPath}/products/home" class="btn btn-warning fw-bold px-4 py-2 rounded-pill">Tiếp tục mua hàng</a>
                </div>
            </div>
            <% } else { %>

            <h3 class="fw-bold text-white mb-4"><i class="fa-solid fa-credit-card text-warning me-2"></i>THÔNG TIN HÓA ĐƠN ĐẶT HÀNG</h3>

            <div class="card checkout-card p-4 p-md-5 shadow-sm">
                <div class="invoice-box p-3 mb-4">
                    <h6 class="text-warning fw-bold mb-3"><i class="fa-solid fa-receipt me-1"></i> Chi tiết mặt hàng thanh toán:</h6>
                    <% if("BUYNONG".equals(request.getAttribute("checkoutType"))) { %>
                    <div class="d-flex justify-content-between small text-light">
                        <span>📖 <%= request.getAttribute("singleProdName") %> (Mua Nhanh)</span>
                        <span class="text-light">SL: x<%= request.getAttribute("singleProdQty") %></span>
                    </div>
                    <% } else { %>
                    <div class="d-flex justify-content-between small text-light">
                        <span>🛒 Đơn hàng đi từ danh sách sản phẩm trong Giỏ Hàng</span>
                        <span class="text-light">Nhiều mặt hàng</span>
                    </div>
                    <% } %>
                </div>

                <form action="${pageContext.request.contextPath}/checkout/submit" method="POST">
                    <input type="hidden" name="typeCheckout" value="<%= request.getAttribute("checkoutType") %>">

                    <% if("BUYNONG".equals(request.getAttribute("checkoutType"))) { %>
                    <input type="hidden" name="buyNowId" value="<%= request.getParameter("buyNowId") %>">
                    <input type="hidden" name="buyNowQty" value="<%= request.getParameter("buyNowQty") %>">
                    <% } %>

                    <div class="mb-3">
                        <label class="form-label text-warning fw-bold">Họ và tên người nhận:</label>
                        <input type="text" name="fullName" class="form-control py-2" 
                               value="${customerInfo != null && customerInfo.fullName != 'null' ? customerInfo.fullName : ''}" 
                               placeholder="Nhập tên người nhận hàng..." required>
                    </div>

                    <div class="mb-3">
                        <label class="form-label text-warning fw-bold">Số điện thoại:</label>
                        <input type="text" id="phoneInput" name="phone" class="form-control py-2" 
                               value="${customerInfo != null && customerInfo.phone != '0000000000' && customerInfo.phone != '0' ? customerInfo.phone : ''}" 
                               placeholder="Nhập số điện thoại (10 số, bắt đầu bằng số 0)..." 
                               required>
                    </div>

                    <div class="mb-4">
                        <label class="form-label text-warning fw-bold">Địa chỉ nhận hàng:</label>
                        <textarea name="address" class="form-control" rows="3" placeholder="Số nhà, tên đường, tòa nhà, quận/huyện..." required></textarea>
                    </div>

                    <div class="mb-4">
                        <label class="form-label text-warning fw-bold">Phương thức vận chuyển & Thanh toán:</label>
                        <input type="hidden" name="paymentMethod" value="BANKING">
                        <div class="static-payment-method py-2 px-3 fw-semibold">
                            Chuyển khoản ATM / Ngân hàng nội địa (Bắt buộc)
                        </div>
                    </div>

                    <div class="mt-4 border-top border-secondary pt-4">
                        <div class="d-flex justify-content-between align-items-center mb-4">
                            <span class="text-white fw-bold" style="font-size: 16px;">TỔNG TIỀN PHẢI TRẢ:</span>
                            <span class="text-danger fw-bold fs-3">
                                <%= String.format("%,.0f", request.getAttribute("totalCheckoutMoney")) %> đ
                            </span>
                        </div>
                        <button type="submit" class="btn btn-order w-100 py-3 rounded-3 text-uppercase fw-bold shadow">
                            <i class="fa-solid fa-circle-check me-2"></i>Xác Nhận Chốt Đơn Đặt Hàng
                        </button>
                    </div>
                </form>
            </div>
            <% } %>
        </div>
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
        
        <script>
            document.addEventListener("DOMContentLoaded", function () {
                const phoneInput = document.getElementById("phoneInput");
                
                if (phoneInput) {
                    function formatPhone() {
                        let value = phoneInput.value.replace(/[^0-9]/g, '');

                        if (value.length > 0 && value.charAt(0) !== '0') {
                            value = '0' + value;
                        }

                        if (value.length > 10) {
                            value = value.substring(0, 10);
                        }

                        phoneInput.value = value;
                        
                        if (value.length < 10) {
                            phoneInput.setCustomValidity("Số điện thoại bắt buộc phải có đúng 10 chữ số.");
                        } else {
                            phoneInput.setCustomValidity("");
                        }
                    }

                    phoneInput.addEventListener("input", formatPhone);
                    phoneInput.addEventListener("paste", function() {
                        setTimeout(formatPhone, 10);
                    });
                    
                    if (phoneInput.value.length > 0) {
                        formatPhone();
                    }
                }
            });
        </script>
    </body>
</html>