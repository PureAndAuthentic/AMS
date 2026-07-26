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
                    <div class="col-sm-6"><h1 class="m-0"><i class="fas fa-hand-holding mr-2"></i>领用归还</h1></div>
                    <div class="col-sm-6">
                        <ol class="breadcrumb float-sm-right">
                            <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/dashboard">首页</a></li>
                            <li class="breadcrumb-item active">领用归还</li>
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
                                <form method="get" action="${pageContext.request.contextPath}/requisition/list" class="form-inline">
                                    <div class="input-group">
                                        <input type="text" name="keyword" class="form-control" placeholder="搜索单号/领用人..." value="${keyword}">
                                        <div class="input-group-append"><button type="submit" class="btn btn-primary"><i class="fas fa-search"></i></button></div>
                                    </div>
                                </form>
                            </div>
                            <div class="col-md-6 text-right">
                                <c:if test="${fn:contains(sessionScope.permissions, 'requisition:add')}">
                                    <a href="${pageContext.request.contextPath}/requisition/edit" class="btn btn-success"><i class="fas fa-plus mr-1"></i>新增领用</a>
                                </c:if>
                            </div>
                        </div>
                    </div>
                    <div class="card-body p-0">
                        <table class="table table-bordered table-striped table-hover">
                            <thead>
                            <tr>
                                <th>单号</th><th>领用人</th><th>电话</th><th>总数量</th><th>预计归还</th>
                                <th>状态</th><th>创建时间</th><th>操作</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="r" items="${list}">
                                <tr>
                                    <td>${r.requisitionNo}</td>
                                    <td>${r.recipient}</td>
                                    <td>${r.phone != null ? r.phone : '-'}</td>
                                    <td>${r.totalQuantity}</td>
                                    <td><fmt:formatDate value="${r.expectedReturnTime}" pattern="yyyy-MM-dd"/></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${r.status == 0}"><span class="badge badge-warning">使用中</span></c:when>
                                            <c:when test="${r.status == 1}"><span class="badge badge-success">已归还</span></c:when>
                                        </c:choose>
                                    </td>
                                    <td><fmt:formatDate value="${r.createTime}" pattern="yyyy-MM-dd HH:mm"/></td>
                                    <td>
                                        <a href="${pageContext.request.contextPath}/requisition/detail?id=${r.id}" class="btn btn-sm btn-info"><i class="fas fa-eye"></i></a>
                                        <c:if test="${fn:contains(sessionScope.permissions, 'requisition:edit')}">
                                            <a href="${pageContext.request.contextPath}/requisition/edit?id=${r.id}" class="btn btn-sm btn-warning"><i class="fas fa-edit"></i></a>
                                        </c:if>
                                        <c:if test="${r.status == 0 && fn:contains(sessionScope.permissions, 'requisition:requisitionReturn')}">
                                            <button class="btn btn-sm btn-success" onclick="if(confirm('确认归还？')) location.href='${pageContext.request.contextPath}/requisition/list?method=return&id=${r.id}'">
                                                <i class="fas fa-undo"></i>
                                            </button>
                                        </c:if>
                                        <c:if test="${fn:contains(sessionScope.permissions, 'requisition:delete')}">
                                            <button class="btn btn-sm btn-danger" onclick="if(confirm('确认删除？')) location.href='${pageContext.request.contextPath}/requisition/delete?id=${r.id}'"><i class="fas fa-trash"></i></button>
                                        </c:if>
                                    </td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty list}"><tr><td colspan="8" class="text-muted text-center">暂无领用记录</td></tr></c:if>
                            </tbody>
                        </table>
                    </div>
                    <div class="card-footer clearfix">
                        <ul class="pagination pagination-sm m-0 float-right">
                            <c:if test="${pageBean.pageNum > 1}"><li class="page-item"><a class="page-link" href="${pageContext.request.contextPath}/requisition/list?page=${pageBean.pageNum-1}&keyword=${keyword}">«</a></li></c:if>
                            <c:forEach begin="1" end="${pageBean.totalPage}" var="p">
                                <li class="page-item ${p == pageBean.pageNum ? 'active' : ''}"><a class="page-link" href="${pageContext.request.contextPath}/requisition/list?page=${p}&keyword=${keyword}">${p}</a></li>
                            </c:forEach>
                            <c:if test="${pageBean.pageNum < pageBean.totalPage}"><li class="page-item"><a class="page-link" href="${pageContext.request.contextPath}/requisition/list?page=${pageBean.pageNum+1}&keyword=${keyword}">»</a></li></c:if>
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