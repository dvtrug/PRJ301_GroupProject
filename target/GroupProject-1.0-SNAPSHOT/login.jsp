<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <!DOCTYPE html>
        <html lang="en">

        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>Login Page</title>
            <link rel="preconnect" href="https://fonts.googleapis.com">
            <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
            <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap"
                rel="stylesheet">
            <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/login.css">
            <!-- Google Identity Services -->
            <script src="https://accounts.google.com/gsi/client" async defer></script>
        </head>

        <body>
            <div class="login-container">
                <h2>Welcome Back</h2>

                <c:if test="${not empty error}">
                    <div class="error">${error}</div>
                </c:if>

                <form action="${pageContext.request.contextPath}/login" method="POST">
                    <div class="form-group">
                        <label for="username">Username</label>
                        <input type="text" id="username" name="username" required>
                    </div>
                    <div class="form-group">
                        <label for="password">Password</label>
                        <input type="password" id="password" name="password" required>
                    </div>
                    <button type="submit" class="btn">Login</button>
                </form>

                <div class="divider">OR</div>

                <!-- Google Login Form -->
                <div class="google-login-container">
                    <div id="g_id_onload"
                        data-client_id="210522659641-c8mpm9uih98bscrj78pai7urlg87cijv.apps.googleusercontent.com"
                        data-context="signin" data-ux_mode="popup"
                        data-login_uri="${pageContext.request.contextPath}/google-login" data-auto_prompt="false">
                    </div>
                    <div class="g_id_signin" data-type="standard" data-shape="rectangular" data-theme="outline"
                        data-text="signin_with" data-size="large" data-logo_alignment="left">
                    </div>
                </div>
                <p style="text-align: center; font-size: 12px; color: #a0aec0; margin-top: 16px;">
                    Note: Google Login requires configuring a valid Client ID.
                </p>
            </div>
        </body>

        </html>