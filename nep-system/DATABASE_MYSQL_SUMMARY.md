# NEP 东软环保公众监督系统数据库 MySQL 语句总结

本文档根据 `nep-backend/src/main/resources/sql/nep.sql` 整理，适用于 MySQL 8.x，字符集使用 `utf8mb4`。

## 一、数据库初始化

脚本首先创建并切换到项目数据库：

```sql
CREATE DATABASE IF NOT EXISTS nep_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE nep_system;
```

含义：

- `nep_system` 是本项目使用的数据库名称。
- `utf8mb4` 支持中文、特殊符号和完整 Unicode 字符。
- `IF NOT EXISTS` 可以避免数据库已存在时报错。

## 二、重建表结构

脚本会先删除旧表，再重新创建：

```sql
DROP TABLE IF EXISTS t_aqi_record;
DROP TABLE IF EXISTS t_feedback;
DROP TABLE IF EXISTS t_region;
DROP TABLE IF EXISTS t_admin;
DROP TABLE IF EXISTS t_grid_worker;
DROP TABLE IF EXISTS t_supervisor;
```

说明：

- 删除顺序先删业务明细表，再删基础表，避免依赖关系影响。
- 当前脚本没有显式创建外键约束，主要通过字段和业务逻辑维护关联关系。
- 重新执行脚本会清空原有数据，适合教学项目初始化环境。

## 三、数据表说明

### 1. `t_supervisor` 公众监督员表

用途：保存公众监督员注册和登录信息。

主要字段：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `id` | `BIGINT` | 主键，自增 |
| `phone` | `VARCHAR(20)` | 手机号，作为监督员登录账号 |
| `password` | `VARCHAR(64)` | 密码，教学项目中暂用明文 |
| `real_name` | `VARCHAR(50)` | 真实姓名 |
| `age` | `INT` | 年龄 |
| `gender` | `VARCHAR(10)` | 性别 |
| `create_time` | `DATETIME` | 创建时间，默认当前时间 |

约束与索引：

- 主键：`id`
- 唯一索引：`uk_supervisor_phone(phone)`，保证手机号不能重复注册。

### 2. `t_grid_worker` AQI 检测网格员表

用途：保存网格员账号、所属地区和工作状态。

主要字段：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `id` | `BIGINT` | 主键，自增 |
| `work_code` | `VARCHAR(32)` | 网格员登录编码 |
| `password` | `VARCHAR(64)` | 密码 |
| `name` | `VARCHAR(50)` | 网格员姓名 |
| `province` | `VARCHAR(50)` | 所属省份 |
| `city` | `VARCHAR(50)` | 所属城市 |
| `work_status` | `TINYINT` | 工作状态，`0` 停用，`1` 可工作 |

约束与索引：

- 主键：`id`
- 唯一索引：`uk_grid_worker_code(work_code)`，保证登录编码唯一。
- 普通索引：`idx_grid_worker_region_status(province, city, work_status)`，用于按地区和状态筛选可指派网格员。

### 3. `t_admin` 系统管理员表

用途：保存后台管理员登录信息。

主要字段：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `id` | `BIGINT` | 主键，自增 |
| `work_code` | `VARCHAR(32)` | 管理员登录编码 |
| `password` | `VARCHAR(64)` | 密码 |
| `name` | `VARCHAR(50)` | 管理员姓名 |

约束与索引：

- 主键：`id`
- 唯一索引：`uk_admin_code(work_code)`，保证管理员编码唯一。

### 4. `t_region` 网格区域字典表

用途：保存省市区域数据，供前端省市下拉框、反馈提交、网格员地区匹配使用。

主要字段：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `id` | `BIGINT` | 主键，自增 |
| `province` | `VARCHAR(50)` | 省份/自治区/直辖市/特别行政区 |
| `city` | `VARCHAR(50)` | 城市 |
| `is_capital` | `TINYINT(1)` | 是否省会、首府或直辖市主城区 |

约束与索引：

- 主键：`id`
- 唯一索引：`uk_region_province_city(province, city)`，避免同一省市重复。
- 普通索引：`idx_region_province(province)`，用于按省份查询城市列表。

数据特点：

- 第一段 `INSERT INTO t_region` 初始化全国省级行政区省会/首府/直辖市，并补充部分大城市。
- 第二段 `INSERT IGNORE INTO t_region` 补充大量常用地级市，解决前端选择省份后城市过少的问题。
- 使用 `INSERT IGNORE` 可以避免重复插入相同省市。

### 5. `t_feedback` 公众监督反馈表

用途：保存公众监督员提交的空气质量监督信息，以及管理员指派网格员后的状态。

主要字段：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `id` | `BIGINT` | 主键，自增 |
| `supervisor_id` | `BIGINT` | 提交反馈的公众监督员 ID |
| `province` | `VARCHAR(50)` | 反馈所在省份 |
| `city` | `VARCHAR(50)` | 反馈所在城市 |
| `detail_address` | `VARCHAR(255)` | 具体地址 |
| `estimate_aqi_level` | `INT` | 监督员预估 AQI 等级 |
| `air_desc` | `VARCHAR(500)` | 空气质量描述 |
| `status` | `TINYINT` | 状态，`0` 待指派，`1` 已指派，`2` 已完成 |
| `grid_worker_id` | `BIGINT` | 被指派的网格员 ID |
| `assign_time` | `DATETIME` | 指派时间 |
| `create_time` | `DATETIME` | 反馈创建时间 |

约束与索引：

- 主键：`id`
- 普通索引：`idx_feedback_supervisor(supervisor_id)`，用于查询某个监督员的历史反馈。
- 普通索引：`idx_feedback_region_status(province, city, status)`，用于后台按地区和状态筛选反馈。
- 普通索引：`idx_feedback_worker_status(grid_worker_id, status)`，用于网格员查看自己的待处理任务。

### 6. `t_aqi_record` 实测 AQI 数据表

用途：保存网格员提交的 SO2、CO、PM2.5 实测等级和综合 AQI 结果。

主要字段：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `id` | `BIGINT` | 主键，自增 |
| `feedback_id` | `BIGINT` | 对应公众反馈 ID |
| `grid_worker_id` | `BIGINT` | 提交检测数据的网格员 ID |
| `province` | `VARCHAR(50)` | 检测省份 |
| `city` | `VARCHAR(50)` | 检测城市 |
| `so2_level` | `INT` | SO2 等级 |
| `co_level` | `INT` | CO 等级 |
| `pm25_level` | `INT` | PM2.5 等级 |
| `aqi_level` | `INT` | 综合 AQI 等级，取三项最大值 |
| `is_exceed` | `TINYINT(1)` | 是否超标 |
| `create_time` | `DATETIME` | 检测记录创建时间 |

约束与索引：

- 主键：`id`
- 普通索引：`idx_aqi_feedback(feedback_id)`，用于根据反馈查询检测结果。
- 普通索引：`idx_aqi_worker(grid_worker_id)`，用于查询某个网格员提交的数据。
- 普通索引：`idx_aqi_region_time(province, city, create_time)`，用于按地区和时间统计 AQI。
- 普通索引：`idx_aqi_level_exceed(aqi_level, is_exceed)`，用于 AQI 等级分布和超标统计。

## 四、初始化数据

### 1. 公众监督员

脚本初始化 2 个公众监督员：

- `13800000001 / 123456`，张三
- `13800000002 / 123456`，李四

### 2. 网格员

脚本初始化 6 个网格员账号，覆盖北京、上海、广州、深圳、杭州、成都等城市。

示例：

- `GW-BJ-001 / 123456`
- `GW-SH-001 / 123456`
- `GW-GD-GZ-001 / 123456`
- `GW-GD-SZ-001 / 123456`

其中成都网格员 `work_status = 0`，表示停用。

### 3. 管理员

脚本初始化 1 个管理员：

- `ADMIN001 / 123456`

### 4. 区域字典

区域数据包括：

- 全国省级行政区省会、首府、直辖市主城区。
- 广东、江苏、浙江、山东、辽宁、福建、河南、湖北、湖南、四川、河北等部分重点城市。
- 后续补充了大量常用地级市，例如河北省的秦皇岛市、邯郸市、保定市、廊坊市等。

这部分数据主要服务前端省市级联选择器，避免只出现少量城市。

### 5. 反馈数据

脚本初始化 5 条公众监督反馈，覆盖北京、广州、杭州、深圳、上海等地区。

反馈状态包括：

- `0` 待指派
- `1` 已指派
- `2` 已完成

### 6. AQI 实测数据

脚本初始化 3 条 AQI 实测记录，分别对应广州、深圳、上海的已完成反馈。

综合 AQI 等级规则：

```text
aqi_level = MAX(so2_level, co_level, pm25_level)
```

是否超标通过 `is_exceed` 标记：

- `0` 未超标
- `1` 超标

## 五、表之间的业务关系

虽然脚本没有写显式外键，但业务上存在以下关系：

| 关系 | 说明 |
| --- | --- |
| `t_feedback.supervisor_id` -> `t_supervisor.id` | 一条反馈由一个公众监督员提交 |
| `t_feedback.grid_worker_id` -> `t_grid_worker.id` | 一条反馈可被指派给一个网格员 |
| `t_aqi_record.feedback_id` -> `t_feedback.id` | 一条 AQI 记录对应一条反馈 |
| `t_aqi_record.grid_worker_id` -> `t_grid_worker.id` | 一条 AQI 记录由一个网格员提交 |
| `province + city` -> `t_region` | 反馈、网格员、AQI 记录都使用区域字典中的省市信息 |

## 六、执行方式

在本机 MySQL 中执行脚本：

```bash
mysql -h127.0.0.1 -P3306 -uroot -p123456 < nep-backend/src/main/resources/sql/nep.sql
```

如果已经进入 `nep-system` 目录，可以这样执行：

```bash
mysql -h127.0.0.1 -P3306 -uroot -p123456 < nep-backend/src/main/resources/sql/nep.sql
```

执行完成后可以检查表：

```sql
USE nep_system;
SHOW TABLES;
SELECT COUNT(*) FROM t_region;
SELECT COUNT(*) FROM t_feedback;
SELECT COUNT(*) FROM t_aqi_record;
```

## 七、整体总结

本数据库脚本完成了 NEP 东软环保公众监督系统的基础数据模型搭建，整体分为三类：

1. 用户身份类：`t_supervisor`、`t_grid_worker`、`t_admin`
2. 区域字典类：`t_region`
3. 业务数据类：`t_feedback`、`t_aqi_record`

系统业务流程是：

1. 公众监督员注册/登录后提交空气质量反馈。
2. 管理员查看反馈并指派对应地区的网格员。
3. 网格员查看任务并提交 SO2、CO、PM2.5 实测等级。
4. 后端计算综合 AQI 等级并生成实测记录。
5. 后台和可视化大屏基于反馈、AQI 记录、地区数据进行统计分析。

该脚本适合课程设计或教学项目使用，结构清晰，初始化数据完整，能够支撑前端登录、反馈提交、任务指派、AQI 提交和统计大屏展示等核心功能。
