-- MySQL dump 10.13  Distrib 8.0.44, for Win64 (x86_64)
--
-- Host: localhost    Database: medcloud_file
-- ------------------------------------------------------
-- Server version	8.0.39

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

--
-- Table structure for table `chat_history`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `chat_history` (
  `chat_id` varchar(32) NOT NULL COMMENT '鑱婂ぉID',
  `session_id` varchar(32) NOT NULL COMMENT '浼氳瘽ID',
  `user_id` varchar(20) NOT NULL COMMENT '鐢ㄦ埛ID',
  `kb_id` varchar(32) DEFAULT NULL COMMENT '鐭ヨ瘑搴揑D',
  `question` text NOT NULL COMMENT '鐢ㄦ埛闂??',
  `answer` text COMMENT 'AI鍥炵瓟',
  `sources` text COMMENT '寮曠敤鏉ユ簮(JSON)',
  `rating` int DEFAULT NULL COMMENT '璇勫垎',
  `helpful` tinyint(1) DEFAULT NULL COMMENT '鏄?惁鏈夊府鍔',
  `model_used` varchar(100) DEFAULT NULL COMMENT '浣跨敤鐨勬ā鍨',
  `response_time` decimal(10,2) DEFAULT NULL COMMENT '鍝嶅簲鏃堕棿',
  `create_time` varchar(25) DEFAULT NULL COMMENT '鍒涘缓鏃堕棿',
  PRIMARY KEY (`chat_id`),
  KEY `idx_session_id` (`session_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_kb_id` (`kb_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='鑱婂ぉ璁板綍琛';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `chat_session`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `chat_session` (
  `session_id` varchar(32) NOT NULL COMMENT '浼氳瘽ID',
  `user_id` varchar(20) NOT NULL COMMENT '鐢ㄦ埛ID',
  `kb_id` varchar(32) DEFAULT NULL COMMENT '鐭ヨ瘑搴揑D',
  `title` varchar(200) DEFAULT NULL COMMENT '浼氳瘽鏍囬?',
  `message_count` int DEFAULT '0' COMMENT '娑堟伅鏁伴噺',
  `pinned` tinyint(1) DEFAULT '0' COMMENT '鏄?惁缃?《',
  `create_time` varchar(25) DEFAULT NULL COMMENT '鍒涘缓鏃堕棿',
  `update_time` varchar(25) DEFAULT NULL COMMENT '鏇存柊鏃堕棿',
  PRIMARY KEY (`session_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_kb_id` (`kb_id`),
  KEY `idx_update_time` (`update_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='鑱婂ぉ浼氳瘽琛';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `commonfile`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `commonfile` (
  `commonFileId` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `userFileId` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '用户文件id',
  PRIMARY KEY (`commonFileId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `file`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `file` (
  `file_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `create_time` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建时间',
  `create_user_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建用户id',
  `file_size` bigint DEFAULT NULL COMMENT '文件大小',
  `file_status` int DEFAULT NULL COMMENT '文件状态(0-失效，1-生效)',
  `file_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '文件url',
  `identifier` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT 'md5唯一标识',
  `modify_time` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '修改时间',
  `modify_user_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '修改用户id',
  `storage_type` int DEFAULT NULL COMMENT '存储类型',
  PRIMARY KEY (`file_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `file_metadata`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `file_metadata` (
  `metadata_id` bigint NOT NULL AUTO_INCREMENT COMMENT '元数据ID',
  `user_file_id` varchar(20) NOT NULL COMMENT '用户文件ID',
  `patient_id` varchar(50) DEFAULT NULL COMMENT '患者ID',
  `patient_name` varchar(50) DEFAULT NULL COMMENT '患者姓名',
  `doctor_id` varchar(50) DEFAULT NULL COMMENT '医生ID',
  `doctor_name` varchar(50) DEFAULT NULL COMMENT '医生姓名',
  `diagnosis` varchar(500) DEFAULT NULL COMMENT '诊断结果',
  `visit_date` varchar(25) DEFAULT NULL COMMENT '就诊日期',
  `department` varchar(100) DEFAULT NULL COMMENT '科室',
  `visit_type` varchar(50) DEFAULT NULL COMMENT '就诊类型',
  `note` text COMMENT '备注',
  `file_summary` text COMMENT '文件摘要(AI生成)',
  `suggested_name` varchar(255) DEFAULT NULL COMMENT '建议文件名(AI生成)',
  `file_category` varchar(50) DEFAULT NULL COMMENT '文件分类',
  `create_time` varchar(25) DEFAULT NULL COMMENT '创建时间',
  `update_time` varchar(25) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`metadata_id`),
  UNIQUE KEY `uk_user_file_id` (`user_file_id`),
  KEY `idx_patient_id` (`patient_id`),
  KEY `idx_doctor_id` (`doctor_id`),
  KEY `idx_visit_date` (`visit_date`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='文件元数据表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `file_summary`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `file_summary` (
  `summary_id` bigint NOT NULL AUTO_INCREMENT COMMENT '鎽樿?ID',
  `user_file_id` varchar(20) NOT NULL COMMENT '鐢ㄦ埛鏂囦欢ID',
  `summary` text COMMENT '鏂囦欢鎽樿?',
  `keywords` varchar(500) DEFAULT NULL COMMENT '鍏抽敭璇?JSON鏁扮粍)',
  `model_used` varchar(100) DEFAULT NULL COMMENT '浣跨敤鐨勬ā鍨',
  `generate_time` varchar(25) DEFAULT NULL COMMENT '鐢熸垚鏃堕棿',
  `update_time` varchar(25) DEFAULT NULL COMMENT '鏇存柊鏃堕棿',
  PRIMARY KEY (`summary_id`),
  UNIQUE KEY `uk_user_file_id` (`user_file_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='鏂囦欢鎽樿?琛';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `file_sync_record`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `file_sync_record` (
  `sync_id` bigint NOT NULL AUTO_INCREMENT COMMENT '鍚屾?ID',
  `user_file_id` varchar(20) NOT NULL COMMENT '鐢ㄦ埛鏂囦欢ID',
  `file_id` varchar(20) NOT NULL COMMENT '鐗╃悊鏂囦欢ID',
  `kb_id` varchar(32) DEFAULT NULL COMMENT '鐭ヨ瘑搴揑D',
  `ragflow_file_id` varchar(32) DEFAULT NULL COMMENT 'RAGFlow鏂囦欢ID',
  `ragflow_document_id` varchar(32) DEFAULT NULL COMMENT 'RAGFlow鏂囨。ID',
  `sync_status` tinyint(1) DEFAULT '0' COMMENT '鍚屾?鐘舵?(0-寰呭悓姝?1-鍚屾?涓?2-宸插悓姝?3-澶辫触)',
  `sync_time` varchar(25) DEFAULT NULL COMMENT '鍚屾?鏃堕棿',
  `error_message` varchar(500) DEFAULT NULL COMMENT '閿欒?淇℃伅',
  `create_time` varchar(25) DEFAULT NULL COMMENT '鍒涘缓鏃堕棿',
  `update_time` varchar(25) DEFAULT NULL COMMENT '鏇存柊鏃堕棿',
  PRIMARY KEY (`sync_id`),
  UNIQUE KEY `uk_user_file_id` (`user_file_id`),
  KEY `idx_file_id` (`file_id`),
  KEY `idx_kb_id` (`kb_id`),
  KEY `idx_sync_status` (`sync_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='鏂囦欢鍚屾?璁板綍琛';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `fileclassification`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `fileclassification` (
  `fileClassificationId` bigint NOT NULL AUTO_INCREMENT,
  `fileExtendName` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '文件扩展名',
  `fileTypeId` bigint DEFAULT NULL COMMENT '文件类型id',
  PRIMARY KEY (`fileClassificationId`)
) ENGINE=InnoDB AUTO_INCREMENT=72 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `fileextend`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `fileextend` (
  `fileExtendName` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `fileExtendDesc` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '文件扩展名描述',
  `fileExtendImgUrl` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '文件扩展名预览图',
  PRIMARY KEY (`fileExtendName`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `filepermission`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `filepermission` (
  `filePermissionId` bigint NOT NULL AUTO_INCREMENT,
  `commonFileId` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '共享文件id',
  `filePermissionCode` int DEFAULT NULL COMMENT '用户对文件的权限码',
  `userId` bigint DEFAULT NULL COMMENT '用户id',
  PRIMARY KEY (`filePermissionId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `filetype`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `filetype` (
  `fileTypeId` int NOT NULL,
  `fileTypeName` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '文件类型名',
  `orderNum` int DEFAULT NULL COMMENT '次序',
  PRIMARY KEY (`fileTypeId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `hibernate_sequence`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `hibernate_sequence` (
  `next_val` bigint DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `image`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `image` (
  `imageId` bigint NOT NULL AUTO_INCREMENT,
  `fileId` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '文件id',
  `imageHeight` int DEFAULT NULL COMMENT '图像的高',
  `imageWidth` int DEFAULT NULL COMMENT '图像的宽',
  PRIMARY KEY (`imageId`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `kb_file_association`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `kb_file_association` (
  `association_id` bigint NOT NULL AUTO_INCREMENT COMMENT '关联ID',
  `create_time` varchar(25) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建时间',
  `error_message` varchar(500) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '错误信息',
  `kb_id` varchar(32) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '知识库ID',
  `ragflow_document_id` varchar(32) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT 'RAGFlow文档ID',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '状态(pending/syncing/synced/failed/removed)',
  `sync_time` varchar(25) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '同步时间',
  `update_time` varchar(25) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '更新时间',
  `user_file_id` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '用户文件ID',
  `chunk_count` int DEFAULT NULL COMMENT '分块数量',
  `indexed_time` varchar(25) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '索引时间',
  PRIMARY KEY (`association_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `kb_permission`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `kb_permission` (
  `permission_id` bigint NOT NULL AUTO_INCREMENT COMMENT '鏉冮檺ID',
  `kb_id` varchar(32) COLLATE utf8mb4_general_ci NOT NULL COMMENT '鐭ヨ瘑搴揑D',
  `user_id` varchar(20) COLLATE utf8mb4_general_ci NOT NULL COMMENT '鐢ㄦ埛ID',
  `authorized_by` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '授权人ID',
  `permission` varchar(20) COLLATE utf8mb4_general_ci DEFAULT 'read' COMMENT '??????(query_only/read/full/collaborate)',
  `expire_time` datetime DEFAULT NULL COMMENT '????????ULL?????????',
  `remark` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '??????',
  `create_time` varchar(25) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鍒涘缓鏃堕棿',
  `update_time` varchar(25) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '??????',
  PRIMARY KEY (`permission_id`),
  UNIQUE KEY `uk_kb_user` (`kb_id`,`user_id`),
  KEY `idx_kb_id` (`kb_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_expire_time` (`expire_time`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='鐭ヨ瘑搴撴潈闄愯〃';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `knowledge_base`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `knowledge_base` (
  `kb_id` varchar(32) COLLATE utf8mb4_general_ci NOT NULL COMMENT '鐭ヨ瘑搴揑D',
  `name` varchar(100) COLLATE utf8mb4_general_ci NOT NULL COMMENT '鐭ヨ瘑搴撳悕绉',
  `description` varchar(500) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鎻忚堪',
  `owner_id` varchar(20) COLLATE utf8mb4_general_ci NOT NULL COMMENT '鎵?湁鑰匢D',
  `visibility` varchar(20) COLLATE utf8mb4_general_ci DEFAULT 'private' COMMENT '鍙??鎬?private/shared/public)',
  `status` varchar(20) COLLATE utf8mb4_general_ci DEFAULT 'ready' COMMENT '鐘舵?(ready/processing/failed)',
  `file_count` int DEFAULT '0' COMMENT '鏂囦欢鏁伴噺',
  `document_count` int DEFAULT '0' COMMENT '鏂囨。鏁伴噺',
  `total_size` bigint DEFAULT '0' COMMENT '鎬诲ぇ灏?瀛楄妭)',
  `parse_mode` varchar(50) COLLATE utf8mb4_general_ci DEFAULT 'general' COMMENT '解析模式',
  `embedding_model` varchar(100) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '宓屽叆妯″瀷',
  `llm_model` varchar(100) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '澶ц?瑷?ā鍨',
  `top_k` int DEFAULT '5' COMMENT 'Top-K鍙傛暟',
  `chunk_size` int DEFAULT '512' COMMENT '鍒嗗潡澶у皬',
  `chunk_overlap` int DEFAULT '50' COMMENT '鍒嗗潡閲嶅彔',
  `ragflow_dataset_id` varchar(32) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT 'RAGFlow鏁版嵁闆咺D',
  `create_time` varchar(25) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鍒涘缓鏃堕棿',
  `update_time` varchar(25) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鏇存柊鏃堕棿',
  PRIMARY KEY (`kb_id`),
  KEY `idx_owner_id` (`owner_id`),
  KEY `idx_status` (`status`),
  KEY `idx_visibility` (`visibility`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='鐭ヨ瘑搴撹〃';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `model_config`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `model_config` (
  `config_id` bigint NOT NULL AUTO_INCREMENT COMMENT '閰嶇疆ID',
  `model_type` varchar(50) NOT NULL COMMENT '妯″瀷绫诲瀷',
  `provider` varchar(50) NOT NULL COMMENT '鎻愪緵鍟',
  `model_name` varchar(100) NOT NULL COMMENT '妯″瀷鍚嶇О',
  `api_key` varchar(200) DEFAULT NULL COMMENT 'API瀵嗛挜',
  `api_url` varchar(200) DEFAULT NULL COMMENT 'API鍦板潃',
  `config_json` text COMMENT '鍏朵粬閰嶇疆(JSON)',
  `is_default` tinyint(1) DEFAULT '0' COMMENT '鏄?惁榛樿?',
  `status` varchar(20) DEFAULT 'active' COMMENT '鐘舵?',
  `create_time` varchar(25) DEFAULT NULL COMMENT '鍒涘缓鏃堕棿',
  `update_time` varchar(25) DEFAULT NULL COMMENT '鏇存柊鏃堕棿',
  PRIMARY KEY (`config_id`),
  KEY `idx_model_type` (`model_type`),
  KEY `idx_provider` (`provider`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='妯″瀷閰嶇疆琛';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `music`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `music` (
  `musicId` bigint NOT NULL AUTO_INCREMENT,
  `album` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `albumArtist` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `albumImage` mediumblob,
  `artist` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `comment` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `composer` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `copyright` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `encoder` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `fileId` bigint DEFAULT NULL COMMENT '文件id',
  `genre` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `lyrics` varchar(10000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '歌词',
  `originalArtist` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `publicer` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `track` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `trackLength` float DEFAULT NULL,
  `url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `year` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  PRIMARY KEY (`musicId`)
) ENGINE=InnoDB AUTO_INCREMENT=2022870854793863169 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notice`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notice` (
  `noticeId` bigint NOT NULL AUTO_INCREMENT,
  `content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci COMMENT 'html内容',
  `createTime` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建时间',
  `createUserId` bigint DEFAULT NULL COMMENT '创建用户id',
  `isLongValidData` int DEFAULT NULL COMMENT '是否长期有效(0-否,1-是)',
  `markdownContent` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci COMMENT 'markdown原文',
  `modifyTime` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '修改时间',
  `modifyUserId` bigint DEFAULT NULL COMMENT '修改用户id',
  `platform` int DEFAULT NULL COMMENT '平台(1-社区,2-管理端,3-网盘,4-股票)',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '标题',
  `validDateTime` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '有效时间',
  PRIMARY KEY (`noticeId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `operation_log`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `operation_log` (
  `log_id` bigint NOT NULL AUTO_INCREMENT COMMENT '鏃ュ織ID',
  `user_id` varchar(20) DEFAULT NULL COMMENT '鐢ㄦ埛ID',
  `username` varchar(50) DEFAULT NULL COMMENT '鐢ㄦ埛鍚',
  `operation` varchar(200) NOT NULL COMMENT '鎿嶄綔鎻忚堪',
  `operation_type` varchar(50) NOT NULL COMMENT '鎿嶄綔绫诲瀷',
  `module` varchar(50) DEFAULT NULL COMMENT '鎵?睘妯″潡',
  `target_id` varchar(50) DEFAULT NULL COMMENT '鎿嶄綔瀵硅薄ID',
  `target_name` varchar(200) DEFAULT NULL COMMENT '鎿嶄綔瀵硅薄鍚嶇О',
  `details` text COMMENT '璇︾粏淇℃伅(JSON)',
  `status` varchar(20) DEFAULT 'success' COMMENT '鎿嶄綔鐘舵?',
  `ip_address` varchar(50) DEFAULT NULL COMMENT 'IP鍦板潃',
  `user_agent` varchar(500) DEFAULT NULL COMMENT '鐢ㄦ埛浠ｇ悊',
  `duration` int DEFAULT NULL COMMENT '鑰楁椂',
  `error_message` varchar(500) DEFAULT NULL COMMENT '閿欒?淇℃伅',
  `create_time` varchar(25) DEFAULT NULL COMMENT '鍒涘缓鏃堕棿',
  PRIMARY KEY (`log_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_operation_type` (`operation_type`),
  KEY `idx_module` (`module`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='鎿嶄綔鏃ュ織琛';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `operationlog`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `operationlog` (
  `operationLogId` bigint NOT NULL AUTO_INCREMENT,
  `detail` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '操作详情',
  `logLevel` int DEFAULT NULL,
  `operation` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '操作',
  `operationObj` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `platform` int DEFAULT NULL COMMENT '平台(1-社区,2-管理端,3-网盘,4-股票)',
  `requestMethod` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `requestURI` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `result` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '操作结果',
  `source` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `terminal` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '终端ip地址',
  `time` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '操作时间',
  `userId` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '用户id',
  PRIMARY KEY (`operationLogId`)
) ENGINE=InnoDB AUTO_INCREMENT=463 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `permission`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `permission` (
  `permissionId` bigint NOT NULL AUTO_INCREMENT,
  `createTime` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建时间',
  `createUserId` bigint DEFAULT NULL COMMENT '创建用户id',
  `modifyTime` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '修改时间',
  `modifyUserId` bigint DEFAULT NULL COMMENT '修改用户id',
  `orderNum` int DEFAULT NULL COMMENT '次序',
  `parentId` bigint DEFAULT NULL COMMENT '父编号',
  `permissionCode` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '权限标识码',
  `permissionName` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '权限名称',
  `resourceType` int DEFAULT NULL COMMENT '资源类型',
  PRIMARY KEY (`permissionId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `picturefile`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `picturefile` (
  `pictureFileId` bigint NOT NULL AUTO_INCREMENT,
  `createTime` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建时间',
  `createUserId` bigint DEFAULT NULL COMMENT '创建用户id',
  `extendName` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '扩展名',
  `fileName` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '文件名',
  `fileSize` bigint DEFAULT NULL COMMENT '文件大小',
  `fileUrl` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '文件url',
  `modifyTime` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '修改时间',
  `modifyUserId` bigint DEFAULT NULL COMMENT '修改用户id',
  `storageType` int DEFAULT NULL COMMENT '存储类型',
  `userId` bigint DEFAULT NULL COMMENT '用户id',
  PRIMARY KEY (`pictureFileId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `recoveryfile`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `recoveryfile` (
  `recoveryFileId` bigint NOT NULL AUTO_INCREMENT,
  `deleteBatchNum` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '删除批次号',
  `deleteTime` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '删除时间',
  `userFileId` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '用户文件id',
  PRIMARY KEY (`recoveryFileId`),
  UNIQUE KEY `user_file_id_index3` (`userFileId`)
) ENGINE=InnoDB AUTO_INCREMENT=50 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `role`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `role` (
  `roleId` bigint NOT NULL AUTO_INCREMENT,
  `available` int DEFAULT NULL COMMENT '是否可用(0-不可用,1-可用)',
  `createTime` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建时间',
  `createUserId` bigint DEFAULT NULL COMMENT '创建用户id',
  `description` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '角色描述',
  `modifyTime` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '修改时间',
  `modifyUserId` bigint DEFAULT NULL COMMENT '修改用户id',
  `roleName` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '角色名',
  PRIMARY KEY (`roleId`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `role_permission`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `role_permission` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `permissionId` bigint DEFAULT NULL COMMENT '权限id',
  `roleId` bigint DEFAULT NULL COMMENT '角色id',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `share`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `share` (
  `shareId` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `endTime` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '失效时间',
  `extractionCode` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '提取码',
  `shareBatchNum` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '分享批次号',
  `shareStatus` int DEFAULT NULL COMMENT '分享状态(0正常,1已失效,2已撤销)',
  `shareTime` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '分享时间',
  `shareType` int DEFAULT NULL COMMENT '分享类型(0公共,1私密,2好友)',
  `userId` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '用户id',
  PRIMARY KEY (`shareId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `sharefile`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sharefile` (
  `shareFileId` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `shareBatchNum` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '分享批次号',
  `shareFilePath` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '分享文件路径',
  `userFileId` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '用户文件id',
  PRIMARY KEY (`shareFileId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `storage`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `storage` (
  `storageId` bigint NOT NULL AUTO_INCREMENT,
  `modifyTime` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '修改时间',
  `modifyUserId` bigint DEFAULT NULL COMMENT '修改用户id',
  `storageSize` bigint DEFAULT NULL COMMENT '占用存储大小',
  `totalStorageSize` bigint DEFAULT NULL COMMENT '总存储大小',
  `userId` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  PRIMARY KEY (`storageId`),
  UNIQUE KEY `userid_index` (`userId`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `storage_quota`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `storage_quota` (
  `quota_id` bigint NOT NULL AUTO_INCREMENT COMMENT '閰嶉?ID',
  `user_id` bigint NOT NULL COMMENT '鐢ㄦ埛ID',
  `total_quota` bigint NOT NULL DEFAULT '10737418240' COMMENT '鎬婚厤棰?瀛楄妭)',
  `used_quota` bigint NOT NULL DEFAULT '0' COMMENT '宸茬敤閰嶉?(瀛楄妭)',
  `create_time` varchar(25) DEFAULT NULL COMMENT '鍒涘缓鏃堕棿',
  `update_time` varchar(25) DEFAULT NULL COMMENT '鏇存柊鏃堕棿',
  PRIMARY KEY (`quota_id`),
  UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='瀛樺偍閰嶉?琛';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `sysparam`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sysparam` (
  `sysParamId` bigint NOT NULL AUTO_INCREMENT,
  `groupName` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `sysParamDesc` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `sysParamKey` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `sysParamValue` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  PRIMARY KEY (`sysParamId`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `system_config`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `system_config` (
  `config_id` bigint NOT NULL AUTO_INCREMENT COMMENT '閰嶇疆ID',
  `config_group` varchar(50) NOT NULL COMMENT '閰嶇疆鍒嗙粍',
  `config_key` varchar(100) NOT NULL COMMENT '閰嶇疆閿',
  `config_value` text COMMENT '閰嶇疆鍊',
  `config_desc` varchar(500) DEFAULT NULL COMMENT '閰嶇疆鎻忚堪',
  `create_time` varchar(25) DEFAULT NULL COMMENT '鍒涘缓鏃堕棿',
  `update_time` varchar(25) DEFAULT NULL COMMENT '鏇存柊鏃堕棿',
  PRIMARY KEY (`config_id`),
  UNIQUE KEY `uk_group_key` (`config_group`,`config_key`),
  KEY `idx_config_group` (`config_group`)
) ENGINE=InnoDB AUTO_INCREMENT=39 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='绯荤粺閰嶇疆琛';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `uploadtask`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `uploadtask` (
  `uploadTaskId` bigint NOT NULL AUTO_INCREMENT,
  `extendName` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '扩展名',
  `fileName` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '文件名称',
  `filePath` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '文件路径',
  `identifier` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT 'md5唯一标识',
  `uploadStatus` int DEFAULT NULL COMMENT '上传状态(1-成功,0-失败或未完成)',
  `uploadTime` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '上传时间',
  `userId` bigint DEFAULT NULL COMMENT '用户id',
  PRIMARY KEY (`uploadTaskId`)
) ENGINE=InnoDB AUTO_INCREMENT=30 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `uploadtaskdetail`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `uploadtaskdetail` (
  `uploadTaskDetailId` bigint NOT NULL AUTO_INCREMENT,
  `chunkNumber` int DEFAULT NULL COMMENT '当前分片数',
  `chunkSize` bigint DEFAULT NULL COMMENT '当前分片大小',
  `filePath` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '文件路径',
  `filename` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '文件名称',
  `identifier` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '文件md5唯一标识',
  `relativePath` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '文件相对路径',
  `totalChunks` int DEFAULT NULL COMMENT '文件总分片数',
  `totalSize` bigint DEFAULT NULL COMMENT '文件总大小',
  PRIMARY KEY (`uploadTaskDetailId`)
) ENGINE=InnoDB AUTO_INCREMENT=67 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `user`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
  `userId` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `addrArea` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '区',
  `addrCity` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '市',
  `addrProvince` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '省',
  `available` int DEFAULT NULL COMMENT '是否可用(0-不可用,1-可用)',
  `birthday` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '生日',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '邮箱',
  `role` varchar(20) COLLATE utf8mb4_general_ci DEFAULT 'patient' COMMENT '瑙掕壊(admin/doctor/patient)',
  `department` varchar(100) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鎵?睘绉戝?',
  `hospital` varchar(100) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鎵?睘鍖婚櫌',
  `status` varchar(20) COLLATE utf8mb4_general_ci DEFAULT 'active' COMMENT '鐘舵?(active/inactive)',
  `imageUrl` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '头像',
  `industry` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '行业',
  `intro` varchar(5000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '个人简介',
  `lastLoginTime` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '最后登录时间',
  `last_login_ip` varchar(50) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鏈?悗鐧诲綍IP',
  `modifyTime` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '修改时间',
  `modifyUserId` bigint DEFAULT NULL COMMENT '修改用户id',
  `password` varchar(35) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '密码',
  `real_name` varchar(50) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鐪熷疄濮撳悕',
  `position` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '地区',
  `registerTime` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '注册时间',
  `salt` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '盐',
  `sex` varchar(3) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '性别',
  `telephone` varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '手机号',
  `username` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '用户名',
  `wxOpenId` varchar(28) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT 'open id',
  `lastLoginIp` varchar(50) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '最后登录IP',
  `realName` varchar(50) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '真实姓名',
  PRIMARY KEY (`userId`),
  KEY `idx_role` (`role`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `user_role`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_role` (
  `userRoleId` bigint NOT NULL AUTO_INCREMENT,
  `roleId` bigint DEFAULT NULL,
  `userId` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  PRIMARY KEY (`userRoleId`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `userfile`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `userfile` (
  `user_file_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `create_time` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建时间',
  `create_user_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建用户id',
  `delete_batch_num` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '删除批次号',
  `is_starred` tinyint(1) DEFAULT '0' COMMENT '鏄?惁鏀惰棌',
  `is_shared` tinyint(1) DEFAULT '0' COMMENT '鏄?惁宸插垎浜',
  `delete_flag` int DEFAULT NULL COMMENT '删除标识(0-未删除，1-已删除)',
  `delete_time` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '删除时间',
  `extend_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT '' COMMENT '扩展名',
  `file_category` varchar(50) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鏂囦欢鍒嗙被',
  `file_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '文件id',
  `file_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '文件名',
  `file_path` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '文件路径',
  `is_dir` int DEFAULT NULL COMMENT '是否是目录(0-否,1-是)',
  `modify_time` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '修改时间',
  `modify_user_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '修改用户id',
  `upload_time` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '修改时间',
  `user_id` bigint DEFAULT NULL COMMENT '用户id',
  `ragflow_file_id` varchar(32) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT 'RAGFlow 文件 ID',
  `ragflow_parent_id` varchar(32) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT 'RAGFlow 父文件夹 ID',
  PRIMARY KEY (`user_file_id`),
  UNIQUE KEY `fileindex` (`user_id`,`file_path`,`file_name`,`extend_name`,`delete_flag`,`is_dir`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `userlogininfo`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `userlogininfo` (
  `userLoginId` bigint NOT NULL AUTO_INCREMENT,
  `userId` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '用户id',
  `userloginDate` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '用户登录日期',
  PRIMARY KEY (`userLoginId`)
) ENGINE=InnoDB AUTO_INCREMENT=532 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-03-18 14:46:38
