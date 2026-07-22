<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored ="false"%>
<nav class="main-header navbar navbar-expand navbar-white navbar-light">
    <ul class="navbar-nav">
        <li class="nav-item">
            <a class="nav-link" data-widget="pushmenu" href="#"><i class="fas fa-bars"></i></a>
        </li>
        <li class="nav-item d-none d-sm-inline-block">
            <a href="${pageContext.request.contextPath}/dashboard" class="nav-link">首页</a>
        </li>
    </ul>

    <ul class="navbar-nav ml-auto">
        <li class="nav-item dropdown">
            <a class="nav-link" data-toggle="dropdown" href="#">
                <i class="far fa-user"></i>
                <span id="nav-username">
                    ${sessionScope.userName != null ? sessionScope.userName : '游客'}
                </span>
            </a>
            <div class="dropdown-menu dropdown-menu-right">
                <a href="#" onclick="logout()" class="dropdown-item">
                    <i class="fas fa-sign-out-alt mr-2"></i>退出登录
                </a>
            </div>
        </li>
    </ul>

    <script>
        function logout() {
            // 清除本地存储
            localStorage.removeItem('token');
            // 调用登出接口
            fetch('${pageContext.request.contextPath}/api/user/logout', { method: 'POST' })
                .finally(() => {
                    window.location.href = '${pageContext.request.contextPath}/login';
                });
        }
    </script>
</nav>