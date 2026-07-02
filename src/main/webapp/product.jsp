<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Product Management Page</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/product.css">
</head>
<body>
    <div class="header">
        <div class="header-left">
            <a href="${pageContext.request.contextPath}/logout" class="btn-logout">Logout</a>
            <c:if test="${sessionScope.user.role == 1}">
                <a href="${pageContext.request.contextPath}/suppliers" class="btn-nav">Suppliers</a>
            </c:if>
        </div>
        <h1>Product Management</h1>
        <div class="user-info">
            Welcome, ${sessionScope.user.username} 
            (${sessionScope.user.role == 1 ? 'Manager' : 'Staff'})
        </div>
    </div>

    <div class="container">
        <c:if test="${not empty error}">
            <div class="error">${error}</div>
        </c:if>

        <div class="card">
            <h2>Add New Product</h2>
            <form action="${pageContext.request.contextPath}/products" method="POST" class="form-row">
                <input type="hidden" name="action" value="insert">
                <div class="form-group">
                    <label>Product ID</label>
                    <input type="text" name="productid" required>
                </div>
                <div class="form-group">
                    <label>Name (5-50 chars)</label>
                    <input type="text" name="name" required minlength="5" maxlength="50">
                </div>
                <div class="form-group">
                    <label>Price</label>
                    <input type="number" step="0.01" min="0" name="price" required>
                </div>
                <div class="form-group">
                    <label>Supplier</label>
                    <select name="supplier_id" required>
                        <option value="">Select Supplier...</option>
                        <c:forEach var="s" items="${suppliers}">
                            <option value="${s.id}">${s.suppliername}</option>
                        </c:forEach>
                    </select>
                </div>
                <button type="submit" class="btn">Add</button>
            </form>
        </div>

        <div class="card">
            <h2>
                Product List
                <c:if test="${sessionScope.user.role == 1}">
                    <span style="font-size: 0.875rem; color: var(--text-muted); font-weight: normal;">(Top 5 Highest Priced)</span>
                </c:if>
            </h2>
            <table>
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Product ID</th>
                        <th>Name</th>
                        <th>Price</th>
                        <th>Supplier</th>
                        <th>Created By</th>
                        <th>Created At</th>
                        <th>Updated At</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="p" items="${listProduct}">
                        <tr>
                            <td>${p.id}</td>
                            <td>${p.productid}</td>
                            <td>${p.name}</td>
                            <td>$${p.price}</td>
                            <td>${p.supplier.suppliername}</td>
                            <td>${p.createdBy}</td>
                            <td><fmt:formatDate value="${p.createdAt}" pattern="yyyy-MM-dd"/></td>
                            <td><fmt:formatDate value="${p.updatedAt}" pattern="yyyy-MM-dd"/></td>
                            <td class="actions">
                                <c:if test="${p.createdBy == sessionScope.user.username}">
                                    <button class="btn-edit" 
                                            data-id="${p.id}" 
                                            data-pid="${fn:escapeXml(p.productid)}" 
                                            data-name="${fn:escapeXml(p.name)}" 
                                            data-price="${p.price}" 
                                            data-supplierid="${p.supplier.id}" 
                                            onclick="openEditModal(this)">Edit</button>
                                    <form action="${pageContext.request.contextPath}/products" method="POST" style="display:inline;">
                                        <input type="hidden" name="action" value="delete">
                                        <input type="hidden" name="id" value="${p.id}">
                                        <button type="submit" class="btn-delete" onclick="return confirm('Delete this product?')">Delete</button>
                                    </form>
                                </c:if>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>

            <c:if test="${sessionScope.user.role == 2 && noOfPages > 1}">
                <div class="pagination">
                    <c:forEach begin="1" end="${noOfPages}" var="i">
                        <c:choose>
                            <c:when test="${currentPage eq i}">
                                <a href="?page=${i}" class="active">${i}</a>
                            </c:when>
                            <c:otherwise>
                                <a href="?page=${i}">${i}</a>
                            </c:otherwise>
                        </c:choose>
                    </c:forEach>
                </div>
            </c:if>
        </div>
    </div>

    <!-- Edit Modal -->
    <div id="editModal" class="modal">
        <div class="modal-content">
            <div class="modal-header">
                <h2>Edit Product</h2>
                <button class="close-btn" onclick="closeEditModal()">&times;</button>
            </div>
            <form action="${pageContext.request.contextPath}/products" method="POST" style="display: flex; flex-direction: column; gap: 1rem;">
                <input type="hidden" name="action" value="update">
                <input type="hidden" name="id" id="edit-id">
                
                <div class="form-group">
                    <label>Product ID</label>
                    <input type="text" id="edit-productid" name="productid" required>
                </div>
                <div class="form-group">
                    <label>Name (5-50 chars)</label>
                    <input type="text" id="edit-name" name="name" required minlength="5" maxlength="50">
                </div>
                <div class="form-group">
                    <label>Price</label>
                    <input type="number" step="0.01" min="0" id="edit-price" name="price" required>
                </div>
                <div class="form-group">
                    <label>Supplier</label>
                    <select id="edit-supplier" name="supplier_id" required>
                        <c:forEach var="s" items="${suppliers}">
                            <option value="${s.id}">${s.suppliername}</option>
                        </c:forEach>
                    </select>
                </div>
                <button type="submit" class="btn">Update Product</button>
            </form>
        </div>
    </div>

    <script>
        function openEditModal(btn) {
            document.getElementById('edit-id').value = btn.getAttribute('data-id');
            document.getElementById('edit-productid').value = btn.getAttribute('data-pid');
            document.getElementById('edit-name').value = btn.getAttribute('data-name');
            document.getElementById('edit-price').value = btn.getAttribute('data-price');
            document.getElementById('edit-supplier').value = btn.getAttribute('data-supplierid');
            document.getElementById('editModal').classList.add('active');
        }
        function closeEditModal() {
            document.getElementById('editModal').classList.remove('active');
        }
    </script>
</body>
</html>
