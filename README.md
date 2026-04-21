# 儿童乐园（Vue + Spring Boot，无数据库）

这是一个小体量的前后端分离示例项目：

- 前端：Vue 3 + Vite
- 后端：Spring Boot 3
- 数据存储：内存（无数据库）

## 功能

- 查看园区公告
- 查看当日活动列表（含年龄段、时段、名额）
- 活动预约（后端内存中更新已预约人数）

## 目录结构

```text
p1/
  backend/   # Spring Boot
  frontend/  # Vue 3 + Vite
```

## 启动方式

### 1) 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端地址：`http://localhost:8080`

### 2) 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端地址：`http://localhost:5173`

## 接口说明

- `GET /api/announcements` 获取公告
- `GET /api/activities` 获取活动列表
- `POST /api/activities/{id}/book` 预约活动
