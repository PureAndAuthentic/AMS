<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<aside class="main-sidebar sidebar-light-primary elevation-4">
    <a href="${pageContext.request.contextPath}/dashboard" class="brand-link">
        <span class="brand-text font-weight-light"><b>资产</b>管理系统</span>
    </a>

    <div class="sidebar">
        <nav class="mt-2">
            <ul class="nav nav-pills nav-sidebar flex-column" data-widget="treeview">
                <!-- 仪表盘：dashboard:view -->
                <c:if test="${fn:contains(sessionScope.permissions, 'dashboard:view')}">
                    <li class="nav-item">
                        <a href="${pageContext.request.contextPath}/dashboard" class="nav-link" id="menu-dashboard">
                            <i class="nav-icon fas fa-tachometer-alt"></i>
                            <p>仪表盘</p>
                        </a>
                    </li>
                </c:if>

                <!-- 资产档案：asset:list -->
                <c:if test="${fn:contains(sessionScope.permissions, 'asset:list')}">
                    <li class="nav-item">
                        <a href="${pageContext.request.contextPath}/asset/list" class="nav-link" id="menu-asset">
                            <i class="nav-icon fas fa-boxes"></i>
                            <p>资产档案</p>
                        </a>
                    </li>
                </c:if>

                <!-- 供应商管理：supplier:list -->
                <c:if test="${fn:contains(sessionScope.permissions, 'supplier:list')}">
                    <li class="nav-item">
                        <a href="${pageContext.request.contextPath}/supplier/list" class="nav-link" id="menu-supplier">
                            <i class="nav-icon fas fa-truck"></i>
                            <p>供应商管理</p>
                        </a>
                    </li>
                </c:if>

                <!-- 分类管理：category:list -->
                <c:if test="${fn:contains(sessionScope.permissions, 'category:list')}">
                    <li class="nav-item">
                        <a href="${pageContext.request.contextPath}/category/list" class="nav-link" id="menu-category">
                            <i class="nav-icon fas fa-tags"></i>
                            <p>分类管理</p>
                        </a>
                    </li>
                </c:if>

                <!-- 领用归还：requisition:list -->
                <c:if test="${fn:contains(sessionScope.permissions, 'requisition:list')}">
                    <li class="nav-item">
                        <a href="${pageContext.request.contextPath}/requisition/list" class="nav-link" id="menu-requisition">
                            <i class="nav-icon fas fa-hand-holding"></i>
                            <p>领用归还</p>
                        </a>
                    </li>
                </c:if>

                <!-- 维修管理：maintenance:list -->
                <c:if test="${fn:contains(sessionScope.permissions, 'maintenance:list')}">
                    <li class="nav-item">
                        <a href="${pageContext.request.contextPath}/maintenance/list" class="nav-link" id="menu-maintenance">
                            <i class="nav-icon fas fa-tools"></i>
                            <p>维修管理</p>
                        </a>
                    </li>
                </c:if>

                <!-- 库存预警：stock:view -->
                <c:if test="${fn:contains(sessionScope.permissions, 'stock:view')}">
                    <li class="nav-item">
                        <a href="${pageContext.request.contextPath}/stock-warning" class="nav-link" id="menu-stock-warning">
                            <i class="nav-icon fas fa-exclamation-triangle text-warning"></i>
                            <p>库存预警 <span class="right badge badge-danger" id="sidebar-stock-count">${stockWarningCount}</span></p>
                        </a>
                    </li>
                </c:if>

                <!-- 到期预警：expiry:view -->
                <c:if test="${fn:contains(sessionScope.permissions, 'expiry:view')}">
                    <li class="nav-item">
                        <a href="${pageContext.request.contextPath}/expiry-warning" class="nav-link" id="menu-expiry-warning">
                            <i class="nav-icon fas fa-clock text-warning"></i>
                            <p>到期预警 <span class="right badge badge-warning" id="sidebar-expiry-count">${expiryWarningCount}</span></p>
                        </a>
                    </li>
                </c:if>
            </ul>
        </nav>
    </div>
</aside>