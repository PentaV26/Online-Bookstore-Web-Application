<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%
    // ĐIỀU HƯỚNG MỚI: Vừa chạy dự án là mở thẳng giao diện trang chủ công cộng để khách xem hàng luôn
    response.sendRedirect(request.getContextPath() + "/products/home");
%>