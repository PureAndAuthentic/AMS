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
                    <div class="col-sm-6"><h1 class="m-0">${master.id != null ? '编辑' : '新增'}领用单</h1></div>
                    <div class="col-sm-6">
                        <ol class="breadcrumb float-sm-right">
                            <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/dashboard">首页</a></li>
                            <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/requisition/list">领用归还</a></li>
                            <li class="breadcrumb-item active">${master.id != null ? '编辑' : '新增'}</li>
                        </ol>
                    </div>
                </div>
            </div>
        </div>
        <section class="content">
            <div class="container-fluid">
                <div class="card">
                    <div class="card-header" style="background:#28a745 !important;color:#fff;">
                        <h3 class="card-title" style="color:#fff !important;">领用单</h3>
                    </div>
                    <div class="card-body">
                        <c:if test="${not empty errorMsg}"><div class="alert alert-danger">${errorMsg}</div></c:if>
                        <form id="reqForm" method="post" action="${pageContext.request.contextPath}/requisition/save">
                            <input type="hidden" name="id" value="${master.id}">
                            <div class="row">
                                <div class="col-md-3">
                                    <div class="form-group"><label>单号</label><input type="text" name="requisitionNo" class="form-control" value="${master.requisitionNo}" readonly></div>
                                </div>
                                <div class="col-md-3">
                                    <div class="form-group"><label>领用人 <span class="text-danger">*</span></label><input type="text" name="recipient" class="form-control" value="${master.recipient}" required></div>
                                </div>
                                <div class="col-md-3">
                                    <div class="form-group"><label>联系电话</label><input type="text" name="phone" class="form-control" value="${master.phone}"></div>
                                </div>
                                <div class="col-md-3">
                                    <div class="form-group"><label>预计归还日期</label><input type="date" name="expectedReturnTime" class="form-control" value="<fmt:formatDate value='${master.expectedReturnTime}' pattern='yyyy-MM-dd'/>"></div>
                                </div>
                            </div>
                            <hr>
                            <h5>领用明细 <button type="button" class="btn btn-sm btn-primary" onclick="addRow()"><i class="fas fa-plus"></i> 添加行</button></h5>
                            <table class="table table-bordered" id="detailTable">
                                <thead>
                                <tr><th>资产</th><th>单位</th><th>数量</th><th>操作</th></tr>
                                </thead>
                                <tbody>
                                <c:forEach var="d" items="${details}" varStatus="vs">
                                    <tr>
                                        <td>
                                            <select name="assetId" class="form-control form-control-sm">
                                                <c:forEach var="a" items="${assetList}">
                                                    <option value="${a.id}" ${d.assetId == a.id ? 'selected' : ''}>${a.code} - ${a.name} (库存:${a.currentQuantity})</option>
                                                </c:forEach>
                                            </select>
                                        </td>
                                        <td><input type="text" name="unit" class="form-control form-control-sm" value="${d.unit != null ? d.unit : '台'}"></td>
                                        <td><input type="number" name="quantity" class="form-control form-control-sm" value="${d.quantity}" min="1" onchange="calcTotal()"></td>
                                        <td><button type="button" class="btn btn-sm btn-danger" onclick="delRow(this)"><i class="fas fa-trash"></i></button></td>
                                    </tr>
                                </c:forEach>
                                <c:if test="${empty details}">
                                    <tr>
                                        <td><select name="assetId" class="form-control form-control-sm"><c:forEach var="a" items="${assetList}"><option value="${a.id}">${a.code} - ${a.name}</option></c:forEach></select></td>
                                        <td><input type="text" name="unit" class="form-control form-control-sm" value="台"></td>
                                        <td><input type="number" name="quantity" class="form-control form-control-sm" value="1" min="1" onchange="calcTotal()"></td>
                                        <td><button type="button" class="btn btn-sm btn-danger" onclick="delRow(this)"><i class="fas fa-trash"></i></button></td>
                                    </tr>
                                </c:if>
                                </tbody>
                                <tfoot>
                                <tr><th colspan="2" class="text-right">总数量：</th><th><input type="text" id="totalQty" class="form-control" value="${master.totalQuantity}" readonly></th><th></th></tr>
                                </tfoot>
                            </table>
                            <div class="card-footer">
                                <a href="${pageContext.request.contextPath}/requisition/list" class="btn btn-default">取消</a>
                                <button type="submit" class="btn btn-success float-right"><i class="fas fa-save mr-1"></i>保存</button>
                            </div>
                        </form>
                    </div>
                </div>
            </div>
        </section>
    </div>
    <%@ include file="common/footer.jsp" %>
</div>
<script>
    function addRow() {
        var tbody = document.querySelector('#detailTable tbody');
        var row = document.createElement('tr');
        var selectHtml = '<select name="assetId" class="form-control form-control-sm">';
        <c:forEach var="a" items="${assetList}">
        selectHtml += '<option value="${a.id}">${a.code} - ${a.name}</option>';
        </c:forEach>
        selectHtml += '</select>';
        row.innerHTML = '<td>' + selectHtml + '</td>' +
            '<td><input type="text" name="unit" class="form-control form-control-sm" value="台"></td>' +
            '<td><input type="number" name="quantity" class="form-control form-control-sm" value="1" min="1" onchange="calcTotal()"></td>' +
            '<td><button type="button" class="btn btn-sm btn-danger" onclick="delRow(this)"><i class="fas fa-trash"></i></button></td>';
        tbody.appendChild(row);
        calcTotal();
    }
    function delRow(btn) {
        if (document.querySelectorAll('#detailTable tbody tr').length > 1) {
            btn.closest('tr').remove();
            calcTotal();
        } else {
            alert('至少保留一行');
        }
    }
    function calcTotal() {
        var total = 0;
        document.querySelectorAll('#detailTable tbody input[name="quantity"]').forEach(function(inp) {
            var val = parseInt(inp.value) || 0;
            total += val;
        });
        document.getElementById('totalQty').value = total;
    }
    window.onload = calcTotal;
</script>
</body>
</html>