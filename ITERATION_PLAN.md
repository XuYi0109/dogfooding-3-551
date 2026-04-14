# 图书管理系统 - 迭代计划

## 项目概述
**项目名称**: Library Management System
**技术栈**: Quarkus + Java 17 + H2 + Panache ORM
**当前版本**: v1.0.0 (基础CRUD版本)

---

## 当前已实现功能 (v1.0.0)

### 已完成接口
| 模块 | 接口 | 方法 | 说明 |
|------|------|------|------|
| 图书 | `/api/books` | GET | 查询所有图书 |
| 图书 | `/api/books/{id}` | GET | 根据ID查询图书 |
| 图书 | `/api/books/search` | GET | 根据书名搜索 |
| 图书 | `/api/books` | POST | 新增图书 |
| 图书 | `/api/books/{id}` | PUT | 更新图书 |
| 图书 | `/api/books/{id}` | DELETE | 删除图书 |
| 作者 | `/api/authors` | GET/POST/PUT/DELETE | 作者CRUD |
| 分类 | `/api/categories` | GET/POST/PUT/DELETE | 分类CRUD |

---

## 迭代计划

### 迭代 1: 借阅管理功能 (v1.1.0)
**预计周期**: 1周
**核心价值**: 实现图书借阅核心业务流程

#### 新增接口
1. **创建借阅记录**
   - 接口: `POST /api/borrow`
   - 功能: 用户借阅图书，扣减库存
   - 输入: 用户ID、图书ID、借阅天数
   - 输出: 借阅记录详情

2. **归还图书**
   - 接口: `PUT /api/borrow/{id}/return`
   - 功能: 归还图书，恢复库存，计算逾期费用
   - 输入: 实际归还日期
   - 输出: 更新后的借阅记录

3. **查询借阅历史**
   - 接口: `GET /api/borrow/user/{userId}`
   - 功能: 查询用户的所有借阅记录
   - 输入: 用户ID，状态筛选
   - 输出: 借阅记录列表

---

### 迭代 2: 会员管理功能 (v1.2.0)
**预计周期**: 1周
**核心价值**: 完善用户体系，支持会员等级

#### 新增接口
1. **会员注册**
   - 接口: `POST /api/members`
   - 功能: 新会员注册
   - 输入: 会员信息（姓名、手机、邮箱）
   - 输出: 会员详情

2. **会员积分查询/兑换**
   - 接口: `GET /api/members/{id}/points`
   - 接口: `POST /api/members/{id}/points/exchange`
   - 功能: 查询积分，积分兑换权益

3. **会员等级变更**
   - 接口: `PUT /api/members/{id}/level`
   - 功能: 根据积分自动/手动升级会员等级

---

### 迭代 3: 统计分析功能 (v1.3.0)
**预计周期**: 1周
**核心价值**: 数据可视化，运营决策支持

#### 新增接口
1. **热门图书排行**
   - 接口: `GET /api/statistics/books/popular`
   - 功能: 统计借阅次数最多的TopN图书
   - 输入: 时间范围、数量
   - 输出: 图书排行列表

2. **借阅趋势统计**
   - 接口: `GET /api/statistics/borrow/trend`
   - 功能: 按月/周统计借阅数量趋势
   - 输入: 开始日期、结束日期
   - 输出: 时间序列统计数据

3. **分类占比分析**
   - 接口: `GET /api/statistics/categories/distribution`
   - 功能: 各分类图书借阅占比
   - 输出: 分类分布数据

---

## 技术架构说明

### 目录结构
```
src/main/java/com/library/
├── entity/          # 领域模型
│   ├── Book.java
│   ├── Author.java
│   └── Category.java
├── dto/             # 数据传输对象
│   ├── BookDTO.java
│   ├── ApiResponse.java
│   └── ...
├── repository/      # 数据访问层
│   ├── BookRepository.java
│   └── ...
├── service/         # 业务逻辑层
│   ├── BookService.java
│   └── ...
├── resource/        # REST API层
│   ├── BookResource.java
│   └── ...
├── mapper/          # 对象映射
│   ├── BookMapper.java
│   └── ...
└── exception/       # 异常处理
    ├── GlobalExceptionHandler.java
    └── ...
```

### 技术亮点
1. **分层架构**: 严格遵循 DTO → Resource → Service → Repository 分层
2. **统一响应**: ApiResponse 封装所有接口返回
3. **全局异常**: 统一异常处理，业务异常与系统异常分离
4. **参数校验**: JSR-380 Validation 自动校验入参
5. **数据库迁移**: Flyway 管理数据库版本
6. **Panache ORM**: 简化的数据访问层

---

## 运行方式

```bash
# 开发模式启动
./mvnw quarkus:dev

# 访问接口
http://localhost:8080/api/books

# H2控制台
http://localhost:8080/h2-console
```
