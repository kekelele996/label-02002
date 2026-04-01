# 项目设计文档

## 系统架构

```mermaid
flowchart TD
    subgraph Frontend["前端 Vue 3"]
        A[Views 页面] --> B[Pinia Stores]
        A --> C[Components 组件]
        B --> D[API 封装层]
    end
    
    subgraph Backend["后端 Java Servlet"]
        E[Filters 过滤器] --> F[Servlets 控制层]
        F --> G[Services 业务层]
        G --> H[Entities 实体层]
        G --> I[内存存储]
    end
    
    D -->|HTTP/JSON| E
```

## 请求处理流程

```mermaid
sequenceDiagram
    participant C as 前端
    participant EF as CharacterEncodingFilter
    participant AF as AuthenticationFilter
    participant S as Servlet
    participant SV as Service
    participant M as 内存存储

    C->>EF: HTTP 请求
    EF->>EF: 设置 UTF-8 编码
    EF->>AF: 传递请求
    AF->>AF: 检查 Session
    alt 未登录且非白名单
        AF-->>C: 401 未授权
    else 已登录或白名单
        AF->>S: 传递请求
        S->>SV: 调用业务方法
        SV->>M: 数据操作
        M-->>SV: 返回结果
        SV-->>S: 返回结果
        S-->>C: JSON 响应
    end
```

## 接口清单

### LoginServlet

| 方法 | 路径 | 描述 | 请求体 | 响应 |
|------|------|------|--------|------|
| POST | /api/login | 用户登录 | `{username, password}` | `{code, message, data: {username}}` |
| POST | /api/logout | 用户登出 | - | `{code, message}` |
| GET | /api/login | 获取登录状态 | - | `{code, message, data: {isLoggedIn, username}}` |

### RecordServlet

| 方法 | 路径 | 描述 | 参数 | 响应 |
|------|------|------|------|------|
| GET | /api/records | 查询记录 | type, startDate, endDate | `{code, message, data: [Record]}` |
| POST | /api/records | 新增记录 | `{amount, type, category, remark, voucherFile}` | `{code, message, data: Record}` |
| DELETE | /api/records | 删除记录 | id | `{code, message}` |

### FileServlet

| 方法 | 路径 | 描述 | 参数 | 响应 |
|------|------|------|------|------|
| POST | /api/files | 上传文件 | multipart/form-data | `{code, message, data: {filename}}` |
| GET | /api/files | 下载文件 | name | 文件二进制流 |

### StatisticsServlet

| 方法 | 路径 | 描述 | 参数 | 响应 |
|------|------|------|------|------|
| GET | /api/statistics/category | 分类统计 | type, year, month | `{code, message, data: {labels, values}}` |
| GET | /api/statistics/trend | 趋势统计 | startDate, endDate | `{code, message, data: {months, income, expense}}` |

## 数据模型

### Record (收支记录)

```java
{
    id: String,           // UUID
    amount: BigDecimal,   // 金额
    type: String,         // "income" | "expense"
    category: String,     // 分类
    remark: String,       // 备注
    voucherFile: String,  // 凭证文件名
    createTime: LocalDateTime // 创建时间
}
```

### Category (分类枚举)

- 餐饮 (FOOD)
- 交通 (TRANSPORT)
- 工资 (SALARY)
- 购物 (SHOPPING)
- 娱乐 (ENTERTAINMENT)
- 医疗 (MEDICAL)
- 教育 (EDUCATION)
- 其他 (OTHER)

## UI/UX 规范

### 颜色

| 用途 | 颜色值 |
|------|--------|
| 主色调 | #409eff |
| 收入色 | #67c23a |
| 支出色 | #f56c6c |
| 背景色 | #f5f7fa |
| 文字主色 | #303133 |
| 文字次色 | #909399 |

### 间距

- xs: 4px
- sm: 8px
- md: 16px
- lg: 24px
- xl: 32px

### 圆角

- 卡片: 8px
- 按钮: 4px

### 阴影

- 卡片: `0 2px 12px 0 rgba(0, 0, 0, 0.1)`
- 轻阴影: `0 2px 4px 0 rgba(0, 0, 0, 0.05)`

## 错误处理

| HTTP 状态码 | 含义 | 响应格式 |
|------------|------|---------|
| 200 | 成功 | `{code: 200, message: "success", data: ...}` |
| 400 | 参数错误 | `{code: 400, message: "错误信息"}` |
| 401 | 未登录 | `{code: 401, message: "未登录"}` |
| 404 | 资源不存在 | `{code: 404, message: "资源不存在"}` |
| 500 | 服务器错误 | `{code: 500, message: "服务器内部错误"}` |
