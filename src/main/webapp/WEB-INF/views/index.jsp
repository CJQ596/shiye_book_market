<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="逛书架"/>
<c:set var="activeNav" value="home"/>
<c:set var="bodyClass" value="home-body"/>
<%@ include file="header.jspf" %>

<main id="main" class="page-shell home-page">
    <section class="hero" aria-labelledby="heroTitle">
        <div class="hero-copy">
            <span class="eyebrow"><span class="eyebrow-dot" aria-hidden="true"></span> 校园里的旧书新遇</span>
            <h1 id="heroTitle">下一本好书，<br><em>也许就在隔壁教学楼。</em></h1>
            <p class="hero-lead">把读完的书交给下一位同学。在这里，每一本旧书都带着上一段阅读的温度，等待被重新翻开。</p>
            <form class="hero-search" action="${ctx}/books" method="get" role="search">
                <label class="sr-only" for="heroKeyword">按书名或描述搜索二手书</label>
                <span class="search-icon" aria-hidden="true">
                    <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="2">
                        <circle cx="11" cy="11" r="7"></circle><path d="m20 20-4-4" stroke-linecap="round"></path>
                    </svg>
                </span>
                <input id="heroKeyword" name="keyword" type="search" maxlength="60"
                       placeholder="搜一搜：高等数学、Java、活着……"
                       value="<c:out value='${keyword}'/>">
                <c:if test="${not empty categoryId}">
                    <input type="hidden" name="categoryId" value="${categoryId}">
                </c:if>
                <button class="btn btn-ink" type="submit">找书</button>
            </form>
            <div class="hero-meta">
                <span><strong>${onSaleCount}</strong> 本在售</span>
                <span class="meta-dot" aria-hidden="true"></span>
                <span>校内线下自提</span>
                <span class="meta-dot" aria-hidden="true"></span>
                <span>让知识继续流动</span>
            </div>
        </div>

        <div class="hero-art" aria-hidden="true">
            <div class="hero-sun"></div>
            <div class="hero-arc"></div>
            <div class="hero-book hero-book-one"><img src="${ctx}/uploads/seed_02.jpg" alt=""></div>
            <div class="hero-book hero-book-two"><img src="${ctx}/uploads/seed_04.jpg" alt=""></div>
            <div class="hero-book hero-book-three"><img src="${ctx}/uploads/seed_01.jpg" alt=""></div>
            <div class="hero-ticket">
                <span class="hero-ticket-label">今日书架</span>
                <strong>${onSaleCount}</strong>
                <span>本好书正在等新主人</span>
            </div>
            <span class="hero-stamp">EST. 2026 · CAMPUS</span>
        </div>
    </section>

    <section class="catalog" aria-labelledby="catalogTitle">
        <div class="section-head">
            <div>
                <span class="section-kicker">BROWSE THE SHELVES</span>
                <h2 id="catalogTitle">书架上的新到旧书</h2>
            </div>
            <p>按分类慢慢逛，或者直接搜书名、描述，找到那本刚好需要的书。</p>
        </div>

        <div class="filter-bar">
            <div class="chip-row" role="group" aria-label="按分类筛选">
                <c:url var="allBooksUrl" value="/books">
                    <c:if test="${not empty keyword}"><c:param name="keyword" value="${keyword}"/></c:if>
                </c:url>
                <a class="filter-chip ${empty categoryId ? 'is-active' : ''}" href="${allBooksUrl}">全部</a>
                <c:forEach var="category" items="${categories}">
                    <c:url var="categoryFilterUrl" value="/books">
                        <c:param name="categoryId" value="${category.id}"/>
                        <c:if test="${not empty keyword}"><c:param name="keyword" value="${keyword}"/></c:if>
                    </c:url>
                    <a class="filter-chip ${categoryId eq category.id ? 'is-active' : ''}" href="${categoryFilterUrl}">
                        <c:out value="${category.name}"/>
                    </a>
                </c:forEach>
            </div>
            <c:if test="${not empty keyword or not empty categoryId}">
                <a class="reset-link" href="${ctx}/books">重置筛选 <span aria-hidden="true">×</span></a>
            </c:if>
        </div>

        <c:if test="${not empty keyword or not empty categoryId}">
            <div class="result-summary">
                <span>
                    当前条件：
                    <c:if test="${not empty keyword}">关键词「<strong><c:out value="${keyword}"/></strong>」</c:if>
                    <c:if test="${not empty keyword and not empty categoryId}"> · </c:if>
                    <c:if test="${not empty categoryId}">
                        <c:forEach var="category" items="${categories}">
                            <c:if test="${category.id eq categoryId}">分类「<strong><c:out value="${category.name}"/></strong>」</c:if>
                        </c:forEach>
                    </c:if>
                </span>
                <span>共找到 <strong>${pageInfo.total}</strong> 本</span>
            </div>
        </c:if>

        <c:choose>
            <c:when test="${not empty pageInfo.list}">
                <div class="book-grid">
                    <c:forEach var="book" items="${pageInfo.list}" varStatus="loop">
                        <article class="book-card" style="--i:${loop.index}">
                            <a class="book-cover-wrap" href="${ctx}/books/detail?id=${book.id}" aria-label="查看《<c:out value='${book.title}'/>》详情">
                                <img class="book-cover" src="${ctx}/uploads/${book.coverPath}"
                                     data-fallback="${ctx}/static/images/cover-placeholder.svg"
                                     onerror="this.onerror=null;this.src=this.dataset.fallback;"
                                     alt="<c:out value='《${book.title}》封面'/>" loading="lazy">
                                <span class="condition-badge"><c:out value="${book.conditionLevel}"/></span>
                                <span class="cover-arrow" aria-hidden="true">↗</span>
                            </a>
                            <div class="book-body">
                                <div class="book-meta">
                                    <span class="category-tag"><c:out value="${book.categoryName}"/></span>
                                    <time datetime="<fmt:formatDate value='${book.createTime}' pattern='yyyy-MM-dd'/>">
                                        <fmt:formatDate value="${book.createTime}" pattern="MM月dd日"/>
                                    </time>
                                </div>
                                <h3 class="book-title">
                                    <a href="${ctx}/books/detail?id=${book.id}"><c:out value="${book.title}"/></a>
                                </h3>
                                <div class="book-foot">
                                    <span class="price"><span class="currency">¥</span><fmt:formatNumber value="${book.price}" minFractionDigits="2" maxFractionDigits="2"/></span>
                                    <span class="seller"><span class="seller-dot" aria-hidden="true"></span><c:out value="${book.sellerNickname}"/></span>
                                </div>
                            </div>
                        </article>
                    </c:forEach>
                </div>
            </c:when>
            <c:otherwise>
                <div class="empty-state">
                    <div class="empty-illustration" aria-hidden="true">
                        <span class="empty-book empty-book-a"></span>
                        <span class="empty-book empty-book-b"></span>
                        <span class="empty-book empty-book-c"></span>
                    </div>
                    <c:choose>
                        <c:when test="${not empty keyword or not empty categoryId}">
                            <h3>没有找到相关二手书</h3>
                            <p>换一个关键词或分类试试，也许那本书正等着被重新描述。</p>
                            <a class="btn btn-outline" href="${ctx}/books">查看全部在售</a>
                        </c:when>
                        <c:otherwise>
                            <h3>书架暂时还空着</h3>
                            <p>成为第一个把旧书放上拾页的人吧。</p>
                            <a class="btn btn-outline" href="${ctx}/books/publish">去发布第一本</a>
                        </c:otherwise>
                    </c:choose>
                </div>
            </c:otherwise>
        </c:choose>

        <c:set var="pagerBase" value="/books"/>
        <c:set var="pagerKeyword" value="${keyword}"/>
        <c:set var="pagerCategoryId" value="${empty categoryId ? '' : categoryId}"/>
        <c:set var="pagerStatus" value=""/>
        <%@ include file="pagination.jspf" %>
    </section>
</main>

<%@ include file="footer.jspf" %>
