# 2026-03-25 CatCare 周进度（第1周底座）

## 已完成

1. 后端架构从 `Controller + Repository` 迁移到 `Controller-Service-Mapper`。
2. 数据访问从 Spring Data JPA 全量切换到 MyBatis-Plus：
   - 新增 `mapper` 包与 10 个 `BaseMapper`。
   - 删除旧 `repository` 包。
   - 引入分页拦截器与自动填充（`createdAt/updatedAt/uploadedAt`）。
3. 编译链路修复：
   - Java 版本升级到 17。
   - Lombok 升级到 1.18.34。
4. 四角色 RBAC 基础完成：
   - 后端角色扩展为 `ADMIN/VOLUNTEER/TEACHER_STUDENT/ADOPTER`。
   - 新增管理员角色分配接口：`PUT /admin/users/{id}/role`。
   - 前端路由守卫改为 `meta.roles` 机制。
5. 数据脚本升级：
   - 兼容现有业务表。
   - 增补 `sys_role/sys_permission/sys_user_role/sys_role_permission` 与六模块扩展表骨架。
6. 验证结果：
   - 后端 `mvn -q -DskipTests compile` 通过。
   - 后端 `mvn -q test` 通过。
   - 前端 `npm run build` 通过。

## 本轮未覆盖（下一轮目标）

1. 领养模块“发布-申请-审核”接口与页面联调（当前仅完成表结构骨架）。
2. 看板聚合接口 `dashboard/*` 与 ECharts 页面。
3. Redis 缓存策略（猫列表/投喂点/看板统计）精准失效实现。
4. Docker Compose（前后端 + MySQL + Redis）一键启动与健康检查。

## 下一步建议（第2周优先）

1. 先做 `adoption_post/application/review` 三步 API + 前端页面。
2. 再做地图投喂点 `feeding_point + feeding_task + feeding_record`。
3. 完成后补 `dashboard` 聚合查询接口。
