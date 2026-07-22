<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored ="false"%>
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
                    <div class="col-sm-6">
                        <h1 class="m-0"><i class="fas fa-boxes mr-2"></i>资产档案</h1>
                    </div>
                    <div class="col-sm-6">
                        <ol class="breadcrumb float-sm-right">
                            <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/dashboard">首页</a></li>
                            <li class="breadcrumb-item active">资产档案</li>
                        </ol>
                    </div>
                </div>
            </div>
        </div>

        <section class="content">
            <div class="container-fluid">
                <div class="card">
                    <div class="card-header">
                        <div class="row align-items-center">
                            <div class="col-md-5">
                                <form method="get" action="${pageContext.request.contextPath}/asset/list" class="form-inline">
                                    <div class="input-group">
                                        <input type="text" name="keyword" class="form-control" placeholder="搜索名称/编码..." value="${keyword}">
                                        <div class="input-group-append">
                                            <button type="submit" class="btn btn-primary"><i class="fas fa-search"></i></button>
                                        </div>
                                    </div>
                                </form>
                            </div>
                            <div class="col-md-7 text-right">
                                <c:if test="${fn:contains(sessionScope.permissions, 'asset:add')}">
                                    <a href="${pageContext.request.contextPath}/asset/edit" class="btn btn-success">
                                        <i class="fas fa-plus mr-1"></i>新增资产
                                    </a>
                                </c:if>
                            </div>
                        </div>
                    </div>
                    <div class="card-body p-0">
                        <table class="table table-bordered table-striped table-hover">
                            <thead>
                            <tr>
                                <th>ID</th><th>编码</th><th>名称</th><th>分类</th><th>供应商</th>
                                <th>库存</th><th>安全库存</th><th>购入日期</th><th>质保(月)</th><th>状态</th>
                                <th>操作</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="a" items="${assetList}" varStatus="vs">
                                <c:set var="stockWarn" value="${a.currentQuantity < a.safetyQuantity}" />
                                <tr class="${stockWarn ? 'table-danger' : ''}">
                                    <td>${a.id}</td>
                                    <td><span class="text-ellipsis" title="${a.code}">${a.code}</span></td>
                                    <td><span class="text-ellipsis" title="${a.name}">${a.name}</span></td>
                                    <td>${a.categoryName != null ? a.categoryName : '-'}</td>
                                    <td>${a.supplierName != null ? a.supplierName : '-'}</td>
                                    <td class="${stockWarn ? 'text-danger font-weight-bold' : ''}">${a.currentQuantity}</td>
                                    <td>${a.safetyQuantity}</td>
                                    <td><fmt:formatDate value="${a.purchaseDate}" pattern="yyyy-MM-dd"/></td>
                                    <td>${a.warrantyMonths}</td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${a.status == 1}"><span class="badge badge-success">在库</span></c:when>
                                            <c:when test="${a.status == 2}"><span class="badge badge-info">已领用</span></c:when>
                                            <c:when test="${a.status == 3}"><span class="badge badge-warning">维修中</span></c:when>
                                            <c:when test="${a.status == 4}"><span class="badge badge-secondary">已报废</span></c:when>
                                            <c:otherwise><span class="badge badge-secondary">未知</span></c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <c:if test="${fn:contains(sessionScope.permissions, 'asset:edit')}">
                                            <a href="${pageContext.request.contextPath}/asset/edit?id=${a.id}" class="btn btn-sm btn-info"><i class="fas fa-edit"></i></a>
                                        </c:if>
                                        <c:if test="${fn:contains(sessionScope.permissions, 'asset:delete')}">
                                            <button class="btn btn-sm btn-danger" onclick="if(confirm('确定删除？')) location.href='${pageContext.request.contextPath}/asset/delete?id=${a.id}'">
                                                <i class="fas fa-trash"></i>
                                            </button>
                                        </c:if>
                                    </td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty assetList}">
                                <tr><td colspan="11" class="text-muted text-center">暂无资产数据</td></tr>
                            </c:if>
                            </tbody>
                        </table>
                    </div>
                    <div class="card-footer clearfix">
                        <ul class="pagination pagination-sm m-0 float-right">
                            <c:if test="${pageBean.pageNum > 1}">
                                <li class="page-item"><a class="page-link" href="${pageContext.request.contextPath}/asset/list?page=${pageBean.pageNum-1}&keyword=${keyword}">«</a></li>
                            </c:if>
                            <c:forEach begin="1" end="${pageBean.totalPage}" var="p">
                                <li class="page-item ${p == pageBean.pageNum ? 'active' : ''}">
                                    <a class="page-link" href="${pageContext.request.contextPath}/asset/list?page=${p}&keyword=${keyword}">${p}</a>
                                </li>
                            </c:forEach>
                            <c:if test="${pageBean.pageNum < pageBean.totalPage}">
                                <li class="page-item"><a class="page-link" href="${pageContext.request.contextPath}/asset/list?page=${pageBean.pageNum+1}&keyword=${keyword}">»</a></li>
                            </c:if>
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