# 校园流浪猫云养护系统（毕设）

基于现有 `frontend + backend` 原型重构完成，采用三层架构（Controller-Service-Mapper）与六模块交付。

## 技术栈

- 后端：Spring Boot 2.7 + Spring Security + MyBatis-Plus + Redis + MySQL
- 前端：Vue3 + Vite + Element Plus + Leaflet + ECharts
- 部署：Docker Compose（frontend + backend + mysql + redis）

## 已完成范围

1. 三层架构与 MyBatis-Plus 全量迁移（不保留 JPA Repository）
2. 四角色 RBAC：`ADMIN` / `VOLUNTEER` / `TEACHER_STUDENT` / `ADOPTER`
3. 六模块：
   - 用户与权限管理
   - 流浪猫全生命周期档案
   - 云养护（投喂点/任务/记录/库存）
   - 健康救助（任务/病历/费用）
   - 领养匹配（发布-申请-审核）
   - 系统管理与可视化（系统配置、操作日志、四类看板）
4. Redis 缓存与精准失效（猫档案列表、投喂点、看板统计）
5. 本地一键部署与数据库清库重建

## 项目结构

```text
毕设/
├─ backend/                     # Spring Boot 后端
│  ├─ src/main/java/com/catcare/
│  │  ├─ controller/            # 控制层
│  │  ├─ service/               # 业务层
│  │  ├─ mapper/                # 数据访问层
│  │  ├─ entity/                # 实体
│  │  ├─ dto/                   # DTO/VO
│  │  ├─ security/              # 安全配置
│  │  └─ config/                # 基础配置
│  └─ src/main/resources/
│     └─ db_schema.sql          # 清库重建脚本
├─ frontend/                    # Vue 前端
│  └─ src/views/                # 页面
├─ docs/plans/                  # 周计划与进度文档
├─ scripts/                     # 部署/验收脚本
└─ docker-compose.yml           # 一键部署
```

## 本地开发启动

### 1) 后端

```bash
cd backend
mvn -DskipTests spring-boot:run
```

### 2) 前端

```bash
cd frontend
npm install
npm run dev
```

默认访问：
- 前端：[http://localhost:5173](http://localhost:5173)
- 后端接口前缀：`/api`

## Docker 一键启动

先打包后端 Jar（Docker 会直接复制该产物）：

```bash
cd backend
mvn -DskipTests package
cd ..
```

然后启动编排：

```bash
docker compose up -d --build
```

如果要清库重建（删除卷后重建）：

```bash
docker compose down -v
docker compose up -d --build
```

也可使用脚本：

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\reset-and-up.ps1
```

## 默认账号

- 管理员：`admin / admin123`

## 测试与验收

- 后端测试：

```bash
cd backend
mvn test
```

- 前端构建：

```bash
cd frontend
npm run build
```

- 端到端冒烟脚本：

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\smoke-test.ps1
```

## 文档索引

- [第1周底座进度](C:/Users/123/OneDrive/Desktop/毕设/docs/plans/2026-03-25-catcare-week1-progress.md)
- [第2-3周模块联动进度](C:/Users/123/OneDrive/Desktop/毕设/docs/plans/2026-03-25-catcare-week2-3-progress.md)
- [第4周收口完成记录](C:/Users/123/OneDrive/Desktop/毕设/docs/plans/2026-03-25-catcare-week4-completion.md)
- [权限矩阵与测试清单](C:/Users/123/OneDrive/Desktop/毕设/docs/tests/rbac-matrix.md)
- [端到端验收清单](C:/Users/123/OneDrive/Desktop/毕设/docs/tests/e2e-acceptance.md)
