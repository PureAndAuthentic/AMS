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
                        <h1 class="m-0"><i class="fas fa-chart-pie mr-2"></i>仪表盘</h1>
                    </div>
                    <div class="col-sm-6">
                        <ol class="breadcrumb float-sm-right">
                            <li class="breadcrumb-item active">首页</li>
                        </ol>
                    </div>
                </div>
            </div>
        </div>

        <section class="content">
            <div class="container-fluid">

                <!-- ===== 统计卡片 ===== -->
                <div class="row mb-3">
                    <div class="col-lg-3 col-md-6 col-sm-6 mb-3">
                        <div class="stat-card">
                            <div class="stat-left">
                                <span class="stat-label">总资产数</span>
                                <span class="stat-value">${totalAssets}</span>
                            </div>
                            <div class="stat-icon-block blue">
                                <i class="fas fa-boxes"></i>
                            </div>
                        </div>
                    </div>
                    <div class="col-lg-3 col-md-6 col-sm-6 mb-3">
                        <div class="stat-card">
                            <div class="stat-left">
                                <span class="stat-label">库存预警</span>
                                <span class="stat-value">${stockWarningCount}</span>
                            </div>
                            <div class="stat-icon-block red">
                                <i class="fas fa-exclamation-triangle"></i>
                            </div>
                        </div>
                    </div>
                    <div class="col-lg-3 col-md-6 col-sm-6 mb-3">
                        <div class="stat-card">
                            <div class="stat-left">
                                <span class="stat-label">待归还领用</span>
                                <span class="stat-value">${pendingCount}</span>
                            </div>
                            <div class="stat-icon-block orange">
                                <i class="fas fa-hand-holding"></i>
                            </div>
                        </div>
                    </div>
                    <div class="col-lg-3 col-md-6 col-sm-6 mb-3">
                        <div class="stat-card">
                            <div class="stat-left">
                                <span class="stat-label">维修中</span>
                                <span class="stat-value">${ongoingCount}</span>
                            </div>
                            <div class="stat-icon-block green">
                                <i class="fas fa-tools"></i>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- ===== ECharts 图表 ===== -->
                <div class="row chart-row">
                    <div class="col-lg-4 col-md-6 col-sm-12">
                        <div class="card chart-card">
                            <div class="card-header">
                                <h3 class="card-title"><i class="fas fa-chart-bar"></i>各分类资产数量</h3>
                            </div>
                            <div class="card-body" style="height:220px; padding:10px;">
                                <div id="chart-bar" class="chart-container" style="width:100%;height:100%;"></div>
                            </div>
                        </div>
                    </div>
                    <div class="col-lg-4 col-md-6 col-sm-12">
                        <div class="card chart-card">
                            <div class="card-header">
                                <h3 class="card-title"><i class="fas fa-chart-pie"></i>资产状态分布</h3>
                            </div>
                            <div class="card-body" style="height:220px; padding:10px;">
                                <div id="chart-pie" class="chart-container" style="width:100%;height:100%;"></div>
                            </div>
                        </div>
                    </div>
                    <div class="col-lg-4 col-md-6 col-sm-12">
                        <div class="card chart-card">
                            <div class="card-header">
                                <h3 class="card-title"><i class="fas fa-chart-line"></i>月度新增趋势</h3>
                            </div>
                            <div class="card-body" style="height:220px; padding:10px;">
                                <div id="chart-line" class="chart-container" style="width:100%;height:100%;"></div>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- ===== 预警 & 最近记录 ===== -->
                <div class="row">
                    <div class="col-md-6">
                        <div class="card">
                            <div class="card-header" style="background:#fef0f0 !important;border-bottom-color:#f5d6d6 !important;">
                                <h3 class="card-title"><i class="fas fa-exclamation-triangle mr-2" style="color:#dc3545;"></i>库存预警 (低库存)</h3>
                                <div class="card-tools">
                                    <a href="${pageContext.request.contextPath}/stock-warning" class="btn btn-sm btn-outline-danger">查看全部</a>
                                </div>
                            </div>
                            <div class="card-body p-0">
                                <table class="table table-sm table-striped">
                                    <thead>
                                    <tr><th>资产编码</th><th>资产名称</th><th>当前库存</th><th>安全库存</th></tr>
                                    </thead>
                                    <tbody>
                                    <c:forEach var="a" items="${stockWarningList}">
                                        <tr class="table-danger">
                                            <td>${a.code}</td>
                                            <td>${a.name}</td>
                                            <td class="font-weight-bold">${a.currentQuantity}</td>
                                            <td>${a.safetyQuantity}</td>
                                        </tr>
                                    </c:forEach>
                                    <c:if test="${empty stockWarningList}">
                                        <tr><td colspan="4" class="text-muted text-center">暂无预警</td></tr>
                                    </c:if>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>
                    <div class="col-md-6">
                        <div class="card">
                            <div class="card-header" style="background:#fef9e7 !important;border-bottom-color:#f5e8c8 !important;">
                                <h3 class="card-title"><i class="fas fa-clock mr-2" style="color:#f5a623;"></i>到期预警 (质保将到期)</h3>
                                <div class="card-tools">
                                    <a href="${pageContext.request.contextPath}/expiry-warning" class="btn btn-sm btn-outline-warning">查看全部</a>
                                </div>
                            </div>
                            <div class="card-body p-0">
                                <table class="table table-sm table-striped">
                                    <thead>
                                    <tr><th>资产编码</th><th>资产名称</th><th>购入日期</th><th>质保到期</th></tr>
                                    </thead>
                                    <tbody>
                                    <c:forEach var="a" items="${expiryWarningList}">
                                        <c:set var="expiryKey" value="expiryDate_${a.id}" />
                                        <tr class="table-warning">
                                            <td>${a.code}</td>
                                            <td>${a.name}</td>
                                            <td><fmt:formatDate value="${a.purchaseDate}" pattern="yyyy-MM-dd"/></td>
                                            <td class="font-weight-bold">${requestScope[expiryKey]}</td>
                                        </tr>
                                    </c:forEach>
                                    <c:if test="${empty expiryWarningList}">
                                        <tr><td colspan="4" class="text-muted text-center">暂无到期预警</td></tr>
                                    </c:if>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="row">
                    <div class="col-md-6">
                        <div class="card">
                            <div class="card-header" style="background:#eef6fe !important;border-bottom-color:#d6e6f5 !important;">
                                <h3 class="card-title"><i class="fas fa-hand-holding mr-2" style="color:#4a7cf7;"></i>最近领用</h3>
                            </div>
                            <div class="card-body p-0">
                                <table class="table table-sm">
                                    <thead>
                                    <tr><th>单号</th><th>领用人</th><th>数量</th><th>状态</th></tr>
                                    </thead>
                                    <tbody>
                                    <c:forEach var="r" items="${recentRequisitions}">
                                        <tr>
                                            <td>${r.requisitionNo}</td>
                                            <td>${r.recipient}</td>
                                            <td>${r.totalQuantity}</td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${r.status == 0}"><span class="badge badge-warning">使用中</span></c:when>
                                                    <c:when test="${r.status == 1}"><span class="badge badge-success">已归还</span></c:when>
                                                </c:choose>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                    <c:if test="${empty recentRequisitions}">
                                        <tr><td colspan="4" class="text-muted text-center">暂无记录</td></tr>
                                    </c:if>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>
                    <div class="col-md-6">
                        <div class="card">
                            <div class="card-header" style="background:#f4f6fa !important;border-bottom-color:#e2e6ed !important;">
                                <h3 class="card-title"><i class="fas fa-tools mr-2" style="color:#6c7a8a;"></i>最近维修</h3>
                            </div>
                            <div class="card-body p-0">
                                <table class="table table-sm">
                                    <thead>
                                    <tr><th>单号</th><th>技师</th><th>费用</th><th>状态</th></tr>
                                    </thead>
                                    <tbody>
                                    <c:forEach var="m" items="${recentMaintenances}">
                                        <tr>
                                            <td>${m.maintenanceOrderNo}</td>
                                            <td>${m.repairTechnician != null ? m.repairTechnician : '-'}</td>
                                            <td><fmt:formatNumber value="${m.totalAmount}" type="currency" currencySymbol="¥"/></td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${m.status == 1}"><span class="badge badge-secondary">待维修</span></c:when>
                                                    <c:when test="${m.status == 2}"><span class="badge badge-warning">维修中</span></c:when>
                                                    <c:when test="${m.status == 3}"><span class="badge badge-success">已完成</span></c:when>
                                                </c:choose>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                    <c:if test="${empty recentMaintenances}">
                                        <tr><td colspan="4" class="text-muted text-center">暂无记录</td></tr>
                                    </c:if>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>
                </div>

            </div>
        </section>
    </div>

    <%@ include file="common/footer.jsp" %>
</div>

<!-- ===== ECharts 图表脚本（使用模拟数据） ===== -->
<script src="https://cdn.jsdelivr.net/npm/echarts@5/dist/echarts.min.js"></script>
<script>
    (function() {
        // 确保 ECharts 已加载
        if (typeof echarts === 'undefined') {
            alert('ECharts 库未加载，请检查网络或刷新页面重试。');
            return;
        }

        // 模拟数据（可直接使用，也可替换为后端接口数据）
        var mockData = {
            categoryStat: [
                { name: '办公设备', value: 5 },
                { name: 'IT设备', value: 12 },
                { name: '办公家具', value: 8 },
                { name: '实验仪器', value: 3 },
                { name: '通讯设备', value: 6 }
            ],
            statusStat: [
                { name: '在库', value: 20 },
                { name: '已领用', value: 5 },
                { name: '维修中', value: 3 },
                { name: '已报废', value: 2 }
            ],
            monthlyTrend: [
                { month: '2025-12', value: 3 },
                { month: '2026-01', value: 5 },
                { month: '2026-02', value: 7 },
                { month: '2026-03', value: 4 },
                { month: '2026-04', value: 6 }
            ]
        };

        var chartColors = {
            bar: ['#6c8cff', '#8aa4ff', '#a8bcff', '#c6d4ff', '#e4ecff'],
            pie: ['#ff9f6c', '#ffb88c', '#ffd1ac', '#ffeacc', '#fff4e6'],
            line: ['#6cd4b8']
        };

        var chartBar, chartPie, chartLine;

        function renderCharts(data) {
            try {
                var barDom = document.getElementById('chart-bar');
                var pieDom = document.getElementById('chart-pie');
                var lineDom = document.getElementById('chart-line');

                if (!barDom || !pieDom || !lineDom) {
                    console.error('图表容器未找到');
                    return;
                }

                if (chartBar) { chartBar.dispose(); chartBar = null; }
                if (chartPie) { chartPie.dispose(); chartPie = null; }
                if (chartLine) { chartLine.dispose(); chartLine = null; }

                chartBar = echarts.init(barDom);
                chartPie = echarts.init(pieDom);
                chartLine = echarts.init(lineDom);

                // ----- 柱状图 -----
                var barOption = {
                    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
                    grid: { left: '8%', right: '6%', top: '12%', bottom: '12%', containLabel: true },
                    xAxis: {
                        type: 'category',
                        data: data.categoryStat.map(item => item.name),
                        axisLabel: { color: '#6c7a8a', fontSize: 11 },
                        axisLine: { lineStyle: { color: '#e9edf2' } },
                        axisTick: { show: false }
                    },
                    yAxis: {
                        type: 'value',
                        axisLabel: { color: '#6c7a8a', fontSize: 11 },
                        splitLine: { lineStyle: { color: '#f1f3f7', type: 'dashed' } },
                        axisLine: { show: false },
                        axisTick: { show: false }
                    },
                    series: [{
                        type: 'bar',
                        data: data.categoryStat.map(item => item.value),
                        barWidth: '40%',
                        itemStyle: {
                            borderRadius: [4, 4, 0, 0],
                            color: function (params) {
                                return chartColors.bar[params.dataIndex % chartColors.bar.length];
                            }
                        },
                        label: { show: true, position: 'top', color: '#495057', fontSize: 11, fontWeight: 500 }
                    }]
                };
                chartBar.setOption(barOption);

                // ----- 饼图 -----
                var pieOption = {
                    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
                    legend: {
                        orient: 'vertical',
                        right: '6%',
                        top: 'center',
                        itemWidth: 12,
                        itemHeight: 12,
                        textStyle: { color: '#495057', fontSize: 12 },
                        align: 'left'
                    },
                    series: [{
                        type: 'pie',
                        radius: ['40%', '70%'],
                        avoidLabelOverlap: true,
                        itemStyle: { borderRadius: 6, borderColor: '#ffffff', borderWidth: 2 },
                        label: {
                            show: true,
                            formatter: '{b}\n{d}%',
                            color: '#495057',
                            fontSize: 11,
                            lineHeight: 16
                        },
                        labelLine: { length: 10, length2: 12 },
                        emphasis: { label: { show: true, fontWeight: 'bold' }, scale: true, scaleSize: 6 },
                        data: data.statusStat.map((item, index) => ({
                            name: item.name,
                            value: item.value,
                            itemStyle: { color: chartColors.pie[index % chartColors.pie.length] }
                        }))
                    }]
                };
                chartPie.setOption(pieOption);

                // ----- 折线图 -----
                var lineOption = {
                    tooltip: { trigger: 'axis', axisPointer: { type: 'cross' } },
                    grid: { left: '8%', right: '6%', top: '12%', bottom: '12%', containLabel: true },
                    xAxis: {
                        type: 'category',
                        data: data.monthlyTrend.map(item => item.month),
                        axisLabel: { color: '#6c7a8a', fontSize: 11 },
                        axisLine: { lineStyle: { color: '#e9edf2' } },
                        axisTick: { show: false }
                    },
                    yAxis: {
                        type: 'value',
                        min: 0,
                        axisLabel: { color: '#6c7a8a', fontSize: 11 },
                        splitLine: { lineStyle: { color: '#f1f3f7', type: 'dashed' } },
                        axisLine: { show: false },
                        axisTick: { show: false }
                    },
                    series: [{
                        type: 'line',
                        smooth: true,
                        symbol: 'circle',
                        symbolSize: 8,
                        lineStyle: { width: 3, color: chartColors.line[0] },
                        areaStyle: {
                            color: {
                                type: 'linear',
                                x: 0, y: 0, x2: 0, y2: 1,
                                colorStops: [
                                    { offset: 0, color: chartColors.line[0] + '55' },
                                    { offset: 1, color: chartColors.line[0] + '0a' }
                                ]
                            }
                        },
                        itemStyle: { color: chartColors.line[0], borderColor: '#ffffff', borderWidth: 2 },
                        data: data.monthlyTrend.map(item => item.value),
                        label: { show: true, position: 'top', color: '#495057', fontSize: 11, fontWeight: 500 }
                    }]
                };
                chartLine.setOption(lineOption);

                chartBar.resize();
                chartPie.resize();
                chartLine.resize();

                console.log('✅ 图表渲染成功');
            } catch (e) {
                console.error('图表渲染失败:', e);
                alert('图表渲染失败，请查看控制台错误信息。');
            }
        }

        window.addEventListener('load', function() {
            renderCharts(mockData);

            var resizeTimer;
            window.addEventListener('resize', function() {
                if (resizeTimer) clearTimeout(resizeTimer);
                resizeTimer = setTimeout(function() {
                    if (chartBar) chartBar.resize();
                    if (chartPie) chartPie.resize();
                    if (chartLine) chartLine.resize();
                }, 200);
            });
        });
    })();
</script>
</body>
</html>