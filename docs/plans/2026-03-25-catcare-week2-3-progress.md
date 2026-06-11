# 2026-03-25 CatCare 周进度（第2-3周联动）

## 本轮已完成

1. 领养三步流程（发布-申请-审核）已落地：
   - 后端新增 `adoption_post / adoption_application / adoption_review` 的实体、Mapper、Service、Controller。
   - 支持状态流转与业务约束：发布、申请去重、审核通过自动关闭帖子、自动回写猫状态 `ADOPTED`、其余待审申请自动拒绝。
   - 前端新增领养页面并完成角色化操作入口（发布、申请、审核）。

2. 云养护核心链路已落地：
   - 后端新增 `feeding_point / feeding_task / feeding_record / inventory_item / inventory_flow` 完整 API。
   - 覆盖地图点位、任务创建/认领/完成、记录上传、库存新增与出入库流水。
   - 前端新增 `Leaflet + OSM` 地图页并联调任务、记录、库存能力。

3. 健康救助扩展能力补齐：
   - 新增 `rescue_medical_record / rescue_expense` 查询与录入接口。
   - 费用公示接口可直接用于页面展示。

4. 看板聚合接口与页面完成：
   - 后端新增 `dashboard/cats`、`dashboard/feeding`、`dashboard/rescue`、`dashboard/adoption`。
   - 前端新增看板页面，交付 4 个基础 ECharts 图表（不含导出）。

5. 缓存与权限增强：
   - Redis 缓存接入 Spring Cache（JSON 序列化，默认 TTL 10 分钟）。
   - 对猫档案列表、投喂点、看板聚合接口增加缓存。
   - 对关键写操作增加精准失效（领养审核、投喂写入、库存变更等）。
   - 新增 `sys_role/sys_user_role` 绑定服务，注册/改角色时同步角色关系表。

6. 系统管理与日志：
   - 新增 `operation_log` 实体、服务与后台分页查询接口 `GET /admin/logs`。
   - 在领养、云养护、救助费用、用户角色变更等核心动作写入操作日志。

7. 部署能力：
   - 新增 `backend/Dockerfile`、`frontend/Dockerfile`、`frontend/nginx.conf`、根目录 `docker-compose.yml`。
   - 支持 `frontend + backend + mysql + redis` 本地一键启动。

## 本轮验证结果（2026-03-25）

1. 后端编译通过：`mvn -q -DskipTests compile`
2. 后端测试通过：`mvn -q test`
3. 前端构建通过：`npm run build`
4. 编排校验通过：`docker compose config`

## 当前剩余收口项（建议第4周）

1. 前端继续按答辩场景优化信息架构与文案（减少表格堆叠，增加流程引导）。
2. 补齐接口与页面级权限矩阵测试用例，形成可展示的测试证据。
3. 结合实际演示数据准备初始化脚本与演示流程脚本（登录账号、演示路径、故障兜底）。
4. 补答辩材料：架构图、ER 图、状态流转图、缓存策略图、部署拓扑图。
