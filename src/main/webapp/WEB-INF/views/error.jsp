<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="statusCode" value="${not empty errorCode ? errorCode : requestScope['javax.servlet.error.status_code']}"/>
<c:choose>
    <c:when test="${not empty errorTitle}">
        <c:set var="shownTitle" value="${errorTitle}"/>
        <c:set var="shownMessage" value="${errorMessage}"/>
        <c:set var="errorKicker" value="${not empty errorKicker ? errorKicker : 'REQUEST NOT COMPLETED'}"/>
    </c:when>
    <c:when test="${statusCode eq 404}">
        <c:set var="shownTitle" value="页面走丢了"/>
        <c:set var="shownMessage" value="你访问的页面不存在，可能已被移动或删除。"/>
        <c:set var="errorKicker" value="PAGE NOT FOUND"/>
    </c:when>
    <c:when test="${statusCode eq 403}">
        <c:set var="shownTitle" value="无权访问"/>
        <c:set var="shownMessage" value="你没有权限查看这个页面。"/>
        <c:set var="errorKicker" value="FORBIDDEN"/>
    </c:when>
    <c:when test="${statusCode eq 400}">
        <c:set var="shownTitle" value="请求参数有误"/>
        <c:set var="shownMessage" value="请检查填写的内容或访问地址，然后重试。"/>
        <c:set var="errorKicker" value="BAD REQUEST"/>
    </c:when>
    <c:when test="${statusCode eq 405}">
        <c:set var="shownTitle" value="不支持的访问方式"/>
        <c:set var="shownMessage" value="请从页面上的按钮或表单进入，不要直接修改访问地址。"/>
        <c:set var="errorKicker" value="METHOD NOT ALLOWED"/>
    </c:when>
    <c:when test="${statusCode eq 413}">
        <c:set var="shownTitle" value="上传文件过大"/>
        <c:set var="shownMessage" value="封面图片大小不能超过 5MB，请重新选择。"/>
        <c:set var="errorKicker" value="PAYLOAD TOO LARGE"/>
    </c:when>
    <c:otherwise>
        <c:set var="shownTitle" value="服务器开小差了"/>
        <c:set var="shownMessage" value="服务器处理请求时出现异常，请稍后重试。"/>
        <c:set var="errorKicker" value="SOMETHING WENT WRONG"/>
    </c:otherwise>
</c:choose>
<c:set var="pageTitle" value="${empty shownTitle ? '页面出错了' : shownTitle}"/>
<c:set var="activeNav" value=""/>
<c:set var="bodyClass" value="status-body"/>
<%@ include file="header.jspf" %>

<main id="main" class="page-shell status-page">
    <div class="status-card panel">
        <div class="status-code" aria-hidden="true"><c:out value="${empty statusCode ? 500 : statusCode}"/></div>
        <span class="section-kicker"><c:out value="${errorKicker}"/></span>
        <h1><c:out value="${shownTitle}"/></h1>
        <p><c:out value="${shownMessage}"/></p>
        <div class="status-actions">
            <a class="btn btn-primary" href="${ctx}/books">返回书架</a>
            <button class="btn btn-ghost" type="button" onclick="history.back()">返回上一页</button>
        </div>
    </div>
</main>

<%@ include file="footer.jspf" %>
