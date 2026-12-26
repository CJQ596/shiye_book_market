package com.nchu.bookmarket.util;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpSession;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CaptchaUtilTest {

    private MockHttpServletRequest requestWithCode(String code) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpSession session = new MockHttpSession();
        request.setSession(session);
        session.setAttribute(CaptchaUtil.SESSION_KEY, code);
        return request;
    }

    @Test
    void validCodeIsAcceptedOnceIgnoringCase() {
        MockHttpServletRequest request = requestWithCode("AbCd");
        assertTrue(CaptchaUtil.verify(request, "abcd"));
        assertNull(request.getSession().getAttribute(CaptchaUtil.SESSION_KEY));
        assertFalse(CaptchaUtil.verify(request, "abcd"));
    }

    @Test
    void refreshingWithNewCodeInvalidatesOldCode() {
        MockHttpServletRequest request = requestWithCode("OLD1");
        // 模拟刷新 /captcha：新验证码覆盖 Session 中的固定属性
        request.getSession().setAttribute(CaptchaUtil.SESSION_KEY, "NEW2");
        assertFalse(CaptchaUtil.verify(request, "OLD1"));
        // 校验失败同样会消费验证码，防止继续尝试或重放
        assertFalse(CaptchaUtil.verify(request, "NEW2"));
    }

    @Test
    void wrongOrBlankCodeIsRejectedAndConsumed() {
        MockHttpServletRequest request = requestWithCode("A2B3");
        assertFalse(CaptchaUtil.verify(request, "XXXX"));
        assertFalse(CaptchaUtil.verify(request, "A2B3"));

        MockHttpServletRequest blankRequest = requestWithCode("A2B3");
        assertFalse(CaptchaUtil.verify(blankRequest, "   "));
        assertNull(blankRequest.getSession().getAttribute(CaptchaUtil.SESSION_KEY));
        assertFalse(CaptchaUtil.verify(new MockHttpServletRequest(), "A2B3"));
    }

    @Test
    void generatedCodesAreFourReadableCharacters() {
        for (int i = 0; i < 200; i++) {
            String code = CaptchaUtil.generateCode();
            assertEquals(4, code.length());
            assertTrue(code.matches("[ABCDEFGHJKLMNPQRSTUVWXYZ23456789]{4}"), code);
        }
    }
}
