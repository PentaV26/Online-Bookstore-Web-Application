<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<nav class="navbar navbar-expand-lg navbar-dark sticky-top shadow-sm">
    <div class="container d-flex justify-content-between align-items-center">
        <!-- Logo trang web -->
        <a class="navbar-brand" href="${pageContext.request.contextPath}/products/home" style="font-weight: 800; color: #ffc107 !important; text-decoration: none;">📚 MEWABOOKS</a>

        <div class="d-flex align-items-center gap-2">
            <!-- NÚT TÌM KIẾM CHUẨN: Dùng button kèm style inline để ép giao diện tối đồng bộ, không bị lỗi lòi ô trắng -->
            <button type="button" class="search-toggle-btn" onclick="toggleSearchForm()"
                    style="background: #2d2d2d !important; border: 1px solid #3d3d3d !important; color: #ffc107 !important; padding: 8px 16px; border-radius: 10px; font-weight: 600; cursor: pointer; display: inline-flex; align-items: center;">
                <i class="fa-solid fa-magnifying-glass me-2"></i>Tìm Kiếm
            </button>

            <!-- Biểu tượng xem giỏ hàng -->
            <a href="${pageContext.request.contextPath}/cart" class="cart-icon-btn" title="Xem giỏ hàng"
               style="background: #2d2d2d !important; border: 1px solid #3d3d3d !important; color: #fff !important; padding: 10px 14px; border-radius: 10px; text-decoration: none; display: inline-flex; align-items: center;">
                <i class="fa-solid fa-cart-shopping"></i>
            </a>

            <!-- Khối Đăng Nhập / Thành Viên -->
            <div class="ms-2 d-flex align-items-center gap-2">
                <c:choose>
                    <%-- TRƯỜNG HỢP CHƯA ĐĂNG NHẬP --%>
                    <c:when test="${empty sessionScope.currentUser}">
                        <a href="${pageContext.request.contextPath}/user/login" 
                           style="background-color: #0d6efd !important; color: #ffffff !important; border: 1px solid #0d6efd; padding: 9px 18px; border-radius: 10px; font-weight: 700; font-size: 14px; text-decoration: none; display: inline-flex; align-items: center; justify-content: center;">
                            <i class="fa-solid fa-user me-2" style="color: #ffffff !important;"></i> Đăng Nhập
                        </a>
                    </c:when>

                    <%-- TRƯỜNG HỢP ĐÃ ĐĂNG NHẬP --%>
                    <c:otherwise>
                        <!-- Nút Quản Lý Hệ Thống dành riêng cho ADMIN (Đặt an toàn bên trong c:otherwise) -->
                        <c:if test="${sessionScope.currentUser.role == 'ADMIN'}">
                            <div class="dropdown">
                                <button class="btn btn-warning dropdown-toggle" type="button" id="adminMenu" data-bs-toggle="dropdown" aria-expanded="false"
                                        style="padding: 8px 16px; border-radius: 10px; font-weight: 600; font-size: 13px; display: inline-flex; align-items: center;">
                                    <i class="fa-solid fa-user-gear me-2"></i>Quản Lý Hệ Thống
                                </button>
                                <ul class="dropdown-menu dropdown-menu-dark shadow" aria-labelledby="adminMenu">
                                    <li>
                                        <!-- 2. Quản lý sách: URL gốc là /admin/book, pathInfo xử lý danh sách là /list -->
                                        <a class="dropdown-item p-2" href="${pageContext.request.contextPath}/admin/book/list">
                                            <i class="fa-solid fa-book me-2 text-warning"></i> Quản lý sách trong kho
                                        </a>
                                    </li>
                                    <li>
                                        <!-- 3. Quản lý nhân sự: Link này chạy thẳng sang UserServlet xử lý phân quyền cũ của bạn -->
                                        <a class="dropdown-item p-2" href="${pageContext.request.contextPath}/user/list">
                                            <i class="fa-solid fa-users me-2 text-warning"></i> Quản lý nhân sự
                                        </a>
                                    </li>
                                    <li><hr class="dropdown-divider"></li>

                                </ul>
                            </div>
                        </c:if>

                        <!-- Khối hiển thị thông tin User và nút Đăng xuất -->
                        <div class="d-flex align-items-center gap-2 px-3 py-2 rounded-3" style="background-color: #2d2d2d; height: 38px;">
                            <span style="font-size: 13px; color: #e0e0e0; white-space: nowrap;">
                                Hi, <strong class="text-warning">${sessionScope.currentUser.fullName}</strong>
                            </span>
                            <a href="${pageContext.request.contextPath}/user/logout" 
                               style="background: transparent; color: #ff4d4d; border: 1px solid #ff4d4d; padding: 4px 10px; border-radius: 6px; font-size: 12px; font-weight: 600; text-decoration: none; white-space: nowrap;">
                                Đăng xuất
                            </a>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</nav>