<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="无权限访问"/>
<c:set var="activeNav" value=""/>
<c:set var="bodyClass" value="status-body"/>
<%@ include file="header.jspf" %>

<main id="main" class="page-shell status-page">
    <div class="status-card panel">
        <div class="status-code" aria-hidden="true">403</div>
        <span class="section-kicker">FORBIDDEN</span>
        <h1>这片书架暂时不开放</h1>
        <p><c:out value="${empty errorMessage ? '你没有权限访问这个页面。' : errorMessage}"/></p>
        <div class="status-actions">
            <a class="btn btn-primary" href="${ctx}/books">返回书架</a>
            <c:if test="${not empty sessionScope.loginUser}">
                <a class="btn btn-ghost" href="${ctx}/my/books">去我的发布</a>
            </c:if>
            <c:if test="${empty sessionScope.loginUser}">
                <a class="btn btn-ghost" href="${ctx}/login">去登录</a>
            </c:if>
        </div>
    </div>
</main>

<%@ include file="footer.jspf" %>
