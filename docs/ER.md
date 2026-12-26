# 数据库设计 · ER 图

渲染图片：[docs/er-diagram.png](er-diagram.png)（同目录的 `er-diagram.html` 为可再次截图的源文件）。

```mermaid
erDiagram
    USER ||--o{ BOOK : "发布 (seller_id)"
    USER ||--o{ MESSAGE : "发表 (user_id)"
    CATEGORY ||--o{ BOOK : "归类 (category_id)"
    BOOK ||--o{ MESSAGE : "拥有 (book_id)"

    USER {
        bigint id PK "自增"
        varchar username UK "NOT NULL, 4-20位"
        varchar password "NOT NULL, BCrypt 60字符"
        varchar nickname "NOT NULL"
        varchar phone "NULL, 11位手机号"
        varchar role "USER / ADMIN"
        tinyint status "1正常 / 0禁用"
        datetime create_time "默认当前时间"
    }
    CATEGORY {
        int id PK "自增"
        varchar name UK "NOT NULL"
        tinyint enabled "1启用 / 0停用，需求补充字段"
    }
    BOOK {
        bigint id PK "自增"
        varchar title "NOT NULL"
        int category_id FK "→ category.id"
        bigint seller_id FK "→ user.id"
        decimal price "DECIMAL(10,2), >0"
        varchar condition_level "五种品相"
        text description "NOT NULL"
        varchar cover_path "UUID相对文件名"
        varchar status "ON_SALE / OFF_SHELF / DELETED"
        datetime create_time "默认当前时间"
    }
    MESSAGE {
        bigint id PK "自增"
        bigint book_id FK "→ book.id"
        bigint user_id FK "→ user.id"
        varchar content "业务校验 1-300 字符"
        datetime create_time "默认当前时间"
    }
```

## 关系说明

| 关系 | 基数 | 外键 | 业务含义 |
|---|---|---|---|
| `user` → `book` | 1 : N | `book.seller_id` → `user.id` | 一个用户发布多本二手书 |
| `category` → `book` | 1 : N | `book.category_id` → `category.id` | 一个分类下有多本二手书 |
| `book` → `message` | 1 : N | `message.book_id` → `book.id` | 一本二手书有多条留言 |
| `user` → `message` | 1 : N | `message.user_id` → `user.id` | 一个用户发表多条留言 |

## 索引与约束

- `user`：主键 `id`；唯一索引 `uk_user_username(username)`；`role`、`status` 取值检查。
- `category`：主键 `id`；唯一索引 `uk_category_name(name)`。
- `book`：主键 `id`；`idx_book_category(category_id)`、`idx_book_seller(seller_id)`、`idx_book_status_time(status, create_time)`；`price > 0` 与状态、品相检查；两个外键 `ON UPDATE CASCADE ON DELETE RESTRICT`。
- `message`：主键 `id`；`idx_message_book_time(book_id, create_time)`、`idx_message_user(user_id)`；两个外键 `ON UPDATE CASCADE ON DELETE RESTRICT`。
- 所有表：`InnoDB`、`utf8mb4`、`utf8mb4_general_ci`、时间列 `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP`。
- `category.enabled` 是在需求文档表结构上的补充字段，用于落实 FR-07“发布时分类必须存在且启用”；初始 5 个分类均为启用状态。
