<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="后台 · 用户管理"/>
<c:set var="activeNav" value="admin"/>
<c:set var="activeAdmin" value="users"/>
<c:set var="bodyClass" value="admin-body"/>
<%@ include file="header.jspf" %>

<main id="main" class="page-shell admin-page">
    <div class="admin-hero">
        <div>
            <span class="section-kicker">ADMIN CONSOLE</span>
            <h1>管理后台</h1>
            <p>查看注册用户，维护普通账号的可用状态。管理员账号的状态受到保护。</p>
        </div>
        <nav class="admin-tabs" aria-label="后台导航">
            <a class="${activeAdmin eq 'books' ? 'is-active' : ''}" href="${ctx}/admin/books">二手书管理</a>
            <a class="${activeAdmin eq 'users' ? 'is-active' : ''}" href="${ctx}/admin/users">用户管理</a>
            <a class="admin-back-link" href="${ctx}/books">返回前台 <span aria-hidden="true">→</span></a>
        </nav>
    </div>

    <section class="admin-panel panel" aria-labelledby="adminUsersTitle">
        <div class="admin-panel-head">
            <div>
                <h2 id="adminUsersTitle">用户列表</h2>
                <p>禁用后，该普通用户将不能再次登录；已登录的会话会在退出或过期后失效。</p>
            </div>
            <span class="result-count">共 <strong>${pageInfo.total}</strong> 位用户</span>
        </div>

        <div class="table-wrap">
            <table class="data-table users-table">
                <caption class="sr-only">后台用户列表</caption>
                <thead>
                    <tr>
                        <th scope="col">用户名</th>
                        <th scope="col">昵称</th>
                        <th scope="col">手机号</th>
                        <th scope="col">角色</th>
                        <th scope="col">状态</th>
                        <th scope="col">注册时间</th>
                        <th scope="col" class="col-actions">操作</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="user" items="${pageInfo.list}">
                        <tr>
                            <td>
                                <span class="table-username"><span class="table-avatar" aria-hidden="true">读</span><strong><c:out value="${user.username}"/></strong></span>
                            </td>
                            <td><c:out value="${user.nickname}"/></td>
                            <td>
                                <c:choose>
                                    <c:when test="${not empty user.phone}"><c:out value="${user.phone}"/></c:when>
                                    <c:otherwise><span class="muted-dash">—</span></c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                <span class="role-badge ${user.role eq 'ADMIN' ? 'is-admin' : ''}">${user.role eq 'ADMIN' ? '管理员' : '普通用户'}</span>
                            </td>
                            <td>
                                <span class="status-badge ${user.status == 1 ? 'is-on' : 'is-off'}">
                                    <span class="status-dot" aria-hidden="true"></span>${user.status == 1 ? '正常' : '已禁用'}
                                </span>
                            </td>
                            <td class="cell-time"><fmt:formatDate value="${user.createTime}" pattern="yyyy-MM-dd HH:mm"/></td>
                            <td>
                                <div class="table-actions">
                                    <c:choose>
                                        <c:when test="${user.role eq 'USER'}">
                                            <c:choose>
                                                <c:when test="${user.status == 1}">
                                                    <form class="inline-form" method="post" action="${ctx}/admin/users/status"
                                                          data-confirm="确定要禁用用户「<c:out value='${user.nickname}'/>」吗？禁用后该账号将不能登录。">
                                                        <input type="hidden" name="id" value="${user.id}">
                                                        <input type="hidden" name="status" value="0">
                                                        <input type="hidden" name="pageNo" value="${pageInfo.pageNum}">
                                                        <button class="btn btn-danger-ghost btn-tiny" type="submit">禁用账号</button>
                                                    </form>
                                                </c:when>
                                                <c:otherwise>
                                                    <form class="inline-form" method="post" action="${ctx}/admin/users/status"
                                                          data-confirm="确定要重新启用用户「<c:out value='${user.nickname}'/>」吗？">
                                                        <input type="hidden" name="id" value="${user.id}">
                                                        <input type="hidden" name="status" value="1">
                                                        <input type="hidden" name="pageNo" value="${pageInfo.pageNum}">
                                                        <button class="btn btn-outline btn-tiny" type="submit">启用账号</button>
                                                    </form>
                                                </c:otherwise>
                                            </c:choose>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="protected-note" title="管理员账号的状态不能通过用户管理功能修改">受保护</span>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>

        <p class="admin-table-footnote">
            <span class="footnote-dot" aria-hidden="true"></span>
            管理员账号（包括当前登录的管理员自己）不会出现在可操作状态中，服务端也会拒绝任何修改管理员状态的请求。
        </p>

        <c:set var="pagerBase" value="/admin/users"/>
        <c:set var="pagerKeyword" value=""/>
        <c:set var="pagerCategoryId" value=""/>
        <c:set var="pagerStatus" value=""/>
        <%@ include file="pagination.jspf" %>
    </section>
</main>

<%@ include file="footer.jspf" %>
