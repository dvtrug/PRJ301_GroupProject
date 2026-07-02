<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
        <!DOCTYPE html>
        <html lang="en">

        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>Supplier Management Page</title>
            <link rel="preconnect" href="https://fonts.googleapis.com">
            <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
            <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap"
                rel="stylesheet">
            <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/supplier.css">
        </head>

        <body>
            <div class="header">
                <div class="header-left">
                    <a href="${pageContext.request.contextPath}/logout" class="btn-logout">Logout</a>
                    <a href="${pageContext.request.contextPath}/products" class="btn-nav">Products</a>
                </div>
                <h1>Supplier Management</h1>
                <div class="user-info">
                    Welcome, ${sessionScope.user.username} (Manager)
                </div>
            </div>

            <div class="container">
                <c:if test="${not empty error}">
                    <div class="error">${error}</div>
                </c:if>

                <div class="card">
                    <h2>Add New Supplier</h2>
                    <form action="${pageContext.request.contextPath}/suppliers" method="POST" class="form-row">
                        <input type="hidden" name="action" value="insert">
                        <div class="form-group">
                            <label for="suppliername">Supplier Name (5-50 chars)</label>
                            <input type="text" id="suppliername" name="suppliername" required minlength="5"
                                maxlength="50">
                        </div>
                        <button type="submit" class="btn">Add Supplier</button>
                    </form>
                </div>

                <div class="card">
                    <h2>Supplier List</h2>
                    <table>
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>Supplier Name</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="supplier" items="${listSupplier}">
                                <tr>
                                    <td>${supplier.id}</td>
                                    <td>${supplier.suppliername}</td>
                                    <td class="actions">
                                        <button class="btn-edit"
                                            data-id="${supplier.id}"
                                            data-name="${fn:escapeXml(supplier.suppliername)}"
                                            onclick="openEditModal(this)">Edit</button>
                                        <form action="${pageContext.request.contextPath}/suppliers" method="POST"
                                            style="display:inline;">
                                            <input type="hidden" name="action" value="delete">
                                            <input type="hidden" name="id" value="${supplier.id}">
                                            <button type="submit" class="btn-delete"
                                                onclick="return confirm('Are you sure?')">Delete</button>
                                        </form>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>

            <!-- Edit Modal -->
            <div id="editModal" class="modal">
                <div class="modal-content">
                    <div class="modal-header">
                        <h2>Edit Supplier</h2>
                        <button class="close-btn" onclick="closeEditModal()">&times;</button>
                    </div>
                    <form action="${pageContext.request.contextPath}/suppliers" method="POST">
                        <input type="hidden" name="action" value="update">
                        <input type="hidden" name="id" id="edit-id">
                        <div class="form-group" style="margin-bottom: 1rem;">
                            <label for="edit-suppliername">Supplier Name</label>
                            <input type="text" id="edit-suppliername" name="suppliername" required minlength="5"
                                maxlength="50">
                        </div>
                        <button type="submit" class="btn" style="width: 100%;">Update</button>
                    </form>
                </div>
            </div>

            <script>
                function openEditModal(btn) {
                    document.getElementById('edit-id').value = btn.getAttribute('data-id');
                    document.getElementById('edit-suppliername').value = btn.getAttribute('data-name');
                    document.getElementById('editModal').classList.add('active');
                }
                function closeEditModal() {
                    document.getElementById('editModal').classList.remove('active');
                }
            </script>
        </body>

        </html>