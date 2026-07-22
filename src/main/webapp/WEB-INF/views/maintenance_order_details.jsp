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
                    <div class="col-sm-6"><h1 class="m-0">维修详情</h1></div>
                    <div class="col-sm-6">
                        <ol class="breadcrumb float-sm-right">
                            <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/dashboard">首页</a></li>
                            <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/maintenance/list">维修管理</a></li>
                            <li class="breadcrumb-item active">详情</li>
                        </ol>
                    </div>
                </div>
            </div>
        </div>
        <section class="content">
            <div class="container-fluid">
                <div class="card">
                    <div class="card-header bg-warning" style="color:#fff;">
                        <h3 class="card-title" style="color:#fff !important;">维修单：${master.maintenanceOrderNo}</h3>
                    </div>
                    <div class="card-body">
                        <div class="row">
                            <div class="col-md-3"><strong>技师：</strong>${master.repairTechnician != null ? master.repairTechnician : '-'}</div>
                            <div class="col-md-3"><strong>电话：</strong>${master.phone != null ? master.phone : '-'}</div>
                            <div class="col-md-3"><strong>总工时：</strong>${master.repairDuration} h</div>
                            <div class="col-md-3"><strong>总费用：</strong><fmt:formatNumber value="${master.totalAmount}" type="currency" currencySymbol="¥"/></div>
                        </div>
                        <div class="row mt-2">
                            <div class="col-md-4"><strong>状态：</strong>
                                <c:choose>
                                    <c:when test="${master.status == 1}"><span class="badge badge-secondary">待维修</span></c:when>
                                    <c:when test="${master.status == 2}"><span class="badge badge-warning">维修中</span></c:when>
                                    <c:when test="${master.status == 3}"><span class="badge badge-success">已完成</span></c:when>
                                </c:choose>
                            </div>
                            <div class="col-md-8"><strong>备注：</strong>${master.remark != null ? master.remark : '-'}</div>
                        </div>
                        <hr>
                        <h5>维修明细</h5>
                        <table class="table table-bordered table-striped">
                            <thead>
                            <tr><th>资产编码</th><th>资产名称</th><th>维修内容</th><th>单位</th><th>数量</th><th>工时</th><th>费用</th></tr>
                            </thead>
                            <tbody>
                            <c:forEach var="d" items="${details}">
                                <tr>
                                    <td>${d.assetCode != null ? d.assetCode : '-'}</td>
                                    <td>${d.assetName != null ? d.assetName : '-'}</td>
                                    <td>${d.repairContent != null ? d.repairContent : '-'}</td>
                                    <td>${d.unit}</td>
                                    <td>${d.quantity}</td>
                                    <td>${d.repairDuration} h</td>
                                    <td><fmt:formatNumber value="${d.cost}" type="currency" currencySymbol="¥"/></td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty details}">
                                <tr><td colspan="7" class="text-muted text-center">暂无明细</td></tr>
                            </c:if>
                            </tbody>
                        </table>
                    </div>
                    <div class="card-footer">
                        <a href="${pageContext.request.contextPath}/maintenance/list" class="btn btn-default"><i class="fas fa-arrow-left mr-1"></i>返回</a>
                    </div>
                </div>
            </div>
        </section>
    </div>
    <%@ include file="common/footer.jsp" %>
</div>
</body>
</html>