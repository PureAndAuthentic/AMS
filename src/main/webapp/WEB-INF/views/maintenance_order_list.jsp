<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ include file="common/header.jsp" %>
<body class="hold-transition sidebar-mini layout-fixed">
<div class="wrapper">
    <%@ include file="common/navbar.jsp" %>
    <%@ include file="common/sidebar.jsp" %>
    <div class="content-wrapper">
        <div class="content-header">
            <div class="container-fluid">
                <div class="row mb-2">
                    <div class="col-sm-6"><h1 class="m-0"><i class="fas fa-tools mr-2"></i>维修管理</h1></div>
                    <div class="col-sm-6">
                        <ol class="breadcrumb float-sm-right">
                            <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/dashboard">首页</a></li>
                            <li class="breadcrumb-item active">维修管理</li>
                        </ol>
                    </div>
                </div>
            </div>
        </div>
        <section class="content">
            <div class="container-fluid">
                <div class="card">
                    <div class="card-header">
                        <div class="row">
                            <div class="col-md-6">
                                <form method="get" action="${pageContext.request.contextPath}/maintenance/list" class="form-inline">
                                    <div class="input-group">
                                        <input type="text" name="keyword" class="form-control" placeholder="搜索单号/技师..." value="${keyword}">
                                        <div class="input-group-append"><button type="submit" class="btn btn-primary"><i class="fas fa-search"></i></button></div>
                                    </div>
                                </form>
                            </div>
                            <div class="col-md-6 text-right">
                                <c:if test="${fn:contains(sessionScope.permissions, 'maintenance:add')}">
                                    <a href="${pageContext.request.contextPath}/maintenance/edit" class="btn btn-success"><i class="fas fa-plus mr-1"></i>新增维修单</a>
                                </c:if>
                            </div>
                        </div>
                    </div>
                    <div class="card-body p-0">
                        <table class="table table-bordered table-striped table-hover">
                            <thead>
                            <tr>
                                <th>单号</th><th>技师</th><th>电话</th><th>总工时</th><th>总费用</th>
                                <th>状态</th><th>备注</th><th>操作</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="m" items="${list}">
                                <tr>
                                    <td>${m.maintenanceOrderNo}</td>
                                    <td>${m.repairTechnician != null ? m.repairTechnician : '-'}</td>
                                    <td>${m.phone != null ? m.phone : '-'}</td>
                                    <td>${m.repairDuration} h</td>
                                    <td><fmt:formatNumber value="${m.totalAmount}" type="currency" currencySymbol="¥"/></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${m.status == 1}"><span class="badge badge-secondary">待维修</span></c:when>
                                            <c:when test="${m.status == 2}"><span class="badge badge-warning">维修中</span></c:when>
                                            <c:when test="${m.status == 3}"><span class="badge badge-success">已完成</span></c:when>
                                        </c:choose>
                                    </td>
                                    <td>${m.remark != null ? m.remark : '-'}</td>
                                    <td>
                                        <a href="${pageContext.request.contextPath}/maintenance/detail?id=${m.id}" class="btn btn-sm btn-info"><i class="fas fa-eye"></i></a>
                                        <c:if test="${fn:contains(sessionScope.permissions, 'maintenance:edit')}">
                                            <a href="${pageContext.request.contextPath}/maintenance/edit?id=${m.id}" class="btn btn-sm btn-warning"><i class="fas fa-edit"></i></a>
                                        </c:if>
                                        <c:if test="${fn:contains(sessionScope.permissions, 'maintenance:delete')}">
                                            <button class="btn btn-sm btn-danger" onclick="if(confirm('确认删除？')) location.href='${pageContext.request.contextPath}/maintenance/delete?id=${m.id}'"><i class="fas fa-trash"></i></button>
                                        </c:if>
                                    </td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty list}"><tr><td colspan="8" class="text-muted text-center">暂无维修记录</td></tr></c:if>
                            </tbody>
                        </table>
                    </div>
                    <div class="card-footer clearfix">
                        <ul class="pagination pagination-sm m-0 float-right">
                            <c:if test="${pageBean.pageNum > 1}"><li class="page-item"><a class="page-link" href="${pageContext.request.contextPath}/maintenance/list?page=${pageBean.pageNum-1}&keyword=${keyword}">«</a></li></c:if>
                            <c:forEach begin="1" end="${pageBean.totalPage}" var="p">
                                <li class="page-item ${p == pageBean.pageNum ? 'active' : ''}"><a class="page-link" href="${pageContext.request.contextPath}/maintenance/list?page=${p}&keyword=${keyword}">${p}</a></li>
                            </c:forEach>
                            <c:if test="${pageBean.pageNum < pageBean.totalPage}"><li class="page-item"><a class="page-link" href="${pageContext.request.contextPath}/maintenance/list?page=${pageBean.pageNum+1}&keyword=${keyword}">»</a></li></c:if>
                        </ul>
                        <span class="text-muted">共 ${pageBean.totalCount} 条记录</span>
                    </div>
                </div>
            </div>
        </section>
    </div>
    <%@ include file="common/footer.jsp" %>
</div>
</body>
</html>