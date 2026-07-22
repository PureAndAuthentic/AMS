<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored ="false"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="common/header.jsp" %>
<body class="hold-transition sidebar-mini layout-fixed">
<div class="wrapper">
    <%@ include file="common/navbar.jsp" %>
    <%@ include file="common/sidebar.jsp" %>

    <div class="content-wrapper">
        <div class="content-header">
            <div class="container-fluid">
                <div class="row mb-2">
                    <div class="col-sm-6">
                        <h1 class="m-0 text-danger"><i class="fas fa-exclamation-triangle"></i> 出错了</h1>
                    </div>
                </div>
            </div>
        </div>
        <section class="content">
            <div class="container-fluid">
                <div class="card">
                    <div class="card-body">
                        <div class="alert alert-danger">
                            <h4><i class="icon fas fa-ban"></i> 错误信息</h4>
                            <p>${errorMsg != null ? errorMsg : '系统繁忙，请稍后重试'}</p>
                        </div>
                        <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-primary">返回首页</a>
                    </div>
                </div>
            </div>
        </section>
    </div>

    <%@ include file="common/footer.jsp" %>
</div>
</body>
</html>