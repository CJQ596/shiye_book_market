package com.nchu.bookmarket.controller;

import com.github.pagehelper.PageInfo;
import com.nchu.bookmarket.dto.BookForm;
import com.nchu.bookmarket.entity.Book;
import com.nchu.bookmarket.entity.LoginUser;
import com.nchu.bookmarket.exception.BusinessException;
import com.nchu.bookmarket.service.BookService;
import com.nchu.bookmarket.service.CategoryService;
import com.nchu.bookmarket.service.MessageService;
import com.nchu.bookmarket.util.SessionConstants;
import com.nchu.bookmarket.util.ValidationUtil;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;

/**
 * 首页浏览、搜索、详情、发布、编辑、删除与我的发布。
 */
@Controller
public class BookController {

    private final BookService bookService;
    private final CategoryService categoryService;
    private final MessageService messageService;

    public BookController(BookService bookService, CategoryService categoryService, MessageService messageService) {
        this.bookService = bookService;
        this.categoryService = categoryService;
        this.messageService = messageService;
    }

    @GetMapping("/")
    public String root() {
        return "redirect:/books";
    }

    @GetMapping("/books")
    public String list(@RequestParam(value = "keyword", required = false) String keyword,
                       @RequestParam(value = "categoryId", required = false) String categoryId,
                       @RequestParam(value = "pageNo", required = false) String pageNo,
                       Model model) {
        String normalizedKeyword = ValidationUtil.trimToNull(keyword);
        Integer normalizedCategoryId = ValidationUtil.parsePositiveInt(categoryId);
        int page = ValidationUtil.parsePageNo(pageNo);

        PageInfo<Book> pageInfo = bookService.listOnSale(normalizedKeyword, normalizedCategoryId, page);
        model.addAttribute("pageInfo", pageInfo);
        model.addAttribute("categories", categoryService.listEnabled());
        model.addAttribute("keyword", normalizedKeyword == null ? "" : normalizedKeyword);
        model.addAttribute("categoryId", normalizedCategoryId);
        model.addAttribute("onSaleCount", bookService.countOnSale());
        return "index";
    }

    @GetMapping("/books/detail")
    public String detail(@RequestParam(value = "id", required = false) String id, Model model) {
        Long bookId = ValidationUtil.parseId(id);
        Book book = bookService.getVisibleBook(bookId);
        model.addAttribute("book", book);
        model.addAttribute("messages", messageService.listByBookId(bookId));
        return "book_detail";
    }

    @GetMapping("/books/publish")
    public String publishPage(Model model) {
        if (!model.containsAttribute("form")) {
            BookForm form = new BookForm();
            form.setConditionLevel("九成新");
            prepareFormModel(model, form, "publish", null, null);
        }
        return "book_form";
    }

    @PostMapping("/books/publish")
    public String publish(@RequestParam(value = "title", required = false) String title,
                          @RequestParam(value = "categoryId", required = false) String categoryId,
                          @RequestParam(value = "price", required = false) String price,
                          @RequestParam(value = "conditionLevel", required = false) String conditionLevel,
                          @RequestParam(value = "description", required = false) String description,
                          @RequestParam(value = "cover", required = false) MultipartFile cover,
                          HttpServletRequest request,
                          Model model,
                          RedirectAttributes redirectAttributes) {
        LoginUser loginUser = SessionConstants.currentUser(request.getSession(false));
        if (loginUser == null) {
            return "redirect:/login";
        }
        BookForm form = buildForm(title, categoryId, price, conditionLevel, description);
        try {
            Book book = toBook(null, form);
            book.setSellerId(loginUser.getId());
            Book created = bookService.publish(book, cover);
            redirectAttributes.addFlashAttribute("successMessage", "发布成功，你的二手书已上架");
            return "redirect:/books/detail?id=" + created.getId();
        } catch (BusinessException ex) {
            prepareFormModel(model, form, "publish", null, null);
            model.addAttribute("formError", ex.getMessage());
            return "book_form";
        }
    }

    @GetMapping("/books/edit")
    public String editPage(@RequestParam(value = "id", required = false) String id,
                           HttpServletRequest request,
                           Model model) {
        LoginUser loginUser = SessionConstants.currentUser(request.getSession(false));
        if (loginUser == null) {
            return "redirect:/login";
        }
        Long bookId = ValidationUtil.parseId(id);
        // 非本人篡改 id 在这里被拒绝（403），不存在/已删除返回统一提示页
        Book existing = bookService.getOwnedBook(bookId, loginUser.getId());
        BookForm form = new BookForm();
        form.setTitle(existing.getTitle());
        form.setCategoryId(existing.getCategoryId() == null ? "" : String.valueOf(existing.getCategoryId()));
        form.setPrice(existing.getPrice() == null ? "" : existing.getPrice().toPlainString());
        form.setConditionLevel(existing.getConditionLevel());
        form.setDescription(existing.getDescription());
        prepareFormModel(model, form, "edit", existing.getId(), existing.getCoverPath());
        return "book_form";
    }

    @PostMapping("/books/edit")
    public String edit(@RequestParam(value = "id", required = false) String id,
                       @RequestParam(value = "title", required = false) String title,
                       @RequestParam(value = "categoryId", required = false) String categoryId,
                       @RequestParam(value = "price", required = false) String price,
                       @RequestParam(value = "conditionLevel", required = false) String conditionLevel,
                       @RequestParam(value = "description", required = false) String description,
                       @RequestParam(value = "cover", required = false) MultipartFile cover,
                       HttpServletRequest request,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        LoginUser loginUser = SessionConstants.currentUser(request.getSession(false));
        if (loginUser == null) {
            return "redirect:/login";
        }
        Long bookId = ValidationUtil.parseId(id);
        // 先做资源归属校验，再解析/保存表单，避免越权用户探测或修改他人数据
        Book existing = bookService.getOwnedBook(bookId, loginUser.getId());
        BookForm form = buildForm(title, categoryId, price, conditionLevel, description);
        try {
            Book book = toBook(bookId, form);
            book.setId(bookId);
            Book updated = bookService.update(book, loginUser.getId(), cover);
            redirectAttributes.addFlashAttribute("successMessage", "二手书信息已更新");
            return "redirect:/books/detail?id=" + updated.getId();
        } catch (BusinessException ex) {
            prepareFormModel(model, form, "edit", existing.getId(), existing.getCoverPath());
            model.addAttribute("formError", ex.getMessage());
            return "book_form";
        }
    }

    @PostMapping("/books/delete")
    public String delete(@RequestParam(value = "id", required = false) String id,
                         HttpServletRequest request,
                         RedirectAttributes redirectAttributes) {
        LoginUser loginUser = SessionConstants.currentUser(request.getSession(false));
        if (loginUser == null) {
            return "redirect:/login";
        }
        Long bookId = ValidationUtil.parseId(id);
        bookService.deleteOwn(bookId, loginUser.getId());
        redirectAttributes.addFlashAttribute("successMessage", "二手书已删除");
        return "redirect:/my/books";
    }

    @GetMapping("/my/books")
    public String myBooks(@RequestParam(value = "pageNo", required = false) String pageNo,
                          HttpServletRequest request,
                          Model model) {
        LoginUser loginUser = SessionConstants.currentUser(request.getSession(false));
        if (loginUser == null) {
            return "redirect:/login";
        }
        PageInfo<Book> pageInfo = bookService.listMyBooks(loginUser.getId(), ValidationUtil.parsePageNo(pageNo));
        model.addAttribute("pageInfo", pageInfo);
        return "my_books";
    }

    private void prepareFormModel(Model model, BookForm form, String mode, Long bookId, String existingCover) {
        model.addAttribute("form", form);
        model.addAttribute("mode", mode);
        model.addAttribute("bookId", bookId);
        model.addAttribute("existingCover", existingCover);
        model.addAttribute("categories", categoryService.listEnabled());
        model.addAttribute("conditions", Book.CONDITION_LEVELS);
    }

    private BookForm buildForm(String title, String categoryId, String price, String conditionLevel, String description) {
        BookForm form = new BookForm();
        form.setTitle(title == null ? "" : title);
        form.setCategoryId(categoryId == null ? "" : categoryId);
        form.setPrice(price == null ? "" : price);
        form.setConditionLevel(conditionLevel == null ? "" : conditionLevel);
        form.setDescription(description == null ? "" : description);
        return form;
    }

    /**
     * 把表单字符串转换为 Book 并给出明确中文校验信息；Service 层还会再次校验。
     */
    private Book toBook(Long id, BookForm form) {
        String title = ValidationUtil.trim(form.getTitle());
        int titleLength = ValidationUtil.charCount(title);
        if (titleLength < 2 || titleLength > 60) {
            throw new BusinessException("书名长度必须为 2～60 个字符");
        }
        Integer selectedCategory = ValidationUtil.parsePositiveInt(form.getCategoryId());
        if (selectedCategory == null || categoryService.getEnabledById(selectedCategory) == null) {
            throw new BusinessException("请选择有效的分类");
        }
        if (!ValidationUtil.isValidPrice(form.getPrice())) {
            throw new BusinessException("价格必须大于 0 且不超过 9999.99，且最多保留两位小数");
        }
        BigDecimal price = ValidationUtil.toPrice(form.getPrice());
        String condition = ValidationUtil.trim(form.getConditionLevel());
        if (!Book.CONDITION_LEVELS.contains(condition)) {
            throw new BusinessException("请选择有效的品相");
        }
        String description = ValidationUtil.trim(form.getDescription());
        int descriptionLength = ValidationUtil.charCount(description);
        if (descriptionLength < 1 || descriptionLength > 1000) {
            throw new BusinessException("描述长度必须为 1～1000 个字符");
        }

        Book book = new Book();
        book.setId(id);
        book.setTitle(title);
        book.setCategoryId(selectedCategory);
        book.setPrice(price);
        book.setConditionLevel(condition);
        book.setDescription(description);
        return book;
    }
}
