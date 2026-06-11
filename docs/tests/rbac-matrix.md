# RBAC 权限矩阵（四角色）

## 角色定义

- `ADMIN`：系统全权限（含后台管理与审计）
- `VOLUNTEER`：救助/云养护主执行角色
- `TEACHER_STUDENT`：普通校园用户（上报、浏览、互动）
- `ADOPTER`：领养申请角色

## 页面级权限矩阵

| 页面 | ADMIN | VOLUNTEER | TEACHER_STUDENT | ADOPTER |
|---|---|---|---|---|
| `/cats` 猫档案 | Y | Y | Y | Y |
| `/dashboard` 看板 | Y | Y | Y | Y |
| `/feeding` 云养护 | Y | Y | Y(浏览) | Y(浏览) |
| `/adoption` 领养 | Y | Y | Y(申请) | Y(申请) |
| `/report` 猫上报 | Y | Y | Y | N |
| `/records` 救助记录 | Y | Y | N | N |
| `/tasks` 救助任务 | Y | Y | N | N |
| `/admin/*` 后台页面 | Y | N | N | N |

## 接口级核心权限矩阵（抽样）

| 接口 | ADMIN | VOLUNTEER | TEACHER_STUDENT | ADOPTER |
|---|---|---|---|---|
| `POST /cats/report` | Y | Y | Y | N |
| `POST /cats/{id}/photos` | Y | Y | N | N |
| `GET /tasks` | Y | Y | N | N |
| `POST /tasks/{id}/claim` | Y | Y | N | N |
| `POST /feeding/points` | Y | Y | N | N |
| `POST /feeding/tasks` | Y | Y | N | N |
| `POST /feeding/records` | Y | Y | N | N |
| `GET /feeding/points` | Y | Y | Y | Y |
| `POST /adoption/posts` | Y | Y | N | N |
| `POST /adoption/posts/{id}/apply` | N | N | Y | Y |
| `POST /adoption/applications/{id}/review` | Y | Y | N | N |
| `GET /admin/logs` | Y | N | N | N |
| `GET /admin/system-configs` | Y | N | N | N |

## 测试建议

1. 每个接口至少验证三类结果：`200`（有权限）、`403`（登录但无权限）、`401`（未登录）。
2. 页面路由守卫验证：直接输入 URL 与菜单点击均要覆盖。
3. 领养流程需重点验证跨角色流转：发布（管理员/志愿者）→申请（领养人/师生）→审核（管理员/志愿者）。

