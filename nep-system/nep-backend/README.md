# nep-backend

东软环保公众监督系统（NEP）后端，技术栈：Spring Boot 2.7.x + MyBatis-Plus 3.5.x + MySQL 8.x + JDK 17。

## Navicat 建库与导入 SQL

1. 打开 Navicat，连接本机 MySQL 8.x。
2. 新建数据库：`nep_system`，字符集选择 `utf8mb4`，排序规则建议 `utf8mb4_unicode_ci`。
3. 右键数据库 `nep_system` → 运行 SQL 文件。
4. 选择：`src/main/resources/sql/nep.sql`。
5. 执行完成后确认存在 `t_supervisor`、`t_grid_worker`、`t_admin`、`t_region`、`t_feedback`、`t_aqi_record`。

## IDEA 导入运行

1. IntelliJ IDEA → Open → 选择 `nep-system/nep-backend`。
2. Project SDK 选择 JDK 17。
3. Maven 自动导入依赖。
4. 修改 `src/main/resources/application.yml` 中 MySQL `username/password` 为本机账号。
5. 运行 `com.neusoft.nep.NepBackendApplication`。
6. 服务地址：`http://localhost:8080/api`。

命令行也可运行：

```bash
mvn spring-boot:run
```

## 接口示例

> 所有接口返回：`{ "code": 200, "message": "success", "data": ... }`

### NEPS 公众监督员

注册：
```bash
curl -X POST http://localhost:8080/api/supervisor/register -H "Content-Type: application/json" -d '{"phone":"13800000003","password":"123456","realName":"王五","age":26,"gender":"男"}'
```

登录：
```bash
curl -X POST http://localhost:8080/api/supervisor/login -H "Content-Type: application/json" -d '{"phone":"13800000001","password":"123456"}'
```

省份列表：
```bash
curl "http://localhost:8080/api/region/provinces"
```

城市列表：
```bash
curl "http://localhost:8080/api/region/cities?province=广东省"
```

提交反馈：
```bash
curl -X POST http://localhost:8080/api/feedback -H "Content-Type: application/json" -d '{"supervisorId":1,"province":"广东省","city":"深圳市","detailAddress":"南山区科技园","estimateAqiLevel":2,"airDesc":"空气有异味"}'
```

我的反馈：
```bash
curl "http://localhost:8080/api/feedback/my?supervisorId=1"
```

### NEPG 网格员

登录：
```bash
curl -X POST http://localhost:8080/api/grid/login -H "Content-Type: application/json" -d '{"workCode":"GW-BJ-001","password":"123456"}'
```

我的任务：
```bash
curl "http://localhost:8080/api/grid/tasks?gridWorkerId=1"
```

任务详情：
```bash
curl "http://localhost:8080/api/grid/task/1"
```

提交实测 AQI（示例反馈 1 为已指派未完成，提交后会更新为已完成）：
```bash
curl -X POST http://localhost:8080/api/aqi/submit -H "Content-Type: application/json" -d '{"feedbackId":1,"gridWorkerId":1,"so2Level":1,"coLevel":2,"pm25Level":3}'
```

### NEPM 系统管理端

登录：
```bash
curl -X POST http://localhost:8080/api/admin/login -H "Content-Type: application/json" -d '{"workCode":"ADMIN001","password":"123456"}'
```

反馈分页查询：
```bash
curl "http://localhost:8080/api/admin/feedback/list?current=1&size=10&province=广东省&status=2"
```

反馈详情：
```bash
curl "http://localhost:8080/api/admin/feedback/1"
```

查询可工作网格员：
```bash
curl "http://localhost:8080/api/admin/grid/available?province=广东省&city=深圳市"
```

指派反馈：
```bash
curl -X POST http://localhost:8080/api/admin/feedback/assign -H "Content-Type: application/json" -d '{"feedbackId":3,"gridWorkerId":5}'
```

AQI 分页查询：
```bash
curl "http://localhost:8080/api/admin/aqi/list?current=1&size=10&isExceed=true"
```

AQI 详情：
```bash
curl "http://localhost:8080/api/admin/aqi/1"
```

### 统计接口（NEPM / NEPV 共用）

省分组超标统计：
```bash
curl "http://localhost:8080/api/stat/province-exceed"
```

AQI 等级分布：
```bash
curl "http://localhost:8080/api/stat/aqi-distribution"
```

近 12 个月趋势：
```bash
curl "http://localhost:8080/api/stat/aqi-trend"
```

实时统计：
```bash
curl "http://localhost:8080/api/stat/realtime"
```

覆盖率：
```bash
curl "http://localhost:8080/api/stat/coverage"
```
