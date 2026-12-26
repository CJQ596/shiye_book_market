package com.nchu.bookmarket.mapper;

import com.nchu.bookmarket.entity.Message;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface MessageMapper {
    List<Message> listByBookId(@Param("bookId") Long bookId);

    int insert(Message message);
}
