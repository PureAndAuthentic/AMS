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
                        <h1 class="m-0 text-warning"><i class="fas fa-clock mr-2"></i>到期预警</h1>
                    </div>
                    <div class="col-sm-6">
                        <ol class="breadcrumb float-sm-right">
                            <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/dashboard">首页</a></li>
                            <li class="breadcrumb-item active">到期预警</li>
                        </ol>
                    </div>
                </div>
            </div>
        </div>
        <section class="content">
            <div class="container-fluid">
                <!-- 统计卡片 -->
                <div class="row mb-3">
                    <div class="col-lg-12 col-md-12 col-sm-12">
                        <div class="stat-card">
                            <div class="stat-left">
                                <span class="stat-label">质保到期预警资产数</span>
                                <span class="stat-value" id="ew-count">${expiryWarningCount}</span>
                            </div>
                            <div class="stat-icon-block orange">
                                <i class="fas fa-clock"></i>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- 资产列表 -->
                <div class="card">
                    <div class="card-header bg-warning">
                        <h3 class="card-title" style="color:#fff !important;"><i class="fas fa-bell mr-2"></i>质保即将到期资产</h3>
                    </div>
                    <div class="card-body p-0">
                        <table class="table table-bordered table-hover">
                            <thead>
                            <tr>
                                <th>编码</th>
                                <th>资产名称</th>
                                <th>分类</th>
                                <th>供应商</th>
                                <th>购入日期</th>
                                <th>质保月数</th>
                                <th>质保到期日</th>
                                <th>状态</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="a" items="${expiryWarningList}">
                                <tr class="table-warning">
                                    <td>${a.code}</td>
                                    <td>${a.name}</td>
                                    <td>${a.categoryName != null ? a.categoryName : '-'}</td>
                                    <td>${a.supplierName != null ? a.supplierName : '-'}</td>
                                    <td><fmt:formatDate value="${a.purchaseDate}" pattern="yyyy-MM-dd"/></td>
                                    <td>${a.warrantyMonths}</td>
                                    <td>
                                        <c:set var="expiryKey" value="expiryDate_${a.id}" />
                                        <span class="font-weight-bold">${requestScope[expiryKey]}</span>
                                        <i class="fas fa-clock text-warning"></i>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${a.status == 1}"><span class="badge badge-success">在库</span></c:when>
                                            <c:when test="${a.status == 2}"><span class="badge badge-info">已领用</span></c:when>
                                            <c:when test="${a.status == 3}"><span class="badge badge-warning">维修中</span></c:when>
                                            <c:when test="${a.status == 4}"><span class="badge badge-secondary">已报废</span></c:when>
                                            <c:otherwise><span class="badge badge-secondary">未知</span></c:otherwise>
                                        </c:choose>
                                    </td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty expiryWarningList}">
                                <tr><td colspan="8" class="text-muted text-center">暂无到期预警</td></tr>
                            </c:if>
                            </tbody>
                        </table>
                    </div>
                    <div class="card-footer bg-light">
                        <div class="alert alert-warning mb-0">
                            <i class="fas fa-info-circle mr-1"></i>
                            <strong>建议：</strong>质保即将到期，建议联系供应商延保或安排检修。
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