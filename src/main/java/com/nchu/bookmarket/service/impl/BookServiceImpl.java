package com.nchu.bookmarket.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.nchu.bookmarket.entity.Book;
import com.nchu.bookmarket.exception.BusinessException;
import com.nchu.bookmarket.exception.ForbiddenException;
import com.nchu.bookmarket.exception.NotFoundException;
import com.nchu.bookmarket.mapper.BookMapper;
import com.nchu.bookmarket.service.BookService;
import com.nchu.bookmarket.service.CategoryService;
import com.nchu.bookmarket.service.FileStorageService;
import com.nchu.bookmarket.util.ValidationUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class BookServiceImpl implements BookService {

    private static final int PAGE_SIZE = 8;
    private static final BigDecimal MAX_PRICE = new BigDecimal("9999.99");
    private static final String NOT_FOUND_MESSAGE = "二手书不存在或已下架";

    private final BookMapper bookMapper;
    private final CategoryService categoryService;
    private final FileStorageService fileStorageService;

    public BookServiceImpl(BookMapper bookMapper, CategoryService categoryService,
                           FileStorageService fileStorageService) {
        this.bookMapper = bookMapper;
        this.categoryService = categoryService;
        this.fileStorageService = fileStorageService;
    }

    @Override
    public PageInfo<Book> listOnSale(String keyword, Integer categoryId, int pageNo) {
        String kw = ValidationUtil.trimToNull(keyword);
        // 非正数的分类参数视为未筛选，避免无意义的查询
        Integer category = categoryId != null && categoryId > 0 ? categoryId : null;
        PageHelper.startPage(Math.max(pageNo, 1), PAGE_SIZE);
        List<Book> books = bookMapper.listOnSale(kw, category);
        return new PageInfo<>(books);
    }

    @Override
    public int countOnSale() {
        return bookMapper.countOnSale();
    }

    @Override
    public PageInfo<Book> listMyBooks(Long sellerId, int pageNo) {
        if (sellerId == null) {
            throw new ForbiddenException("请先登录");
        }
        PageHelper.startPage(Math.max(pageNo, 1), PAGE_SIZE);
        List<Book> books = bookMapper.listBySeller(sellerId);
        return new PageInfo<>(books);
    }

    @Override
    public PageInfo<Book> listAdminBooks(String status, int pageNo) {
        String filter = null;
        if (Book.STATUS_ON_SALE.equals(status) || Book.STATUS_OFF_SHELF.equals(status)) {
            filter = status;
        }
        PageHelper.startPage(Math.max(pageNo, 1), PAGE_SIZE);
        List<Book> books = bookMapper.listAdmin(filter);
        return new PageInfo<>(books);
    }

    @Override
    public Book getVisibleBook(Long id) {
        Book book = id == null ? null : bookMapper.findById(id);
        if (book == null) {
            throw new NotFoundException(NOT_FOUND_MESSAGE);
        }
        return book;
    }

    @Override
    public Book getOwnedBook(Long id, Long sellerId) {
        Book book = getVisibleBook(id);
        if (sellerId == null || !sellerId.equals(book.getSellerId())) {
            throw new ForbiddenException("无权操作他人的二手书");
        }
        return book;
    }

    @Override
    @Transactional
    public Book publish(Book book, MultipartFile cover) {
        normalizeAndValidate(book);
        if (cover == null || cover.isEmpty()) {
            throw new BusinessException("请选择封面图片");
        }
        book.setStatus(Book.STATUS_ON_SALE);
        String newFilename = fileStorageService.saveCover(cover);
        book.setCoverPath(newFilename);
        try {
            int rows = bookMapper.insert(book);
            if (rows != 1 || book.getId() == null) {
                throw new BusinessException("发布失败，请稍后重试");
            }
        } catch (RuntimeException ex) {
            // 数据库写入失败时清理刚保存的新文件，避免留下无主文件
            fileStorageService.deleteQuietly(newFilename);
            throw ex;
        }
        return bookMapper.findById(book.getId());
    }

    @Override
    @Transactional
    public Book update(Book book, Long sellerId, MultipartFile newCover) {
        if (book == null) {
            throw new BusinessException("请求参数不正确");
        }
        Book existing = getOwnedBook(book.getId(), sellerId);
        normalizeAndValidate(book);
        book.setSellerId(sellerId);

        String newFilename = null;
        if (newCover != null && !newCover.isEmpty()) {
            newFilename = fileStorageService.saveCover(newCover);
            book.setCoverPath(newFilename);
        } else {
            // 未重新上传时保留原有封面
            book.setCoverPath(existing.getCoverPath());
        }
        try {
            int rows = bookMapper.updateByOwner(book);
            if (rows != 1) {
                throw new NotFoundException(NOT_FOUND_MESSAGE);
            }
        } catch (RuntimeException ex) {
            if (newFilename != null) {
                fileStorageService.deleteQuietly(newFilename);
            }
            throw ex;
        }
        return bookMapper.findById(book.getId());
    }

    @Override
    @Transactional
    public void deleteOwn(Long id, Long sellerId) {
        getOwnedBook(id, sellerId);
        int rows = bookMapper.logicDeleteByOwner(id, sellerId);
        if (rows != 1) {
            throw new NotFoundException(NOT_FOUND_MESSAGE);
        }
    }

    @Override
    @Transactional
    public Book changeStatusByAdmin(Long id, String targetStatus) {
        if (!Book.STATUS_ON_SALE.equals(targetStatus) && !Book.STATUS_OFF_SHELF.equals(targetStatus)) {
            throw new BusinessException("不支持的二手书状态操作");
        }
        Book book = getVisibleBook(id);
        if (targetStatus.equals(book.getStatus())) {
            return book;
        }
        int rows = bookMapper.updateStatusByAdmin(id, targetStatus);
        if (rows != 1) {
            throw new NotFoundException(NOT_FOUND_MESSAGE);
        }
        return bookMapper.findById(id);
    }

    @Override
    @Transactional
    public Book deleteByAdmin(Long id) {
        Book book = getVisibleBook(id);
        int rows = bookMapper.logicDeleteByAdmin(id);
        if (rows != 1) {
            throw new NotFoundException(NOT_FOUND_MESSAGE);
        }
        return book;
    }

    /**
     * 服务层再次校验，保证任何调用方都不能绕过 Controller 写入非法数据。
     */
    private void normalizeAndValidate(Book book) {
        if (book == null) {
            throw new BusinessException("请求参数不正确");
        }
        String title = ValidationUtil.trim(book.getTitle());
        int titleLength = ValidationUtil.charCount(title);
        if (titleLength < 2 || titleLength > 60) {
            throw new BusinessException("书名长度必须为 2～60 个字符");
        }
        if (categoryService.getEnabledById(book.getCategoryId()) == null) {
            throw new BusinessException("请选择有效的分类");
        }
        BigDecimal price = book.getPrice();
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0 || price.compareTo(MAX_PRICE) > 0) {
            throw new BusinessException("价格必须大于 0 且不超过 9999.99");
        }
        if (price.stripTrailingZeros().scale() > 2) {
            throw new BusinessException("价格最多保留两位小数");
        }
        String condition = ValidationUtil.trim(book.getConditionLevel());
        if (!Book.CONDITION_LEVELS.contains(condition)) {
            throw new BusinessException("请选择有效的品相");
        }
        String description = ValidationUtil.trim(book.getDescription());
        int descriptionLength = ValidationUtil.charCount(description);
        if (descriptionLength < 1 || descriptionLength > 1000) {
            throw new BusinessException("描述长度必须为 1～1000 个字符");
        }

        book.setTitle(title);
        book.setPrice(price.setScale(2, RoundingMode.UNNECESSARY));
        book.setConditionLevel(condition);
        book.setDescription(description);
    }
}
