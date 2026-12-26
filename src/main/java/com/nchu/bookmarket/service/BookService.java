package com.nchu.bookmarket.service;

import com.github.pagehelper.PageInfo;
import com.nchu.bookmarket.entity.Book;
import org.springframework.web.multipart.MultipartFile;

public interface BookService {
    PageInfo<Book> listOnSale(String keyword, Integer categoryId, int pageNo);

    int countOnSale();

    PageInfo<Book> listMyBooks(Long sellerId, int pageNo);

    PageInfo<Book> listAdminBooks(String status, int pageNo);

    /** 详情：不存在或已逻辑删除时抛出 NotFoundException。 */
    Book getVisibleBook(Long id);

    /** 编辑/删除前校验：书存在、未删除且属于当前登录用户。 */
    Book getOwnedBook(Long id, Long sellerId);

    Book publish(Book book, MultipartFile cover);

    Book update(Book book, Long sellerId, MultipartFile newCover);

    void deleteOwn(Long id, Long sellerId);

    Book changeStatusByAdmin(Long id, String targetStatus);

    Book deleteByAdmin(Long id);
}
