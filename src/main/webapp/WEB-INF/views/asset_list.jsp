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
                            <div class="col-md-4">
                                <form method="get" action="${pageContext.request.contextPath}/asset/list" class="form-inline">
                                    <div class="input-group">
                                        <input type="text" name="keyword" class="form-control" placeholder="搜索名称/编码..." value="${keyword}">
                                        <div class="input-group-append">
                                            <button type="submit" class="btn btn-primary"><i class="fas fa-search"></i></button>
                                        </div>
                                    </div>
                                </form>
                            </div>
                            <div class="col-md-8 text-right">
                                <!-- 导入 Excel 按钮 -->
                                <button type="button" class="btn btn-info" id="importBtn">
                                    <i class="fas fa-file-import mr-1"></i>导入 Excel
                                </button>
                                <!-- 隐藏的文件选择框 -->
                                <input type="file" id="importFileInput" accept=".xlsx,.xls" style="display:none;">
                                <a href="${pageContext.request.contextPath}/asset/export" class="btn btn-success" style="margin-right: 5px;">
                                    <i class="fas fa-file-excel mr-1"></i>导出 Excel
                                </a>
                                <!-- 添加新属性按钮（需要 asset:edit 或 asset:add 权限？这里只显示给有编辑权限的用户，但添加属性可能更通用，暂且用 asset:edit） -->
                                <c:if test="${fn:contains(permissions, 'asset:edit')}">
                                    <button type="button" class="btn btn-primary" data-toggle="modal" data-target="#addExtraModal">
                                        <i class="fas fa-tag mr-1"></i>添加新属性
                                    </button>
                                </c:if>
                                <c:if test="${fn:contains(permissions, 'asset:add')}">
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
                                <th>其他属性</th>
                                <th>历史</th>      <!-- 新增列 -->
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
                                        <c:set var="extraSize" value="${a.extra != null ? a.extra.size() : 0}" />
                                        <c:if test="${extraSize > 0}">
                                            <span class="badge badge-info">${extraSize} 项</span>
                                        </c:if>
                                        <button type="button" class="btn btn-sm btn-outline-primary" onclick="showExtra(${a.id}, '${a.name}')">
                                            <i class="fas fa-eye"></i> 详情
                                        </button>
                                    </td>
                                    <td>
                                        <button type="button" class="btn btn-sm btn-outline-secondary" onclick="showHistory(${a.id})">
                                            <i class="fas fa-history"></i> 查看
                                        </button>
                                    </td>
                                    <td>
                                        <c:if test="${fn:contains(permissions, 'asset:edit')}">
                                            <a href="${pageContext.request.contextPath}/asset/edit?id=${a.id}" class="btn btn-sm btn-info"><i class="fas fa-edit"></i></a>
                                        </c:if>
                                        <c:if test="${fn:contains(permissions, 'asset:delete')}">
                                            <button class="btn btn-sm btn-danger" onclick="if(confirm('确定删除？')) location.href='${pageContext.request.contextPath}/asset/delete?id=${a.id}'">
                                                <i class="fas fa-trash"></i>
                                            </button>
                                        </c:if>
                                    </td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty assetList}">
                                <tr><td colspan="12" class="text-muted text-center">暂无资产数据</td></tr>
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

<!-- 模态框1：添加新属性（需要 asset:edit 权限） -->
<c:if test="${fn:contains(permissions, 'asset:addExtra')}">
    <div class="modal fade" id="addExtraModal" tabindex="-1" role="dialog">
        <div class="modal-dialog" role="document">
            <div class="modal-content">
                <div class="modal-header" style="background:#1a3a7a !important;color:#fff;">
                    <h5 class="modal-title" style="color:#fff !important;"><i class="fas fa-tag mr-2"></i>为资产添加新属性</h5>
                    <button type="button" class="close" data-dismiss="modal" aria-label="Close">
                        <span style="color:#fff;" aria-hidden="true">&times;</span>
                    </button>
                </div>
                <div class="modal-body">
                    <form id="addExtraForm">
                        <div class="form-group">
                            <label for="extraAssetId">选择资产 <span class="text-danger">*</span></label>
                            <select class="form-control" id="extraAssetId" required>
                                <option value="">请选择资产</option>
                                <c:forEach var="opt" items="${assetOptions}">
                                    <option value="${opt.id}">${opt.name} (ID:${opt.id})</option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="form-group">
                            <label for="extraKey">属性名 <span class="text-danger">*</span></label>
                            <input type="text" class="form-control" id="extraKey" placeholder="例如：颜色" required>
                        </div>
                        <div class="form-group">
                            <label for="extraValue">属性值 <span class="text-danger">*</span></label>
                            <input type="text" class="form-control" id="extraValue" placeholder="例如：红色" required>
                        </div>
                    </form>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-default" data-dismiss="modal">取消</button>
                    <button type="button" class="btn btn-primary" id="saveExtraBtn"><i class="fas fa-save mr-1"></i>保存</button>
                </div>
            </div>
        </div>
    </div>
</c:if>

<!-- 模态框2：查看属性详情（无需额外权限，但只有有查看权限的用户才能看到按钮） -->
<div class="modal fade" id="extraDetailModal" tabindex="-1" role="dialog">
    <div class="modal-dialog" role="document">
        <div class="modal-content">
            <div class="modal-header" style="background:#28a745 !important;color:#fff;">
                <h5 class="modal-title" style="color:#fff !important;"><i class="fas fa-list mr-2"></i>扩展属性详情 - <span id="detailAssetName"></span></h5>
                <button type="button" class="close" data-dismiss="modal" aria-label="Close">
                    <span style="color:#fff;" aria-hidden="true">&times;</span>
                </button>
            </div>
            <div class="modal-body" id="extraDetailBody">
                <div class="text-center text-muted">加载中...</div>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-default" data-dismiss="modal">关闭</button>
            </div>
        </div>
    </div>
</div>

<!-- ===== 模态框3：查看历史变更 ===== -->
<div class="modal fade" id="historyModal" tabindex="-1" role="dialog">
    <div class="modal-dialog modal-lg" role="document">
        <div class="modal-content">
            <div class="modal-header" style="background:#6c757d !important;color:#fff;">
                <h5 class="modal-title" style="color:#fff !important;"><i class="fas fa-history mr-2"></i>变更历史 - <span id="historyAssetName"></span></h5>
                <button type="button" class="close" data-dismiss="modal" aria-label="Close">
                    <span style="color:#fff;" aria-hidden="true">&times;</span>
                </button>
            </div>
            <div class="modal-body" id="historyBody">
                <div class="text-center text-muted">加载中...</div>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-default" data-dismiss="modal">关闭</button>
            </div>
        </div>
    </div>
</div>
<!-- SweetAlert2 -->
<script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
<script>
        $(function() {
        // 点击导入按钮触发文件选择
        $('#importBtn').on('click', function() {
            $('#importFileInput').click();
        });

        // 文件选择后自动上传
        $('#importFileInput').on('change', function() {
        var file = this.files[0];
        if (!file) return;

        // 校验文件扩展名
        var ext = file.name.split('.').pop().toLowerCase();
        if (ext !== 'xlsx' && ext !== 'xls') {
        Swal.fire('错误', '仅支持 .xlsx 或 .xls 格式', 'error');
        $(this).val(''); // 清空输入
        return;
    }

        // 准备 FormData
        var formData = new FormData();
        formData.append('file', file);

        // 显示加载状态
        Swal.fire({
        title: '正在导入...',
        text: '请稍候',
        allowOutsideClick: false,
        didOpen: function() {
        Swal.showLoading();
    }
    });

        // AJAX 上传
        $.ajax({
        url: '${pageContext.request.contextPath}/asset/importExcel',
        type: 'POST',
        data: formData,
        processData: false,
        contentType: false,
        dataType: 'json',
        success: function(res) {
        Swal.close(); // 关闭加载提示

        if (res.code === 200) {
        var msg = res.msg;
        var errors = res.errors || [];
        var errorHtml = '';
        if (errors.length > 0) {
        errorHtml = '<br><br><div style="text-align:left;max-height:200px;overflow-y:auto;font-size:13px;">' +
        '<b>错误明细：</b><ul>' +
        errors.map(function(e) { return '<li>' + e + '</li>'; }).join('') +
        '</ul></div>';
    }

        Swal.fire({
        icon: 'success',
        title: '导入完成',
        html: msg + errorHtml,
        confirmButtonText: '确定',
        allowOutsideClick: false
    }).then(function(result) {
        if (result.isConfirmed) {
        window.location.href = '${pageContext.request.contextPath}/asset/list';
    }
    });
    } else {
        Swal.fire('导入失败', res.msg || '未知错误', 'error');
    }
    },
        error: function(xhr) {
        Swal.close();
        var errMsg = xhr.responseJSON && xhr.responseJSON.msg ? xhr.responseJSON.msg : '网络或服务器异常';
        Swal.fire('导入失败', errMsg, 'error');
    },
        complete: function() {
        // 清空 input，以便重复选择同一文件
        $('#importFileInput').val('');
    }
    });
    });
    });
    // ----- 查看历史变更 -----
    function showHistory(assetId) {
        // 获取资产名称（从当前行获取）
        var row = $('button[onclick*="showHistory(' + assetId + ')"]').closest('tr');
        var name = row.find('td:eq(2)').text().trim(); // 假设第3列是名称
        if (!name) name = '资产 #' + assetId;
        $('#historyAssetName').text(name);
        $('#historyBody').html('<div class="text-center text-muted">加载中...</div>');

        $.ajax({
            url: '${pageContext.request.contextPath}/asset/history',
            type: 'GET',
            data: { id: assetId },
            dataType: 'json',
            success: function(logs) {
                if (logs && logs.length > 0) {
                    var html = '<table class="table table-bordered table-striped table-sm">' +
                        '<thead><tr><th>时间</th><th>操作人</th><th>操作类型</th><th>字段</th><th>旧值</th><th>新值</th></tr></thead><tbody>';
                    logs.forEach(function(log) {
                        var opType = log.operationType;
                        var typeLabel = '';
                        if (opType === 'I') typeLabel = '<span class="badge badge-success">新增</span>';
                        else if (opType === 'U') typeLabel = '<span class="badge badge-warning">更新</span>';
                        else if (opType === 'D') typeLabel = '<span class="badge badge-danger">删除</span>';
                        var time = log.createTime ? new Date(log.createTime).toLocaleString() : '-';
                        html += '<tr>' +
                            '<td>' + time + '</td>' +
                            '<td>' + (log.operator || '-') + '</td>' +
                            '<td>' + typeLabel + '</td>' +
                            '<td>' + (log.fieldName || '-') + '</td>' +
                            '<td>' + (log.oldValue || '-') + '</td>' +
                            '<td>' + (log.newValue || '-') + '</td>' +
                            '</tr>';
                    });
                    html += '</tbody></table>';
                    $('#historyBody').html(html);
                } else {
                    $('#historyBody').html('<div class="alert alert-info">该资产暂无变更记录。</div>');
                }
            },
            error: function() {
                $('#historyBody').html('<div class="alert alert-danger">加载失败，请重试。</div>');
            }
        });

        $('#historyModal').modal('show');
    }

    $(function() {
        // ----- 添加属性 -----
        $('#saveExtraBtn').on('click', function() {
            var assetId = $('#extraAssetId').val();
            var key = $('#extraKey').val().trim();
            var value = $('#extraValue').val().trim();

            if (!assetId || !key || !value) {
                alert('请完整填写所有必填项');
                return;
            }

            var btn = $(this);
            btn.prop('disabled', true).html('<i class="fas fa-spinner fa-spin mr-1"></i>保存中...');

            $.ajax({
                url: '${pageContext.request.contextPath}/asset/addExtra',
                type: 'POST',
                data: {
                    assetId: assetId,
                    key: key,
                    value: value
                },
                dataType: 'json',
                success: function(res) {
                    if (res.code === 200) {
                        alert('属性添加成功！');
                        $('#addExtraModal').modal('hide');
                        location.reload();
                    } else {
                        alert('添加失败：' + res.msg);
                    }
                },
                error: function() {
                    alert('请求失败，请检查网络');
                },
                complete: function() {
                    btn.prop('disabled', false).html('<i class="fas fa-save mr-1"></i>保存');
                }
            });
        });

        // 模态框关闭重置表单
        $('#addExtraModal').on('hidden.bs.modal', function() {
            $('#addExtraForm')[0].reset();
        });
    });

    // ----- 查看属性详情 -----
    function showExtra(assetId, assetName) {
        $('#detailAssetName').text(assetName);
        $('#extraDetailBody').html('<div class="text-center text-muted">加载中...</div>');

        $.ajax({
            url: '${pageContext.request.contextPath}/asset/detail',
            type: 'GET',
            data: { id: assetId },
            dataType: 'json',
            success: function(asset) {
                var extra = asset.extra;
                if (extra && Object.keys(extra).length > 0) {
                    var html = '<table class="table table-bordered table-striped">' +
                        '<thead><tr><th>属性名</th><th>属性值</th></tr></thead><tbody>';
                    for (var key in extra) {
                        if (extra.hasOwnProperty(key)) {
                            var val = extra[key];
                            if (typeof val === 'object') val = JSON.stringify(val);
                            html += '<tr><td><strong>' + key + '</strong></td><td>' + val + '</td></tr>';
                        }
                    }
                    html += '</tbody></table>';
                    $('#extraDetailBody').html(html);
                } else {
                    $('#extraDetailBody').html('<div class="alert alert-info">该资产暂无扩展属性。</div>');
                }
            },
            error: function() {
                $('#extraDetailBody').html('<div class="alert alert-danger">加载失败，请重试。</div>');
            }
        });

        $('#extraDetailModal').modal('show');
    }
</script>

</body>
</html>