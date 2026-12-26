package com.nchu.bookmarket.service.impl;

import com.nchu.bookmarket.entity.Message;
import com.nchu.bookmarket.exception.BusinessException;
import com.nchu.bookmarket.mapper.MessageMapper;
import com.nchu.bookmarket.service.MessageService;
import com.nchu.bookmarket.util.ValidationUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MessageServiceImpl implements MessageService {

    private final MessageMapper messageMapper;

    public MessageServiceImpl(MessageMapper messageMapper) {
        this.messageMapper = messageMapper;
    }

    @Override
    public List<Message> listByBookId(Long bookId) {
        return messageMapper.listByBookId(bookId);
    }

    @Override
    @Transactional
    public Message add(Long bookId, Long userId, String content) {
        String text = ValidationUtil.trim(content);
        int length = ValidationUtil.charCount(text);
        if (length < 1 || length > 300) {
            throw new BusinessException("留言内容长度必须为 1～300 个字符");
        }
        Message message = new Message();
        message.setBookId(bookId);
        message.setUserId(userId);
        message.setContent(text);
        int rows = messageMapper.insert(message);
        if (rows != 1 || message.getId() == null) {
            throw new BusinessException("留言发布失败，请稍后重试");
        }
        return message;
    }
}
