package com.nchu.bookmarket.entity;

import java.io.Serializable;
import java.util.Date;

/**
 * 留言 JavaBean，对应 message 表；userNickname 来自关联 user 表的展示字段。
 */
public class Message implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long bookId;
    private Long userId;
    private String content;
    private Date createTime;
    private String userNickname;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getUserNickname() {
        return userNickname;
    }

    public void setUserNickname(String userNickname) {
        this.userNickname = userNickname;
    }
}
