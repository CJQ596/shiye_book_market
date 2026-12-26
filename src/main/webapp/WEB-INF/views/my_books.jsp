<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="我的发布"/>
<c:set var="activeNav" value="my"/>
<c:set var="bodyClass" value="shelf-body"/>
<%@ include file="header.jspf" %>

<main id="main" class="page-shell shelf-page">
    <div class="page-heading page-heading-row">
        <div>
            <span class="section-kicker">MY LITTLE SHELF</span>
            <h1>我的发布</h1>
            <p>这里是你放上拾页的所有二手书。可以查看状态、编辑信息，或把已售出的书从书架上取下。</p>
        </div>
        <a class="btn btn-primary btn-lg" href="${ctx}/books/publish"><span aria-hidden="true">＋</span> 发布二手书</a>
    </div>

    <c:choose>
        <c:when test="${not empty pageInfo.list}">
            <div class="my-book-list">
                <c:forEach var="book" items="${pageInfo.list}" varStatus="loop">
                    <article class="my-book-row panel" style="--i:${loop.index}">
                        <a class="my-book-cover" href="${ctx}/books/detail?id=${book.id}" aria-label="查看《<c:out value='${book.title}'/>》详情">
                            <img src="${ctx}/uploads/${book.coverPath}"
                                 data-fallback="${ctx}/static/images/cover-placeholder.svg"
                                 onerror="this.onerror=null;this.src=this.dataset.fallback;"
                                 alt="<c:out value='《${book.title}》封面'/>" loading="lazy">
                        </a>
                        <div class="my-book-main">
                            <div class="my-book-badges">
                                <span class="status-badge ${book.status eq 'ON_SALE' ? 'is-on' : 'is-off'}">
                                    <span class="status-dot" aria-hidden="true"></span><c:out value="${book.statusLabel}"/>
                                </span>
                                <span class="category-tag"><c:out value="${book.categoryName}"/></span>
                            </div>
                            <h2 class="my-book-title">
                                <a href="${ctx}/books/detail?id=${book.id}"><c:out value="${book.title}"/></a>
                            </h2>
                            <div class="my-book-meta">
                                <span class="my-book-price"><span>¥</span><fmt:formatNumber value="${book.price}" minFractionDigits="2" maxFractionDigits="2"/></span>
                                <span class="meta-separator" aria-hidden="true"></span>
                                <span>品相 · <c:out value="${book.conditionLevel}"/></span>
                                <span class="meta-separator" aria-hidden="true"></span>
                                <span>发布于 <fmt:formatDate value="${book.createTime}" pattern="yyyy-MM-dd HH:mm"/></span>
                            </div>
                            <c:if test="${book.status eq 'OFF_SHELF'}">
                                <p class="my-book-note">这本书已被管理员下架，暂时不会出现在首页；可以编辑信息或等待重新上架。</p>
                            </c:if>
                        </div>
                        <div class="my-book-actions">
                            <a class="btn btn-outline btn-small" href="${ctx}/books/edit?id=${book.id}">编辑</a>
                            <a class="btn btn-ghost btn-small" href="${ctx}/books/detail?id=${book.id}">查看详情</a>
                            <form class="inline-form" method="post" action="${ctx}/books/delete"
                                  data-confirm="确定要删除《<c:out value='${book.title}'/>》吗？删除后将无法恢复，也不会再出现在书架和后台列表中。">
                                <input type="hidden" name="id" value="${book.id}">
                                <button class="btn btn-danger-ghost btn-small" type="submit">删除</button>
                            </form>
                        </div>
                    </article>
                </c:forEach>
            </div>
        </c:when>
        <c:otherwise>
            <div class="empty-state panel">
                <div class="empty-illustration" aria-hidden="true">
                    <span class="empty-book empty-book-a"></span>
                    <span class="empty-book empty-book-b"></span>
                    <span class="empty-book empty-book-c"></span>
                </div>
                <h3>你的书架还是空的</h3>
                <p>把闲置的教材、教辅或课外书放上来，让它在校园里继续旅行。</p>
                <a class="btn btn-primary" href="${ctx}/books/publish">发布第一本二手书</a>
            </div>
        </c:otherwise>
    </c:choose>

    <c:set var="pagerBase" value="/my/books"/>
    <c:set var="pagerKeyword" value=""/>
    <c:set var="pagerCategoryId" value=""/>
    <c:set var="pagerStatus" value=""/>
    <%@ include file="pagination.jspf" %>
</main>

<%@ include file="footer.jspf" %>
