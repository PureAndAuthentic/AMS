<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored ="false"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>企业轻量资产管理系统 · 浅色主题</title>

    <!-- AdminLTE 3.x -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/admin-lte@3.2/dist/css/adminlte.min.css">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/@fortawesome/fontawesome-free@6.4/css/all.min.css">
    <!-- jQuery & Bootstrap (AdminLTE 依赖) -->
    <script src="https://cdn.jsdelivr.net/npm/jquery@3.6/dist/jquery.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@4.6/dist/js/bootstrap.bundle.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/admin-lte@3.2/dist/js/adminlte.min.js"></script>

    <style>
        /* ========== 全局浅色调覆写（与 demo 一致） ========== */
        body { font-family: "Microsoft YaHei", "PingFang SC", sans-serif; background: #f5f7fb !important; }
        .content-wrapper { background: #f5f7fb !important; }

        /* 顶部导航 */
        .main-header.navbar {
            background: #ffffff !important;
            border-bottom: 1px solid #e9edf2 !important;
            box-shadow: 0 1px 4px rgba(0,0,0,0.02) !important;
        }
        .main-header .navbar-nav .nav-link { color: #495057 !important; }
        .main-header .navbar-nav .nav-link:hover { color: #1a3a7a !important; }

        /* 侧边栏 */
        .main-sidebar {
            background: #ffffff !important;
            border-right: 1px solid #e9edf2 !important;
            box-shadow: 2px 0 8px rgba(0,0,0,0.02) !important;
        }
        .main-sidebar .brand-link {
            background: #f8f9fc !important;
            border-bottom: 1px solid #e9edf2 !important;
        }
        .main-sidebar .brand-link .brand-text { color: #1a3a7a !important; }
        .sidebar-dark-primary .nav-sidebar .nav-link { color: #495057 !important; }
        .sidebar-dark-primary .nav-sidebar .nav-link:hover {
            background: #f1f3f7 !important;
            color: #1a3a7a !important;
        }
        .sidebar-dark-primary .nav-sidebar > .nav-item > .nav-link.active {
            background: #e9edf4 !important;
            color: #1a3a7a !important;
            font-weight: 600;
        }
        .sidebar-dark-primary .nav-sidebar .nav-link .nav-icon { color: #6c7a8a !important; }
        .sidebar-dark-primary .nav-sidebar .nav-link.active .nav-icon { color: #1a3a7a !important; }

        /* 卡片 */
        .card {
            background: #ffffff !important;
            border: 1px solid #e9edf2 !important;
            border-radius: 10px !important;
            box-shadow: 0 1px 6px rgba(0,0,0,0.02) !important;
        }
        .card-header {
            background: #fafbfd !important;
            border-bottom: 1px solid #e9edf2 !important;
            border-radius: 10px 10px 0 0 !important;
        }
        .card-header .card-title { color: #212529 !important; font-weight: 500; }
        .card-header .card-title i { color: #1a3a7a; margin-right: 6px; }

        /* 表格 */
        .table thead th {
            background: #f8f9fc !important;
            color: #212529 !important;
            border-bottom: 2px solid #e9edf2 !important;
        }
        .table-bordered { border-color: #e9edf2 !important; }
        .table-bordered th, .table-bordered td { border-color: #e9edf2 !important; }
        .table-striped tbody tr:nth-of-type(odd) { background: #fafbfd !important; }
        .table-hover tbody tr:hover { background: #f1f3f7 !important; }

        /* 面包屑 */
        .breadcrumb-item a { color: #1a3a7a !important; }
        .breadcrumb-item.active { color: #6c7a8a !important; }

        /* 页脚 */
        .main-footer {
            background: #ffffff !important;
            border-top: 1px solid #e9edf2 !important;
            color: #6c7a8a !important;
        }

        /* 分页 */
        .pagination .page-item.active .page-link {
            background: #1a3a7a !important;
            border-color: #1a3a7a !important;
            color: #fff !important;
        }
        .pagination .page-link {
            color: #1a3a7a !important;
            background: #fff !important;
            border-color: #e9edf2 !important;
        }
        .pagination .page-link:hover { background: #f1f3f7 !important; }

        /* 按钮 */
        .btn-primary {
            background: #1a3a7a !important;
            border-color: #1a3a7a !important;
        }
        .btn-primary:hover {
            background: #0f2a5a !important;
            border-color: #0f2a5a !important;
        }
        .btn-success {
            background: #28a745 !important;
            border-color: #28a745 !important;
        }
        .btn-success:hover {
            background: #1e7e34 !important;
            border-color: #1e7e34 !important;
        }

        /* 自定义 */
        .text-ellipsis {
            display: inline-block;
            max-width: 120px;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
            vertical-align: middle;
        }
        .suggest-purchase { color: #dc3545; font-weight: bold; }
    </style>
</head>