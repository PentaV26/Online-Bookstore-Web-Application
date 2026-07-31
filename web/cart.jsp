<%-- 
    Document   : cart
    Created on : Jun 22, 2026, 10:36:16 AM
    Author     : Tran Quang Tu
--%>

<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Giỏ Hàng Của Bạn - MEWABOOKS</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        body { background-color: #121212; color: #e0e0e0; font-family: 'Segoe UI', sans-serif; }
        .navbar { background-color: #1e1e1e !important; border-bottom: 1px solid #2d2d2d; height: 70px; }
        .navbar-brand { font-weight: 800; color: #ffc107 !important; }
        .cart-card { background: #1e1e1e; border-radius: 15px; border: 1px solid #2d2d2d; }
        .table-dark-custom { --bs-table-bg: #1e1e1e; color: #e0e0e0; border-color: #2d2d2d; margin-bottom: 0; }
        .table-dark-custom th { background-color: #1a1a1a; color: #ffc107; font-weight: 700; border-bottom: 2px solid #3d3d3d; }
        .table-dark-custom td { vertical-align: middle; }
        .quantity-input { max-width: 70px; background-color: #121212; border: 1px solid #3d3d3d; color: #fff; text-align: center; }
        .quantity-input:focus { background-color: #1a1a1a; color: #fff; border-color: #ffc107; box-shadow: none; }
        .btn-update { background-color: #2d2d2d; border: 1px solid #444; color: #ffc107; font-weight: 600; transition: all 0.2s; }
        .btn-update:hover { background-color: #ffc107; color: #121212; }
        .btn-delete { background-color: #2d2d2d; border: 1px solid #444; color: #ff4d4d; font-weight: 600; transition: all 0.2s; }
        .btn-delete:hover { background-color: #ff4d4d; color: #fff; }
        .total-box { background-color: #1a1a1a; border: 1px solid #2d2d2d; border-radius: 12px; }
        .price-text { color: #ff4d4d; font-weight: 800; font-size: 22px; }
        .btn-checkout { background-color: #ffc107; color: #121212; font-weight: 700; border-radius: 30px; transition: all 0.2s; }
        .btn-checkout:hover { background-color: #e0a800; color: #121212; }
        .back-link { color: #aaa; transition: color 0.2s; font-weight: 600; text-decoration: none; }
        .back-link:hover { color: #ffc107; }
        
        .empty-cart-text {
            color: #dddddd !important;
            font-weight: 600 !important;
        }
    </style>
</head>
<body>

    <!-- ===================================================================== -->
    <!-- TÍCH HỢP: Gọi Header dùng chung thay cho thẻ navbar cũ                    -->
    <!-- ===================================================================== -->
    <%@include file="header.jsp" %>

    <div class="container my-5">
        <h3 class="fw-bold text-white mb-4"><i class="fa-solid fa-cart-shopping text-warning me-2"></i>GIỎ HÀNG CỦA BẠN</h3>
        
        <div class="card cart-card table-responsive shadow-sm mb-4">
            <table class="table table-dark-custom table-hover">
                <thead>
                    <tr>
                        <th scope="col" class="ps-4">Tên sản phẩm</th>
                        <th scope="col">Đơn giá</th>
                        <th scope="col" style="width: 180px;">Số lượng</th>
                        <th scope="col">Thành tiền</th>
                        <th scope="col" class="text-center pe-4">Hành động</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${not empty sessionScope.cart.items}">
                            <c:forEach items="${sessionScope.cart.items}" var="item">
                                <tr>
                                    <td class="ps-4 fw-bold text-white">${item.product.name}</td>
                                    <!-- FIX: Ép màu sáng rõ cho Đơn giá sách -->
                                    <td style="color: #dddddd !important;">${String.format("%,.0f", item.price)} đ</td>
                                    <td>
                                        <form action="cart?action=update&id=${item.product.id}" method="post" class="d-flex align-items-center gap-2">
                                            <input type="number" name="quantity" value="${item.quantity}" min="1" class="form-control form-control-sm quantity-input rounded-3">
                                            <button type="submit" class="btn btn-sm btn-update rounded-3 px-3">Sửa</button>
                                        </form>
                                    </td>
                                    <td class="fw-bold text-warning">${String.format("%,.0f", item.price * item.quantity)} đ</td>
                                    <td class="text-center pe-4">
                                        <form action="cart?action=delete&id=${item.product.id}" method="post" style="display:inline;">
                                            <button type="submit" class="btn btn-sm btn-delete rounded-3 px-3" onclick="return confirm('Bạn có chắc chắn muốn xóa sản phẩm này khỏi giỏ hàng?')">
                                                <i class="fa-solid fa-trash-can me-1"></i> Xóa
                                            </button>
                                        </form>
                                    </td>
                                </tr>
                            </c:forEach>
                        </c:when>
                        <c:otherwise>
                            <tr>
                                <td colspan="5" class="text-center py-5">
                                    <i class="fa-solid fa-box-open fa-3x mb-3 d-block text-secondary" style="opacity: 0.7;"></i>
                                    <span class="empty-cart-text">Giỏ hàng của bạn đang trống trơn.</span>
                                </td>
                            </tr>
                        </c:otherwise>
                    </c:choose>
                </tbody>
            </table>
        </div>

        <c:if test="${not empty sessionScope.cart.items}">
            <div class="row justify-content-end">
                <div class="col-md-5">
                    <div class="p-4 total-box shadow-sm text-end">
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <!-- FIX: Ép màu sáng rõ cho nhãn Tổng tiền thanh toán -->
                            <span class="fw-bold" style="color: #dddddd !important;">Tổng tiền thanh toán:</span>
                            <span class="price-text">${String.format("%,.0f", sessionScope.cart.totalMoney)} VNĐ</span>
                        </div>
                        
                        <div class="mt-3 border-top border-secondary pt-3">
                            <a href="${pageContext.request.contextPath}/checkout/view" class="btn btn-checkout w-100 py-2.5 text-uppercase fw-bold shadow">
                                <i class="fa-solid fa-credit-card me-2"></i>Tiến hành đặt hàng
                            </a>
                        </div>
                    </div>
                </div>
            </div>
        </c:if>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>