package com.nchu.bookmarket.controller;

import com.nchu.bookmarket.exception.BusinessException;
import com.nchu.bookmarket.exception.ForbiddenException;
import com.nchu.bookmarket.exception.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.servlet.ModelAndView;

/**
 * 统一异常出口：不把异常堆栈展示给用户，未预期异常记录到 Tomcat 日志。
 */
@ControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(NotFoundException.class)
    public ModelAndView handleNotFound(NotFoundException ex) {
        String title = ex.getMessage() == null || ex.getMessage().trim().isEmpty()
                ? "没有找到相关内容" : ex.getMessage();
        String detail;
        if ("二手书不存在或已下架".equals(title)) {
            detail = "这本书可能已被删除，或者访问的链接有误。";
        } else {
            detail = "没有找到对应的记录，请返回上一页重试。";
        }
        ModelAndView view = errorView(HttpStatus.NOT_FOUND, title, detail);
        view.addObject("errorKicker", "PAGE NOT FOUND");
        return view;
    }

    @ExceptionHandler(ForbiddenException.class)
    public ModelAndView handleForbidden(ForbiddenException ex) {
        ModelAndView view = new ModelAndView("403");
        view.setStatus(HttpStatus.FORBIDDEN);
        view.addObject("errorMessage", ex.getMessage());
        return view;
    }

    @ExceptionHandler(BusinessException.class)
    public ModelAndView handleBusiness(BusinessException ex) {
        ModelAndView view = errorView(HttpStatus.BAD_REQUEST, "请求无法完成", ex.getMessage());
        view.addObject("errorKicker", "REQUEST NOT COMPLETED");
        return view;
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ModelAndView handleUploadTooLarge(MaxUploadSizeExceededException ex) {
        ModelAndView view = errorView(HttpStatus.PAYLOAD_TOO_LARGE, "上传文件过大", "封面图片大小不能超过 5MB，请重新选择。");
        view.addObject("errorKicker", "PAYLOAD TOO LARGE");
        return view;
    }

    @ExceptionHandler(MultipartException.class)
    public ModelAndView handleMultipart(MultipartException ex) {
        ModelAndView view = errorView(HttpStatus.BAD_REQUEST, "上传失败", "文件上传请求无效，请重新选择封面图片后再试。");
        view.addObject("errorKicker", "UPLOAD FAILED");
        return view;
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class})
    public ModelAndView handleBadParameter(Exception ex) {
        ModelAndView view = errorView(HttpStatus.BAD_REQUEST, "请求参数不正确", "请检查访问地址或返回上一页重试。");
        view.addObject("errorKicker", "BAD REQUEST");
        return view;
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView handleUnexpected(Exception ex) {
        log.error("未处理的服务器异常", ex);
        ModelAndView view = errorView(HttpStatus.INTERNAL_SERVER_ERROR, "服务器开小差了", "服务器处理请求时出现异常，请稍后重试。");
        view.addObject("errorKicker", "SOMETHING WENT WRONG");
        return view;
    }

    private ModelAndView errorView(HttpStatus status, String title, String message) {
        ModelAndView view = new ModelAndView("error");
        view.setStatus(status);
        view.addObject("errorCode", status.value());
        view.addObject("errorTitle", title);
        view.addObject("errorMessage", message == null || message.trim().isEmpty()
                ? "请返回首页继续浏览。" : message);
        return view;
    }
}
