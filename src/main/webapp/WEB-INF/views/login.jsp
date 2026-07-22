<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false"%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>登录 - 资产管理系统</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/admin-lte@3.2/dist/css/adminlte.min.css">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/@fortawesome/fontawesome-free@6.4/css/all.min.css">
    <style>
        body {
            background: linear-gradient(135deg, #eef2f7 0%, #d5dde8 100%);
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
        }
        .login-box .card {
            border-radius: 14px;
            overflow: hidden;
            border: none !important;
            box-shadow: 0 12px 40px rgba(0,0,0,0.08) !important;
        }
        .login-box .card-header {
            background: #1a3a7a !important;
            border-bottom: none;
            padding: 24px 20px;
        }
        .login-box .card-header h1 {
            font-weight: 300;
            letter-spacing: 2px;
            color: #fff;
        }
        .login-box .card-header h1 b {
            font-weight: 700;
        }
    </style>
</head>
<body>
<div class="login-box">
    <div class="card shadow-lg">
        <div class="card-header text-center">
            <h1><b>资产</b>管理系统</h1>
            <p class="text-white-50 mb-0" style="font-size:0.9rem;">企业轻量资产 · 全生命周期管理</p>
        </div>
        <div class="card-body">
            <div id="login-error" class="alert alert-danger" style="display:none;">用户名或密码错误</div>
            <form id="loginForm">
                <div class="input-group mb-3">
                    <input type="text" id="login-user" class="form-control" value="admin" placeholder="用户名" required>
                    <div class="input-group-append">
                        <div class="input-group-text"><i class="fas fa-user"></i></div>
                    </div>
                </div>
                <div class="input-group mb-3">
                    <input type="password" id="login-pwd" class="form-control" value="123456" placeholder="密码" required>
                    <div class="input-group-append">
                        <div class="input-group-text"><i class="fas fa-lock"></i></div>
                    </div>
                </div>
                <div class="row">
                    <div class="col-8">
                        <div class="icheck-primary">
                            <input type="checkbox" id="remember" checked>
                            <label for="remember">记住我</label>
                        </div>
                    </div>
                    <div class="col-4">
                        <button type="submit" class="btn btn-primary btn-block">登录</button>
                    </div>
                </div>
            </form>
            <div class="mt-3 text-center text-muted"><small>演示账号：admin / 123456</small></div>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/jquery@3.6/dist/jquery.min.js"></script>
<script>
    $(function() {
        $('#loginForm').on('submit', function(e) {
            e.preventDefault();
            var userName = $('#login-user').val();
            var password = $('#login-pwd').val();
            $.ajax({
                url: '${pageContext.request.contextPath}/api/user/login',
                type: 'POST',
                data: { userName: userName, password: password },
                dataType: 'json',
                success: function(res) {
                    if (res.code === 200) {
                        // 存储 token 到 localStorage（方便后续前端 API 调用）
                        localStorage.setItem('token', res.data.token);
                        localStorage.setItem('userName', res.data.userName);
                        localStorage.setItem('realName', res.data.realName);
                        localStorage.setItem('access', res.data.access);
                        // 跳转到仪表盘，浏览器会自动携带 Cookie 中的 token
                        window.location.href = '${pageContext.request.contextPath}/dashboard';
                    } else {
                        $('#login-error').text(res.msg).show();
                    }
                },
                error: function() {
                    $('#login-error').text('请求失败').show();
                }
            });
        });
    });
</script>
</body>
</html>