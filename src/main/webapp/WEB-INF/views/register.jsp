<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="注册"/>
<c:set var="activeNav" value="register"/>
<c:set var="bodyClass" value="auth-body"/>
<%@ include file="header.jspf" %>

<main id="main" class="page-shell auth-page">
    <section class="auth-shell auth-shell-register">
        <aside class="auth-aside auth-aside-register" aria-label="拾页寄语">
            <span class="auth-aside-kicker">JOIN THE SHELVES</span>
            <blockquote>“把你翻过的页，<br>交给下一个<br>需要的人。”</blockquote>
            <p class="auth-aside-text">注册一个账号，把闲置的教材、教辅和课外书<br>放上校园里的小小书架。</p>
            <div class="auth-cover-stack" aria-hidden="true">
                <img src="${ctx}/uploads/seed_07.jpg" alt="">
                <img src="${ctx}/uploads/seed_02.jpg" alt="" class="is-front">
                <img src="${ctx}/uploads/seed_08.jpg" alt="">
            </div>
            <span class="auth-aside-footnote">拾页 · 校园二手书集市</span>
        </aside>

        <div class="auth-panel">
            <div class="auth-panel-head">
                <span class="section-kicker">CREATE ACCOUNT</span>
                <h1>加入拾页</h1>
                <p>填写下面的信息，建立你的校园书架账号。</p>
            </div>

            <c:if test="${not empty errorMessage}">
                <div class="alert alert-error" role="alert">
                    <span class="alert-icon" aria-hidden="true">!</span>
                    <span><c:out value="${errorMessage}"/></span>
                </div>
            </c:if>

            <form class="form-stack" method="post" action="${ctx}/register">
                <div class="form-grid two-col">
                    <div class="form-field">
                        <label for="regUsername">用户名 <span class="req">*</span></label>
                        <input id="regUsername" name="username" type="text"
                               value="<c:out value='${form.username}'/>" placeholder="例如：book_lover"
                               pattern="[A-Za-z0-9_]{4,20}" maxlength="20" autocomplete="username"
                               required autofocus>
                        <span class="field-hint">4～20 位字母、数字或下划线</span>
                    </div>
                    <div class="form-field">
                        <label for="regNickname">昵称 <span class="req">*</span></label>
                        <input id="regNickname" name="nickname" type="text"
                               value="<c:out value='${form.nickname}'/>" placeholder="同学们怎么称呼你"
                               maxlength="20" autocomplete="nickname" required>
                        <span class="field-hint">1～20 个字符，会展示在二手书和留言旁</span>
                    </div>
                </div>

                <div class="form-field">
                    <label for="regPhone">手机号 <span class="optional">选填</span></label>
                    <input id="regPhone" name="phone" type="tel"
                           value="<c:out value='${form.phone}'/>" placeholder="11 位手机号，方便线下联系"
                           pattern="1[3-9][0-9]{9}" maxlength="11" inputmode="numeric" autocomplete="tel">
                    <span class="field-hint">只在双方线下联系时使用；也可以不填。</span>
                </div>

                <div class="form-grid two-col">
                    <div class="form-field">
                        <label for="regPassword">密码 <span class="req">*</span></label>
                        <input id="regPassword" name="password" type="password" placeholder="6～20 位"
                               minlength="6" maxlength="20" autocomplete="new-password" required>
                        <span class="field-hint">6～20 位，将使用 BCrypt 加密保存</span>
                    </div>
                    <div class="form-field">
                        <label for="regConfirmPassword">确认密码 <span class="req">*</span></label>
                        <input id="regConfirmPassword" name="confirmPassword" type="password"
                               placeholder="请再输入一次密码" minlength="6" maxlength="20"
                               autocomplete="new-password" required>
                    </div>
                </div>

                <div class="form-field">
                    <label for="regCaptcha">图形验证码 <span class="req">*</span></label>
                    <div class="captcha-row">
                        <input id="regCaptcha" class="captcha-input" name="captcha" type="text"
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

                <button class="btn btn-primary btn-block btn-lg" type="submit">注册账号</button>
            </form>

            <div class="auth-switch">
                已经有账号了？<a class="text-link-strong" href="${ctx}/login">直接登录</a>
            </div>
            <p class="auth-fineprint">注册即表示你已了解：平台不提供在线支付、订单、物流与交易担保。</p>
        </div>
    </section>
</main>

<%@ include file="footer.jspf" %>
