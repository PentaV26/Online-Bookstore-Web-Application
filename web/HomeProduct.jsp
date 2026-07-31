<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="Models.Product"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>MewaBooks - Siêu Thị Sản Phẩm Số</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
        <style>
            body { background-color: #121212; color: #e0e0e0; font-family: 'Segoe UI', sans-serif; }
            
            /* CSS bổ trợ cho thanh Header dùng chung */
            .navbar { background-color: #1e1e1e !important; border-bottom: 1px solid #2d2d2d; height: 70px; }
            .search-toggle-btn { background: #2d2d2d; border: 1px solid #3d3d3d; color: #ffc107; padding: 10px 15px; border-radius: 10px; transition: all 0.2s; font-weight: 600; }
            .search-toggle-btn:hover { background: #ffc107; color: #121212; }
            .cart-icon-btn { background: #2d2d2d; border: 1px solid #3d3d3d; color: #fff; padding: 10px 14px; border-radius: 10px; transition: all 0.2s; }
            .cart-icon-btn:hover { border-color: #ffc107; color: #ffc107; }
            
            /* CSS Form Tìm Kiếm - ÉP CHỮ TRẮNG RÕ NÉT */
            .search-wrapper { display: none; margin-top: 20px; -webkit-animation: slideDown 0.3s ease forwards; animation: slideDown 0.3s ease forwards; }
            .search-card { background-color: #1e1e1e; border: 1px solid #2d2d2d; border-radius: 15px; }
            
            .form-control, .form-select { 
                background-color: #2d2d2d !important; 
                border: 1px solid #3d3d3d !important; 
                color: #ffffff !important; 
            }
            .form-control:focus, .form-select:focus { 
                background-color: #333 !important; 
                color: #ffffff !important; 
                border-color: #ffc107 !important; 
                box-shadow: none; 
            }
            
            .form-control::placeholder { color: #aaaaaa !important; opacity: 1; }
            .form-control:-ms-input-placeholder { color: #aaaaaa !important; }
            .form-control::-ms-input-placeholder { color: #aaaaaa !important; }
            
            /* Thẻ sản phẩm */
            .product-card { border: 1px solid #2d2d2d; border-radius: 15px; overflow: hidden; transition: all 0.3s ease; background: #1e1e1e; height: 100%; }
            .product-card:hover { transform: translateY(-8px); box-shadow: 0 15px 30px rgba(0,0,0,0.5); border-color: #ffc107; }
            .img-container { height: 260px; position: relative; background-color: #1a1a1a; display: flex; align-items: center; justify-content: center; border-bottom: 1px solid #2d2d2d; padding: 15px; overflow: hidden; }
            .product-img { max-width: 100%; max-height: 100%; object-fit: contain; transition: transform 0.4s ease; }
            .product-card:hover .product-img { transform: scale(1.06); }
            .category-badge { position: absolute; top: 10px; left: 10px; font-size: 11px; padding: 5px 10px; border-radius: 20px; font-weight: 600; z-index: 2; background-color: #2d2d2d; color: #ffc107; }
            .product-title { font-size: 14px; font-weight: 700; height: 40px; overflow: hidden; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; margin-bottom: 5px; color: #fff; }
            .product-author { font-size: 12px; color: #aaaaaa; font-style: italic; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
            .product-price { color: #ff4d4d; font-weight: 800; font-size: 15px; }
            
            .modal-content-custom { background-color: #1e1e1e; border: 1px solid #2d2d2d; border-radius: 15px; color: #fff; }
            .modal-header-custom { border-bottom: 1px solid #2d2d2d; }
            .modal-footer-custom { border-top: 1px solid #2d2d2d; }

            .logout-btn { background: transparent; color: #ff4d4d; border: 1px solid #ff4d4d; padding: 4px 10px; border-radius: 6px; font-size: 12px; font-weight: 600; text-decoration: none; transition: all 0.2s; }
            .logout-btn:hover { background: #ff4d4d; color: #fff; }

            /* Định dạng thanh số trang màu Dark cao cấp */
            .pagination .page-link { background-color: #1e1e1e; color: #ffffff; border: 1px solid #2d2d2d; transition: all 0.2s; }
            .pagination .page-link:hover { background-color: #ffc107; color: #121212; border-color: #ffc107; }
            .pagination .page-item.active .page-link { background-color: #ffc107 !important; color: #121212 !important; border-color: #ffc107 !important; }
            .pagination .page-item.disabled .page-link { background-color: #161616; color: #444; border-color: #222; }

            @keyframes slideDown { from { opacity: 0; transform: translateY(-10px); } to { opacity: 1; transform: translateY(0); } }
            @-webkit-keyframes slideDown { from { opacity: 0; transform: translateY(-10px); } to { opacity: 1; transform: translateY(0); } }
        </style>
    </head>
    <body>

        <!-- Nhúng thanh Menu Header dùng chung từ file header.jsp -->
        <%@include file="header.jsp" %>

        <!-- Khối Alert thông báo thêm vào giỏ hàng thành công -->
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

        <!-- Khung Tìm kiếm -->
        <div class="container search-wrapper" id="searchArea">
            <div class="card p-4 shadow-sm border-0 search-card">
                <form action="${pageContext.request.contextPath}/products/home" method="GET" class="row g-3">
                    <div class="col-md-6">
                        <label class="form-label fw-bold text-warning">🔍 Nhập tên sản phẩm:</label>
                        <input type="text" name="txt" class="form-control" placeholder="Nhập từ khóa tìm kiếm..." value="<%= request.getAttribute("searchValue") != null ? request.getAttribute("searchValue") : "" %>">
                    </div>
                    <div class="col-md-4">
                        <label class="form-label fw-bold text-warning">📁 Lọc theo thể loại:</label>
                        <% String selectedCat = (String) request.getAttribute("selectedCat"); %>
                        <select name="category" class="form-select">
                            <option value="" style="color: #fff; background: #2d2d2d;">-- Tất cả thể loại --</option>
                            <option value="1" <%= "1".equals(selectedCat) ? "selected" : "" %> style="color: #fff; background: #2d2d2d;">Văn học - Tiểu thuyết</option>
                            <option value="2" <%= "2".equals(selectedCat) ? "selected" : "" %> style="color: #fff; background: #2d2d2d;">Kinh doanh - Đầu tư</option>
                            <option value="3" <%= "3".equals(selectedCat) ? "selected" : "" %> style="color: #fff; background: #2d2d2d;">Kỹ năng sống - Tâm lý</option>
                            <option value="4" <%= "4".equals(selectedCat) ? "selected" : "" %> style="color: #fff; background: #2d2d2d;">Khoa học - Biển học</option>
                            <option value="5" <%= "5".equals(selectedCat) ? "selected" : "" %> style="color: #fff; background: #2d2d2d;">Công nghệ - Lập trình</option>
                        </select>
                    </div>
                    <div class="col-md-2 d-flex align-items-end">
                        <button type="submit" class="btn btn-warning w-100 fw-bold rounded-3 py-2 text-dark">Áp dụng</button>
                    </div>
                </form>
            </div>
        </div>

        <!-- ===================================================================== -->
        <!-- KHỐI 1: KHỐI 8 SẢN PHẨM NỔI BẬT (CHỈ HIỆN Ở TRANG CHỦ & TRANG 1)        -->
        <!-- ===================================================================== -->
        <% if (request.getAttribute("featuredProducts") != null) { %>
            <div class="container mt-5">
                <h3 class="fw-bold text-warning mb-4">☀️ 8 SẢN PHẨM NỔI BẬT</h3>
                <div class="row row-cols-1 row-cols-sm-2 row-cols-md-3 row-cols-lg-4 g-4">
                    <%
                        List<Product> featured = (List<Product>) request.getAttribute("featuredProducts");
                        for (Product prod : featured) {
                            String currentImg = prod.getImage();
                    %>
                        <div class="col">
                            <div class="card product-card shadow-sm" style="border-color: #ffc107;">
                                <div class="img-container">
                                    <span class="badge bg-warning text-dark position-absolute top-10 left-10 shadow fw-bold" style="border-radius: 20px; font-size: 11px; z-index:2;">NỔI BẬT</span>
                                    <% 
                                        String cleanImg = (currentImg != null) ? currentImg.trim() : "";
                                        if (cleanImg.isEmpty()) { 
                                    %>
                                        <img src="${pageContext.request.contextPath}/book-covers/default.png" class="product-img" alt="Ảnh mặc định">
                                    <% 
                                        } else { 
                                    %>
                                        <img src="${pageContext.request.contextPath}/book-covers/<%= cleanImg %>" class="product-img" alt="Ảnh sản phẩm">
                                    <% 
                                        } 
                                    %>
                                </div>
                                <div class="card-body d-flex flex-column justify-content-between p-3">
                                    <div>
                                        <h5 class="product-title" title="<%= prod.getName() %>"><%= prod.getName() %></h5>
                                        <p class="product-author mb-2">Tình trạng: Mới tinh 100%</p>
                                    </div>
                                    <div class="mt-2 border-top border-secondary pt-3">
                                        <div class="d-flex justify-content-between align-items-center mb-2">
                                            <span class="product-price"><%= String.format("%,.0f", prod.getPrice()) %> đ</span>
                                            <small class="text-success fw-bold">Còn hàng</small>
                                        </div>
                                        <div class="d-flex gap-2">
                                            <a href="${pageContext.request.contextPath}/products/detail?id=<%= prod.getId() %>" class="btn btn-sm btn-outline-warning rounded-pill px-3 fw-bold py-2"><i class="fa-solid fa-eye"></i></a>
                                            <a href="${pageContext.request.contextPath}/cart?action=add&id=<%= prod.getId() %>" class="btn btn-sm btn-success rounded-pill fw-bold py-2 text-white flex-grow-1"><i class="fa-solid fa-cart-plus me-1"></i> + Giỏ</a>
                                            <button type="button" class="btn btn-sm btn-warning rounded-pill fw-bold py-2 text-dark flex-grow-1" onclick="openBuyModal('<%= prod.getId() %>', '<%= prod.getName() %>', '<%= prod.getPrice() %>')"><i class="fa-solid fa-bolt"></i> Mua</button>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>
                    <% } %>
                </div>
            </div>
            <hr class="container my-5" style="border-top: 1px dashed #3d3d3d;">
        <% } %>


        <!-- ===================================================================== -->
        <!-- KHỐI 2: TẤT CẢ SẢN PHẨM (DANH SÁCH CHÍNH CÓ PHÂN TRANG)                 -->
        <!-- ===================================================================== -->
        <div class="container my-5">
            <h3 class="fw-bold text-white mb-4">
                <%= (request.getAttribute("isHomePage") != null && (Boolean)request.getAttribute("isHomePage")) ? "📖 TOÀN BỘ KỆ SÁCH" : "🔍 KẾT QUẢ TÌM KIẾM" %>
            </h3>
            
            <div class="row row-cols-1 row-cols-sm-2 row-cols-md-3 row-cols-lg-4 g-4">
                <%
                    List<Product> list = (List<Product>) request.getAttribute("productsData");
                    if (list != null && !list.isEmpty()) {
                        for (Product prod : list) {
                            String currentImg = prod.getImage();
                %>
                    <div class="col">
                        <div class="card product-card shadow-sm">
                            <div class="img-container">
                                <span class="badge category-badge shadow">Sách Số</span>
                                <% 
                                    String cleanImg = (currentImg != null) ? currentImg.trim() : "";
                                    if (cleanImg.isEmpty()) { 
                                %>
                                    <img src="${pageContext.request.contextPath}/book-covers/default.png" class="product-img" alt="Ảnh mặc định">
                                <% 
                                    } else { 
                                %>
                                    <img src="${pageContext.request.contextPath}/book-covers/<%= cleanImg %>" class="product-img" alt="Ảnh sản phẩm">
                                <% 
                                    } 
                                %>
                            </div>
                            
                            <div class="card-body d-flex flex-column justify-content-between p-3">
                                <div>
                                    <h5 class="product-title" title="<%= prod.getName() %>"><%= prod.getName() %></h5>
                                    <p class="product-author mb-2">Tình trạng: Mới tinh 100%</p>
                                </div>
                                
                                <div class="mt-2 border-top border-secondary pt-3">
                                    <div class="d-flex justify-content-between align-items-center mb-2">
                                        <span class="product-price"><%= String.format("%,.0f", prod.getPrice()) %> đ</span>
                                        <small class="text-success fw-bold">Còn hàng</small>
                                    </div>
                                    
                                    <div class="d-flex gap-2">
                                        <a href="${pageContext.request.contextPath}/products/detail?id=<%= prod.getId() %>" class="btn btn-sm btn-outline-warning rounded-pill px-3 fw-bold py-2"><i class="fa-solid fa-eye"></i></a>
                                        <a href="${pageContext.request.contextPath}/cart?action=add&id=<%= prod.getId() %>" class="btn btn-sm btn-success rounded-pill fw-bold py-2 text-white flex-grow-1"><i class="fa-solid fa-cart-plus me-1"></i> + Giỏ</a>
                                        <button type="button" class="btn btn-sm btn-warning rounded-pill fw-bold py-2 text-dark flex-grow-1" onclick="openBuyModal('<%= prod.getId() %>', '<%= prod.getName() %>', '<%= prod.getPrice() %>')"><i class="fa-solid fa-bolt"></i> Mua</button>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                <%
                        }
                    } else {
                %>
                    <div class="col-12 w-100 text-center my-5">
                        <h5 style="color: #dddddd !important; font-weight: 600;">😔 Không tìm thấy sản phẩm phù hợp.</h5>
                    </div>
                <%
                    }
                %>
            </div>
        </div>

        <!-- THANH ĐIỀU HƯỚNG SỐ TRANG -->
        <c:if test="${endPage > 1}">
            <div class="container d-flex justify-content-center my-5">
                <nav aria-label="Page navigation">
                    <ul class="pagination pagination-md gap-2">
                        <li class="page-item ${currentPage == 1 ? 'disabled' : ''}">
                            <a class="page-link shadow-sm rounded-3 px-3 py-2" href="home?page=${currentPage - 1}${not empty searchValue ? '&txt='.concat(searchValue) : ''}${not empty selectedCat ? '&category='.concat(selectedCat) : ''}"><i class="fa-solid fa-chevron-left"></i></a>
                        </li>
                        <c:forEach begin="1" end="${endPage}" var="i">
                            <li class="page-item ${currentPage == i ? 'active' : ''}">
                                <a class="page-link shadow-sm rounded-3 fw-bold px-3 py-2" href="home?page=${i}${not empty searchValue ? '&txt='.concat(searchValue) : ''}${not empty selectedCat ? '&category='.concat(selectedCat) : ''}">${i}</a>
                            </li>
                        </c:forEach>
                        <li class="page-item ${currentPage == endPage ? 'disabled' : ''}">
                            <a class="page-link shadow-sm rounded-3 px-3 py-2" href="home?page=${currentPage + 1}${not empty searchValue ? '&txt='.concat(searchValue) : ''}${not empty selectedCat ? '&category='.concat(selectedCat) : ''}"><i class="fa-solid fa-chevron-right"></i></a>
                        </li>
                    </ul>
                </nav>
            </div>
        </c:if>

        <!-- Popup Modal Mua Ngay -->
        <div class="modal fade" id="buyNowModal" tabindex="-1" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content modal-content-custom">
                    <div class="modal-header modal-header-custom">
                        <h5 class="modal-title fw-bold text-warning" id="modalProdName">Tên sản phẩm</h5>
                        <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Close"></button>
                    </div>
                    <form action="${pageContext.request.contextPath}/checkout/view" method="GET">
                        <div class="modal-body">
                            <input type="hidden" id="modalProdId" name="buyNowId">
                            <div class="mb-3">
                                <label class="form-label text-muted small">Giá sản phẩm:</label>
                                <div class="fw-bold text-danger fs-4" id="modalProdPrice">0 đ</div>
                            </div>
                            <div class="mb-2">
                                <label class="form-label fw-bold text-white">Chọn số lượng mua:</label>
                                <input type="number" name="buyNowQty" value="1" min="1" max="99" class="form-control text-center py-2 fw-bold text-warning" style="font-size: 18px;" required>
                            </div>
                        </div>
                        <div class="modal-footer modal-footer-custom">
                            <button type="button" class="btn btn-secondary rounded-pill px-4" data-bs-dismiss="modal">Hủy</button>
                            <button type="submit" class="btn btn-warning text-dark fw-bold rounded-pill px-4">
                                <i class="fa-solid fa-credit-card me-1"></i> Đi Đến Thanh Toán
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>

        <script>
            function openBuyModal(id, name, price) {
                document.getElementById("modalProdId").value = id;
                document.getElementById("modalProdName").innerText = "⚡ Mua Ngay: " + name;
                var formattedPrice = new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(price);
                document.getElementById("modalProdPrice").innerText = formattedPrice;
                var myModal = new bootstrap.Modal(document.getElementById('buyNowModal'));
                myModal.show();
            }

            function toggleSearchForm() {
                var searchArea = document.getElementById("searchArea");
                if (searchArea.style.display === "none" || searchArea.style.display === "") {
                    searchArea.style.display = "block";
                } else {
                    searchArea.style.display = "none";
                }
            }
            
            window.onload = function() {
                var searchVal = "<%= request.getAttribute("searchValue") != null ? request.getAttribute("searchValue").toString().trim() : "" %>";
                var catVal = "<%= request.getAttribute("selectedCat") != null ? request.getAttribute("selectedCat").toString().trim() : "" %>";
                if(searchVal !== "" || catVal !== "") {
                    document.getElementById("searchArea").style.display = "block";
                }
            };
        </script>
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    </body>
</html>