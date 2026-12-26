/* 拾页校园二手书 · 页面交互：验证码刷新、封面预览与校验、操作确认。 */
(function () {
    'use strict';

    /* ---------- 1. 验证码：点击图片或“换一张”刷新 ---------- */
    function refreshCaptcha(trigger) {
        var row = trigger.closest('.captcha-row');
        if (!row) {
            return;
        }
        var image = row.querySelector('img[data-captcha-image]');
        if (!image) {
            return;
        }
        var rawSource = image.getAttribute('data-base-src') || image.getAttribute('src') || '';
        var base = rawSource.split('?')[0];
        image.setAttribute('data-base-src', base);
        // 每次刷新都带不同的查询参数，避免浏览器复用旧图；服务端会覆盖 Session 中的旧验证码
        image.setAttribute('src', base + '?t=' + Date.now());
        var input = row.querySelector('.captcha-input');
        if (input) {
            input.value = '';
            input.focus();
        }
    }

    document.addEventListener('click', function (event) {
        var trigger = event.target.closest('[data-captcha-refresh]');
        if (!trigger) {
            return;
        }
        event.preventDefault();
        refreshCaptcha(trigger);
    });

    /* ---------- 2. 封面预览：本地预览 + 扩展名/MIME/大小前置校验 ---------- */
    var coverInput = document.querySelector('[data-cover-input]');
    if (coverInput) {
        var previewImage = document.getElementById('coverPreview');
        var errorBox = document.querySelector('[data-cover-error]');
        var fileNameBox = document.querySelector('[data-cover-filename]');
        var defaultHint = fileNameBox ? fileNameBox.textContent.trim() : '';
        var initialPreview = previewImage ? (previewImage.getAttribute('src') || '') : '';
        var objectUrl = null;
        var expectedMime = {
            jpg: 'image/jpeg',
            jpeg: 'image/jpeg',
            png: 'image/png',
            webp: 'image/webp'
        };

        var hideError = function () {
            if (errorBox) {
                errorBox.hidden = true;
                errorBox.textContent = '';
            }
        };

        var showError = function (message) {
            if (errorBox) {
                errorBox.textContent = message;
                errorBox.hidden = false;
            }
        };

        var resetPreview = function () {
            if (objectUrl) {
                URL.revokeObjectURL(objectUrl);
                objectUrl = null;
            }
            if (previewImage) {
                previewImage.src = initialPreview;
            }
        };

        var formatSize = function (bytes) {
            if (bytes >= 1024 * 1024) {
                return (bytes / 1024 / 1024).toFixed(2) + ' MB';
            }
            return Math.max(1, Math.round(bytes / 1024)) + ' KB';
        };

        coverInput.addEventListener('change', function () {
            hideError();
            var file = coverInput.files && coverInput.files[0];
            if (!file) {
                resetPreview();
                if (fileNameBox) {
                    fileNameBox.textContent = defaultHint;
                }
                return;
            }

            var fileName = file.name || '';
            var dot = fileName.lastIndexOf('.');
            var extension = dot >= 0 ? fileName.slice(dot + 1).toLowerCase() : '';
            var maxBytes = parseInt(coverInput.getAttribute('data-max-bytes'), 10) || 5242880;
            if (!Object.prototype.hasOwnProperty.call(expectedMime, extension)) {
                coverInput.value = '';
                resetPreview();
                if (fileNameBox) {
                    fileNameBox.textContent = defaultHint;
                }
                showError('仅支持 JPG、JPEG、PNG、WEBP 格式的封面图片，请重新选择。');
                return;
            }
            if ((file.type || '').toLowerCase() !== expectedMime[extension]) {
                coverInput.value = '';
                resetPreview();
                if (fileNameBox) {
                    fileNameBox.textContent = defaultHint;
                }
                showError('文件类型与扩展名不一致，仅支持 JPG、JPEG、PNG、WEBP 图片。');
                return;
            }
            if (file.size > maxBytes) {
                coverInput.value = '';
                resetPreview();
                if (fileNameBox) {
                    fileNameBox.textContent = defaultHint;
                }
                showError('封面图片大小不能超过 5MB，当前文件为 ' + formatSize(file.size) + '，请重新选择。');
                return;
            }

            if (objectUrl) {
                URL.revokeObjectURL(objectUrl);
            }
            objectUrl = URL.createObjectURL(file);
            if (previewImage) {
                previewImage.src = objectUrl;
            }
            if (fileNameBox) {
                fileNameBox.textContent = fileName + ' · ' + formatSize(file.size);
            }
        });
    }

    /* ---------- 3. 删除/禁用等敏感操作：JavaScript 二次确认 ---------- */
    document.addEventListener('submit', function (event) {
        var form = event.target;
        if (!form || !form.matches || !form.matches('form[data-confirm]')) {
            return;
        }
        var message = form.getAttribute('data-confirm') || '确定要执行此操作吗？';
        if (!window.confirm(message)) {
            event.preventDefault();
            event.stopPropagation();
        }
    });
})();
