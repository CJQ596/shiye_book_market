<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="修改密码"/>
<c:set var="activeNav" value="password"/>
<c:set var="bodyClass" value="auth-body"/>
<%@ include file="header.jspf" %>

<main id="main" class="page-shell auth-page">
    <section class="auth-shell">
        <aside class="auth-aside auth-aside-password" aria-label="账号安全提示">
            <span class="auth-aside-kicker">ACCOUNT SECURITY</span>
            <blockquote>“给书架，<br>换一把新锁。”</blockquote>
            <p class="auth-aside-text">定期更换密码，不把账号借给他人使用。<br>修改成功后，本次登录会立即失效。</p>
            <div class="auth-cover-stack" aria-hidden="true">
                <img src="${ctx}/uploads/seed_14.jpg" alt="">
                <img src="${ctx}/uploads/seed_08.jpg" alt="" class="is-front">
                <img src="${ctx}/uploads/seed_12.jpg" alt="">
            </div>
            <span class="auth-aside-footnote">拾页 · 账号安全</span>
        </aside>

        <div class="auth-panel">
            <div class="auth-panel-head">
                <span class="section-kicker">CHANGE PASSWORD</span>
                <h1>修改登录密码</h1>
                <p>当前账号：<strong class="inline-strong"><c:out value="${sessionScope.loginUser.nickname}"/></strong>（<c:out value="${sessionScope.loginUser.username}"/>）</p>
            </div>

            <c:if test="${not empty errorMessage}">
                <div class="alert alert-error" role="alert">
                    <span class="alert-icon" aria-hidden="true">!</span>
                    <span><c:out value="${errorMessage}"/></span>
                </div>
            </c:if>

            <form class="form-stack" method="post" action="${ctx}/password" autocomplete="off">
                <div class="form-field">
                    <label for="oldPassword">原密码 <span class="req">*</span></label>
                    <input id="oldPassword" name="oldPassword" type="password" placeholder="请输入当前使用的密码"
                           maxlength="20" autocomplete="current-password" required autofocus>
                </div>
                <div class="form-field">
                    <label for="newPassword">新密码 <span class="req">*</span></label>
                    <input id="newPassword" name="newPassword" type="password" placeholder="6～20 位，且不能与原密码相同"
                           minlength="6" maxlength="20" autocomplete="new-password" required>
                    <span class="field-hint">长度 6～20 位，不能与原密码相同。</span>
                </div>
                <div class="form-field">
                    <label for="confirmNewPassword">确认新密码 <span class="req">*</span></label>
                    <input id="confirmNewPassword" name="confirmPassword" type="password" placeholder="请再次输入新密码"
                           minlength="6" maxlength="20" autocomplete="new-password" required>
                </div>
                <div class="security-note">
                    <span class="security-note-icon" aria-hidden="true">i</span>
                    <span>为保护账号安全，修改成功后本次登录会失效，需要使用新密码重新登录；所有密码输入框都不会回显。</span>
                </div>
                <div class="form-actions form-actions-stretch">
                    <button class="btn btn-primary btn-lg" type="submit">确认修改</button>
                    <a class="btn btn-ghost btn-lg" href="${ctx}/books">返回书架</a>
                </div>
            </form>
        </div>
    </section>
</main>

<%@ include file="footer.jspf" %>
