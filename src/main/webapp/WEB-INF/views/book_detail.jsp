<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="${book.title}"/>
<c:set var="activeNav" value="home"/>
<c:set var="bodyClass" value="detail-body"/>
<%@ include file="header.jspf" %>

<main id="main" class="page-shell detail-page">
    <nav class="breadcrumb" aria-label="面包屑导航">
        <a href="${ctx}/books">书架</a>
        <span aria-hidden="true">/</span>
        <a href="${ctx}/books?categoryId=${book.categoryId}"><c:out value="${book.categoryName}"/></a>
        <span aria-hidden="true">/</span>
        <span aria-current="page"><c:out value="${book.title}"/></span>
    </nav>

    <c:if test="${book.status eq 'OFF_SHELF'}">
        <div class="notice notice-warn" role="status">
            <span class="notice-icon" aria-hidden="true">!</span>
            <span>这本二手书已下架，暂时不能交易，你仍然可以查看它的信息和留言。</span>
        </div>
    </c:if>

    <div class="detail-layout">
        <div class="detail-cover-panel">
            <div class="detail-cover-frame">
                <span class="cover-tape" aria-hidden="true"></span>
                <img class="detail-cover" src="${ctx}/uploads/${book.coverPath}"
                     data-fallback="${ctx}/static/images/cover-placeholder.svg"
                     onerror="this.onerror=null;this.src=this.dataset.fallback;"
                     alt="<c:out value='《${book.title}》封面'/>">
            </div>
            <div class="detail-cover-caption">
                <span>封面展示</span>
                <span>·</span>
                <span>仅此一本</span>
            </div>
        </div>

        <div class="detail-info">
            <div class="detail-badges">
                <span class="category-tag"><c:out value="${book.categoryName}"/></span>
                <span class="status-badge ${book.status eq 'ON_SALE' ? 'is-on' : 'is-off'}">
                    <span class="status-dot" aria-hidden="true"></span>
                    <c:out value="${book.statusLabel}"/>
                </span>
            </div>
            <h1 class="detail-title"><c:out value="${book.title}"/></h1>

            <div class="detail-price-row">
                <span class="detail-price"><span class="detail-currency">¥</span><fmt:formatNumber value="${book.price}" minFractionDigits="2" maxFractionDigits="2"/></span>
                <span class="condition-pill">品相 · <strong><c:out value="${book.conditionLevel}"/></strong></span>
            </div>

            <div class="detail-description-block">
                <span class="detail-label">书况自述</span>
                <p class="detail-description"><c:out value="${book.description}"/></p>
            </div>

            <dl class="detail-meta">
                <div>
                    <dt>卖家</dt>
                    <dd><span class="seller-avatar" aria-hidden="true">读</span><c:out value="${book.sellerNickname}"/></dd>
                </div>
                <div>
                    <dt>分类</dt>
                    <dd><c:out value="${book.categoryName}"/></dd>
                </div>
                <div>
                    <dt>发布时间</dt>
                    <dd><fmt:formatDate value="${book.createTime}" pattern="yyyy年MM月dd日 HH:mm"/></dd>
                </div>
                <div>
                    <dt>交易方式</dt>
                    <dd>线下联系 · 校内自提</dd>
                </div>
            </dl>

            <c:if test="${not empty sessionScope.loginUser and sessionScope.loginUser.id eq book.sellerId}">
                <div class="owner-bar">
                    <div class="owner-note">
                        <span class="owner-dot" aria-hidden="true"></span>
                        <span>这是你发布的二手书，可以随时编辑或删除。</span>
                    </div>
                    <div class="owner-actions">
                        <a class="btn btn-outline btn-small" href="${ctx}/books/edit?id=${book.id}">编辑</a>
                        <form class="inline-form" method="post" action="${ctx}/books/delete"
                              data-confirm="确定要删除《<c:out value='${book.title}'/>》吗？删除后将无法恢复，也不会再出现在书架和后台列表中。">
                            <input type="hidden" name="id" value="${book.id}">
                            <button class="btn btn-danger-ghost btn-small" type="submit">删除</button>
                        </form>
                    </div>
                </div>
            </c:if>

            <c:if test="${book.status eq 'ON_SALE'}">
                <div class="contact-tip">
                    <span class="contact-tip-icon" aria-hidden="true">
                        <svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="currentColor" stroke-width="1.8">
                            <path d="M21 11.5a8.4 8.4 0 0 1-9 8.4 9 9 0 0 1-3.8-.8L3 21l1.7-4.8A8.2 8.2 0 0 1 3.8 11 8.4 8.4 0 0 1 12.2 3 8.4 8.4 0 0 1 21 11.5z" stroke-linecap="round" stroke-linejoin="round"></path>
                        </svg>
                    </span>
                    <div>
                        <strong>喜欢这本书？先在下方留言吧。</strong>
                        <span>和卖家约好校内见面的时间与地点。平台不提供在线支付、订单与交易担保。</span>
                    </div>
                </div>
            </c:if>
        </div>
    </div>

    <section id="messages" class="messages-section" aria-labelledby="messagesTitle">
        <div class="section-head section-head-small">
            <div>
                <span class="section-kicker">BOOK TALK</span>
                <h2 id="messagesTitle">给卖家留言 <span class="count-pill">${messages.size()}</span></h2>
            </div>
            <p>问问品相、约个自提时间，或者告诉卖家你想收下它。</p>
        </div>

        <c:if test="${not empty messageError}">
            <div class="alert alert-error" role="alert">
                <span class="alert-icon" aria-hidden="true">!</span>
                <span><c:out value="${messageError}"/></span>
            </div>
        </c:if>
        <c:if test="${not empty messageSuccess}">
            <div class="alert alert-success" role="status">
                <span class="alert-icon" aria-hidden="true">✓</span>
                <span><c:out value="${messageSuccess}"/></span>
            </div>
        </c:if>

        <c:choose>
            <c:when test="${not empty sessionScope.loginUser}">
                <form class="message-form" method="post" action="${ctx}/messages/add">
                    <input type="hidden" name="bookId" value="${book.id}">
                    <div class="message-avatar message-avatar-self" aria-hidden="true">读</div>
                    <div class="message-editor">
                        <label class="sr-only" for="messageContent">留言内容</label>
                        <textarea id="messageContent" name="content" rows="3" maxlength="300"
                                  placeholder="问问品相、约个自提时间，或者告诉卖家你想收下它……" required></textarea>
                        <div class="message-form-foot">
                            <span>最多 300 个字符，请勿填写手机号等敏感隐私。</span>
                            <button class="btn btn-primary btn-small" type="submit">发布留言</button>
                        </div>
                    </div>
                </form>
            </c:when>
            <c:otherwise>
                <div class="login-prompt">
                    <span class="login-prompt-icon" aria-hidden="true">✎</span>
                    <span>登录后即可给卖家留言，和卖家约一个校内自提时间。</span>
                    <a class="btn btn-ink btn-small" href="${ctx}/login">去登录</a>
                </div>
            </c:otherwise>
        </c:choose>

        <c:choose>
            <c:when test="${not empty messages}">
                <ol class="message-list">
                    <c:forEach var="message" items="${messages}">
                        <li class="message-item">
                            <div class="message-avatar" aria-hidden="true"><c:out value="${fn:substring(message.userNickname, 0, 1)}"/></div>
                            <div class="message-main">
                                <div class="message-head">
                                    <strong><c:out value="${message.userNickname}"/></strong>
                                    <c:if test="${message.userId eq book.sellerId}">
                                        <span class="seller-tag">卖家</span>
                                    </c:if>
                                    <time datetime="<fmt:formatDate value='${message.createTime}' pattern='yyyy-MM-dd HH:mm'/>">
                                        <fmt:formatDate value="${message.createTime}" pattern="MM月dd日 HH:mm"/>
                                    </time>
                                </div>
                                <p><c:out value="${message.content}"/></p>
                            </div>
                        </li>
                    </c:forEach>
                </ol>
            </c:when>
            <c:otherwise>
                <div class="empty-inline">
                    <span class="empty-inline-mark" aria-hidden="true">“</span>
                    <span>还没有留言，来做第一个问书的人吧。</span>
                </div>
            </c:otherwise>
        </c:choose>
    </section>

    <div class="detail-back-row">
        <a class="text-link-strong" href="${ctx}/books">← 返回书架继续逛逛</a>
    </div>
</main>

<%@ include file="footer.jspf" %>
