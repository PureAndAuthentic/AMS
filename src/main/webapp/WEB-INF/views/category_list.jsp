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
                        <h1 class="m-0"><i class="fas fa-tags mr-2"></i>分类管理</h1>
                    </div>
                    <div class="col-sm-6">
                        <ol class="breadcrumb float-sm-right">
                            <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/dashboard">首页</a></li>
                            <li class="breadcrumb-item active">分类管理</li>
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
                                <form method="get" action="${pageContext.request.contextPath}/category/list" class="form-inline">
                                    <div class="input-group">
                                        <input type="text" name="keyword" class="form-control" placeholder="搜索分类..." value="${keyword}">
                                        <div class="input-group-append">
                                            <button type="submit" class="btn btn-primary"><i class="fas fa-search"></i></button>
                                        </div>
                                    </div>
                                </form>
                            </div>
                            <div class="col-md-6 text-right">
                                <c:if test="${fn:contains(permissions, 'category:add')}">
                                    <button class="btn btn-success" data-toggle="modal" data-target="#categoryModal">
                                        <i class="fas fa-plus mr-1"></i>新增分类
                                    </button>
                                </c:if>
                            </div>
                        </div>
                    </div>
                    <div class="card-body p-0">
                        <table class="table table-bordered table-striped table-hover">
                            <thead>
                            <tr><th>ID</th><th>分类名称</th><th>描述</th><th>创建时间</th><th>操作</th></tr>
                            </thead>
                            <tbody>
                            <c:forEach var="c" items="${categoryList}" varStatus="vs">
                                <tr>
                                    <td>${c.id}</td>
                                    <td>${c.name}</td>
                                    <td>${c.description != null ? c.description : '-'}</td>
                                    <td><fmt:formatDate value="${c.createTime}" pattern="yyyy-MM-dd"/></td>
                                    <td>
                                        <c:if test="${fn:contains(permissions, 'category:delete')}">
                                            <button class="btn btn-sm btn-danger" onclick="if(confirm('确定删除？')) location.href='${pageContext.request.contextPath}/category/delete?id=${c.id}'">
                                                <i class="fas fa-trash"></i>
                                            </button>
                                        </c:if>
                                    </td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty categoryList}">
                                <tr><td colspan="5" class="text-muted text-center">暂无分类数据</td></tr>
                            </c:if>
                            </tbody>
                        </table>
                    </div>
                    <div class="card-footer clearfix">
                        <ul class="pagination pagination-sm m-0 float-right">
                            <c:if test="${pageBean.pageNum > 1}">
                                <li class="page-item"><a class="page-link" href="${pageContext.request.contextPath}/category/list?page=${pageBean.pageNum-1}&keyword=${keyword}">«</a></li>
                            </c:if>
                            <c:forEach begin="1" end="${pageBean.totalPage}" var="p">
                                <li class="page-item ${p == pageBean.pageNum ? 'active' : ''}">
                                    <a class="page-link" href="${pageContext.request.contextPath}/category/list?page=${p}&keyword=${keyword}">${p}</a>
                                </li>
                            </c:forEach>
                            <c:if test="${pageBean.pageNum < pageBean.totalPage}">
                                <li class="page-item"><a class="page-link" href="${pageContext.request.contextPath}/category/list?page=${pageBean.pageNum+1}&keyword=${keyword}">»</a></li>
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

<!-- 新增分类 Modal -->
<c:if test="${fn:contains(permissions, 'category:add')}">
    <div class="modal fade" id="categoryModal" tabindex="-1">
        <div class="modal-dialog">
            <div class="modal-content">
                <div class="modal-header" style="background:#1a3a7a !important;color:#fff;">
                    <h5 class="modal-title" style="color:#fff !important;">新增分类</h5>
                    <button type="button" class="close" data-dismiss="modal"><span style="color:#fff;">&times;</span></button>
                </div>
                <form method="post" action="${pageContext.request.contextPath}/category/save">
                    <div class="modal-body">
                        <div class="form-group">
                            <label>分类名称 <span class="text-danger">*</span></label>
                            <input type="text" name="name" class="form-control" required>
                        </div>
                        <div class="form-group">
                            <label>描述</label>
                            <textarea name="description" class="form-control" rows="2"></textarea>
                        </div>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-default" data-dismiss="modal">取消</button>
                        <button type="submit" class="btn btn-primary">保存</button>
                    </div>
                </form>
            </div>
        </div>
    </div>
</c:if>
</body>
</html>