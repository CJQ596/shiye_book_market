<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="isEdit" value="${mode eq 'edit'}"/>
<c:choose>
    <c:when test="${isEdit}">
        <c:set var="pageTitle" value="编辑二手书"/>
        <c:set var="previewSrc" value="${ctx}/uploads/${existingCover}"/>
    </c:when>
    <c:otherwise>
        <c:set var="pageTitle" value="发布二手书"/>
        <c:set var="previewSrc" value="${ctx}/static/images/cover-placeholder.svg"/>
    </c:otherwise>
</c:choose>
<c:set var="activeNav" value="${isEdit ? 'my' : 'publish'}"/>
<c:set var="bodyClass" value="form-body"/>
<%@ include file="header.jspf" %>

<main id="main" class="page-shell publish-page">
    <nav class="breadcrumb" aria-label="面包屑导航">
        <a href="${ctx}/books">书架</a>
        <span aria-hidden="true">/</span>
        <c:choose>
            <c:when test="${isEdit}">
                <a href="${ctx}/my/books">我的发布</a>
                <span aria-hidden="true">/</span>
                <span aria-current="page">编辑二手书</span>
            </c:when>
            <c:otherwise>
                <span aria-current="page">发布二手书</span>
            </c:otherwise>
        </c:choose>
    </nav>

    <div class="page-heading">
        <div>
            <span class="section-kicker">${isEdit ? 'EDIT YOUR BOOK' : 'SHARE A BOOK'}</span>
            <h1>${isEdit ? '把书籍信息更新一下' : '让这本旧书，遇见下一位同学'}</h1>
            <p>${isEdit ? '修改后可回封面，不选新图片会继续使用原来的封面。' : '认真填写书况和价格，一本书会更容易找到真正需要它的人。'}</p>
        </div>
    </div>

    <div class="publish-layout">
        <form id="bookForm" class="panel form-panel" method="post" enctype="multipart/form-data"
              <c:choose>
                  <c:when test="${isEdit}">action="${ctx}/books/edit?id=${bookId}"</c:when>
                  <c:otherwise>action="${ctx}/books/publish"</c:otherwise>
              </c:choose>>
            <div class="form-panel-head">
                <h2>书籍信息</h2>
                <span>带 <span class="req">*</span> 的项目为必填</span>
            </div>

            <c:if test="${not empty formError}">
                <div class="alert alert-error" role="alert">
                    <span class="alert-icon" aria-hidden="true">!</span>
                    <span><c:out value="${formError}"/></span>
                </div>
            </c:if>

            <div class="form-grid two-col">
                <div class="form-field span-2">
                    <label for="bookTitle">书名 <span class="req">*</span></label>
                    <input id="bookTitle" name="title" type="text" value="<c:out value='${form.title}'/>"
                           placeholder="例如：高等数学（第七版）上册" minlength="2" maxlength="60" required
                           <c:if test="${not isEdit}">autofocus</c:if>>
                    <span class="field-hint">2～60 个字符，建议把版次和册数写清楚。</span>
                </div>

                <div class="form-field">
                    <label for="bookCategory">分类 <span class="req">*</span></label>
                    <select id="bookCategory" name="categoryId" required>
                        <option value="">请选择分类</option>
                        <c:forEach var="category" items="${categories}">
                            <option value="${category.id}" ${form.categoryId eq category.id ? 'selected' : ''}>
                                <c:out value="${category.name}"/>
                            </option>
                        </c:forEach>
                    </select>
                </div>

                <div class="form-field">
                    <label for="bookCondition">品相 <span class="req">*</span></label>
                    <select id="bookCondition" name="conditionLevel" required>
                        <option value="">请选择品相</option>
                        <c:forEach var="condition" items="${conditions}">
                            <option value="<c:out value='${condition}'/>" ${form.conditionLevel eq condition ? 'selected' : ''}>
                                <c:out value="${condition}"/>
                            </option>
                        </c:forEach>
                    </select>
                </div>

                <div class="form-field">
                    <label for="bookPrice">价格（元） <span class="req">*</span></label>
                    <div class="input-affix">
                        <span aria-hidden="true">¥</span>
                        <input id="bookPrice" name="price" type="text" inputmode="decimal"
                               value="<c:out value='${form.price}'/>" placeholder="0.00"
                               pattern="[0-9]{1,4}(\.[0-9]{1,2})?" maxlength="7" required>
                    </div>
                    <span class="field-hint">大于 0，最多两位小数，不超过 9999.99。</span>
                </div>

                <div class="form-field span-2">
                    <label for="bookDescription">书况描述 <span class="req">*</span></label>
                    <textarea id="bookDescription" name="description" rows="6" minlength="1" maxlength="1000"
                              placeholder="可以写写版本、有没有笔记或划线、书角与书脊的情况，以及方便自提的时间地点……"
                              required><c:out value="${form.description}"/></textarea>
                    <span class="field-hint">1～1000 个字符。真实、具体的描述会让买家更安心。</span>
                </div>

                <div class="form-field span-2">
                    <label for="cover">${isEdit ? '更换封面图（可选）' : '封面图'} <c:if test="${not isEdit}"><span class="req">*</span></c:if></label>
                    <label class="upload-box" for="cover">
                        <span class="upload-icon" aria-hidden="true">
                            <svg viewBox="0 0 24 24" width="26" height="26" fill="none" stroke="currentColor" stroke-width="1.7">
                                <rect x="3" y="5" width="18" height="15" rx="3"></rect>
                                <circle cx="8.5" cy="10" r="1.6"></circle>
                                <path d="m4 17 5-4 3.5 3 2.5-2 5 4" stroke-linecap="round" stroke-linejoin="round"></path>
                            </svg>
                        </span>
                        <span class="upload-copy">
                            <strong>${isEdit ? '点击更换一张新封面' : '点击选择封面图片'}</strong>
                            <small data-cover-filename>${isEdit ? '不选择则保留当前封面' : '支持 JPG / JPEG / PNG / WEBP，最大 5MB'}</small>
                        </span>
                        <span class="upload-button">选择图片</span>
                        <input id="cover" class="upload-input" name="cover" type="file"
                               accept=".jpg,.jpeg,.png,.webp,image/jpeg,image/png,image/webp"
                               data-cover-input data-max-bytes="5242880"
                               ${isEdit ? '' : 'required'}>
                    </label>
                    <span class="field-hint">仅支持 JPG / JPEG / PNG / WEBP，单张不超过 5MB，建议使用清晰的 3:4 竖版封面。</span>
                    <div class="alert alert-error upload-error" data-cover-error role="alert" hidden></div>
                </div>
            </div>

            <div class="form-actions">
                <button class="btn btn-primary btn-lg" type="submit">${isEdit ? '保存修改' : '发布二手书'}</button>
                <c:choose>
                    <c:when test="${isEdit}">
                        <a class="btn btn-ghost btn-lg" href="${ctx}/books/detail?id=${bookId}">取消编辑</a>
                    </c:when>
                    <c:otherwise>
                        <a class="btn btn-ghost btn-lg" href="${ctx}/my/books">先去看看我的发布</a>
                    </c:otherwise>
                </c:choose>
            </div>
        </form>

        <aside class="publish-aside" aria-label="封面预览与发布提示">
            <div class="panel preview-card">
                <div class="preview-card-head">
                    <span class="section-kicker">COVER PREVIEW</span>
                    <span class="preview-tag">3 : 4</span>
                </div>
                <div class="preview-cover-frame">
                    <img id="coverPreview" src="${previewSrc}"
                         data-placeholder="${ctx}/static/images/cover-placeholder.svg"
                         alt="封面预览">
                </div>
                <p class="preview-tip">选择图片后可立即在这里预览。最终展示效果以书架卡片为准。</p>
            </div>

            <div class="tips-card">
                <span class="tips-number">01</span>
                <h3>让旧书更快找到新主人</h3>
                <ul>
                    <li>写清版次、册数和是否有笔记，减少来回沟通。</li>
                    <li>给一个温和合理的价格，二手书也能被认真对待。</li>
                    <li>封面用实拍图更可信；至少有一张清晰的正面图。</li>
                    <li>所有交易在校内线下完成，平台不提供支付担保。</li>
                </ul>
            </div>
        </aside>
    </div>
</main>

<%@ include file="footer.jspf" %>
