<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Chỉnh Sửa Sách</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/book-management.css">
    <style>
        .form-card {
            background: #fff; border-radius: 10px;
            box-shadow: 0 0.15rem 1.75rem rgba(58,59,69,.15);
            padding: 30px 36px; max-width: 780px; margin: 0 auto;
        }
        .form-card h3 { margin: 0 0 24px; color: #333; font-size: 20px; border-bottom: 2px solid #f6c23e; padding-bottom: 10px; }
        .form-group { margin-bottom: 18px; }
        .form-group label { display: block; font-weight: 600; margin-bottom: 6px; color: #555; font-size: 14px; }
        .form-group input, .form-group select, .form-group textarea {
            width: 100%; padding: 9px 12px; border: 1px solid #e3e6f0;
            border-radius: 5px; font-size: 14px; outline: none; box-sizing: border-box;
            transition: border-color .2s;
        }
        .form-group input:focus, .form-group select:focus, .form-group textarea:focus { border-color: #f6c23e; }
        .form-group input[readonly] { background: #f8f9fc; color: #777; }
        .form-row { display: flex; gap: 20px; }
        .form-row .form-group { flex: 1; }
        .preview-box { width: 80px; height: 110px; border: 2px dashed #ccc; border-radius: 6px;
            display: flex; align-items: center; justify-content: center; margin-top: 8px;
            overflow: hidden; background: #fafafa; }
        .preview-box img { width: 100%; height: 100%; object-fit: cover; }
        .form-actions { display: flex; gap: 12px; margin-top: 28px; }
        .alert-error { background:#f8d7da; color:#721c24; padding:10px 16px; border-radius:6px;
            margin-bottom:18px; border:1px solid #f5c6cb; }
        .btn-warning { background: #f6c23e; color: #fff; border: none; }
        .btn-warning:hover { background: #e0ad21; }
    </style>
</head>
<body class="book-module-body">
<div class="book-management-wrapper">

    <header class="module-header" style="display:flex;align-items:center;gap:12px;">
        <a href="${pageContext.request.contextPath}/admin/book/list" class="btn btn-outline" style="font-size:13px;">
            <i class="fas fa-arrow-left"></i> Quay lại
        </a>
        <h2 style="margin:0;">Chỉnh Sửa Sách — <span style="color:#f6c23e">#${book.code}</span></h2>
    </header>

    <div class="form-card">
        <h3><i class="fas fa-edit" style="color:#f6c23e"></i> Thông tin sách</h3>

        <c:if test="${not empty error}">
            <div class="alert-error"><i class="fas fa-exclamation-circle"></i> ${error}</div>
        </c:if>

        <form action="${pageContext.request.contextPath}/admin/book/edit" method="POST">
            <%-- ID ẩn để server biết đang sửa sách nào --%>
            <input type="hidden" name="id" value="${book.id}">

            <%-- Mã sách (readonly) --%>
            <div class="form-group">
                <label>Mã Sách</label>
                <input type="text" value="${book.code}" readonly>
            </div>

            <div class="form-row">
                <%-- Tên sách --%>
                <div class="form-group" style="flex:2">
                    <label>Tên Sách <span style="color:red">*</span></label>
                    <input type="text" name="title" value="${book.title}" required>
                </div>
                <%-- Thể loại --%>
                <div class="form-group">
                    <label>Thể Loại <span style="color:red">*</span></label>
                    <select name="categoryId" required>
                        <c:forEach items="${categories}" var="cat">
                            <option value="${cat.id}" <c:if test="${cat.id == book.categoryId}">selected</c:if>>${cat.name}</option>
                        </c:forEach>
                    </select>
                </div>
            </div>

            <%-- Tác giả --%>
            <div class="form-group">
                <label>Tác Giả <span style="color:red">*</span></label>
                <input type="text" name="authorNames" value="${book.authorNames}"
                       placeholder="Ví dụ: George Orwell (cách nhau bằng dấu phẩy)" required>
            </div>

            <div class="form-row">
                <%-- Ảnh bìa --%>
                <div class="form-group">
                    <label>Tên File Ảnh Bìa</label>
                    <input type="text" name="coverUrl" id="coverInput" value="${book.coverUrl}"
                           placeholder="Ví dụ: sapiens.jpg"
                           oninput="previewCover(this.value)">
                    <div class="preview-box">
                        <c:choose>
                            <c:when test="${not empty book.coverUrl}">
                                <img id="coverPreview"
                                     src="${pageContext.request.contextPath}/book-covers/${book.coverUrl}"
                                     alt="Ảnh bìa">
                            </c:when>
                            <c:otherwise>
                                <img id="coverPreview" style="display:none" alt="">
                            </c:otherwise>
                        </c:choose>
                    </div>
                    <small style="color:#888;">File ảnh phải có sẵn trong thư mục <code>book-covers/</code></small>
                </div>

                <%-- Giá & Số lượng --%>
                <div class="form-group">
                    <label>Giá Bán (VNĐ) <span style="color:red">*</span></label>
                    <input type="number" name="price" value="${book.price}" min="0" step="1000" required>
                    <label style="margin-top:14px;">Tồn Kho <span style="color:red">*</span></label>
                    <input type="number" name="stockQty" value="${book.stockQty}" min="0" required>
                </div>
            </div>

            <div class="form-row">
                <%-- ISBN --%>
                <div class="form-group">
                    <label>ISBN</label>
                    <input type="text" name="isbn" value="${book.isbn}">
                </div>
                <%-- Trạng thái --%>
                <div class="form-group">
                    <label>Trạng Thái <span style="color:red">*</span></label>
                    <select name="status" required>
                        <option value="ACTIVE"   <c:if test="${book.status == 'ACTIVE'}">selected</c:if>>Đang kinh doanh</option>
                        <option value="INACTIVE" <c:if test="${book.status != 'ACTIVE'}">selected</c:if>>Ngừng kinh doanh</option>
                    </select>
                </div>
            </div>

            <%-- Mô tả --%>
            <div class="form-group">
                <label>Mô Tả</label>
                <textarea name="description" rows="3">${book.description}</textarea>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn btn-warning">
                    <i class="fas fa-save"></i> Lưu Thay Đổi
                </button>
                <a href="${pageContext.request.contextPath}/admin/book/list" class="btn btn-secondary">
                    <i class="fas fa-times"></i> Hủy
                </a>
            </div>
        </form>
    </div>
</div>

<script>
    function previewCover(filename) {
        const img = document.getElementById('coverPreview');
        const ctx = '${pageContext.request.contextPath}';
        if (filename.trim()) {
            img.src = ctx + '/book-covers/' + filename.trim();
            img.style.display = 'block';
            img.onerror = function() { this.style.display = 'none'; };
        } else {
            img.style.display = 'none';
        }
    }
</script>
</body>
</html>
