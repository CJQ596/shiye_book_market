<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="后台 · 二手书管理"/>
<c:set var="activeNav" value="admin"/>
<c:set var="activeAdmin" value="books"/>
<c:set var="bodyClass" value="admin-body"/>
<%@ include file="header.jspf" %>

<main id="main" class="page-shell admin-page">
    <div class="admin-hero">
        <div>
            <span class="section-kicker">ADMIN CONSOLE</span>
            <h1>管理后台</h1>
            <p>维护书架上的每一本书：下架、恢复上架，或把不再展示的二手书逻辑删除。</p>
        </div>
        <nav class="admin-tabs" aria-label="后台导航">
            <a class="${activeAdmin eq 'books' ? 'is-active' : ''}" href="${ctx}/admin/books">二手书管理</a>
            <a class="${activeAdmin eq 'users' ? 'is-active' : ''}" href="${ctx}/admin/users">用户管理</a>
            <a class="admin-back-link" href="${ctx}/books">返回前台 <span aria-hidden="true">→</span></a>
        </nav>
    </div>

    <section class="admin-panel panel" aria-labelledby="adminBooksTitle">
        <div class="admin-panel-head">
            <div>
                <h2 id="adminBooksTitle">二手书列表</h2>
                <p>包含在售与已下架的二手书；已逻辑删除的记录不会出现在这里。</p>
            </div>
            <span class="result-count">当前筛选共 <strong>${pageInfo.total}</strong> 本</span>
        </div>

        <div class="admin-filter-row">
            <span class="filter-label">按状态筛选</span>
            <div class="chip-row" role="group" aria-label="按状态筛选二手书">
                <a class="filter-chip ${empty statusFilter ? 'is-active' : ''}" href="${ctx}/admin/books">全部</a>
                <a class="filter-chip ${statusFilter eq 'ON_SALE' ? 'is-active' : ''}" href="${ctx}/admin/books?status=ON_SALE">在售</a>
                <a class="filter-chip ${statusFilter eq 'OFF_SHELF' ? 'is-active' : ''}" href="${ctx}/admin/books?status=OFF_SHELF">已下架</a>
            </div>
        </div>

        <c:choose>
            <c:when test="${not empty pageInfo.list}">
                <div class="table-wrap">
                    <table class="data-table">
                        <caption class="sr-only">后台二手书列表</caption>
                        <thead>
                            <tr>
                                <th scope="col">二手书</th>
                                <th scope="col">分类</th>
                                <th scope="col">卖家</th>
                                <th scope="col">价格</th>
                                <th scope="col">状态</th>
                                <th scope="col">发布时间</th>
                                <th scope="col" class="col-actions">操作</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="book" items="${pageInfo.list}">
                                <tr>
                                    <td>
                                        <div class="table-book">
                                            <a class="table-cover" href="${ctx}/books/detail?id=${book.id}" tabindex="-1" aria-hidden="true">
                                                <img src="${ctx}/uploads/${book.coverPath}"
                                                     data-fallback="${ctx}/static/images/cover-placeholder.svg"
                                                     onerror="this.onerror=null;this.src=this.dataset.fallback;"
                                                     alt="">
                                            </a>
                                            <div class="table-book-info">
                                                <a class="table-book-title" href="${ctx}/books/detail?id=${book.id}"><c:out value="${book.title}"/></a>
                                                <span><c:out value="${book.conditionLevel}"/></span>
                                            </div>
                                        </div>
                                    </td>
                                    <td><span class="category-tag"><c:out value="${book.categoryName}"/></span></td>
                                    <td><c:out value="${book.sellerNickname}"/></td>
                                    <td class="cell-price">¥<fmt:formatNumber value="${book.price}" minFractionDigits="2" maxFractionDigits="2"/></td>
                                    <td>
                                        <span class="status-badge ${book.status eq 'ON_SALE' ? 'is-on' : 'is-off'}">
                                            <span class="status-dot" aria-hidden="true"></span><c:out value="${book.statusLabel}"/>
                                        </span>
                                    </td>
                                    <td class="cell-time"><fmt:formatDate value="${book.createTime}" pattern="yyyy-MM-dd HH:mm"/></td>
                                    <td>
                                        <div class="table-actions">
                                            <c:choose>
                                                <c:when test="${book.status eq 'ON_SALE'}">
                                                    <form class="inline-form" method="post" action="${ctx}/admin/books/status">
                                                        <input type="hidden" name="id" value="${book.id}">
                                                        <input type="hidden" name="status" value="OFF_SHELF">
                                                        <input type="hidden" name="pageNo" value="${pageInfo.pageNum}">
                                                        <input type="hidden" name="filter" value="${statusFilter}">
                                                        <button class="btn btn-ghost btn-tiny" type="submit">下架</button>
                                                    </form>
                                                </c:when>
                                                <c:otherwise>
                                                    <form class="inline-form" method="post" action="${ctx}/admin/books/status">
                                                        <input type="hidden" name="id" value="${book.id}">
                                                        <input type="hidden" name="status" value="ON_SALE">
                                                        <input type="hidden" name="pageNo" value="${pageInfo.pageNum}">
                                                        <input type="hidden" name="filter" value="${statusFilter}">
                                                        <button class="btn btn-outline btn-tiny" type="submit">恢复上架</button>
                                                    </form>
                                                </c:otherwise>
                                            </c:choose>
                                            <form class="inline-form" method="post" action="${ctx}/admin/books/delete"
                                                  data-confirm="确定要删除《<c:out value='${book.title}'/>》吗？删除后将不再出现在首页、我的发布和后台列表中。">
                                                <input type="hidden" name="id" value="${book.id}">
                                                <input type="hidden" name="pageNo" value="${pageInfo.pageNum}">
                                                <input type="hidden" name="filter" value="${statusFilter}">
                                                <button class="btn btn-danger-ghost btn-tiny" type="submit">删除</button>
                                            </form>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:when>
            <c:otherwise>
                <div class="empty-state empty-state-compact">
                    <div class="empty-illustration" aria-hidden="true">
                        <span class="empty-book empty-book-a"></span>
                        <span class="empty-book empty-book-b"></span>
                        <span class="empty-book empty-book-c"></span>
                    </div>
                    <h3>当前筛选下没有二手书</h3>
                    <p>换一个状态筛选看看，或返回全部列表。</p>
                    <a class="btn btn-outline btn-small" href="${ctx}/admin/books">查看全部二手书</a>
                </div>
            </c:otherwise>
        </c:choose>

        <c:set var="pagerBase" value="/admin/books"/>
        <c:set var="pagerKeyword" value=""/>
        <c:set var="pagerCategoryId" value=""/>
        <c:set var="pagerStatus" value="${statusFilter}"/>
        <%@ include file="pagination.jspf" %>
    </section>
</main>

<%@ include file="footer.jspf" %>
