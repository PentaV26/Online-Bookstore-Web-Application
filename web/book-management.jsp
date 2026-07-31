<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <!DOCTYPE html>
        <html lang="vi">

        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>Quản lý Kho sách & Thể loại</title>
            <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
            <link rel="stylesheet" href="${pageContext.request.contextPath}/css/book-management.css">
            <style>
                /* ===== TOAST NOTIFICATION ===== */
                #toast-container {
                    position: fixed;
                    top: 24px;
                    right: 24px;
                    z-index: 9999;
                    display: flex;
                    flex-direction: column;
                    gap: 10px;
                    pointer-events: none;
                }
                .toast {
                    display: flex;
                    align-items: center;
                    gap: 12px;
                    padding: 14px 20px;
                    border-radius: 10px;
                    box-shadow: 0 8px 24px rgba(0,0,0,.18);
                    font-size: 14px;
                    font-weight: 600;
                    min-width: 280px;
                    max-width: 380px;
                    pointer-events: all;
                    animation: toastIn .35s cubic-bezier(.21,1.02,.73,1) forwards;
                    position: relative;
                    overflow: hidden;
                }
                .toast::after {
                    content: '';
                    position: absolute;
                    bottom: 0; left: 0;
                    height: 3px;
                    background: rgba(255,255,255,.5);
                    animation: toastProgress 3.5s linear forwards;
                    width: 100%;
                }
                .toast.toast-success { background: #1cc88a; color: #fff; }
                .toast.toast-error   { background: #e74a3b; color: #fff; }
                .toast.toast-warning { background: #f6c23e; color: #fff; }
                .toast .toast-icon   { font-size: 20px; flex-shrink: 0; }
                .toast .toast-close  {
                    margin-left: auto; cursor: pointer;
                    background: none; border: none;
                    color: rgba(255,255,255,.8); font-size: 16px;
                    flex-shrink: 0; padding: 0;
                }
                .toast.toast-out {
                    animation: toastOut .3s ease-in forwards;
                }
                @keyframes toastIn {
                    from { transform: translateX(120%); opacity: 0; }
                    to   { transform: translateX(0);    opacity: 1; }
                }
                @keyframes toastOut {
                    from { transform: translateX(0);    opacity: 1; }
                    to   { transform: translateX(120%); opacity: 0; }
                }
                @keyframes toastProgress {
                    from { width: 100%; }
                    to   { width: 0%; }
                }
            </style>
        </head>

        <body class="book-module-body">

            <div class="book-management-wrapper">

                <header class="module-header">
                    <h2>Quản lý Kho Sách & Thể Loại</h2>
                </header>

                <%-- Thông báo thành công / lỗi sau redirect --%>
                <c:if test="${not empty param.msg}">
                    <c:choose>
                        <c:when test="${param.msg == 'add_success'}">
                            <div style="background:#d4edda;color:#155724;padding:10px 16px;border-radius:6px;margin-bottom:15px;border:1px solid #c3e6cb">
                                <i class="fas fa-check-circle"></i> Thêm sách mới thành công!
                            </div>
                        </c:when>
                        <c:when test="${param.msg == 'edit_success'}">
                            <div style="background:#d4edda;color:#155724;padding:10px 16px;border-radius:6px;margin-bottom:15px;border:1px solid #c3e6cb">
                                <i class="fas fa-check-circle"></i> Cập nhật sách thành công!
                            </div>
                        </c:when>
                        <c:when test="${param.msg == 'delete_success'}">
                            <div style="background:#d4edda;color:#155724;padding:10px 16px;border-radius:6px;margin-bottom:15px;border:1px solid #c3e6cb">
                                <i class="fas fa-check-circle"></i> Đã xóa sách thành công!
                            </div>
                        </c:when>
                        <c:when test="${param.msg == 'delete_fail'}">
                            <div style="background:#f8d7da;color:#721c24;padding:10px 16px;border-radius:6px;margin-bottom:15px;border:1px solid #f5c6cb">
                                <i class="fas fa-exclamation-circle"></i> Xóa sách thất bại. Vui lòng thử lại!
                            </div>
                        </c:when>
                    </c:choose>
                </c:if>

                <%--====================METRICS CARDS (Số liệu thống kê động)====================--%>
                    <section class="metrics-container">
                        <div class="metric-card border-blue">
                            <div class="metric-info">
                                <span class="metric-title">Tổng số Sách</span>
                                <h3 class="metric-value">${totalBooks}</h3>
                            </div>
                            <i class="fas fa-book metric-icon text-blue"></i>
                        </div>
                        <div class="metric-card border-green">
                            <div class="metric-info">
                                <span class="metric-title">Các Thể Loại</span>
                                <h3 class="metric-value">${totalCategories}</h3>
                            </div>
                            <i class="fas fa-tags metric-icon text-green"></i>
                        </div>
                        <div class="metric-card border-yellow">
                            <div class="metric-info">
                                <span class="metric-title">Sắp Hết Hàng</span>
                                <h3 class="metric-value">${lowStockCount}</h3>
                            </div>
                            <i class="fas fa-exclamation-triangle metric-icon text-yellow"></i>
                        </div>
                        <div class="metric-card border-red">
                            <div class="metric-info">
                                <span class="metric-title">Ngừng Kinh Doanh</span>
                                <h3 class="metric-value">${inactiveCount}</h3>
                            </div>
                            <i class="fas fa-ban metric-icon text-red"></i>
                        </div>
                    </section>

                    <%--====================TOOLBAR: TÌM KIẾM & LỌC====================--%>
                        <section class="toolbar-section">
                            <form action="${pageContext.request.contextPath}/admin/book/list" method="GET"
                                class="filter-form">
                                <div class="search-box">
                                    <i class="fas fa-search"></i>
                                    <input type="text" name="search" placeholder="Nhập tên sách hoặc tác giả..."
                                        value="${currentSearch}">
                                </div>

                                <%-- Dropdown thể loại: dữ liệu động từ DB --%>
                                    <select name="category" class="filter-select">
                                        <option value="">-- Tất cả thể loại --</option>
                                        <c:forEach items="${categories}" var="cat">
                                            <option value="${cat.id}" <c:if test="${currentCategory == cat.id}">selected
                                                </c:if>>
                                                ${cat.name}
                                            </option>
                                        </c:forEach>
                                    </select>

                                    <%-- Dropdown trạng thái tồn kho --%>
                                        <select name="status" class="filter-select">
                                            <option value="">-- Trạng thái --</option>
                                            <option value="IN_STOCK" <c:if test="${currentStatus == 'IN_STOCK'}">
                                                selected</c:if>>Còn hàng</option>
                                            <option value="LOW_STOCK" <c:if test="${currentStatus == 'LOW_STOCK'}">
                                                selected</c:if>>Sắp hết</option>
                                            <option value="OUT_OF_STOCK" <c:if
                                                test="${currentStatus == 'OUT_OF_STOCK'}">selected</c:if>>Hết hàng
                                            </option>
                                        </select>

                                        <button type="submit" class="btn btn-secondary">Lọc</button>
                            </form>

                            <div class="action-group">
                        <button type="button" class="btn btn-outline" id="btn-manage-category"
                                onclick="location.href='${pageContext.request.contextPath}/admin/category/list'">
                                <i class="fas fa-list"></i> QL Thể loại
                            </button>
                            <button type="button" class="btn btn-primary" id="btn-add-book"
                                onclick="location.href='${pageContext.request.contextPath}/admin/book/add'">
                                <i class="fas fa-plus"></i> Thêm Sách Mới
                            </button>
                            </div>
                        </section>

                        <%--====================BẢNG DANH SÁCH SÁCH (Dữ liệu động)====================--%>
                            <section class="table-section">
                                <table class="data-table" id="tbl-book-inventory">
                                    <thead>
                                        <tr>
                                            <th>Mã Sách</th>
                                            <th>Ảnh Bìa</th>
                                            <th>Tên Sách & Tác Giả</th>
                                            <th>Thể Loại</th>
                                            <th>Giá Bán</th>
                                            <th>Tồn Kho</th>
                                            <th>Trạng Thái</th>
                                            <th>Hành Động</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:choose>
                                            <%-- Trường hợp: Không có sách nào thỏa điều kiện lọc --%>
                                                <c:when test="${empty bookList}">
                                                    <tr>
                                                        <td colspan="8"
                                                            style="text-align: center; padding: 30px; color: #858796;">
                                                            <i class="fas fa-search"
                                                                style="font-size: 24px; margin-bottom: 10px; display:block;"></i>
                                                            Không tìm thấy sách nào phù hợp với điều kiện lọc.
                                                        </td>
                                                    </tr>
                                                </c:when>

                                                <%-- Trường hợp: Duyệt và hiển thị danh sách sách --%>
                                                    <c:otherwise>
                                                        <c:forEach items="${bookList}" var="b">
                                                            <tr>
                                                                <td><strong>#${b.code}</strong></td>

                                                                <%-- Ảnh bìa: dùng context path để tạo đường dẫn đầy đủ
                                                                    --%>
                                                                    <td>
                                                                        <c:choose>
                                                                            <c:when test="${not empty b.coverUrl}">
                                                                                <img src="${pageContext.request.contextPath}/book-covers/${b.coverUrl}"
                                                                                    alt="Ảnh bìa ${b.title}"
                                                                                    class="book-thumbnail"
                                                                                    onerror="this.src='https://via.placeholder.com/50x70'">
                                                                            </c:when>
                                                                            <c:otherwise>
                                                                                <img src="https://via.placeholder.com/50x70"
                                                                                    alt="Chưa có ảnh bìa"
                                                                                    class="book-thumbnail">
                                                                            </c:otherwise>
                                                                        </c:choose>
                                                                    </td>

                                                                    <%-- Tên sách & Tác giả --%>
                                                                        <td>
                                                                            <strong>${b.title}</strong><br>
                                                                            <span
                                                                                class="author-name">${b.authorNames}</span>
                                                                        </td>

                                                                        <%-- Thể loại --%>
                                                                            <td>${b.categoryName}</td>

                                                                            <%-- Giá bán (đã format sẵn từ Model) --%>
                                                                                <td class="price">${b.formattedPrice}
                                                                                </td>

                                                                                <%-- Số lượng tồn kho --%>
                                                                                    <td>${b.stockQty}</td>

                                                                                    <%-- Badge trạng thái tồn kho (tự
                                                                                        động đổi màu) --%>
                                                                                        <td>
                                                                                            <span
                                                                                                class="badge ${b.stockBadgeClass}">
                                                                                                ${b.stockStatusLabel}
                                                                                            </span>
                                                                                        </td>

                                                                                        <%-- Các nút hành động --%>
                                                                                            <td>
                                                                                            <div class="action-buttons">
                                                                                                <a href="${pageContext.request.contextPath}/admin/book/edit?id=${b.id}"
                                                                                                    class="action-icon edit"
                                                                                                    title="Chỉnh sửa">
                                                                                                    <i class="fas fa-edit"></i>
                                                                                                </a>
                                                                                                <a href="${pageContext.request.contextPath}/admin/book/delete?id=${b.id}"
                                                                                                    class="action-icon delete"
                                                                                                    title="Xóa"
                                                                                                    onclick="return confirm('Bạn có chắc muốn xóa sách \'${b.title}\' không?')">
                                                                                                    <i class="fas fa-trash-alt"></i>
                                                                                                </a>
                                                                                            </div>
                                                                                        </td>
                                                            </tr>
                                                        </c:forEach>
                                                    </c:otherwise>
                                        </c:choose>
                                    </tbody>
                                </table>
                            </section>

                            <%--====================PHÂN TRANG====================--%>
                                <section class="pagination-section">
                                    <span class="pagination-info">
                                        Hiển thị ${filteredCount} của ${totalBooks} sách
                                    </span>
                                    <ul class="pagination-list">
                                        <li><a href="#" class="page-link disabled"><i
                                                    class="fas fa-chevron-left"></i></a></li>
                                        <li><a href="#" class="page-link active">1</a></li>
                                        <li><a href="#" class="page-link"><i class="fas fa-chevron-right"></i></a></li>
                                    </ul>
                                </section>

            </div>

        <%-- ===== TOAST CONTAINER ===== --%>
        <div id="toast-container"></div>

        <script>
            // Hàm tạo và hiển thị toast
            function showToast(message, type) {
                const iconMap = {
                    success: 'fa-check-circle',
                    error:   'fa-times-circle',
                    warning: 'fa-exclamation-triangle'
                };
                const container = document.getElementById('toast-container');
                const toast = document.createElement('div');
                toast.className = 'toast toast-' + type;
                toast.innerHTML =
                    '<i class="fas ' + iconMap[type] + ' toast-icon"></i>' +
                    '<span>' + message + '</span>' +
                    '<button class="toast-close" onclick="dismissToast(this.parentElement)">' +
                    '  <i class="fas fa-times"></i></button>';
                container.appendChild(toast);

                // Tự đóng sau 3.5 giây
                setTimeout(function() { dismissToast(toast); }, 3500);
            }

            function dismissToast(toast) {
                if (!toast || toast.classList.contains('toast-out')) return;
                toast.classList.add('toast-out');
                setTimeout(function() { if (toast.parentElement) toast.parentElement.removeChild(toast); }, 300);
            }

            // Đọc tham số msg từ URL để hiển thị toast tương ứng
            (function() {
                const params = new URLSearchParams(window.location.search);
                const msg = params.get('msg');
                if (msg === 'add_success')    showToast('Thêm sách mới thành công!', 'success');
                else if (msg === 'edit_success')  showToast('Cập nhật sách thành công!', 'success');
                else if (msg === 'delete_success') showToast('Đã xóa sách thành công!', 'success');
                else if (msg === 'delete_fail')   showToast('Xóa thất bại. Vui lòng thử lại!', 'error');
                else if (msg === 'not_found')     showToast('Không tìm thấy sách!', 'warning');
            })();
        </script>

        </body>

        </html>