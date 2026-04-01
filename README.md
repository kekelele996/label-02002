# 个人收支管理系统

一个基于 Java Servlet + Vue 3 的简易个人收支管理系统，支持收支记录管理、凭证图片上传和数据可视化。


## How to run

使用 Docker Compose 一键启动所有服务：

```bash
# 构建并启动所有服务
docker-compose up -d --build

# 查看服务运行状态
docker-compose ps

# 查看服务日志
docker-compose logs -f

# 停止所有服务
docker-compose down

# 停止并删除数据卷（会清除数据库数据）
docker-compose down -v



## Services

| 服务名称 | 描述 | 端口映射 | 访问地址 |
|---------|------|---------|---------|
| **frontend** | 前端项目入口 | 8081:80 | http://localhost:8081 |
| **backend** | 后端API服务 | 8080:8080 | http://localhost:8080/api |


##  题目内容
题目一：简易个人收支管理系统（综合核心技术，难度中等） 
核心要求 
1.技术覆盖：Servlet（CRUD 接口）+ Vue3（前端页面）+ 会话技术（用户登录态维持）+ 文件上传（收支凭证上传）+ 过滤器（登录校验、中文乱码处理）+ MVC 分层（实体类 / Service/Servlet 分离）+ ECharts（收支数据可视化）； 
2.功能模块： 
登录模块：用户名密码登录，通过 Session 维持登录态，过滤器拦截未登录访问； 
收支记录管理：新增（金额、类型、备注、凭证图片上传）、查询（按时间 / 类型筛选）、删除收支记录，文件下载可导出凭证图片； 
数据可视化：ECharts 渲染月度收支饼图（分类占比）、折线图（收支趋势），基于前端筛选条件动态刷新； 
3.简化要求：数据存储用内存集合（无需数据库），仅实现单用户功能，重点考察 MVC 分层和技术整合能力。


## 技术栈

### 后端
- Java 17 + Servlet 6.0
- MVC 分层架构 (Entity/Service/Servlet)
- 内存存储 (ConcurrentHashMap)
- HttpSession 会话管理
- Gson JSON 处理
- SLF4J 日志

### 前端
- Vue 3 + Vite
- Element Plus UI 组件库
- ECharts 数据可视化
- Pinia 状态管理
- Axios HTTP 客户端
- SCSS 样式

## 功能特性

- ✅ 用户登录/登出 (Session 维持登录态)
- ✅ 收支记录 CRUD (新增、查询、删除)
- ✅ 凭证图片上传/下载
- ✅ 按时间/类型筛选记录
- ✅ 分类统计饼图
- ✅ 收支趋势折线图
- ✅ 响应式布局

## 项目结构

```
expense-tracker/
├── backend/                    # Java Servlet 后端
│   ├── src/main/java/com/expense/
│   │   ├── entity/            # 实体类
│   │   ├── service/           # 业务逻辑层
│   │   ├── servlet/           # 控制层
│   │   ├── filter/            # 过滤器
│   │   └── util/              # 工具类
│   ├── src/main/webapp/WEB-INF/
│   │   └── web.xml            # Servlet 配置
│   └── pom.xml
├── frontend/                   # Vue 3 前端
│   ├── src/
│   │   ├── api/               # API 封装
│   │   ├── components/        # 通用组件
│   │   ├── router/            # 路由配置
│   │   ├── stores/            # Pinia 状态管理
│   │   ├── styles/            # 全局样式
│   │   └── views/             # 页面组件
│   ├── package.json
│   └── vite.config.js
└── README.md
```

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.8+
- Node.js 18+
- npm 9+

### 后端启动

```bash
cd backend

# 编译打包
mvn clean package

# 使用内嵌 Tomcat 运行
mvn cargo:run
```

后端服务将在 http://localhost:8080 启动

### 前端启动

```bash
cd frontend

# 安装依赖
npm install

# 开发模式启动
npm run dev
```

前端服务将在 http://localhost:5173 启动

### 默认账号

- 用户名: `admin`
- 密码: `123456`

## API 接口

### 认证接口

| 方法 | 路径 | 描述 |
|------|------|------|
| POST | /api/login | 用户登录 |
| POST | /api/logout | 用户登出 |
| GET | /api/login | 获取登录状态 |

### 收支记录接口

| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/records | 查询记录列表 |
| POST | /api/records | 新增记录 |
| DELETE | /api/records?id={id} | 删除记录 |

### 文件接口

| 方法 | 路径 | 描述 |
|------|------|------|
| POST | /api/files | 上传凭证图片 |
| GET | /api/files?name={filename} | 下载凭证图片 |

### 统计接口

| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/statistics/category | 分类统计 |
| GET | /api/statistics/trend | 趋势统计 |

## 收支分类

系统支持以下分类：
- 餐饮、交通、工资、购物、娱乐、医疗、教育、其他

## Docker 部署

### 一键启动

```bash
# 构建并启动所有服务
docker-compose up -d --build

# 查看日志
docker-compose logs -f

# 停止服务
docker-compose down
```

启动后访问 http://localhost:8081 即可使用（后端 API 端口为 8080）。

### 单独构建

```bash
# 构建后端镜像
docker build -t expense-backend ./backend

# 构建前端镜像
docker build -t expense-frontend ./frontend

# 运行后端
docker run -d -p 8080:8080 --name backend expense-backend

# 运行前端
docker run -d -p 8081:80 --link backend expense-frontend
```

### 数据持久化

上传的凭证图片存储在 Docker Volume `expense-uploads` 中，容器重启后数据不会丢失。

```bash
# 查看 Volume
docker volume ls

# 备份数据
docker run --rm -v expense-uploads:/data -v $(pwd):/backup alpine tar cvf /backup/uploads-backup.tar /data
```

## 注意事项

1. 收支记录数据存储在内存中，容器重启后会丢失（凭证图片不会丢失）
2. 上传的凭证图片保存在 Docker Volume 中
3. 仅支持 jpg、png、gif 格式图片，最大 5MB
4. 生产环境建议配置 HTTPS
