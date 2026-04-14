# API接口测试文档

## 启动方式
```bash
mvn quarkus:dev
```
服务地址：http://localhost:8080

---

## 一、借阅管理功能API

### 1. 创建借阅记录
**接口**: `POST /api/borrow`

**请求示例**:
```json
{
    "userId": 1,
    "bookId": 1,
    "borrowDays": 14
}
```

**curl命令**:
```bash
curl -X POST http://localhost:8080/api/borrow \
  -H "Content-Type: application/json" \
  -d '{"userId":1,"bookId":1,"borrowDays":14}'
```

**成功响应** (201 Created):
```json
{
    "success": true,
    "message": "Book borrowed successfully",
    "data": {
        "id": 6,
        "userId": 1,
        "bookId": 1,
        "bookTitle": "Harry Potter and the Philosopher's Stone",
        "bookIsbn": "9780747532743",
        "borrowDate": "2026-04-14T10:30:00",
        "dueDate": "2026-04-28",
        "returnDate": null,
        "status": "BORROWED",
        "fineAmount": 0,
        "finePaid": false,
        "overdueDays": 0
    }
}
```

**错误场景**:
- 图书不存在: 404 "Book not found"
- 库存不足: 400 "Book is not available for borrowing"
- 用户已借阅未归还: 400 "User has already borrowed this book"

---

### 2. 归还图书
**接口**: `PUT /api/borrow/{id}/return`

**curl命令**:
```bash
curl -X PUT http://localhost:8080/api/borrow/1/return
```

**成功响应** (200 OK):

**正常归还**:
```json
{
    "success": true,
    "message": "Book returned successfully",
    "data": {
        "borrowId": 2,
        "returnDate": "2026-04-14T10:35:00",
        "overdueDays": 0,
        "fineAmount": 0,
        "message": "Book returned successfully"
    }
}
```

**逾期归还** (示例ID=1，逾期14天):
```json
{
    "success": true,
    "message": "Book returned with overdue. Fine: 7.00",
    "data": {
        "borrowId": 1,
        "returnDate": "2026-04-14T10:35:00",
        "overdueDays": 14,
        "fineAmount": 7.00,
        "message": "Book returned with overdue. Fine: 7.00"
    }
}
```

**错误场景**:
- 借阅记录不存在: 404 "Borrow record not found"
- 已归还: 400 "Book has already been returned"

---

### 3. 用户借阅历史查询
**接口**: `GET /api/borrow/user/{userId}`

**curl命令**:
```bash
curl http://localhost:8080/api/borrow/user/1
```

**成功响应** (200 OK):
```json
{
    "success": true,
    "message": null,
    "data": [
        {
            "id": 1,
            "userId": 1,
            "bookId": 1,
            "bookTitle": "Harry Potter and the Philosopher's Stone",
            "bookIsbn": "9780747532743",
            "borrowDate": "2026-03-25T10:00:00",
            "dueDate": "2026-04-08",
            "returnDate": null,
            "status": "OVERDUE",
            "fineAmount": 0,
            "finePaid": false,
            "overdueDays": 6
        },
        {
            "id": 2,
            "userId": 1,
            "bookId": 2,
            "bookTitle": "1984",
            "bookIsbn": "9780451524935",
            "borrowDate": "2026-04-09T10:00:00",
            "dueDate": "2026-04-23",
            "returnDate": null,
            "status": "BORROWED",
            "fineAmount": 0,
            "finePaid": false,
            "overdueDays": 0
        }
    ]
}
```

---

### 4. 用户当前借阅查询
**接口**: `GET /api/borrow/user/{userId}/active`

**curl命令**:
```bash
curl http://localhost:8080/api/borrow/user/1/active
```

---

### 5. 查询单条借阅记录
**接口**: `GET /api/borrow/{id}`

**curl命令**:
```bash
curl http://localhost:8080/api/borrow/1
```

---

## 二、统计分析功能API

### 1. 热门图书排行 (TopN)
**接口**: `GET /api/statistics/popular-books?topN=10`

**curl命令**:
```bash
curl "http://localhost:8080/api/statistics/popular-books?topN=5"
```

**成功响应** (200 OK):
```json
{
    "success": true,
    "message": null,
    "data": [
        {
            "bookId": 1,
            "bookTitle": "Harry Potter and the Philosopher's Stone",
            "isbn": "9780747532743",
            "borrowCount": 2,
            "rank": 1
        },
        {
            "bookId": 2,
            "bookTitle": "1984",
            "isbn": "9780451524935",
            "borrowCount": 2,
            "rank": 2
        },
        {
            "bookId": 3,
            "bookTitle": "Refactoring",
            "isbn": "9780201485677",
            "borrowCount": 1,
            "rank": 3
        }
    ]
}
```

---

### 2. 借阅趋势分析 - 按日
**接口**: `GET /api/statistics/borrow-trend/day?days=30`

**curl命令**:
```bash
curl "http://localhost:8080/api/statistics/borrow-trend/day?days=7"
```

**成功响应** (200 OK):
```json
{
    "success": true,
    "message": null,
    "data": [
        {
            "date": "2026-04-08",
            "period": "2026-04-08",
            "borrowCount": 1,
            "returnCount": 0
        },
        {
            "date": "2026-04-09",
            "period": "2026-04-09",
            "borrowCount": 2,
            "returnCount": 0
        },
        {
            "date": "2026-04-10",
            "period": "2026-04-10",
            "borrowCount": 0,
            "returnCount": 0
        }
    ]
}
```

---

### 3. 借阅趋势分析 - 按月
**接口**: `GET /api/statistics/borrow-trend/month?months=12`

**curl命令**:
```bash
curl "http://localhost:8080/api/statistics/borrow-trend/month?months=3"
```

**成功响应** (200 OK):
```json
{
    "success": true,
    "message": null,
    "data": [
        {
            "date": "2026-02-01",
            "period": "2026-02",
            "borrowCount": 2,
            "returnCount": 0
        },
        {
            "date": "2026-03-01",
            "period": "2026-03",
            "borrowCount": 2,
            "returnCount": 0
        },
        {
            "date": "2026-04-01",
            "period": "2026-04",
            "borrowCount": 1,
            "returnCount": 0
        }
    ]
}
```

---

### 4. 分类占比分析
**接口**: `GET /api/statistics/category-ratio`

**curl命令**:
```bash
curl http://localhost:8080/api/statistics/category-ratio
```

**成功响应** (200 OK):
```json
{
    "success": true,
    "message": null,
    "data": [
        {
            "categoryId": 1,
            "categoryName": "Fiction",
            "borrowCount": 4,
            "ratio": 80.00
        },
        {
            "categoryId": 4,
            "categoryName": "History",
            "borrowCount": 1,
            "ratio": 20.00
        }
    ]
}
```

---

## 三、测试流程建议

1. **基础测试**:
   - GET /api/borrow/user/1 查看初始化数据
   - POST /api/borrow 借阅一本图书(userId=3, bookId=3)
   - GET /api/borrow/user/3 验证借阅记录
   - PUT /api/borrow/6/return 归还图书
   - 验证库存是否恢复

2. **逾期测试**:
   - PUT /api/borrow/1/return 归还逾期图书
   - 验证罚金计算(14天 × 0.5 = 7.00)

3. **统计测试**:
   - GET /api/statistics/popular-books 查看排名
   - GET /api/statistics/borrow-trend/day 查看日趋势
   - GET /api/statistics/category-ratio 查看分类占比
