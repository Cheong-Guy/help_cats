# 校园流浪猫云养护系统实现计划（SpringBoot + Vue3）

**目标**  
在现有后端骨架基础上补齐安全认证、控制器、DTO、文件上传、管理员流程与会话存储，并搭建 Vue3 前端完成论文功能。

**范围与假设**  
- 完整功能范围（用户、猫咪上报/审核/档案、救助记录、物资捐赠、任务认领、公告、留言互动、管理员后台）  
- 认证方式：Session/Cookie + Spring Session + Redis  
- 数据库：MySQL 本机 `cat_care`（root/root）  
- Redis：本机 `localhost:6379`  
- 前端：Vue3 + Element Plus + Pinia + Vite  
- 默认管理员：`admin/admin123`  
- 领养：管理员修改猫咪状态为 `ADOPTED`  
- 上传目录：项目内 `./uploads`

**关键改动**  
1. 修复后端现有源码乱码与编译问题，统一 DTO 输出。  
2. 引入 Spring Security + Spring Session + Redis，完成认证与权限控制。  
3. 补齐业务 API（用户、猫咪、上报审核、救助记录、捐赠、任务、公告、评论）。  
4. 完成文件上传与静态资源映射。  
5. 搭建前端工程与页面，打通主要流程。

**验证**  
后端启动通过 + Postman 验证核心流程；前端可正常登录并完成主要功能链路。
