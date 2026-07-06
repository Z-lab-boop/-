-- NEP 东软环保公众监督系统数据库脚本
-- MySQL 8.x / utf8mb4

CREATE DATABASE IF NOT EXISTS nep_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE nep_system;

DROP TABLE IF EXISTS t_aqi_record;
DROP TABLE IF EXISTS t_feedback;
DROP TABLE IF EXISTS t_region;
DROP TABLE IF EXISTS t_admin;
DROP TABLE IF EXISTS t_grid_worker;
DROP TABLE IF EXISTS t_supervisor;

CREATE TABLE t_supervisor (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  phone VARCHAR(20) NOT NULL COMMENT '手机号，公众监督员身份识别',
  password VARCHAR(64) NOT NULL COMMENT '密码，教学项目暂用明文',
  real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
  age INT NULL,
  gender VARCHAR(10) NULL,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_supervisor_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公众监督员';

CREATE TABLE t_grid_worker (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  work_code VARCHAR(32) NOT NULL COMMENT '登录编码',
  password VARCHAR(64) NOT NULL,
  name VARCHAR(50) NOT NULL,
  province VARCHAR(50) NOT NULL,
  city VARCHAR(50) NOT NULL,
  work_status TINYINT NOT NULL DEFAULT 1 COMMENT '0停用/1可工作',
  UNIQUE KEY uk_grid_worker_code (work_code),
  KEY idx_grid_worker_region_status (province, city, work_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AQI检测网格员';

CREATE TABLE t_admin (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  work_code VARCHAR(32) NOT NULL,
  password VARCHAR(64) NOT NULL,
  name VARCHAR(50) NOT NULL,
  UNIQUE KEY uk_admin_code (work_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统管理员';

CREATE TABLE t_region (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  province VARCHAR(50) NOT NULL,
  city VARCHAR(50) NOT NULL,
  is_capital TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否省会/首府/直辖市主城区',
  UNIQUE KEY uk_region_province_city (province, city),
  KEY idx_region_province (province)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='网格区域字典';

CREATE TABLE t_feedback (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  supervisor_id BIGINT NOT NULL,
  province VARCHAR(50) NOT NULL,
  city VARCHAR(50) NOT NULL,
  detail_address VARCHAR(255) NOT NULL,
  estimate_aqi_level INT NOT NULL COMMENT '监督员预估AQI等级',
  air_desc VARCHAR(500) NULL,
  status TINYINT NOT NULL DEFAULT 0 COMMENT '0待指派/1已指派/2已完成',
  grid_worker_id BIGINT NULL,
  assign_time DATETIME NULL,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_feedback_supervisor (supervisor_id),
  KEY idx_feedback_region_status (province, city, status),
  KEY idx_feedback_worker_status (grid_worker_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公众监督反馈';

CREATE TABLE t_aqi_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  feedback_id BIGINT NOT NULL,
  grid_worker_id BIGINT NOT NULL,
  province VARCHAR(50) NOT NULL,
  city VARCHAR(50) NOT NULL,
  so2_level INT NOT NULL,
  co_level INT NOT NULL,
  pm25_level INT NOT NULL,
  aqi_level INT NOT NULL COMMENT '三项等级最大值',
  is_exceed TINYINT(1) NOT NULL COMMENT '是否超标',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_aqi_feedback (feedback_id),
  KEY idx_aqi_worker (grid_worker_id),
  KEY idx_aqi_region_time (province, city, create_time),
  KEY idx_aqi_level_exceed (aqi_level, is_exceed)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实测AQI数据';

INSERT INTO t_supervisor (id, phone, password, real_name, age, gender, create_time) VALUES
(1, '13800000001', '123456', '张三', 28, '男', '2026-06-01 09:00:00'),
(2, '13800000002', '123456', '李四', 32, '女', '2026-06-02 10:00:00');

INSERT INTO t_grid_worker (id, work_code, password, name, province, city, work_status) VALUES
(1, 'GW-BJ-001', '123456', '王北京', '北京市', '北京市', 1),
(2, 'GW-SH-001', '123456', '赵上海', '上海市', '上海市', 1),
(3, 'GW-GD-GZ-001', '123456', '陈广州', '广东省', '广州市', 1),
(4, 'GW-GD-SZ-001', '123456', '林深圳', '广东省', '深圳市', 1),
(5, 'GW-ZJ-HZ-001', '123456', '吴杭州', '浙江省', '杭州市', 1),
(6, 'GW-SC-CD-001', '123456', '周成都', '四川省', '成都市', 0);

INSERT INTO t_admin (id, work_code, password, name) VALUES
(1, 'ADMIN001', '123456', '系统管理员');

-- 区域字典：覆盖全国省级行政区省会/首府/直辖市，并补充部分2022大城市示例；教学项目可继续补全106个大城市。
INSERT INTO t_region (province, city, is_capital) VALUES
('北京市','北京市',1),('天津市','天津市',1),('河北省','石家庄市',1),('山西省','太原市',1),('内蒙古自治区','呼和浩特市',1),
('辽宁省','沈阳市',1),('吉林省','长春市',1),('黑龙江省','哈尔滨市',1),('上海市','上海市',1),('江苏省','南京市',1),
('浙江省','杭州市',1),('安徽省','合肥市',1),('福建省','福州市',1),('江西省','南昌市',1),('山东省','济南市',1),
('河南省','郑州市',1),('湖北省','武汉市',1),('湖南省','长沙市',1),('广东省','广州市',1),('广西壮族自治区','南宁市',1),
('海南省','海口市',1),('重庆市','重庆市',1),('四川省','成都市',1),('贵州省','贵阳市',1),('云南省','昆明市',1),
('西藏自治区','拉萨市',1),('陕西省','西安市',1),('甘肃省','兰州市',1),('青海省','西宁市',1),('宁夏回族自治区','银川市',1),
('新疆维吾尔自治区','乌鲁木齐市',1),('香港特别行政区','香港',1),('澳门特别行政区','澳门',1),('台湾省','台北市',1),
('广东省','深圳市',0),('广东省','佛山市',0),('广东省','东莞市',0),('江苏省','苏州市',0),('江苏省','无锡市',0),
('浙江省','宁波市',0),('浙江省','温州市',0),('山东省','青岛市',0),('辽宁省','大连市',0),('福建省','厦门市',0),
('河南省','洛阳市',0),('湖北省','襄阳市',0),('湖南省','株洲市',0),('四川省','绵阳市',0),('河北省','唐山市',0);

-- 补充常用地级市，避免前端省市下拉只出现少量城市。
-- 采用 INSERT IGNORE，重复执行脚本或补丁时不会插入重复地区。
INSERT IGNORE INTO t_region (province, city, is_capital) VALUES
('河北省','秦皇岛市',0),('河北省','邯郸市',0),('河北省','邢台市',0),('河北省','保定市',0),('河北省','张家口市',0),('河北省','承德市',0),('河北省','沧州市',0),('河北省','廊坊市',0),('河北省','衡水市',0),
('山西省','大同市',0),('山西省','阳泉市',0),('山西省','长治市',0),('山西省','晋城市',0),('山西省','朔州市',0),('山西省','晋中市',0),('山西省','运城市',0),('山西省','忻州市',0),('山西省','临汾市',0),('山西省','吕梁市',0),
('辽宁省','鞍山市',0),('辽宁省','抚顺市',0),('辽宁省','本溪市',0),('辽宁省','丹东市',0),('辽宁省','锦州市',0),('辽宁省','营口市',0),('辽宁省','阜新市',0),('辽宁省','辽阳市',0),('辽宁省','盘锦市',0),('辽宁省','铁岭市',0),('辽宁省','朝阳市',0),('辽宁省','葫芦岛市',0),
('江苏省','徐州市',0),('江苏省','常州市',0),('江苏省','南通市',0),('江苏省','连云港市',0),('江苏省','淮安市',0),('江苏省','盐城市',0),('江苏省','扬州市',0),('江苏省','镇江市',0),('江苏省','泰州市',0),('江苏省','宿迁市',0),
('浙江省','嘉兴市',0),('浙江省','湖州市',0),('浙江省','绍兴市',0),('浙江省','金华市',0),('浙江省','衢州市',0),('浙江省','舟山市',0),('浙江省','台州市',0),('浙江省','丽水市',0),
('安徽省','芜湖市',0),('安徽省','蚌埠市',0),('安徽省','淮南市',0),('安徽省','马鞍山市',0),('安徽省','淮北市',0),('安徽省','铜陵市',0),('安徽省','安庆市',0),('安徽省','黄山市',0),('安徽省','滁州市',0),('安徽省','阜阳市',0),('安徽省','宿州市',0),('安徽省','六安市',0),('安徽省','亳州市',0),('安徽省','池州市',0),('安徽省','宣城市',0),
('福建省','莆田市',0),('福建省','三明市',0),('福建省','泉州市',0),('福建省','漳州市',0),('福建省','南平市',0),('福建省','龙岩市',0),('福建省','宁德市',0),
('江西省','景德镇市',0),('江西省','萍乡市',0),('江西省','九江市',0),('江西省','新余市',0),('江西省','鹰潭市',0),('江西省','赣州市',0),('江西省','吉安市',0),('江西省','宜春市',0),('江西省','抚州市',0),('江西省','上饶市',0),
('山东省','淄博市',0),('山东省','枣庄市',0),('山东省','东营市',0),('山东省','烟台市',0),('山东省','潍坊市',0),('山东省','济宁市',0),('山东省','泰安市',0),('山东省','威海市',0),('山东省','日照市',0),('山东省','临沂市',0),('山东省','德州市',0),('山东省','聊城市',0),('山东省','滨州市',0),('山东省','菏泽市',0),
('河南省','开封市',0),('河南省','平顶山市',0),('河南省','安阳市',0),('河南省','鹤壁市',0),('河南省','新乡市',0),('河南省','焦作市',0),('河南省','濮阳市',0),('河南省','许昌市',0),('河南省','漯河市',0),('河南省','三门峡市',0),('河南省','南阳市',0),('河南省','商丘市',0),('河南省','信阳市',0),('河南省','周口市',0),('河南省','驻马店市',0),
('湖北省','黄石市',0),('湖北省','十堰市',0),('湖北省','宜昌市',0),('湖北省','鄂州市',0),('湖北省','荆门市',0),('湖北省','孝感市',0),('湖北省','荆州市',0),('湖北省','黄冈市',0),('湖北省','咸宁市',0),('湖北省','随州市',0),
('湖南省','衡阳市',0),('湖南省','邵阳市',0),('湖南省','岳阳市',0),('湖南省','常德市',0),('湖南省','张家界市',0),('湖南省','益阳市',0),('湖南省','郴州市',0),('湖南省','永州市',0),('湖南省','怀化市',0),('湖南省','娄底市',0),('湖南省','湘潭市',0),
('广东省','珠海市',0),('广东省','汕头市',0),('广东省','韶关市',0),('广东省','河源市',0),('广东省','梅州市',0),('广东省','惠州市',0),('广东省','汕尾市',0),('广东省','中山市',0),('广东省','江门市',0),('广东省','阳江市',0),('广东省','湛江市',0),('广东省','茂名市',0),('广东省','肇庆市',0),('广东省','清远市',0),('广东省','潮州市',0),('广东省','揭阳市',0),('广东省','云浮市',0),
('四川省','自贡市',0),('四川省','攀枝花市',0),('四川省','泸州市',0),('四川省','德阳市',0),('四川省','广元市',0),('四川省','遂宁市',0),('四川省','内江市',0),('四川省','乐山市',0),('四川省','南充市',0),('四川省','眉山市',0),('四川省','宜宾市',0),('四川省','广安市',0),('四川省','达州市',0),('四川省','雅安市',0),('四川省','巴中市',0),('四川省','资阳市',0);

INSERT INTO t_feedback (id, supervisor_id, province, city, detail_address, estimate_aqi_level, air_desc, status, grid_worker_id, assign_time, create_time) VALUES
(1, 1, '北京市', '北京市', '朝阳区望京街道', 2, '有轻微异味，能见度一般', 1, 1, '2026-06-10 10:00:00', '2026-06-10 09:30:00'),
(2, 2, '广东省', '广州市', '天河区体育西路', 3, '道路扬尘明显', 2, 3, '2026-05-12 11:00:00', '2026-05-12 10:20:00'),
(3, 1, '浙江省', '杭州市', '西湖区文三路', 1, '空气情况较好', 0, NULL, NULL, '2026-06-15 08:40:00'),
(4, 1, '广东省', '深圳市', '南山区科技园', 2, '午后有轻微灰霾', 2, 4, '2026-04-03 09:30:00', '2026-04-03 08:30:00'),
(5, 2, '上海市', '上海市', '浦东新区世纪大道', 1, '空气清新', 2, 2, '2026-03-20 14:00:00', '2026-03-20 13:20:00');

INSERT INTO t_aqi_record (id, feedback_id, grid_worker_id, province, city, so2_level, co_level, pm25_level, aqi_level, is_exceed, create_time) VALUES
(1, 2, 3, '广东省', '广州市', 2, 1, 3, 3, 1, '2026-05-12 15:00:00'),
(2, 4, 4, '广东省', '深圳市', 1, 2, 2, 2, 1, '2026-04-03 16:00:00'),
(3, 5, 2, '上海市', '上海市', 1, 1, 1, 1, 0, '2026-03-20 16:30:00');
