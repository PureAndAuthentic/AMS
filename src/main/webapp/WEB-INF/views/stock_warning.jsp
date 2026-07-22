<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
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
                        <h1 class="m-0 text-danger"><i class="fas fa-exclamation-triangle mr-2"></i>库存预警</h1>
                    </div>
                    <div class="col-sm-6">
                        <ol class="breadcrumb float-sm-right">
                            <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/dashboard">首页</a></li>
                            <li class="breadcrumb-item active">库存预警</li>
                        </ol>
                    </div>
                </div>
            </div>
        </div>
        <section class="content">
            <div class="container-fluid">
                <div class="row mb-3">
                    <div class="col-lg-6 col-md-6 col-sm-12">
                        <div class="stat-card">
                            <div class="stat-left">
                                <span class="stat-label">库存预警资产数</span>
                                <span class="stat-value" id="sw-count">${stockWarningCount}</span>
                            </div>
                            <div class="stat-icon-block red">
                                <i class="fas fa-exclamation-circle"></i>
                            </div>
                        </div>
                    </div>
                    <div class="col-lg-6 col-md-6 col-sm-12">
                        <div class="stat-card">
                            <div class="stat-left">
                                <span class="stat-label">建议补货总量</span>
                                <span class="stat-value" id="sw-suggest">${suggestTotal}</span>
                            </div>
                            <div class="stat-icon-block orange">
                                <i class="fas fa-shopping-cart"></i>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="card">
                    <div class="card-header bg-danger">
                        <h3 class="card-title" style="color:#fff !important;"><i class="fas fa-bell mr-2"></i>低库存资产列表</h3>
                    </div>
                    <div class="card-body p-0">
                        <table class="table table-bordered table-hover">
                            <thead>
                            <tr>
                                <th>编码</th>
                                <th>资产名称</th>
                                <th>分类</th>
                                <th>供应商</th>
                                <th>当前库存</th>
                                <th>安全库存</th>
                                <th>缺口</th>
                                <th>建议补货</th>
                                <th>状态</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="a" items="${stockWarningList}">
                                <tr class="table-danger">
                                    <td>${a.code}</td>
                                    <td>${a.name}</td>
                                    <td>${a.categoryName}</td>
                                    <td>${a.supplierName}</td>
                                    <td class="font-weight-bold text-danger">${a.currentQuantity}</td>
                                    <td>${a.safetyQuantity}</td>
                                    <td class="text-danger">-${a.safetyQuantity - a.currentQuantity}</td>
                                    <td class="suggest-purchase">${a.safetyQuantity * 2 - a.currentQuantity}</td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${a.status == 1}"><span class="badge badge-success">在库</span></c:when>
                                            <c:when test="${a.status == 2}"><span class="badge badge-info">已领用</span></c:when>
                                            <c:when test="${a.status == 3}"><span class="badge badge-warning">维修中</span></c:when>
                                            <c:when test="${a.status == 4}"><span class="badge badge-secondary">已报废</span></c:when>
                                        </c:choose>
                                    </td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty stockWarningList}">
                                <tr><td colspan="9" class="text-muted text-center">暂无库存预警</td></tr>
                            </c:if>
                            </tbody>
                        </table>
                    </div>
                    <div class="card-footer bg-light">
                        <div class="alert alert-warning mb-0"><i class="fas fa-info-circle mr-1"></i>
                            <strong>补货建议：</strong>建议补货量 = 安全库存 × 2 − 当前库存。请及时补货。
                        </div>
                    </div>
                </div>
            </div>
        </section>
    </div>
    <%@ include file="common/footer.jsp" %>
</div>
</body>
</html>