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
                        <h1 class="m-0"><i class="fas fa-truck mr-2"></i>供应商管理</h1>
                    </div>
                    <div class="col-sm-6">
                        <ol class="breadcrumb float-sm-right">
                            <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/dashboard">首页</a></li>
                            <li class="breadcrumb-item active">供应商管理</li>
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
                                <form method="get" action="${pageContext.request.contextPath}/supplier/list" class="form-inline">
                                    <div class="input-group">
                                        <input type="text" name="keyword" class="form-control" placeholder="搜索供应商..." value="${keyword}">
                                        <div class="input-group-append">
                                            <button type="submit" class="btn btn-primary"><i class="fas fa-search"></i></button>
                                        </div>
                                    </div>
                                </form>
                            </div>
                            <div class="col-md-6 text-right">
                                <c:if test="${fn:contains(permissions, 'supplier:add')}">
                                    <button class="btn btn-success" data-toggle="modal" data-target="#supplierModal">
                                        <i class="fas fa-plus mr-1"></i>新增供应商
                                    </button>
                                </c:if>
                            </div>
                        </div>
                    </div>
                    <div class="card-body p-0">
                        <table class="table table-bordered table-striped table-hover">
                            <thead>
                            <tr>
                                <th>ID</th><th>名称</th><th>联系人</th><th>电话</th><th>地址</th><th>状态</th><th>创建时间</th>
                                <th>操作</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="s" items="${supplierList}" varStatus="vs">
                                <tr>
                                    <td>${s.id}</td>
                                    <td>${s.name}</td>
                                    <td>${s.contact != null ? s.contact : '-'}</td>
                                    <td>${s.phone != null ? s.phone : '-'}</td>
                                    <td>${s.address != null ? s.address : '-'}</td>
                                    <td>
                                        <c:if test="${s.status == 1}"><span class="badge badge-success">合作中</span></c:if>
                                        <c:if test="${s.status == 0}"><span class="badge badge-secondary">已停用</span></c:if>
                                    </td>
                                    <td><fmt:formatDate value="${s.createTime}" pattern="yyyy-MM-dd"/></td>
                                    <td>
                                        <c:if test="${fn:contains(permissions, 'supplier:delete')}">
                                            <button class="btn btn-sm btn-danger" onclick="if(confirm('确定删除？')) location.href='${pageContext.request.contextPath}/supplier/delete?id=${s.id}'">
                                                <i class="fas fa-trash"></i>
                                            </button>
                                        </c:if>
                                    </td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty supplierList}">
                                <tr><td colspan="8" class="text-muted text-center">暂无供应商数据</td></tr>
                            </c:if>
                            </tbody>
                        </table>
                    </div>
                    <div class="card-footer clearfix">
                        <ul class="pagination pagination-sm m-0 float-right">
                            <c:if test="${pageBean.pageNum > 1}">
                                <li class="page-item"><a class="page-link" href="${pageContext.request.contextPath}/supplier/list?page=${pageBean.pageNum-1}&keyword=${keyword}">«</a></li>
                            </c:if>
                            <c:forEach begin="1" end="${pageBean.totalPage}" var="p">
                                <li class="page-item ${p == pageBean.pageNum ? 'active' : ''}">
                                    <a class="page-link" href="${pageContext.request.contextPath}/supplier/list?page=${p}&keyword=${keyword}">${p}</a>
                                </li>
                            </c:forEach>
                            <c:if test="${pageBean.pageNum < pageBean.totalPage}">
                                <li class="page-item"><a class="page-link" href="${pageContext.request.contextPath}/supplier/list?page=${pageBean.pageNum+1}&keyword=${keyword}">»</a></li>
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

<!-- 新增供应商 Modal -->
<c:if test="${fn:contains(permissions, 'supplier:add')}">
    <div class="modal fade" id="supplierModal" tabindex="-1">
        <div class="modal-dialog">
            <div class="modal-content">
                <div class="modal-header" style="background:#1a3a7a !important;color:#fff;">
                    <h5 class="modal-title" style="color:#fff !important;">新增供应商</h5>
                    <button type="button" class="close" data-dismiss="modal"><span style="color:#fff;">&times;</span></button>
                </div>
                <form method="post" action="${pageContext.request.contextPath}/supplier/save">
                    <div class="modal-body">
                        <div class="form-group">
                            <label>供应商名称 <span class="text-danger">*</span></label>
                            <input type="text" name="name" class="form-control" required>
                        </div>
                        <div class="form-group">
                            <label>联系人</label>
                            <input type="text" name="contact" class="form-control">
                        </div>
                        <div class="form-group">
                            <label>联系电话</label>
                            <input type="text" name="phone" class="form-control">
                        </div>
                        <div class="form-group">
                            <label>地址</label>
                            <textarea name="address" class="form-control" rows="2"></textarea>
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