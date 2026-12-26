package com.nchu.bookmarket.controller;

import com.github.pagehelper.PageInfo;
import com.nchu.bookmarket.entity.Book;
import com.nchu.bookmarket.entity.User;
import com.nchu.bookmarket.exception.BusinessException;
import com.nchu.bookmarket.service.BookService;
import com.nchu.bookmarket.service.UserService;
import com.nchu.bookmarket.util.ValidationUtil;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 后台管理：仅 ADMIN 可访问，由 spring-mvc.xml 的拦截器统一保护。
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final BookService bookService;
    private final UserService userService;

    public AdminController(BookService bookService, UserService userService) {
        this.bookService = bookService;
        this.userService = userService;
    }

    @GetMapping
    public String index() {
        return "redirect:/admin/books";
    }

    @GetMapping("/books")
    public String books(@RequestParam(value = "status", required = false) String status,
                        @RequestParam(value = "pageNo", required = false) String pageNo,
                        Model model) {
        String normalizedStatus = ValidationUtil.trim(status);
        String filter = null;
        if (Book.STATUS_ON_SALE.equals(normalizedStatus) || Book.STATUS_OFF_SHELF.equals(normalizedStatus)) {
            filter = normalizedStatus;
        }
        PageInfo<Book> pageInfo = bookService.listAdminBooks(filter, ValidationUtil.parsePageNo(pageNo));
        model.addAttribute("pageInfo", pageInfo);
        model.addAttribute("statusFilter", filter == null ? "" : filter);
        return "admin_books";
    }

    @PostMapping("/books/status")
    public String changeBookStatus(@RequestParam(value = "id", required = false) String id,
                                   @RequestParam(value = "status", required = false) String status,
                                   @RequestParam(value = "pageNo", required = false) String pageNo,
                                   @RequestParam(value = "filter", required = false) String filter,
                                   RedirectAttributes redirectAttributes) {
        Book book = bookService.changeStatusByAdmin(ValidationUtil.parseId(id), ValidationUtil.trim(status));
        String action = Book.STATUS_ON_SALE.equals(book.getStatus()) ? "已恢复上架《" : "已下架《";
        redirectAttributes.addFlashAttribute("successMessage", action + book.getTitle() + "》");
        appendListParams(redirectAttributes, pageNo, filter);
        return "redirect:/admin/books";
    }

    @PostMapping("/books/delete")
    public String deleteBook(@RequestParam(value = "id", required = false) String id,
                             @RequestParam(value = "pageNo", required = false) String pageNo,
                             @RequestParam(value = "filter", required = false) String filter,
                             RedirectAttributes redirectAttributes) {
        Book deleted = bookService.deleteByAdmin(ValidationUtil.parseId(id));
        redirectAttributes.addFlashAttribute("successMessage", "已删除《" + deleted.getTitle() + "》");
        appendListParams(redirectAttributes, pageNo, filter);
        return "redirect:/admin/books";
    }

    @GetMapping("/users")
    public String users(@RequestParam(value = "pageNo", required = false) String pageNo, Model model) {
        PageInfo<User> pageInfo = userService.listUsers(ValidationUtil.parsePageNo(pageNo));
        model.addAttribute("pageInfo", pageInfo);
        return "admin_users";
    }

    @PostMapping("/users/status")
    public String changeUserStatus(@RequestParam(value = "id", required = false) String id,
                                   @RequestParam(value = "status", required = false) String status,
                                   @RequestParam(value = "pageNo", required = false) String pageNo,
                                   RedirectAttributes redirectAttributes) {
        String statusText = ValidationUtil.trim(status);
        Integer targetStatus;
        if ("1".equals(statusText)) {
            targetStatus = 1;
        } else if ("0".equals(statusText)) {
            targetStatus = 0;
        } else {
            throw new BusinessException("不支持的用户状态");
        }
        User user = userService.changeUserStatus(ValidationUtil.parseId(id), targetStatus);
        String action = targetStatus == 1 ? "已启用用户「" : "已禁用用户「";
        redirectAttributes.addFlashAttribute("successMessage", action + user.getNickname() + "」");
        redirectAttributes.addAttribute("pageNo", ValidationUtil.parsePageNo(pageNo));
        return "redirect:/admin/users";
    }

    private void appendListParams(RedirectAttributes redirectAttributes, String pageNo, String filter) {
        redirectAttributes.addAttribute("pageNo", ValidationUtil.parsePageNo(pageNo));
        String normalizedFilter = ValidationUtil.trim(filter);
        if (Book.STATUS_ON_SALE.equals(normalizedFilter) || Book.STATUS_OFF_SHELF.equals(normalizedFilter)) {
            redirectAttributes.addAttribute("status", normalizedFilter);
        }
    }
}
