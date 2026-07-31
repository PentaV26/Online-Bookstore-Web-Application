<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="Models.Product"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Chi Tiết Sản Phẩm - MEWABOOKS</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
        <style>
            body { background-color: #121212; color: #e0e0e0; font-family: 'Segoe UI', sans-serif; }
            .navbar { background-color: #1e1e1e !important; border-bottom: 1px solid #2d2d2d; height: 70px; }
            .navbar-brand { font-weight: 800; color: #ffc107 !important; }
            .back-link { color: #aaa; font-weight: 600; transition: color 0.2s; text-decoration: none; }
            .back-link:hover { color: #ffc107; }
            .detail-card { background: #1e1e1e; border-radius: 20px; border: 1px solid #2d2d2d; }
            .img-detail-box { background-color: #1a1a1a; border-radius: 15px; padding: 20px; min-height: 420px; display: flex; align-items: center; justify-content: center; border: 1px solid #2d2d2d; }
            .img-fluid { max-height: 450px; object-fit: contain; border-radius: 8px; }
            .price-tag { font-size: 32px; color: #ff4d4d; font-weight: 800; }
            .section-title { font-size: 16px; font-weight: 700; color: #fff; border-left: 4px solid #ffc107; padding-left: 10px; margin-bottom: 15px; }
            .table-dark-custom { --bs-table-bg: #252525; color: #e0e0e0; border-color: #3d3d3d; }
            .summary-box { background-color: #252525; border-left: 5px solid #ffc107; text-align: justify; line-height: 1.6; }
            
            /* CSS cho ô nhập số lượng */
            .quantity-input { background-color: #121212 !important; border: 1px solid #3d3d3d !important; color: #ffc107 !important; font-size: 16px; }
            .quantity-input:focus { border-color: #ffc107 !important; box-shadow: none !important; }
            .btn-add-cart { background-color: #ffc107; color: #121212; font-weight: 700; transition: all 0.2s; }
            .btn-add-cart:hover { background-color: #e0a800; color: #121212; transform: translateY(-2px); }
        </style>
    </head>
    <body>

        <%@include file="header.jsp" %>
        
        <c:if test="${not empty sessionScope.cartSuccessMessage}">
            <div class="container mt-3">
                <div class="alert alert-success alert-dismissible fade show text-white fw-bold border-0 shadow-sm" 
                     role="alert" 
                     style="background-color: #28a745 !important; border-radius: 10px;">
                    <i class="fa-solid fa-circle-check me-2"></i> ${sessionScope.cartSuccessMessage}
                    <button type="button" class="btn-close btn-close-white" data-bs-dismiss="alert" aria-label="Close"></button>
                </div>
            </div>
            <% session.removeAttribute("cartSuccessMessage"); %>
        </c:if>

        <div class="container my-5">
            <a href="${pageContext.request.contextPath}/products/home" class="btn btn-link mb-4 p-0 back-link">
                <i class="fa-solid fa-arrow-left me-2"></i>Quay lại Kệ Sách Chính
            </a>
            
            <%
                Product p = (Product) request.getAttribute("singleProduct");
                if (p != null) {
            %>
                <div class="card detail-card shadow p-4 p-lg-5">
                    <div class="row g-5">
                        
                        <div class="col-md-5">
                            <div class="img-detail-box shadow-sm">
                                <img src="${pageContext.request.contextPath}/book-covers/<%= p.getImage() %>" class="img-fluid shadow" alt="Ảnh sản phẩm">
                            </div>
                        </div>
                        
                        <div class="col-md-7 d-flex flex-column justify-content-between">
                            <div>
                                <span class="badge bg-warning text-dark px-3 py-2 rounded-pill fw-bold mb-2">Sách Số</span>
                                <h1 class="fw-bold mb-2 text-white"><%= p.getName() %></h1>
                                <div class="price-tag mb-4"><%= String.format("%,.0f", p.getPrice()) %> VNĐ</div>
                                
                                <div class="section-title">📊 THÔNG SỐ & TÌNH TRẠNG SẢN PHẨM</div>
                                <table class="table table-bordered table-dark-custom mb-4">
                                    <tbody>
                                        <tr>
                                            <td class="fw-bold w-30" style="background-color: #1a1a1a; color: #dddddd !important;">Tình trạng hàng</td>
                                            <td class="px-3 fw-bold text-success">Mới tinh 100% - Nguyên seal mới cứng</td>
                                        </tr>
                                        <tr>
                                            <td class="fw-bold" style="background-color: #1a1a1a; color: #dddddd !important;">Số lượng sẵn có</td>
                                            <td class="px-3 fw-bold text-warning"><%= p.getQuantity() %> cuốn trong kho</td>
                                        </tr>
                                        <tr>
                                            <td class="fw-bold" style="background-color: #1a1a1a; color: #dddddd !important;">Định dạng đóng gói</td>
                                            <td class="px-3 text-muted" style="color: #aaaaaa !important;">Bìa mềm cao cấp - Có tay gấp bảo vệ</td>
                                        </tr>
                                    </tbody>
                                </table>

                                <div class="section-title">📖 TÓM TẮT NỘI DUNG TÁC PHẨM</div>
                                <div class="p-3 rounded-3 summary-box text-light mb-4">
                                    <%
                                        String desc = p.getDescription();
                                        if (desc != null && !desc.trim().isEmpty()) {
                                    %>
                                        <%= desc %>
                                    <% } else { %>
                                        <span style="color:#aaa; font-style:italic;">Chưa có mô tả cho cuốn sách này.</span>
                                    <% } %>
                                </div>
                            </div>

                            <div class="mt-2 border-top border-secondary pt-4">
                                <form action="${pageContext.request.contextPath}/cart?action=add&id=<%= p.getId() %>" method="POST" class="row g-3 align-items-end">
                                    
                                    <div class="col-12 col-sm-4 col-md-3">
                                        <label class="form-label small fw-bold mb-2" style="color: #dddddd !important;">
                                            <i class="fa-solid fa-calculator me-1"></i> Số lượng mua:
                                        </label>
                                        <input type="number" name="quantity" value="1" min="1" max="<%= p.getQuantity() %>" 
                                               class="form-control text-center py-2 fw-bold quantity-input rounded-3" required>
                                    </div>
                                    
                                    <div class="col-12 col-sm-8 col-md-9">
                                        <button type="submit" class="btn btn-add-cart w-100 py-2.5 rounded-3 text-uppercase fw-bold shadow">
                                            <i class="fa-solid fa-cart-plus me-2"></i> Thêm Vào Giỏ Hàng
                                        </button>
                                    </div>
                                    
                                </form>
                            </div>
                            
                        </div>
                    </div>
                </div>
            <% } %>
        </div>
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    </body>
</html>