# nep-frontend

东软环保公众监督系统（NEP）前端工程，技术栈：Vue 3 + Vite + Vue Router + Axios + Element-Plus + font-awesome + ECharts。

## 启动前准备

先启动后端服务：

```text
http://localhost:8081/api
```

前端开发代理已在 `vite.config.js` 中配置：

```text
/api -> http://localhost:8081
```

## 最终启动顺序

1. 建库并导入 SQL：

   ```text
   使用 Navicat 连接 MySQL 8.x，运行 nep-backend/src/main/resources/sql/nep.sql
   ```

2. IDEA 启动后端：

   ```text
   打开 nep-system/nep-backend
   确认 application.yml 中 MySQL username/password 正确
   运行 com.neusoft.nep.NepBackendApplication
   后端地址：http://localhost:8081/api
   ```

3. VS Code 启动前端：

   ```bash
   cd nep-system/nep-frontend
   npm install
   npm run dev
   ```

   前端地址：

   ```text
   http://localhost:5173
   ```

4. 浏览器访问各端：

   ```text
   首页：http://localhost:5173/home
   NEPS：http://localhost:5173/neps/login
   NEPG：http://localhost:5173/nepg/login
   NEPM：http://localhost:5173/nepm/login
   NEPV：http://localhost:5173/nepv
   ```

5. 联调网络说明：
   - 后端端口固定为 `8081`，接口前缀为 `/api`。
   - 前端开发端口固定为 `5173`，并开启 `strictPort`，端口被占用时会直接报错，不会自动跳到其他端口。
   - `vite.config.js` 已配置 `/api -> http://localhost:8081` 代理，前端 Axios 默认使用 `/api`。
   - 后端 CORS 已允许 `http://localhost:5173`、`http://127.0.0.1:5173`。

## 安装与运行

在 `nep-system/nep-frontend` 目录执行：

```bash
npm install
npm run dev
```

访问：

```text
http://localhost:5173
```

生产构建：

```bash
npm run build
```

代码检查：

```bash
npm run lint
```

## 页面路由

| 模块 | 路由 | 说明 |
| --- | --- | --- |
| 首页 | `/home` | 四端入口 |
| NEPS | `/neps/login` | 公众监督员登录 |
| NEPS | `/neps/register` | 公众监督员注册 |
| NEPS | `/neps/feedback` | 提交监督信息 |
| NEPS | `/neps/history` | 我的历史反馈 |
| NEPG | `/nepg/login` | 网格员登录 |
| NEPG | `/nepg/tasks` | 我的任务列表 |
| NEPG | `/nepg/task/:id` | 任务详情 |
| NEPG | `/nepg/aqi-submit/:feedbackId?` | 提交实测 AQI |
| NEPM | `/nepm/login` | 管理员登录 |
| NEPM | `/nepm/feedback` | 公众监督数据管理 |
| NEPM | `/nepm/aqi` | 确认 AQI 数据管理 |
| NEPM | `/nepm/stat` | 统计数据管理 |
| NEPV | `/nepv` | 深色科技风可视化大屏 |

## 预置账号

来自后端 `src/main/resources/sql/nep.sql`。

### 公众监督员

```text
13800000001 / 123456
13800000002 / 123456
```

### 网格员

```text
GW-BJ-001 / 123456
GW-SH-001 / 123456
GW-GD-GZ-001 / 123456
GW-GD-SZ-001 / 123456
GW-ZJ-HZ-001 / 123456
```

> `GW-SC-CD-001` 为停用账号，不能登录。

### 管理员

```text
ADMIN001 / 123456
```

## 联调流程

1. 打开 `/neps/login`，使用监督员账号登录。
2. 进入 `/neps/feedback`，选择省市、填写地址和空气质量描述，提交反馈。
3. 打开 `/nepm/login`，使用管理员账号登录。
4. 进入 `/nepm/feedback`，筛选待指派反馈，查看详情并指派网格员。
5. 打开 `/nepg/login`，使用对应网格员账号登录。
6. 进入 `/nepg/tasks` 查看任务，打开详情并在 `/nepg/aqi-submit/:feedbackId` 提交 SO2/CO/PM2.5 等级。
7. 回到 `/nepm/aqi` 查看实测 AQI 记录。
8. 打开 `/nepm/stat` 或 `/nepv` 查看统计图表和大屏。

## 数据可视化说明

- NEPM 统计页和 NEPV 大屏均调用 `/api/stat/*`。
- 图表包括：省分组超标、AQI 分布、近 12 月趋势、实时检测数量、网格覆盖率。
- NEPV 每 30 秒自动刷新，并在页面销毁时清理定时器和 ECharts 实例。
- 未额外引入中国地图 geoJSON；当前用省份 AQI 超标排行图替代地图，避免新增外部资源依赖。
