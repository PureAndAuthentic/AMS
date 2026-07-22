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
                        <h1 class="m-0"><i class="fas fa-${asset != null && asset.id != null ? 'edit' : 'plus'} mr-2"></i>${asset != null && asset.id != null ? '编辑资产' : '新增资产'}</h1>
                    </div>
                    <div class="col-sm-6">
                        <ol class="breadcrumb float-sm-right">
                            <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/dashboard">首页</a></li>
                            <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/asset/list">资产档案</a></li>
                            <li class="breadcrumb-item active">${asset != null && asset.id != null ? '编辑' : '新增'}</li>
                        </ol>
                    </div>
                </div>
            </div>
        </div>

        <section class="content">
            <div class="container-fluid">
                <div class="card">
                    <div class="card-header" style="background:#1a3a7a !important;color:#fff;">
                        <h3 class="card-title" style="color:#fff !important;">资产信息</h3>
                    </div>
                    <div class="card-body">
                        <c:if test="${not empty errorMsg}">
                            <div class="alert alert-danger">${errorMsg}</div>
                        </c:if>
                        <form id="assetForm" method="post" action="${pageContext.request.contextPath}/asset/save">
                            <input type="hidden" name="id" value="${asset.id}">
                            <div class="row">
                                <div class="col-md-6">
                                    <div class="form-group">
                                        <label>资产编码</label>
                                        <input type="text" name="code" class="form-control" value="${asset.code}" readonly>
                                    </div>
                                    <div class="form-group">
                                        <label>资产名称 <span class="text-danger">*</span></label>
                                        <input type="text" name="name" class="form-control" value="${asset.name}" required>
                                    </div>
                                    <div class="form-group">
                                        <label>分类 <span class="text-danger">*</span></label>
                                        <select name="categoryId" class="form-control" required>
                                            <c:forEach var="cat" items="${categoryList}">
                                                <option value="${cat.id}" ${asset != null && asset.categoryId == cat.id ? 'selected' : ''}>${cat.name}</option>
                                            </c:forEach>
                                        </select>
                                    </div>
                                    <div class="form-group">
                                        <label>供应商</label>
                                        <select name="supplierId" class="form-control">
                                            <option value="">请选择</option>
                                            <c:forEach var="sup" items="${supplierList}">
                                                <option value="${sup.id}" ${asset != null && asset.supplierId == sup.id ? 'selected' : ''}>${sup.name}</option>
                                            </c:forEach>
                                        </select>
                                    </div>
                                </div>
                                <div class="col-md-6">
                                    <div class="form-group">
                                        <label>当前库存</label>
                                        <input type="number" name="currentQuantity" class="form-control" value="${asset != null ? asset.currentQuantity : 0}" min="0">
                                    </div>
                                    <div class="form-group">
                                        <label>安全库存</label>
                                        <input type="number" name="safetyQuantity" class="form-control" value="${asset != null ? asset.safetyQuantity : 5}" min="0">
                                    </div>
                                    <div class="form-group">
                                        <label>购入日期</label>
                                        <input type="date" name="purchaseDate" class="form-control" value="<fmt:formatDate value='${asset.purchaseDate}' pattern='yyyy-MM-dd'/>">
                                    </div>
                                    <div class="form-group">
                                        <label>质保月数</label>
                                        <input type="number" name="warrantyMonths" class="form-control" value="${asset != null ? asset.warrantyMonths : 12}" min="0">
                                    </div>
                                    <div class="form-group">
                                        <label>状态</label>
                                        <select name="status" class="form-control">
                                            <option value="1" ${asset != null && asset.status == 1 ? 'selected' : ''}>在库</option>
                                            <option value="2" ${asset != null && asset.status == 2 ? 'selected' : ''}>已领用</option>
                                            <option value="3" ${asset != null && asset.status == 3 ? 'selected' : ''}>维修中</option>
                                            <option value="4" ${asset != null && asset.status == 4 ? 'selected' : ''}>已报废</option>
                                        </select>
                                    </div>
                                </div>
                            </div>
                            <div class="card-footer">
                                <a href="${pageContext.request.contextPath}/asset/list" class="btn btn-default">取消</a>
                                <button type="submit" class="btn btn-primary float-right"><i class="fas fa-save mr-1"></i>保存</button>
                            </div>
                        </form>
                    </div>
                </div>
            </div>
        </section>
    </div>

    <%@ include file="common/footer.jsp" %>
</div>
</body>
</html>