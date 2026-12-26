<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="登录"/>
<c:set var="activeNav" value="login"/>
<c:set var="bodyClass" value="auth-body"/>
<%@ include file="header.jspf" %>

<main id="main" class="page-shell auth-page">
    <section class="auth-shell">
        <aside class="auth-aside auth-aside-login" aria-label="拾页寄语">
            <span class="auth-aside-kicker">WELCOME BACK</span>
            <blockquote>“一本书被读完，<br>并不是终点。”</blockquote>
            <p class="auth-aside-text">把它放回校园的书架，<br>下一位翻开它的人，也许就在隔壁教室。</p>
            <div class="auth-cover-stack" aria-hidden="true">
                <img src="${ctx}/uploads/seed_04.jpg" alt="">
                <img src="${ctx}/uploads/seed_01.jpg" alt="" class="is-front">
                <img src="${ctx}/uploads/seed_15.jpg" alt="">
            </div>
            <span class="auth-aside-footnote">拾页 · 校园二手书集市</span>
        </aside>

        <div class="auth-panel">
            <div class="auth-panel-head">
                <span class="section-kicker">LOGIN</span>
                <h1>欢迎回来</h1>
                <p>登录后发布二手书、留言，或管理你的书架。</p>
            </div>

            <c:if test="${not empty errorMessage}">
                <div class="alert alert-error" role="alert">
                    <span class="alert-icon" aria-hidden="true">!</span>
                    <span><c:out value="${errorMessage}"/></span>
                </div>
            </c:if>

            <form class="form-stack" method="post" action="${ctx}/login">
                <div class="form-field">
                    <label for="loginUsername">用户名</label>
                    <input id="loginUsername" name="username" type="text"
                           value="<c:out value='${form.username}'/>" placeholder="请输入用户名"
                           autocomplete="username" maxlength="20" required autofocus>
                </div>
                <div class="form-field">
                    <label for="loginPassword">密码</label>
                    <input id="loginPassword" name="password" type="password"
                           placeholder="请输入密码" autocomplete="current-password" maxlength="20" required>
                </div>
                <div class="form-field">
                    <label for="loginCaptcha">图形验证码</label>
                    <div class="captcha-row">
                        <input id="loginCaptcha" class="captcha-input" name="captcha" type="text"
                               placeholder="4 位验证码" maxlength="4" autocomplete="off"
                               spellcheck="false" required>
                        <button type="button" class="captcha-image-btn" data-captcha-refresh
                                aria-label="点击刷新验证码" title="点击刷新验证码">
                            <img data-captcha-image src="${ctx}/captcha" width="120" height="44" alt="图形验证码">
                        </button>
                        <button type="button" class="text-link" data-captcha-refresh>换一张</button>
                    </div>
                    <span class="field-hint">不区分大小写，点击图片也可以换一张。</span>
                </div>
                <button class="btn btn-primary btn-block btn-lg" type="submit">登录</button>
            </form>

            <div class="auth-switch">
                还没有账号？<a class="text-link-strong" href="${ctx}/register">免费注册</a>
            </div>
            <p class="auth-fineprint">平台仅提供二手书信息与留言，买卖双方线下联系、线下交易。</p>
        </div>
    </section>
</main>

<%@ include file="footer.jspf" %>
