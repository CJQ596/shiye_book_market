package com.nchu.bookmarket.service;

import com.nchu.bookmarket.entity.Message;

import java.util.List;

public interface MessageService {
    List<Message> listByBookId(Long bookId);

    Message add(Long bookId, Long userId, String content);
}
