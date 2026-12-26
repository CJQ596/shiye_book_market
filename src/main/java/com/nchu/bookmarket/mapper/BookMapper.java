package com.nchu.bookmarket.mapper;

import com.nchu.bookmarket.entity.Book;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface BookMapper {
    List<Book> listOnSale(@Param("keyword") String keyword, @Param("categoryId") Integer categoryId);

    List<Book> listBySeller(@Param("sellerId") Long sellerId);

    List<Book> listAdmin(@Param("status") String status);

    /** 按 id 查询未逻辑删除的二手书。 */
    Book findById(@Param("id") Long id);

    int insert(Book book);

    int updateByOwner(Book book);

    int logicDeleteByOwner(@Param("id") Long id, @Param("sellerId") Long sellerId);

    int updateStatusByAdmin(@Param("id") Long id, @Param("status") String status);

    int logicDeleteByAdmin(@Param("id") Long id);

    int countOnSale();
}
