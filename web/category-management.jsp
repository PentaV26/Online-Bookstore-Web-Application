<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Quản lý Thể Loại</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/book-management.css">
    <style>
        .cat-card {
            background: #fff; border-radius: 10px;
            box-shadow: 0 0.15rem 1.75rem rgba(58,59,69,.15);
            padding: 28px 32px; max-width: 800px; margin: 0 auto;
        }
        .cat-card h3 { margin: 0 0 20px; color: #333; font-size: 19px;
            border-bottom: 2px solid #1cc88a; padding-bottom: 10px; }
        .cat-table { width: 100%; border-collapse: collapse; }
        .cat-table th, .cat-table td {
            padding: 12px 16px; border-bottom: 1px solid #e3e6f0;
            text-align: left; font-size: 14px;
        }
        .cat-table th { background: #f8f9fc; font-weight: 700; color: #444; }
        .cat-table tr:hover td { background: #f8f9fc; }
        .edit-input { border: 1px solid #e3e6f0; border-radius: 4px;
            padding: 6px 10px; font-size: 14px; width: 180px; }
        .edit-input:focus { border-color: #1cc88a; outline: none; }
        .btn-sm { padding: 5px 11px; font-size: 13px; border-radius: 4px;
            cursor: pointer; border: none; font-weight: 600; transition: all .2s; }
        .btn-save  { background: #1cc88a; color: #fff; }
        .btn-save:hover  { background: #17a673; }
        .btn-del   { background: #e74a3b; color: #fff; }
        .btn-del:hover   { background: #c23321; }
        .badge-count { background: #eaf4ff; color: #4e73df; padding: 3px 10px;
            border-radius: 20px; font-size: 12px; font-weight: 600; }
        .add-form { display: flex; gap: 10px; margin-top: 20px; align-items: center; }
        .add-form input { flex: 1; padding: 9px 12px; border: 1px solid #e3e6f0;
            border-radius: 5px; font-size: 14px; outline: none; }
        .add-form input:focus { border-color: #1cc88a; }
        .alert-success { background:#d4edda; color:#155724; padding:10px 16px;
            border-radius:6px; margin-bottom:16px; border:1px solid #c3e6cb; }
        .alert-error   { background:#f8d7da; color:#721c24; padding:10px 16px;
            border-radius:6px; margin-bottom:16px; border:1px solid #f5c6cb; }
    </style>
</head>
<body class="book-module-body">
<div class="book-management-wrapper">

    <header class="module-header" style="display:flex;align-items:center;gap:12px;">
        <a href="${pageContext.request.contextPath}/admin/book/list" class="btn btn-outline" style="font-size:13px;">
            <i class="fas fa-arrow-left"></i> Quay lại Danh sách Sách
        </a>
        <h2 style="margin:0;">Quản lý Thể Loại</h2>
    </header>

    <div class="cat-card">
        <h3><i class="fas fa-tags" style="color:#1cc88a"></i> Danh sách thể loại</h3>

        <%-- Thông báo --%>
        <c:if test="${not empty successMsg}">
            <div class="alert-success"><i class="fas fa-check-circle"></i> ${successMsg}</div>
        </c:if>
        <c:if test="${not empty errorMsg}">
            <div class="alert-error"><i class="fas fa-exclamation-circle"></i> ${errorMsg}</div>
        </c:if>

        <%-- Bảng danh sách thể loại --%>
        <table class="cat-table" id="tbl-categories">
            <thead>
                <tr>
                    <th style="width:50px">STT</th>
                    <th>Tên Thể Loại</th>
                    <th style="width:120px;text-align:center">Số Sách</th>
                    <th style="width:180px;text-align:center">Hành Động</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${empty categoryList}">
                        <tr>
                            <td colspan="4" style="text-align:center;padding:24px;color:#858796;">
                                Chưa có thể loại nào.
                            </td>
                        </tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach items="${categoryList}" var="row" varStatus="loop">
                            <c:set var="cat"       value="${row[0]}" />
                            <c:set var="bookCount" value="${row[1]}" />
                            <tr>
                                <td>${loop.index + 1}</td>
                                <td>
                                    <%-- Form inline sửa tên --%>
                                    <form action="${pageContext.request.contextPath}/admin/category/edit"
                                          method="POST" style="display:flex;align-items:center;gap:8px;">
                                        <input type="hidden" name="id" value="${cat.id}">
                                        <input class="edit-input" type="text" name="name"
                                               value="${cat.name}" required>
                                        <button class="btn-sm btn-save" type="submit" title="Lưu">
                                            <i class="fas fa-save"></i>
                                        </button>
                                    </form>
                                </td>
                                <td style="text-align:center">
                                    <span class="badge-count">${bookCount} sách</span>
                                </td>
                                <td style="text-align:center">
                                    <a href="${pageContext.request.contextPath}/admin/category/delete?id=${cat.id}"
                                       class="btn-sm btn-del"
                                       onclick="return confirm('Xóa thể loại \'${cat.name}\'? Thao tác này không thể hoàn tác!')"
                                       title="Xóa thể loại">
                                        <i class="fas fa-trash-alt"></i> Xóa
                                    </a>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </tbody>
        </table>

        <%-- Form thêm thể loại mới --%>
        <form action="${pageContext.request.contextPath}/admin/category/add" method="POST">
            <div class="add-form">
                <input type="text" name="name" placeholder="Nhập tên thể loại mới..." required>
                <button type="submit" class="btn btn-primary">
                    <i class="fas fa-plus"></i> Thêm Thể Loại
                </button>
            </div>
        </form>
    </div>
</div>
</body>
</html>
