-- Ordering-system 数据库初始化脚本（脱敏版）
-- 适用：MySQL 8.0+（本项目在 MySQL 9.6 上验证）
--
-- 内容说明：
--   * 由原 weixin 库的结构导出，包含 8 张表：admin、category、chat_message、food、order1、order_food、setting、user。
--   * 保留 9 个分类、81 个菜品以及原有的图片/满减/音乐配置。
--   * 所有菜品库存 remaining 统一初始化为 10。
--   * user、order1、order_food、admin、chat_message 均为空表；已移除真实用户 openid 和历史订单。
--   * setting.appsecret 已替换为占位符 YOUR_WECHAT_APPSECRET，不包含真实 AppSecret 或数据库密码。
--   * setting.appid 保留为当前小程序的 AppID（公开标识）；如换用其他小程序，请同时修改 setting.appid 与 miniprogram/project.config.json。
--
-- 使用前请备份已有数据！本脚本会 DROP TABLE IF EXISTS 后重建 weixin 库中的上述 8 张表。
-- 建议只对空库或测试库执行。
--
-- 在仓库根目录执行（Windows cmd，mysql 需在 PATH 中；也可以直接在 Navicat/MySQL Workbench 中运行本文件）：
--   mysql -uroot -p --default-character-set=utf8mb4 < database\weixin_init.sql
--
-- 导入完成后，请把微信 AppSecret 填回 setting 表：
--   UPDATE weixin.setting SET value = '你的微信AppSecret' WHERE name = 'appsecret';
--
-- 也可以用环境变量 DB_PASSWORD 配置后端数据库密码，不要把真实密码提交到 Git。


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `weixin` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `weixin`;
DROP TABLE IF EXISTS `admin`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `admin` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `username` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '',
  `password` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '',
  `salt` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `username` (`username`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `admin` WRITE;
/*!40000 ALTER TABLE `admin` DISABLE KEYS */;
/*!40000 ALTER TABLE `admin` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `category`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `category` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '',
  `sort` int NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `category` WRITE;
/*!40000 ALTER TABLE `category` DISABLE KEYS */;
INSERT INTO `category` VALUES (1,'热销推荐',1),(2,'特色小吃',2),(3,'甜粥',3),(4,'凉菜',4),(5,'醇香奶茶',5),(6,'主食',6),(7,'小炒菜',7),(8,'现磨咖啡',8),(9,'鲜果奶茶',9);
/*!40000 ALTER TABLE `category` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `chat_message`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `chat_message` (
  `id` int NOT NULL AUTO_INCREMENT,
  `user_id` int DEFAULT NULL,
  `content` text,
  `is_admin` tinyint DEFAULT '0',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `chat_message` WRITE;
/*!40000 ALTER TABLE `chat_message` DISABLE KEYS */;
/*!40000 ALTER TABLE `chat_message` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `food`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `food` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `category_id` int unsigned NOT NULL DEFAULT '0',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '',
  `price` decimal(10,2) unsigned NOT NULL DEFAULT '0.00',
  `image_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '',
  `status` tinyint unsigned NOT NULL DEFAULT '0',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT NULL,
  `delete_time` datetime DEFAULT NULL,
  `remaining` int DEFAULT '9999',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=82 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `food` WRITE;
/*!40000 ALTER TABLE `food` DISABLE KEYS */;
INSERT INTO `food` VALUES (1,1,'奶香糯玉米松饼',14.00,'images/1.jpg',1,'2024-04-16 09:22:15',NULL,NULL,10),(2,1,'鲜枣馍',13.00,'images/2.jpg',1,'2024-04-16 09:22:15',NULL,NULL,10),(3,1,'华夫饼',12.00,'images/3.jpg',1,'2024-04-16 09:22:15',NULL,NULL,10),(4,1,'琥珀珍珠奶茶（中杯）',10.00,'images/4.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(5,1,'香柠咖啡（大杯）',14.00,'images/5.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(6,1,'柠檬椰果养乐多/大杯',17.00,'images/6.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(7,1,'芒果养乐多/大杯',16.00,'images/7.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(8,1,'葡萄柚养乐多/大杯',18.00,'images/8.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(9,1,'绿茶养乐多/大杯',14.00,'images/9.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(10,1,'加10元得冷饮杯',10.00,'images/10.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(11,1,'红茶拿铁/大杯',14.00,'images/11.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(12,1,'珍珠红茶拿铁/大杯',14.00,'images/12.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(13,1,'鲜醇牛奶三兄弟/中杯',14.00,'images/13.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(14,1,'鲜醇草莓欧蕾/中杯',14.00,'images/14.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(15,1,'鲜醇芒果欧蕾/中杯',12.00,'images/15.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(16,1,'铁观音茶拿铁珍珠/大杯',15.00,'images/16.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(17,2,'南瓜荷叶饼',13.00,'images/17.jpg',1,'2024-04-16 09:22:15',NULL,NULL,10),(18,2,'鲜枣馍',12.00,'images/18.jpg',1,'2024-04-16 09:22:15',NULL,NULL,10),(19,2,'芝士火腿包',10.00,'images/19.jpg',1,'2024-04-16 09:22:15',NULL,NULL,10),(20,2,'华夫饼',10.00,'images/20.jpg',1,'2024-04-16 09:22:15',NULL,NULL,10),(21,3,'红豆薏米紫米粥',15.00,'images/21.jpg',1,'2024-04-16 09:22:15',NULL,NULL,10),(22,3,'枸杞酒酿玉米羹',14.00,'images/22.jpg',1,'2024-04-16 09:22:15',NULL,NULL,10),(23,3,'红豆桂圆银耳羹/大份',14.00,'images/23.jpg',1,'2024-04-16 09:22:15',NULL,NULL,10),(24,3,'红豆桂圆银耳羹/小份',11.00,'images/24.jpg',1,'2024-04-16 09:22:15',NULL,NULL,10),(25,3,'冬瓜酥肉汤/大份',14.00,'images/25.jpg',1,'2024-04-16 09:22:15',NULL,NULL,10),(26,3,'冬瓜酥肉汤/小份',11.00,'images/26.jpg',1,'2024-04-16 09:22:15',NULL,NULL,10),(27,3,'土豆炖豆腐/大份',14.00,'images/27.jpg',1,'2024-04-16 09:22:15',NULL,NULL,10),(28,3,'土豆炖豆腐/小份',11.00,'images/28.jpg',1,'2024-04-16 09:22:15',NULL,NULL,10),(29,4,'口水鸡',12.00,'images/29.jpg',1,'2024-04-16 09:22:15',NULL,NULL,10),(30,5,'鲜芋奶茶/中杯',11.00,'images/30.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(31,5,'珍珠奶茶/大杯',11.00,'images/31.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(32,5,'珍珠奶茶/中杯',9.00,'images/32.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(33,5,'布丁奶茶/大杯',11.00,'images/33.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(34,5,'布丁奶茶/中杯',9.00,'images/34.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(35,5,'奶茶三兄弟/大杯',13.00,'images/35.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(36,5,'奶茶三兄弟/中杯',11.00,'images/36.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(37,5,'双拼奶茶/大杯',12.00,'images/37.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(38,5,'双拼奶茶/中杯',10.00,'images/38.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(39,5,'红豆奶茶/大杯',12.00,'images/39.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(40,5,'红豆奶茶/中杯',10.00,'images/40.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(41,5,'QQ奶茶/大杯',12.00,'images/41.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(42,5,'QQ奶茶/中杯',10.00,'images/42.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(43,5,'椰果奶茶/大杯',11.00,'images/43.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(44,5,'椰果奶茶/中杯',9.00,'images/44.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(45,5,'仙草冻奶茶/大杯',11.00,'images/45.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(46,5,'仙草冻奶茶/中杯',9.00,'images/46.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(47,5,'铁观音珍珠奶茶/大杯',12.00,'images/47.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(48,5,'琥珀珍珠奶茶大杯 ',12.00,'images/48.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(49,6,'奶香糯玉米松饼',10.00,'images/49.jpg',1,'2024-04-16 09:22:15',NULL,NULL,10),(50,6,'红糖酥饼',10.00,'images/50.jpg',1,'2024-04-16 09:22:15',NULL,NULL,10),(51,7,'耗油青菜小炒/大份',12.00,'images/51.jpg',1,'2024-04-16 09:22:15',NULL,NULL,10),(52,7,'耗油青菜小炒/小份',10.00,'images/52.jpg',1,'2024-04-16 09:22:15',NULL,NULL,10),(53,7,'鸡蛋木耳小炒/大份',12.00,'images/53.jpg',1,'2024-04-16 09:22:15',NULL,NULL,10),(54,7,'鸡蛋木耳小炒/小份',10.00,'images/54.jpg',1,'2024-04-16 09:22:15',NULL,NULL,10),(55,7,'可乐鸡翅',11.00,'images/55.jpg',1,'2024-04-16 09:22:15',NULL,NULL,10),(56,7,'油菜沙拉/大份',11.00,'images/56.jpg',1,'2024-04-16 09:22:15',NULL,NULL,10),(57,7,'油菜沙拉/小份',9.00,'images/57.jpg',1,'2024-04-16 09:22:15',NULL,NULL,10),(58,8,'美式咖啡/中杯',8.00,'images/58.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(59,8,'香柠咖啡/大杯',14.00,'images/59.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(60,8,'拿铁咖啡/大杯',16.00,'images/60.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(61,8,'拿铁咖啡/中杯',13.00,'images/61.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(62,8,'卡布奇诺/大杯',16.00,'images/62.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(63,8,'卡布奇诺/中杯',13.00,'images/63.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(64,8,'摩卡咖啡/大杯',19.00,'images/64.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(65,8,'摩卡咖啡/中杯',16.00,'images/65.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(66,8,'珍珠拿铁/大杯',16.00,'images/66.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(67,8,'香草拿铁/大杯',19.00,'images/67.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(68,8,'香草拿铁/中杯',16.00,'images/68.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(69,8,'法式奶霜咖啡/大杯',15.00,'images/69.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(70,8,'海盐焦糖拿铁/大杯',18.00,'images/70.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(71,8,'海盐焦糖拿铁/中杯',15.00,'images/71.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(72,8,'香柠咖啡',14.00,'images/72.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(73,9,'法式奶霜草莓果茶（大杯）',15.00,'images/73.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(74,9,'鲜百香双响炮/大杯',13.00,'images/74.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(75,9,'柠檬霸/大杯',13.00,'images/75.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(76,9,'金桔柠檬汁/中杯',11.00,'images/76.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(77,9,'葡萄柚绿茶/中杯',11.00,'images/77.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(78,9,'草莓果茶/中杯',10.00,'images/78.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(79,9,'鲜柠檬红茶/中杯',10.00,'images/79.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(80,9,'鲜柠檬绿茶/中杯',10.00,'images/80.webp',1,'2024-04-16 09:22:15',NULL,NULL,10),(81,9,'鲜百香绿茶/中杯',10.00,'images/81.webp',1,'2024-04-16 09:22:15',NULL,NULL,10);
/*!40000 ALTER TABLE `food` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `order1`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order1` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `user_id` int unsigned NOT NULL DEFAULT '0',
  `price` decimal(10,2) unsigned NOT NULL DEFAULT '0.00',
  `promotion` decimal(10,2) unsigned NOT NULL DEFAULT '0.00',
  `number` int unsigned NOT NULL DEFAULT '0',
  `is_pay` tinyint unsigned NOT NULL DEFAULT '0',
  `is_taken` tinyint unsigned NOT NULL DEFAULT '0',
  `comment` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `pay_time` datetime DEFAULT NULL,
  `taken_time` datetime DEFAULT NULL,
  `diner_count` int DEFAULT '1',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `order1` WRITE;
/*!40000 ALTER TABLE `order1` DISABLE KEYS */;
/*!40000 ALTER TABLE `order1` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `order_food`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_food` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `order_id` int unsigned NOT NULL DEFAULT '0',
  `food_id` int unsigned NOT NULL DEFAULT '0',
  `number` int unsigned NOT NULL DEFAULT '0',
  `price` decimal(10,2) NOT NULL DEFAULT '0.00',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `order_food` WRITE;
/*!40000 ALTER TABLE `order_food` DISABLE KEYS */;
/*!40000 ALTER TABLE `order_food` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `setting`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `setting` (
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `value` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  PRIMARY KEY (`name`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `setting` WRITE;
/*!40000 ALTER TABLE `setting` DISABLE KEYS */;
INSERT INTO `setting` VALUES ('appid','wxc82bd454f73f1a09'),('appsecret','YOUR_WECHAT_APPSECRET'),('bg_music','http://127.0.0.1:8080/static/uploads/default/bg_music.mp3'),('img_ad','/static/uploads/default/image_ad.png'),('img_category','[\"/static/uploads/default/bottom_1.png\",\"/static/uploads/default/bottom_2.png\",\"/static/uploads/default/bottom_3.png\",\"/static/uploads/default/bottom_1.png\"]'),('img_swiper','[\"/static/uploads/default/banner_1.png\",\"/static/uploads/default/banner_2.png\",\"/static/uploads/default/banner_3.png\"]'),('promotion','[{\"k\":50,\"v\":10}]');
/*!40000 ALTER TABLE `setting` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `openid` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '',
  `price` decimal(10,2) unsigned NOT NULL DEFAULT '0.00',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
/*!40000 ALTER TABLE `user` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
