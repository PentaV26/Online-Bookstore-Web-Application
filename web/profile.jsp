<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
    <head>
        <title>Trang cá nhân nhân sự</title>
        <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <c:if test="${empty sessionScope.currentUser}">
            <c:redirect url="/user/login" />
        </c:if>

        <nav style="text-align: center; margin-top: 20px;">
            <a href="${pageContext.request.contextPath}/user/profile">Hồ sơ cá nhân</a>

            <c:if test="${sessionScope.userRole ne 'CUSTOMER'}">
                | <a href="${pageContext.request.contextPath}/user/list">Quản lý Nhân sự</a>
                | <a href="${pageContext.request.contextPath}/user/listCustomer">Quản lý Khách hàng</a>
            </c:if>

            | <a href="${pageContext.request.contextPath}/user/logout" style="color: red;">Đăng xuất</a>
        </nav>

        <div class="container">
            <h2>Thông Tin Tài Khoản Hệ Thống</h2>
            <ul>
                <li><strong>Mã nhân sự (Id):</strong> ${sessionScope.currentUser.id}</li>
                <li><strong>Tên đăng nhập (Username):</strong> ${sessionScope.currentUser.username}</li>
                <li><strong>Họ và tên:</strong> ${sessionScope.currentUser.fullName}</li>
                <li><strong>Vai trò hệ thống:</strong> <span style="color: blue; font-weight: bold;">${sessionScope.currentUser.role}</span></li>
                <li><strong>Trạng thái:</strong> Active</li>
            </ul>
        </div>
    </body>
</html>