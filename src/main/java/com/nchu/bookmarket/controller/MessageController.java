package com.nchu.bookmarket.controller;

import com.nchu.bookmarket.entity.Book;
import com.nchu.bookmarket.entity.LoginUser;
import com.nchu.bookmarket.exception.BusinessException;
import com.nchu.bookmarket.service.BookService;
import com.nchu.bookmarket.service.MessageService;
import com.nchu.bookmarket.util.SessionConstants;
import com.nchu.bookmarket.util.ValidationUtil;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpServletRequest;

/**
 * 留言提交：仅 POST，要求登录；成功后重定向回详情页留言区。
 */
@Controller
public class MessageController {

    private final BookService bookService;
    private final MessageService messageService;

    public MessageController(BookService bookService, MessageService messageService) {
        this.bookService = bookService;
        this.messageService = messageService;
    }

    @PostMapping("/messages/add")
    public String add(@RequestParam(value = "bookId", required = false) String bookId,
                      @RequestParam(value = "content", required = false) String content,
                      HttpServletRequest request,
                      RedirectAttributes redirectAttributes) {
        LoginUser loginUser = SessionConstants.currentUser(request.getSession(false));
        if (loginUser == null) {
            return "redirect:/login";
        }
        Long id = ValidationUtil.parseId(bookId);
        // 不存在或已逻辑删除的二手书不能留言
        Book book = bookService.getVisibleBook(id);
        try {
            messageService.add(book.getId(), loginUser.getId(), content);
            redirectAttributes.addFlashAttribute("messageSuccess", "留言发布成功");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("messageError", ex.getMessage());
        }
        return "redirect:/books/detail?id=" + book.getId() + "#messages";
    }
}
