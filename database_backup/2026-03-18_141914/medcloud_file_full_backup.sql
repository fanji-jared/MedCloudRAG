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
-- Dumping data for table `chat_history`
--

LOCK TABLES `chat_history` WRITE;
/*!40000 ALTER TABLE `chat_history` DISABLE KEYS */;
/*!40000 ALTER TABLE `chat_history` ENABLE KEYS */;
UNLOCK TABLES;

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
-- Dumping data for table `chat_session`
--

LOCK TABLES `chat_session` WRITE;
/*!40000 ALTER TABLE `chat_session` DISABLE KEYS */;
/*!40000 ALTER TABLE `chat_session` ENABLE KEYS */;
UNLOCK TABLES;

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
-- Dumping data for table `commonfile`
--

LOCK TABLES `commonfile` WRITE;
/*!40000 ALTER TABLE `commonfile` DISABLE KEYS */;
/*!40000 ALTER TABLE `commonfile` ENABLE KEYS */;
UNLOCK TABLES;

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
-- Dumping data for table `file`
--

LOCK TABLES `file` WRITE;
/*!40000 ALTER TABLE `file` DISABLE KEYS */;
INSERT INTO `file` VALUES ('2031793843087093760','2026-03-12 02:06:15','3',294161,1,'files/file/2031793842835435520/系统开发类论文撰写说明.docx','14d185725156df843cb714b672b0b9fa',NULL,NULL,2),('2033002538592641024','2026-03-15 10:09:11','1',7471,1,'files/file/2033002537942523904/frp穿透配置.md','209480096d1dce544b03309b81c0e5de',NULL,NULL,2),('2033071534377586688','2026-03-15 14:43:21','1',319,1,'files/file/2033071533958156288/sample-1.csv','b9de0d237457dc0a0cfa846c8499a774',NULL,NULL,2),('2033071542313209856','2026-03-15 14:43:22','1',6553,1,'files/file/2033071542137049088/sample-1.html','8fd223125312fbeac0c57d76a44e1c38',NULL,NULL,2),('2033071542980104192','2026-03-15 14:43:23','1',2367,1,'files/file/2033071542703280128/sample-1.json','f0185dd24e9f239821a250c0cddb9c11',NULL,NULL,2),('2033071550886367232','2026-03-15 14:43:25','1',127365,1,'files/file/2033071550609543168/前端后端 开发实习-简洁.pdf','fe03f5e8c568eaedd81bbdda6f1ec61e',NULL,NULL,2),('2033071554740932608','2026-03-15 14:43:25','1',1051083,1,'files/file/2033071554577354752/电子签名.psd','5e7bc2c324d29ba4ad878afcb1be1a35',NULL,NULL,2),('2033957354231840768','2026-03-18 01:23:17','1',5963,1,'files/2fbac4671b0211f1a031e298dcbb4c0b/论文提纲11-25.md','1fb3ec9ef07c40ff9eb72e1ff10b42cc',NULL,NULL,2);
/*!40000 ALTER TABLE `file` ENABLE KEYS */;
UNLOCK TABLES;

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
-- Dumping data for table `file_metadata`
--

LOCK TABLES `file_metadata` WRITE;
/*!40000 ALTER TABLE `file_metadata` DISABLE KEYS */;
INSERT INTO `file_metadata` VALUES (1,'2031680746829725696','568858','口几乎',NULL,NULL,'没问题','2026-03-14','神经科',NULL,'',NULL,NULL,'病历','2026-03-13 19:50:43','2026-03-13 21:41:41'),(2,'2031793842835435520','','',NULL,NULL,'','','',NULL,'',NULL,'__ERROR___ CONNECTION_ERROR - litellm.APIConnectionError_ Ollama_chatException - Cannot connect to host 192.168.1.15_11434 ssl_default [Connect call failed (\'192.168.1.15\', 11434)] LiteLLM Retried_ 5 times','其他','2026-03-14 18:07:48','2026-03-14 18:47:20'),(3,'2032982875003445248','','',NULL,NULL,'','','',NULL,'',NULL,'处方','处方','2026-03-15 08:55:41','2026-03-15 09:54:25'),(4,'2033002537942523904','','',NULL,NULL,'','','',NULL,'',NULL,NULL,'检查报告','2026-03-15 10:54:19','2026-03-15 10:54:19');
/*!40000 ALTER TABLE `file_metadata` ENABLE KEYS */;
UNLOCK TABLES;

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
-- Dumping data for table `file_summary`
--

LOCK TABLES `file_summary` WRITE;
/*!40000 ALTER TABLE `file_summary` DISABLE KEYS */;
/*!40000 ALTER TABLE `file_summary` ENABLE KEYS */;
UNLOCK TABLES;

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
-- Dumping data for table `file_sync_record`
--

LOCK TABLES `file_sync_record` WRITE;
/*!40000 ALTER TABLE `file_sync_record` DISABLE KEYS */;
/*!40000 ALTER TABLE `file_sync_record` ENABLE KEYS */;
UNLOCK TABLES;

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
-- Dumping data for table `fileclassification`
--

LOCK TABLES `fileclassification` WRITE;
/*!40000 ALTER TABLE `fileclassification` DISABLE KEYS */;
INSERT INTO `fileclassification` VALUES (1,'bmp',1),(2,'jpg',1),(3,'png',1),(4,'tif',1),(5,'gif',1),(6,'jpeg',1),(7,'doc',2),(8,'docx',2),(9,'docm',2),(10,'dot',2),(11,'dotx',2),(12,'dotm',2),(13,'odt',2),(14,'fodt',2),(15,'ott',2),(16,'rtf',2),(17,'txt',2),(18,'html',2),(19,'htm',2),(20,'mht',2),(21,'xml',2),(22,'pdf',2),(23,'djvu',2),(24,'fb2',2),(25,'epub',2),(26,'xps',2),(27,'xls',2),(28,'xlsx',2),(29,'xlsm',2),(30,'xlt',2),(31,'xltx',2),(32,'xltm',2),(33,'ods',2),(34,'fods',2),(35,'ots',2),(36,'csv',2),(37,'pps',2),(38,'ppsx',2),(39,'ppsm',2),(40,'ppt',2),(41,'pptx',2),(42,'pptm',2),(43,'pot',2),(44,'potx',2),(45,'potm',2),(46,'odp',2),(47,'fodp',2),(48,'otp',2),(49,'hlp',2),(50,'wps',2),(51,'java',2),(52,'js',2),(53,'css',2),(54,'json',2),(55,'avi',3),(56,'mp4',3),(57,'mpg',3),(58,'mov',3),(59,'swf',3),(60,'wav',4),(61,'aif',4),(62,'au',4),(63,'mp3',4),(64,'ram',4),(65,'wma',4),(66,'mmf',4),(67,'amr',4),(68,'aac',4),(69,'flac',4),(70,'md',2),(71,'markdown',2);
/*!40000 ALTER TABLE `fileclassification` ENABLE KEYS */;
UNLOCK TABLES;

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
-- Dumping data for table `fileextend`
--

LOCK TABLES `fileextend` WRITE;
/*!40000 ALTER TABLE `fileextend` DISABLE KEYS */;
INSERT INTO `fileextend` VALUES ('aac',NULL,NULL),('aif',NULL,NULL),('amr',NULL,NULL),('au',NULL,NULL),('avi',NULL,NULL),('bmp',NULL,NULL),('css',NULL,NULL),('csv',NULL,NULL),('djvu',NULL,NULL),('doc',NULL,NULL),('docm',NULL,NULL),('docx',NULL,NULL),('dot',NULL,NULL),('dotm',NULL,NULL),('dotx',NULL,NULL),('epub',NULL,NULL),('fb2',NULL,NULL),('flac',NULL,NULL),('fodp',NULL,NULL),('fods',NULL,NULL),('fodt',NULL,NULL),('gif',NULL,NULL),('hlp',NULL,NULL),('htm',NULL,NULL),('html',NULL,NULL),('java',NULL,NULL),('jpeg',NULL,NULL),('jpg',NULL,NULL),('js',NULL,NULL),('json',NULL,NULL),('mht',NULL,NULL),('mmf',NULL,NULL),('mov',NULL,NULL),('mp3',NULL,NULL),('mp4',NULL,NULL),('mpg',NULL,NULL),('odp',NULL,NULL),('ods',NULL,NULL),('odt',NULL,NULL),('otp',NULL,NULL),('ots',NULL,NULL),('ott',NULL,NULL),('pdf',NULL,NULL),('png',NULL,NULL),('pot',NULL,NULL),('potm',NULL,NULL),('potx',NULL,NULL),('pps',NULL,NULL),('ppsm',NULL,NULL),('ppsx',NULL,NULL),('ppt',NULL,NULL),('pptm',NULL,NULL),('pptx',NULL,NULL),('ram',NULL,NULL),('rtf',NULL,NULL),('swf',NULL,NULL),('tif',NULL,NULL),('txt',NULL,NULL),('wav',NULL,NULL),('wma',NULL,NULL),('wps',NULL,NULL),('xls',NULL,NULL),('xlsm',NULL,NULL),('xlsx',NULL,NULL),('xlt',NULL,NULL),('xltm',NULL,NULL),('xltx',NULL,NULL),('xml',NULL,NULL),('xps',NULL,NULL);
/*!40000 ALTER TABLE `fileextend` ENABLE KEYS */;
UNLOCK TABLES;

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
-- Dumping data for table `filepermission`
--

LOCK TABLES `filepermission` WRITE;
/*!40000 ALTER TABLE `filepermission` DISABLE KEYS */;
/*!40000 ALTER TABLE `filepermission` ENABLE KEYS */;
UNLOCK TABLES;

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
-- Dumping data for table `filetype`
--

LOCK TABLES `filetype` WRITE;
/*!40000 ALTER TABLE `filetype` DISABLE KEYS */;
INSERT INTO `filetype` VALUES (0,'全部',NULL),(1,'图片',NULL),(2,'文档',NULL),(3,'视频',NULL),(4,'音乐',NULL),(5,'其他',NULL);
/*!40000 ALTER TABLE `filetype` ENABLE KEYS */;
UNLOCK TABLES;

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
-- Dumping data for table `hibernate_sequence`
--

LOCK TABLES `hibernate_sequence` WRITE;
/*!40000 ALTER TABLE `hibernate_sequence` DISABLE KEYS */;
INSERT INTO `hibernate_sequence` VALUES (1);
/*!40000 ALTER TABLE `hibernate_sequence` ENABLE KEYS */;
UNLOCK TABLES;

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
-- Dumping data for table `image`
--

LOCK TABLES `image` WRITE;
/*!40000 ALTER TABLE `image` DISABLE KEYS */;
INSERT INTO `image` VALUES (1,'2003739368649138176',2544,1888),(2,'2003836847042338816',5262,13603),(3,'2004218343796346880',2544,1888),(4,'2022858033469235200',717,1729),(5,'2022858348541157376',2544,1888),(6,'2022870798749573120',717,1729),(7,'2027680860843479040',311,323),(8,'2030920774944563200',717,1729),(9,'2033071553239371776',717,1729);
/*!40000 ALTER TABLE `image` ENABLE KEYS */;
UNLOCK TABLES;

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
-- Dumping data for table `kb_file_association`
--

LOCK TABLES `kb_file_association` WRITE;
/*!40000 ALTER TABLE `kb_file_association` DISABLE KEYS */;
INSERT INTO `kb_file_association` VALUES (1,'2026-03-15 01:07:32','InputStream must not be null','6e4f6aec70f64353b36b948d6968d5d5',NULL,'failed',NULL,'2026-03-15 01:07:32','2031793465759117312',NULL,NULL),(2,'2026-03-15 16:19:24',NULL,'068b1c447f664668bde0c841542be8f4','31274ba8c77340abba94faaddca5886f','indexed','2026-03-15 16:19:24','2026-03-15 16:19:24','2033002537942523904',NULL,'2026-03-15 16:19:24'),(3,'2026-03-15 16:23:10',NULL,'6e4f6aec70f64353b36b948d6968d5d5','12d3117770e54f2ab1832fb84a50ba86','indexed','2026-03-15 16:23:11','2026-03-15 16:23:10','2033002537942523904',NULL,'2026-03-15 16:23:11'),(4,'2026-03-15 16:23:11',NULL,'6e4f6aec70f64353b36b948d6968d5d5','179e1804f6664436964ac2333b587c41','indexed','2026-03-15 16:23:11','2026-03-15 16:23:11','2033096462472589312',NULL,'2026-03-15 16:23:11'),(5,'2026-03-15 16:23:38',NULL,'068b1c447f664668bde0c841542be8f4','d09b763cd94846cabf76fdf812ea4f1a','indexed','2026-03-15 16:23:38','2026-03-15 16:23:38','2033096462472589312',NULL,'2026-03-15 16:23:38');
/*!40000 ALTER TABLE `kb_file_association` ENABLE KEYS */;
UNLOCK TABLES;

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
-- Dumping data for table `kb_permission`
--

LOCK TABLES `kb_permission` WRITE;
/*!40000 ALTER TABLE `kb_permission` DISABLE KEYS */;
INSERT INTO `kb_permission` VALUES (3,'6e4f6aec70f64353b36b948d6968d5d5','3','1','read',NULL,'','2026-03-15 10:56:02','2026-03-15 10:56:02');
/*!40000 ALTER TABLE `kb_permission` ENABLE KEYS */;
UNLOCK TABLES;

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
-- Dumping data for table `knowledge_base`
--

LOCK TABLES `knowledge_base` WRITE;
/*!40000 ALTER TABLE `knowledge_base` DISABLE KEYS */;
INSERT INTO `knowledge_base` VALUES ('068b1c447f664668bde0c841542be8f4','公开知识库','公开知识库测试','1','public','ready',0,0,0,'general','text-embedding-ada-002',NULL,5,512,50,'5ecafe321dce11f198792e1b4bdf834a','2026-03-12 12:46:01','2026-03-15 16:23:38'),('6e4f6aec70f64353b36b948d6968d5d5','77697','7868658','1','private','ready',0,0,0,'general','text-embedding-ada-002',NULL,5,512,50,'7f06d5731d6211f1a1a5e6d5053dc67a','2026-03-11 23:53:49','2026-03-15 16:23:11');
/*!40000 ALTER TABLE `knowledge_base` ENABLE KEYS */;
UNLOCK TABLES;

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
-- Dumping data for table `model_config`
--

LOCK TABLES `model_config` WRITE;
/*!40000 ALTER TABLE `model_config` DISABLE KEYS */;
/*!40000 ALTER TABLE `model_config` ENABLE KEYS */;
UNLOCK TABLES;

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
-- Dumping data for table `music`
--

LOCK TABLES `music` WRITE;
/*!40000 ALTER TABLE `music` DISABLE KEYS */;
INSERT INTO `music` VALUES (2022859785971081216,'','',NULL,'','','',NULL,'',2022859785899778048,'','',NULL,NULL,'',NULL,58,NULL,'2018'),(2022870854793863168,'','',NULL,'','','',NULL,'',2022870854655451136,'','',NULL,NULL,'',NULL,58,NULL,'2018');
/*!40000 ALTER TABLE `music` ENABLE KEYS */;
UNLOCK TABLES;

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
-- Dumping data for table `notice`
--

LOCK TABLES `notice` WRITE;
/*!40000 ALTER TABLE `notice` DISABLE KEYS */;
/*!40000 ALTER TABLE `notice` ENABLE KEYS */;
UNLOCK TABLES;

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
-- Dumping data for table `operation_log`
--

LOCK TABLES `operation_log` WRITE;
/*!40000 ALTER TABLE `operation_log` DISABLE KEYS */;
/*!40000 ALTER TABLE `operation_log` ENABLE KEYS */;
UNLOCK TABLES;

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
-- Dumping data for table `operationlog`
--

LOCK TABLES `operationlog` WRITE;
/*!40000 ALTER TABLE `operationlog` DISABLE KEYS */;
INSERT INTO `operationlog` VALUES (1,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2025-12-24 16:05:57','1'),(2,'操作成功',NULL,'创建文件夹',NULL,3,'POST','/file/createFold','成功','文件接口','127.0.0.1','2025-12-24 16:06:55','1'),(3,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2025-12-24 16:07:47','1'),(4,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2025-12-24 16:07:47','1'),(5,'操作成功',NULL,'分享文件',NULL,3,'POST','/share/sharefile','成功','文件分享','127.0.0.1','2025-12-24 17:42:22','1'),(6,'操作成功',NULL,'分享文件',NULL,3,'POST','/share/sharefile','成功','文件分享','127.0.0.1','2025-12-24 17:42:57','1'),(7,'操作成功',NULL,'保存分享文件',NULL,3,'POST','/share/savesharefile','成功','文件分享','127.0.0.1','2025-12-24 17:43:13','1'),(8,'操作成功',NULL,'批量删除文件',NULL,3,'POST','/file/batchdeletefile','成功','文件接口','127.0.0.1','2025-12-24 17:43:33','1'),(9,'操作成功',NULL,'批量删除文件',NULL,3,'POST','/file/batchdeletefile','成功','文件接口','127.0.0.1','2025-12-24 17:43:39','1'),(10,'操作成功',NULL,'批量删除回收文件',NULL,3,'POST','/recoveryfile/batchdelete','成功','回收站文件接口','127.0.0.1','2025-12-24 17:43:45','1'),(11,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2025-12-24 22:35:05','1'),(12,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2025-12-24 22:35:05','1'),(13,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2025-12-24 22:35:05','1'),(14,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2025-12-24 22:35:06','1'),(15,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2025-12-24 22:35:06','1'),(16,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2025-12-24 22:35:08','1'),(17,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2025-12-25 23:16:37','1'),(18,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2025-12-25 23:49:22','1'),(19,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2025-12-25 23:51:00','1'),(20,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2025-12-25 23:51:04','1'),(21,'操作成功',NULL,'删除文件',NULL,3,'POST','/file/deletefile','成功','文件接口','127.0.0.1','2025-12-25 23:51:09','1'),(22,'操作成功',NULL,'删除文件',NULL,3,'POST','/file/deletefile','成功','文件接口','127.0.0.1','2025-12-25 23:51:15','1'),(23,'操作成功',NULL,'删除回收文件',NULL,3,'POST','/recoveryfile/deleterecoveryfile','成功','回收站文件接口','127.0.0.1','2025-12-25 23:55:45','1'),(24,'操作成功',NULL,'删除回收文件',NULL,3,'POST','/recoveryfile/deleterecoveryfile','成功','回收站文件接口','127.0.0.1','2025-12-25 23:55:48','1'),(25,'操作成功',NULL,'删除文件',NULL,3,'POST','/file/deletefile','成功','文件接口','127.0.0.1','2025-12-26 00:17:54','1'),(26,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2025-12-26 00:18:49','1'),(27,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2025-12-26 00:18:50','1'),(28,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2025-12-26 00:18:53','1'),(29,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2025-12-26 00:35:25','1'),(30,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2025-12-26 00:41:46','1'),(31,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2025-12-26 00:42:20','1'),(32,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2025-12-26 00:47:25','1'),(33,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2025-12-26 00:48:23','1'),(34,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2025-12-26 00:48:27','1'),(35,'操作成功',NULL,'删除文件',NULL,3,'POST','/file/deletefile','成功','文件接口','127.0.0.1','2025-12-26 00:48:33','1'),(36,'操作成功',NULL,'删除文件',NULL,3,'POST','/file/deletefile','成功','文件接口','127.0.0.1','2025-12-26 00:48:38','1'),(37,'操作成功',NULL,'删除文件',NULL,3,'POST','/file/deletefile','成功','文件接口','127.0.0.1','2025-12-26 00:48:42','1'),(38,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2025-12-26 00:49:07','1'),(39,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2025-12-26 00:49:07','1'),(40,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2025-12-26 00:49:07','1'),(41,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2025-12-26 00:49:07','1'),(42,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2025-12-26 00:49:08','1'),(43,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2025-12-26 00:49:18','1'),(44,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2025-12-26 00:49:18','1'),(45,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-02-08 16:24:07','1'),(46,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-02-08 16:57:19','1'),(47,'操作成功',NULL,'删除回收文件',NULL,3,'POST','/recoveryfile/deleterecoveryfile','成功','回收站文件接口','127.0.0.1','2026-02-08 18:27:51','1'),(48,'操作成功',NULL,'删除回收文件',NULL,3,'POST','/recoveryfile/deleterecoveryfile','成功','回收站文件接口','127.0.0.1','2026-02-08 18:27:55','1'),(49,'操作成功',NULL,'删除回收文件',NULL,3,'POST','/recoveryfile/deleterecoveryfile','成功','回收站文件接口','127.0.0.1','2026-02-08 18:27:59','1'),(50,'操作成功',NULL,'删除回收文件',NULL,3,'POST','/recoveryfile/deleterecoveryfile','成功','回收站文件接口','127.0.0.1','2026-02-08 18:28:02','1'),(51,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-08 18:28:41','1'),(52,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-02-08 19:37:08','1'),(53,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-02-08 20:11:00','1'),(54,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-02-08 20:27:48','1'),(55,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-02-08 20:28:17','1'),(56,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-08 20:50:06','1'),(57,'操作成功',NULL,'创建文件夹',NULL,3,'POST','/file/createFold','成功','文件接口','127.0.0.1','2026-02-08 23:18:34','1'),(58,'操作成功',NULL,'文件移动',NULL,3,'POST','/file/movefile','成功','文件接口','127.0.0.1','2026-02-08 23:18:37','1'),(59,'手机号或密码错误！',NULL,'用户登录',NULL,3,'GET','/user/login','失败','用户管理','127.0.0.1','2026-02-15 10:05:17',''),(60,'手机号或密码错误！',NULL,'用户登录',NULL,3,'GET','/user/login','失败','用户管理','127.0.0.1','2026-02-15 10:05:32',''),(61,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-02-15 10:05:45','1'),(62,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:07:53','1'),(63,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:09:18','1'),(64,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:09:22','1'),(65,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:12:28','1'),(66,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:13:06','1'),(67,'操作成功',NULL,'删除文件',NULL,3,'POST','/file/deletefile','成功','文件接口','127.0.0.1','2026-02-15 10:18:12','1'),(68,'操作成功',NULL,'删除文件',NULL,3,'POST','/file/deletefile','成功','文件接口','127.0.0.1','2026-02-15 10:18:14','1'),(69,'操作成功',NULL,'删除文件',NULL,3,'POST','/file/deletefile','成功','文件接口','127.0.0.1','2026-02-15 10:18:19','1'),(70,'操作成功',NULL,'删除文件',NULL,3,'POST','/file/deletefile','成功','文件接口','127.0.0.1','2026-02-15 10:18:23','1'),(71,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:18:32','1'),(72,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:18:32','1'),(73,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:19:47','1'),(74,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:19:47','1'),(75,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:19:47','1'),(76,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:19:47','1'),(77,'操作成功',NULL,'上传文件',NULL,3,NULL,NULL,'成功','文件传输接口',NULL,'2026-02-15 10:19:47','1'),(78,'操作成功',NULL,'删除回收文件',NULL,3,'POST','/recoveryfile/deleterecoveryfile','成功','回收站文件接口','127.0.0.1','2026-02-15 10:20:04','1'),(79,'操作成功',NULL,'删除回收文件',NULL,3,'POST','/recoveryfile/deleterecoveryfile','成功','回收站文件接口','127.0.0.1','2026-02-15 10:20:07','1'),(80,'操作成功',NULL,'删除回收文件',NULL,3,'POST','/recoveryfile/deleterecoveryfile','成功','回收站文件接口','127.0.0.1','2026-02-15 10:20:09','1'),(81,'操作成功',NULL,'删除回收文件',NULL,3,'POST','/recoveryfile/deleterecoveryfile','成功','回收站文件接口','127.0.0.1','2026-02-15 10:20:12','1'),(82,'操作成功',NULL,'删除文件',NULL,3,'POST','/file/deletefile','成功','文件接口','127.0.0.1','2026-02-15 10:20:27','1'),(83,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:30','1'),(84,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:30','1'),(85,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:30','1'),(86,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:30','1'),(87,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:30','1'),(88,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:30','1'),(89,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:41','1'),(90,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:41','1'),(91,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:41','1'),(92,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:41','1'),(93,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:42','1'),(94,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:42','1'),(95,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:42','1'),(96,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:42','1'),(97,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:42','1'),(98,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:42','1'),(99,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:43','1'),(100,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:43','1'),(101,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:43','1'),(102,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:43','1'),(103,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:43','1'),(104,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:43','1'),(105,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:43','1'),(106,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:43','1'),(107,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:43','1'),(108,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:43','1'),(109,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:44','1'),(110,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:44','1'),(111,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:44','1'),(112,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:44','1'),(113,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:44','1'),(114,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:44','1'),(115,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:44','1'),(116,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:44','1'),(117,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:44','1'),(118,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:45','1'),(119,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:45','1'),(120,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:45','1'),(121,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:45','1'),(122,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 10:25:45','1'),(123,'操作成功',NULL,'删除文件',NULL,3,'POST','/file/deletefile','成功','文件接口','127.0.0.1','2026-02-15 10:27:05','1'),(124,'操作成功',NULL,'删除文件',NULL,3,'POST','/file/deletefile','成功','文件接口','127.0.0.1','2026-02-15 10:27:08','1'),(125,'操作成功',NULL,'删除回收文件',NULL,3,'POST','/recoveryfile/deleterecoveryfile','成功','回收站文件接口','127.0.0.1','2026-02-15 10:27:13','1'),(126,'操作成功',NULL,'删除回收文件',NULL,3,'POST','/recoveryfile/deleterecoveryfile','成功','回收站文件接口','127.0.0.1','2026-02-15 10:27:15','1'),(127,'操作成功',NULL,'删除回收文件',NULL,3,'POST','/recoveryfile/deleterecoveryfile','成功','回收站文件接口','127.0.0.1','2026-02-15 10:27:18','1'),(128,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:15','1'),(129,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:16','1'),(130,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:29','1'),(131,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:29','1'),(132,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:29','1'),(133,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:29','1'),(134,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:29','1'),(135,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:29','1'),(136,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:30','1'),(137,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:30','1'),(138,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:30','1'),(139,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:30','1'),(140,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:30','1'),(141,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:30','1'),(142,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:30','1'),(143,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:30','1'),(144,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:30','1'),(145,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:30','1'),(146,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:31','1'),(147,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:31','1'),(148,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:31','1'),(149,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:31','1'),(150,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:31','1'),(151,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:31','1'),(152,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:32','1'),(153,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:32','1'),(154,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:32','1'),(155,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:32','1'),(156,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:32','1'),(157,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:32','1'),(158,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:33','1'),(159,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:33','1'),(160,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:33','1'),(161,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:33','1'),(162,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:33','1'),(163,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:33','1'),(164,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:33','1'),(165,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:33','1'),(166,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:34','1'),(167,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:34','1'),(168,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:34','1'),(169,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:34','1'),(170,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:09:34','1'),(171,'操作成功',NULL,'删除文件',NULL,3,'POST','/file/deletefile','成功','文件接口','127.0.0.1','2026-02-15 11:11:51','1'),(172,'操作成功',NULL,'删除文件',NULL,3,'POST','/file/deletefile','成功','文件接口','127.0.0.1','2026-02-15 11:11:55','1'),(173,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:12:05','1'),(174,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:12:17','1'),(175,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:12:17','1'),(176,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:12:17','1'),(177,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:12:17','1'),(178,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:12:17','1'),(179,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:12:17','1'),(180,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:12:17','1'),(181,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:12:18','1'),(182,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:12:18','1'),(183,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:12:18','1'),(184,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-15 11:12:18','1'),(185,'操作成功',NULL,'删除文件',NULL,3,'POST','/file/deletefile','成功','文件接口','127.0.0.1','2026-02-15 11:12:42','1'),(186,'操作成功',NULL,'分享文件',NULL,3,'POST','/share/sharefile','成功','文件分享','127.0.0.1','2026-02-15 11:13:04','1'),(187,'手机号或密码错误！',NULL,'用户登录',NULL,3,'GET','/user/login','失败','用户管理','127.0.0.1','2026-02-26 01:59:45',''),(188,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-02-26 02:00:10','1'),(189,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-02-26 02:02:07','1'),(190,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-02-26 02:16:09','1'),(191,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-02-26 02:17:26','1'),(192,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-02-26 02:17:47','1'),(193,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-02-26 02:19:33','1'),(194,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-02-26 02:21:49','1'),(195,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-02-26 15:00:51','1'),(196,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-02-26 15:06:23','1'),(197,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-02-26 15:08:11','1'),(198,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-02-26 15:09:07','1'),(199,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-02-26 15:27:59','1'),(200,'操作成功',NULL,'批量删除文件',NULL,3,'POST','/file/batchdeletefile','成功','文件接口','127.0.0.1','2026-02-26 19:13:54','1'),(201,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-26 19:14:06','1'),(202,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-26 19:14:06','1'),(203,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-26 19:14:06','1'),(204,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-26 19:14:06','1'),(205,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-26 19:14:06','1'),(206,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-26 19:14:06','1'),(207,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-26 19:14:06','1'),(208,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-26 19:14:07','1'),(209,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-26 19:14:07','1'),(210,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-26 19:14:07','1'),(211,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-26 19:14:07','1'),(212,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-02-28 17:41:58','1'),(213,'操作成功',NULL,'批量删除文件',NULL,3,'POST','/file/batchdeletefile','成功','文件接口','127.0.0.1','2026-02-28 17:42:20','1'),(214,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-28 17:42:43','1'),(215,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-02-28 17:42:44','1'),(216,'手机号或密码错误！',NULL,'用户登录',NULL,3,'GET','/user/login','失败','用户管理','127.0.0.1','2026-02-28 18:16:22',''),(217,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-02-28 18:16:35','1'),(218,'操作成功',NULL,'批量删除回收文件',NULL,3,'POST','/recoveryfile/batchdelete','成功','回收站文件接口','127.0.0.1','2026-02-28 18:37:40','1'),(219,'手机号或密码错误！',NULL,'用户登录',NULL,3,'GET','/user/login','失败','用户管理','127.0.0.1','2026-03-02 02:05:21',''),(220,'手机号或密码错误！',NULL,'用户登录',NULL,3,'GET','/user/login','失败','用户管理','127.0.0.1','2026-03-02 02:06:18',''),(221,'手机号或密码错误！',NULL,'用户登录',NULL,3,'GET','/user/login','失败','用户管理','127.0.0.1','2026-03-02 02:06:36',''),(222,'手机号或密码错误！',NULL,'用户登录',NULL,3,'GET','/user/login','失败','用户管理','127.0.0.1','2026-03-02 02:06:43',''),(223,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-03-02 02:06:55','1'),(224,'手机号或密码错误！',NULL,'用户登录',NULL,3,'GET','/user/login','失败','用户管理','127.0.0.1','2026-03-02 02:08:31',''),(225,'手机号或密码错误！',NULL,'用户登录',NULL,3,'GET','/user/login','失败','用户管理','127.0.0.1','2026-03-02 02:10:07',''),(226,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-03-02 02:10:23','1'),(227,'手机号或密码错误！',NULL,'用户登录',NULL,3,'GET','/user/login','失败','用户管理','127.0.0.1','2026-03-02 02:10:55',''),(228,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-03-02 02:14:23','1'),(229,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-03-02 02:14:50','1'),(230,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-03-02 02:15:22','1'),(231,'手机号或密码错误！',NULL,'用户登录',NULL,3,'GET','/user/login','失败','用户管理','127.0.0.1','2026-03-02 02:15:39',''),(232,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-03-02 02:15:49','1'),(233,'操作成功',NULL,'删除文件',NULL,3,'POST','/file/deletefile','成功','文件接口','127.0.0.1','2026-03-02 02:16:08','1'),(234,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-02 02:29:49','1'),(235,'手机号或密码错误！',NULL,'用户登录',NULL,3,'GET','/user/login','失败','用户管理','127.0.0.1','2026-03-07 00:53:42',''),(236,'手机号或密码错误！',NULL,'用户登录',NULL,3,'GET','/user/login','失败','用户管理','127.0.0.1','2026-03-07 00:53:55',''),(237,'手机号或密码错误！',NULL,'用户登录',NULL,3,'GET','/user/login','失败','用户管理','127.0.0.1','2026-03-07 00:54:47',''),(238,'手机号或密码错误！',NULL,'用户登录',NULL,3,'GET','/user/login','失败','用户管理','127.0.0.1','2026-03-07 00:54:53',''),(239,'手机号或密码错误！',NULL,'用户登录',NULL,3,'GET','/user/login','失败','用户管理','127.0.0.1','2026-03-07 01:01:36',''),(240,'手机号或密码错误！',NULL,'用户登录',NULL,3,'GET','/user/login','失败','用户管理','127.0.0.1','2026-03-07 01:01:48',''),(241,'手机号或密码错误！',NULL,'用户登录',NULL,3,'GET','/user/login','失败','用户管理','127.0.0.1','2026-03-07 01:07:11',''),(242,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','0:0:0:0:0:0:0:1','2026-03-07 01:12:31','1'),(243,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-03-07 01:14:26','1'),(244,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-03-07 01:14:27','1'),(245,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-03-07 22:12:55','1'),(246,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-03-09 01:48:23','1'),(247,'操作成功',NULL,'删除文件',NULL,3,'POST','/file/deletefile','成功','文件接口','127.0.0.1','2026-03-09 01:48:28','1'),(248,'操作成功',NULL,'删除回收文件',NULL,3,'POST','/recoveryfile/deleterecoveryfile','成功','回收站文件接口','127.0.0.1','2026-03-09 01:48:34','1'),(249,'操作成功',NULL,'删除回收文件',NULL,3,'POST','/recoveryfile/deleterecoveryfile','成功','回收站文件接口','127.0.0.1','2026-03-09 01:48:37','1'),(250,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-03-09 02:44:25','1'),(251,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-03-09 02:46:46','1'),(252,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-03-09 02:50:07','1'),(253,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-03-09 02:51:20','1'),(254,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-03-09 03:56:51','1'),(255,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-03-09 04:16:50','1'),(256,'手机号或密码错误！',NULL,'用户登录',NULL,3,'GET','/user/login','失败','用户管理','0:0:0:0:0:0:0:1','2026-03-09 04:19:37',''),(257,'手机号或密码错误！',NULL,'用户登录',NULL,3,'GET','/user/login','失败','用户管理','127.0.0.1','2026-03-09 04:20:53',''),(258,'手机号或密码错误！',NULL,'用户登录',NULL,3,'GET','/user/login','失败','用户管理','127.0.0.1','2026-03-09 04:21:10',''),(259,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-03-09 04:22:19','1'),(260,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-09 04:26:53','1'),(261,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-03-09 04:29:25','1'),(262,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-03-09 04:31:27','1'),(263,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-03-09 04:47:54','1'),(264,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-03-09 04:48:03','1'),(265,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-03-09 05:06:02','1'),(266,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-03-09 14:57:12','1'),(267,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-09 14:59:22','1'),(268,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-03-09 15:20:17','1'),(269,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-09 15:24:05','1'),(270,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-03-09 15:59:30','1'),(271,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-09 15:59:38','1'),(272,'操作成功',NULL,'极速上传',NULL,3,'GET','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-09 16:16:58','1'),(273,'操作成功',NULL,'上传文件',NULL,3,'POST','/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-09 16:17:00','1'),(274,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-03-09 17:18:49','1'),(275,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-03-10 03:03:55','1'),(276,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-03-10 03:45:34','1'),(277,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-03-10 04:07:57','1'),(278,'操作成功',NULL,'用户登录',NULL,3,'GET','/user/login','成功','用户管理','127.0.0.1','2026-03-10 04:32:07','1'),(279,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-10 11:40:53','1'),(280,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-10 13:52:58','1'),(281,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-10 15:42:58','1'),(282,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-10 15:55:31','1'),(283,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-11 00:35:14','1'),(284,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-11 00:58:16','1'),(285,'操作成功',NULL,'批量删除文件',NULL,3,'POST','/api/file/batchdeletefile','成功','文件接口','127.0.0.1','2026-03-11 01:25:28','1'),(286,'操作成功',NULL,'批量删除回收文件',NULL,3,'POST','/api/recoveryfile/batchdelete','成功','回收站文件接口','127.0.0.1','2026-03-11 01:29:50','1'),(287,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-11 01:42:00','1'),(288,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-11 01:43:49','1'),(289,'手机号或密码错误！',NULL,'用户登录',NULL,3,'GET','/api/user/login','失败','用户管理','127.0.0.1','2026-03-11 01:44:04',''),(290,'手机号或密码错误！',NULL,'用户登录',NULL,3,'GET','/api/user/login','失败','用户管理','0:0:0:0:0:0:0:1','2026-03-11 01:47:51',''),(291,'手机号或密码错误！',NULL,'用户登录',NULL,3,'GET','/api/user/login','失败','用户管理','0:0:0:0:0:0:0:1','2026-03-11 01:51:06',''),(292,'操作成功',NULL,'用户注册',NULL,3,'POST','/api/user/register','成功','用户管理','0:0:0:0:0:0:0:1','2026-03-11 01:53:46',''),(293,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','0:0:0:0:0:0:0:1','2026-03-11 01:54:12','2031428310584111104'),(294,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','0:0:0:0:0:0:0:1','2026-03-11 01:54:53','2'),(295,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','0:0:0:0:0:0:0:1','2026-03-11 01:55:08','3'),(296,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-11 02:03:43','1'),(297,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-11 02:04:54','1'),(298,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-11 02:10:31','1'),(299,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-11 02:11:23','3'),(300,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-11 02:13:11','2'),(301,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-11 02:14:02','1'),(302,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-11 02:23:39','1'),(303,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-11 02:41:31','1'),(304,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-11 02:52:24','1'),(305,'手机号或密码错误！',NULL,'用户登录',NULL,3,'GET','/api/user/login','失败','用户管理','0:0:0:0:0:0:0:1','2026-03-11 03:03:00',''),(306,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','0:0:0:0:0:0:0:1','2026-03-11 03:04:19','1'),(307,'操作成功',NULL,'用户注册',NULL,3,'POST','/api/user/register','成功','用户管理','0:0:0:0:0:0:0:1','2026-03-11 03:10:02',''),(308,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','0:0:0:0:0:0:0:1','2026-03-11 03:10:09','2031447506877542400'),(309,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','0:0:0:0:0:0:0:1','2026-03-11 03:11:08','1'),(310,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','0:0:0:0:0:0:0:1','2026-03-11 03:18:28','1'),(311,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','0:0:0:0:0:0:0:1','2026-03-11 03:18:55','1'),(312,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','0:0:0:0:0:0:0:1','2026-03-11 03:19:27','1'),(313,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-11 03:27:14','1'),(314,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-11 15:52:58','1'),(315,'手机号或密码错误！',NULL,'用户登录',NULL,3,'GET','/api/user/login','失败','用户管理','0:0:0:0:0:0:0:1','2026-03-11 17:28:21',''),(316,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','0:0:0:0:0:0:0:1','2026-03-11 17:28:55','1'),(317,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','0:0:0:0:0:0:0:1','2026-03-11 17:32:32','1'),(318,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','0:0:0:0:0:0:0:1','2026-03-11 17:36:31','1'),(319,'操作成功',NULL,'极速上传',NULL,3,'GET','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-11 18:36:46','1'),(320,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-11 18:36:51','1'),(321,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-11 20:55:39','1'),(322,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-11 21:57:25','1'),(323,'{storageQuota=10737418240}',1,'更新用户配额','admin',3,NULL,NULL,'success',NULL,'127.0.0.1','2026-03-11 21:58:28','1'),(324,'{storageQuota=10737418240}',1,'更新用户配额','admin',3,NULL,NULL,'success',NULL,'127.0.0.1','2026-03-11 21:58:49','1'),(325,'{storageQuota=1073741824}',1,'更新用户配额','admin',3,NULL,NULL,'success',NULL,'127.0.0.1','2026-03-11 21:59:34','1'),(326,'操作成功',NULL,'分享文件',NULL,3,'POST','/api/share/sharefile','成功','文件分享','127.0.0.1','2026-03-11 22:05:33','1'),(327,'操作成功',NULL,'创建文件夹',NULL,3,'POST','/api/file/createFold','成功','文件接口','127.0.0.1','2026-03-11 22:06:14','1'),(328,'操作成功',NULL,'文件复制',NULL,3,'POST','/api/file/copyfile','成功','文件接口','127.0.0.1','2026-03-11 22:06:23','1'),(329,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-12 01:19:40','1'),(330,NULL,1,'删除用户','testuser1',3,NULL,NULL,'success',NULL,'127.0.0.1','2026-03-12 01:20:05','1'),(331,'手机号或密码错误！',NULL,'用户登录',NULL,3,'GET','/api/user/login','失败','用户管理','127.0.0.1','2026-03-12 01:20:42',''),(332,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-12 01:20:56','2'),(333,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-12 01:29:01','1'),(334,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-12 02:04:00','1'),(335,'操作成功',NULL,'极速上传',NULL,3,'GET','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-12 02:04:27','1'),(336,'操作成功',NULL,'极速上传',NULL,3,'GET','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-12 02:04:44','1'),(337,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-12 02:04:45','1'),(338,'操作成功',NULL,'批量删除文件',NULL,3,'POST','/api/file/batchdeletefile','成功','文件接口','127.0.0.1','2026-03-12 02:05:03','1'),(339,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-12 02:05:45','3'),(340,'操作成功',NULL,'极速上传',NULL,3,'GET','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-12 02:06:15','3'),(341,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-12 02:06:15','3'),(342,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-12 03:05:35','1'),(343,'手机号或密码错误！',NULL,'用户登录',NULL,3,'GET','/api/user/login','失败','用户管理','0:0:0:0:0:0:0:1','2026-03-12 03:32:06',''),(344,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','0:0:0:0:0:0:0:1','2026-03-12 03:32:28','2'),(345,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-12 03:44:52','1'),(346,NULL,1,'删除用户','testuser99',3,NULL,NULL,'success',NULL,'127.0.0.1','2026-03-12 03:55:43','1'),(347,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-12 12:46:17','3'),(348,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-12 12:46:41','1'),(349,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','0:0:0:0:0:0:0:1','2026-03-13 00:45:13','2'),(350,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','0:0:0:0:0:0:0:1','2026-03-13 00:56:37','2'),(351,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-13 01:02:51','1'),(352,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','0:0:0:0:0:0:0:1','2026-03-13 01:07:29','2'),(353,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','0:0:0:0:0:0:0:1','2026-03-13 01:18:06','2'),(354,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','0:0:0:0:0:0:0:1','2026-03-13 01:18:34','2'),(355,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','0:0:0:0:0:0:0:1','2026-03-13 01:22:04','2'),(356,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-13 01:24:07','1'),(357,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-13 13:27:41','1'),(358,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-14 15:14:35','3'),(359,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-14 15:25:10','1'),(360,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-14 16:03:45','3'),(361,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-14 19:27:57','1'),(362,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-15 00:40:45','1'),(363,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-15 03:31:29','1'),(364,'操作成功',NULL,'极速上传',NULL,3,'GET','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 03:31:46','1'),(365,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 03:31:51','1'),(366,'操作成功',NULL,'极速上传',NULL,3,'GET','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 08:50:58','1'),(367,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 08:51:03','1'),(368,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-15 09:48:16','1'),(369,NULL,1,'创建备份',NULL,3,NULL,NULL,'success',NULL,'127.0.0.1','2026-03-15 09:51:15','1'),(370,'操作成功',NULL,'极速上传',NULL,3,'GET','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 10:09:05','1'),(371,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 10:09:11','1'),(372,'操作成功',NULL,'批量删除文件',NULL,3,'POST','/api/file/batchdeletefile','成功','文件接口','127.0.0.1','2026-03-15 10:09:31','1'),(373,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-15 10:51:19','1'),(374,NULL,1,'更新用户','doctor1',3,NULL,NULL,'success',NULL,'127.0.0.1','2026-03-15 10:51:40','1'),(375,'role: doctor',1,'更新用户角色','doctor1',3,NULL,NULL,'success',NULL,'127.0.0.1','2026-03-15 10:51:40','1'),(376,'操作成功',NULL,'批量删除回收文件',NULL,3,'POST','/api/recoveryfile/batchdelete','成功','回收站文件接口','127.0.0.1','2026-03-15 11:00:07','1'),(377,'操作成功',NULL,'极速上传',NULL,3,'GET','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:14','1'),(378,'操作成功',NULL,'极速上传',NULL,3,'GET','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:14','1'),(379,'操作成功',NULL,'极速上传',NULL,3,'GET','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:15','1'),(380,'操作成功',NULL,'极速上传',NULL,3,'GET','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:15','1'),(381,'操作成功',NULL,'极速上传',NULL,3,'GET','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:15','1'),(382,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:16','1'),(383,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:16','1'),(384,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:17','1'),(385,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:17','1'),(386,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:17','1'),(387,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:18','1'),(388,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:18','1'),(389,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:19','1'),(390,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:19','1'),(391,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:20','1'),(392,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:20','1'),(393,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:21','1'),(394,'操作成功',NULL,'上传文件',NULL,3,NULL,NULL,'成功','文件传输接口',NULL,'2026-03-15 14:43:21','1'),(395,'操作成功',NULL,'上传文件',NULL,3,NULL,NULL,'成功','文件传输接口',NULL,'2026-03-15 14:43:21','1'),(396,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:21','1'),(397,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:21','1'),(398,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:21','1'),(399,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:22','1'),(400,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:22','1'),(401,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:22','1'),(402,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:22','1'),(403,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:22','1'),(404,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:23','1'),(405,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:23','1'),(406,'操作成功',NULL,'极速上传',NULL,3,'GET','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:23','1'),(407,'操作成功',NULL,'极速上传',NULL,3,'GET','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:23','1'),(408,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:23','1'),(409,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:23','1'),(410,'操作成功',NULL,'极速上传',NULL,3,'GET','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:24','1'),(411,'操作成功',NULL,'极速上传',NULL,3,'GET','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:24','1'),(412,'操作成功',NULL,'极速上传',NULL,3,'GET','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:24','1'),(413,'操作成功',NULL,'极速上传',NULL,3,'GET','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:24','1'),(414,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:24','1'),(415,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:25','1'),(416,'操作成功',NULL,'极速上传',NULL,3,'GET','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:25','1'),(417,'操作成功',NULL,'极速上传',NULL,3,NULL,NULL,'成功','文件传输接口',NULL,'2026-03-15 14:43:25','1'),(418,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 14:43:25','1'),(419,'操作成功',NULL,'极速上传',NULL,3,'GET','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-15 16:22:24','1'),(420,'操作成功',NULL,'批量删除文件',NULL,3,'POST','/api/file/batchdeletefile','成功','文件接口','127.0.0.1','2026-03-16 15:51:06','1'),(421,'操作成功',NULL,'极速上传',NULL,3,'GET','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-16 20:43:45','1'),(422,'操作成功',NULL,'极速上传',NULL,3,'GET','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-16 21:44:39','1'),(423,'操作成功',NULL,'用户登录',NULL,3,'GET','/api/user/login','成功','用户管理','127.0.0.1','2026-03-17 00:25:06','1'),(424,'操作成功',NULL,'批量删除文件',NULL,3,'POST','/api/file/batchdeletefile','成功','文件接口','127.0.0.1','2026-03-17 00:53:04','1'),(425,'操作成功',NULL,'极速上传',NULL,3,'GET','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-17 01:25:39','1'),(426,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-17 01:25:46','1'),(427,'操作成功',NULL,'创建文件夹',NULL,3,'POST','/api/file/createFold','成功','文件接口','127.0.0.1','2026-03-17 01:31:38','1'),(428,'操作成功',NULL,'极速上传',NULL,3,'GET','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-17 01:31:49','1'),(429,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-17 01:31:50','1'),(430,'操作成功',NULL,'批量删除文件',NULL,3,'POST','/api/file/batchdeletefile','成功','文件接口','127.0.0.1','2026-03-17 01:58:59','1'),(431,'操作成功',NULL,'极速上传',NULL,3,'GET','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-17 01:59:27','1'),(432,'操作成功',NULL,'创建文件夹',NULL,3,'POST','/api/file/createFold','成功','文件接口','127.0.0.1','2026-03-17 02:01:27','1'),(433,'操作成功',NULL,'极速上传',NULL,3,'GET','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-17 02:01:40','1'),(434,'操作成功',NULL,'批量删除文件',NULL,3,'POST','/api/file/batchdeletefile','成功','文件接口','127.0.0.1','2026-03-17 02:22:12','1'),(435,'操作成功',NULL,'极速上传',NULL,3,'GET','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-17 02:23:01','1'),(436,'操作成功',NULL,'批量删除文件',NULL,3,'POST','/api/file/batchdeletefile','成功','文件接口','127.0.0.1','2026-03-17 02:39:50','1'),(437,'操作成功',NULL,'极速上传',NULL,3,'GET','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-17 02:40:12','1'),(438,'操作成功',NULL,'删除文件',NULL,3,'POST','/api/file/deletefile','成功','文件接口','127.0.0.1','2026-03-17 10:35:23','1'),(439,'操作成功',NULL,'极速上传',NULL,3,'GET','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-17 10:35:43','1'),(440,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-17 10:35:48','1'),(441,'操作成功',NULL,'批量删除文件',NULL,3,'POST','/api/file/batchdeletefile','成功','文件接口','127.0.0.1','2026-03-17 12:39:39','1'),(442,'操作成功',NULL,'极速上传',NULL,3,'GET','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-17 12:40:01','1'),(443,'操作成功',NULL,'批量删除文件',NULL,3,'POST','/api/file/batchdeletefile','成功','文件接口','127.0.0.1','2026-03-17 14:42:57','1'),(444,'操作成功',NULL,'极速上传',NULL,3,'GET','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-17 14:43:21','1'),(445,'操作成功',NULL,'批量删除回收文件',NULL,3,'POST','/api/recoveryfile/batchdelete','成功','回收站文件接口','127.0.0.1','2026-03-17 14:45:48','1'),(446,'操作成功',NULL,'批量删除文件',NULL,3,'POST','/api/file/batchdeletefile','成功','文件接口','127.0.0.1','2026-03-17 14:46:05','1'),(447,'操作成功',NULL,'批量删除文件',NULL,3,'POST','/api/file/batchdeletefile','成功','文件接口','127.0.0.1','2026-03-17 14:46:41','1'),(448,'操作成功',NULL,'批量删除文件',NULL,3,'POST','/api/file/batchdeletefile','成功','文件接口','127.0.0.1','2026-03-17 14:46:47','1'),(449,'操作成功',NULL,'批量删除文件',NULL,3,'POST','/api/file/batchdeletefile','成功','文件接口','127.0.0.1','2026-03-17 14:46:55','1'),(450,'操作成功',NULL,'批量删除文件',NULL,3,'POST','/api/file/batchdeletefile','成功','文件接口','127.0.0.1','2026-03-17 14:47:06','1'),(451,'操作成功',NULL,'批量删除回收文件',NULL,3,'POST','/api/recoveryfile/batchdelete','成功','回收站文件接口','127.0.0.1','2026-03-17 14:47:21','1'),(452,'操作成功',NULL,'极速上传',NULL,3,'GET','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-17 15:59:55','1'),(453,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-17 15:59:56','1'),(454,'操作成功',NULL,'批量删除文件',NULL,3,'POST','/api/file/batchdeletefile','成功','文件接口','127.0.0.1','2026-03-18 00:33:33','1'),(455,'操作成功',NULL,'批量删除回收文件',NULL,3,'POST','/api/recoveryfile/batchdelete','成功','回收站文件接口','127.0.0.1','2026-03-18 00:34:29','1'),(456,'操作成功',NULL,'极速上传',NULL,3,'GET','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-18 00:35:06','1'),(457,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-18 00:35:07','1'),(458,'操作成功',NULL,'批量删除文件',NULL,3,'POST','/api/file/batchdeletefile','成功','文件接口','127.0.0.1','2026-03-18 00:54:44','1'),(459,'操作成功',NULL,'批量删除回收文件',NULL,3,'POST','/api/recoveryfile/batchdelete','成功','回收站文件接口','127.0.0.1','2026-03-18 00:54:48','1'),(460,'操作成功',NULL,'极速上传',NULL,3,'GET','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-18 00:55:20','1'),(461,'操作成功',NULL,'极速上传',NULL,3,'GET','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-18 01:23:13','1'),(462,'操作成功',NULL,'上传文件',NULL,3,'POST','/api/filetransfer/uploadfile','成功','文件传输接口','127.0.0.1','2026-03-18 01:23:17','1');
/*!40000 ALTER TABLE `operationlog` ENABLE KEYS */;
UNLOCK TABLES;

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
-- Dumping data for table `permission`
--

LOCK TABLES `permission` WRITE;
/*!40000 ALTER TABLE `permission` DISABLE KEYS */;
/*!40000 ALTER TABLE `permission` ENABLE KEYS */;
UNLOCK TABLES;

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
-- Dumping data for table `picturefile`
--

LOCK TABLES `picturefile` WRITE;
/*!40000 ALTER TABLE `picturefile` DISABLE KEYS */;
/*!40000 ALTER TABLE `picturefile` ENABLE KEYS */;
UNLOCK TABLES;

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
-- Dumping data for table `recoveryfile`
--

LOCK TABLES `recoveryfile` WRITE;
/*!40000 ALTER TABLE `recoveryfile` DISABLE KEYS */;
/*!40000 ALTER TABLE `recoveryfile` ENABLE KEYS */;
UNLOCK TABLES;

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
-- Dumping data for table `role`
--

LOCK TABLES `role` WRITE;
/*!40000 ALTER TABLE `role` DISABLE KEYS */;
INSERT INTO `role` VALUES (1,1,NULL,NULL,'超级管理员','2021-11-10 20:46:06',NULL,'超级管理员'),(2,1,NULL,NULL,'普通用户',NULL,NULL,'普通用户');
/*!40000 ALTER TABLE `role` ENABLE KEYS */;
UNLOCK TABLES;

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
-- Dumping data for table `role_permission`
--

LOCK TABLES `role_permission` WRITE;
/*!40000 ALTER TABLE `role_permission` DISABLE KEYS */;
/*!40000 ALTER TABLE `role_permission` ENABLE KEYS */;
UNLOCK TABLES;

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
-- Dumping data for table `share`
--

LOCK TABLES `share` WRITE;
/*!40000 ALTER TABLE `share` DISABLE KEYS */;
INSERT INTO `share` VALUES ('2003763168329605120','2025-12-16 00:00:00','617927','be496f00187c4dfcb8d06d4f1882a203',0,'2025-12-24 17:42:22',1,'1'),('2003763317390974976','2025-12-31 00:00:00',NULL,'fd14877ad0994160a1739b611afd85ef',0,'2025-12-24 17:42:57',0,'1'),('2022871755520647168','2026-02-17 00:00:00','752253','97f104a4ebec4dfeb72e62f673fd5170',0,'2026-02-15 11:13:04',1,'1'),('2031733266168012800','2026-03-10 00:00:00',NULL,'e73e768c8c0a45f49d7b0af2b6d1e46f',0,'2026-03-11 22:05:33',0,'1');
/*!40000 ALTER TABLE `share` ENABLE KEYS */;
UNLOCK TABLES;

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
-- Dumping data for table `sharefile`
--

LOCK TABLES `sharefile` WRITE;
/*!40000 ALTER TABLE `sharefile` DISABLE KEYS */;
INSERT INTO `sharefile` VALUES ('2003763168371548160','be496f00187c4dfcb8d06d4f1882a203','/','2003739368665915392'),('2003763317466472448','fd14877ad0994160a1739b611afd85ef','/','2003739368665915392'),('2022871755755528192','97f104a4ebec4dfeb72e62f673fd5170','/','2022871560183521281'),('2031733266423865344','e73e768c8c0a45f49d7b0af2b6d1e46f','/','2031680746829725696');
/*!40000 ALTER TABLE `sharefile` ENABLE KEYS */;
UNLOCK TABLES;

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
-- Dumping data for table `storage`
--

LOCK TABLES `storage` WRITE;
/*!40000 ALTER TABLE `storage` DISABLE KEYS */;
INSERT INTO `storage` VALUES (1,NULL,NULL,NULL,1024,'1'),(2,NULL,NULL,NULL,1024,'3'),(3,NULL,NULL,NULL,1024,'2');
/*!40000 ALTER TABLE `storage` ENABLE KEYS */;
UNLOCK TABLES;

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
-- Dumping data for table `storage_quota`
--

LOCK TABLES `storage_quota` WRITE;
/*!40000 ALTER TABLE `storage_quota` DISABLE KEYS */;
/*!40000 ALTER TABLE `storage_quota` ENABLE KEYS */;
UNLOCK TABLES;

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
-- Dumping data for table `sysparam`
--

LOCK TABLES `sysparam` WRITE;
/*!40000 ALTER TABLE `sysparam` DISABLE KEYS */;
INSERT INTO `sysparam` VALUES (1,NULL,'总存储大小（单位M）','totalStorageSize','1024'),(2,NULL,'系统初始化数据标识','initDataFlag','1'),(3,NULL,'当前脚本的版本号','version','1.1.2');
/*!40000 ALTER TABLE `sysparam` ENABLE KEYS */;
UNLOCK TABLES;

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
-- Dumping data for table `system_config`
--

LOCK TABLES `system_config` WRITE;
/*!40000 ALTER TABLE `system_config` DISABLE KEYS */;
INSERT INTO `system_config` VALUES (1,'system','name','鏅鸿兘鍖荤枟缃戠洏绯荤粺','绯荤粺鍚嶇О','2026-03-09 23:19:30',NULL),(2,'system','version','1.0.0','绯荤粺鐗堟湰','2026-03-09 23:19:30',NULL),(3,'system','max_file_size','104857600','鏈?ぇ鏂囦欢澶у皬(瀛楄妭)','2026-03-09 23:19:30',NULL),(4,'system','default_quota','10737418240','榛樿?瀛樺偍閰嶉?(瀛楄妭)','2026-03-09 23:19:30',NULL),(5,'system','token_expiration','86400','Token杩囨湡鏃堕棿(绉?','2026-03-09 23:19:30',NULL),(6,'ragflow','url','http://localhost:9380','RAGFlow鏈嶅姟鍦板潃','2026-03-09 23:19:30',NULL),(7,'ragflow','api_key','','RAGFlow API瀵嗛挜','2026-03-09 23:19:30',NULL),(8,'ragflow','embedding_model','text-embedding-ada-002','宓屽叆妯″瀷','2026-03-09 23:19:30',NULL),(9,'ragflow','llm_model','gpt-4','澶ц?瑷?ā鍨','2026-03-09 23:19:30',NULL),(10,'ragflow','top_k','5','Top-K鍙傛暟','2026-03-09 23:19:30',NULL),(11,'ragflow','chunk_size','512','鍒嗗潡澶у皬','2026-03-09 23:19:30',NULL),(12,'ragflow','chunk_overlap','50','鍒嗗潡閲嶅彔','2026-03-09 23:19:30',NULL),(13,'feature','knowledge_base','true','鐭ヨ瘑搴撳姛鑳藉紑鍏','2026-03-09 23:19:30',NULL),(14,'feature','smart_qa','true','鏅鸿兘闂?瓟鍔熻兘寮?叧','2026-03-09 23:19:30',NULL),(15,'feature','file_summary','true','鏂囦欢鎽樿?鍔熻兘寮?叧','2026-03-09 23:19:30',NULL),(16,'feature','operation_log','true','鎿嶄綔鏃ュ織鍔熻兘寮?叧','2026-03-09 23:19:30',NULL),(17,'watermark','config','{\"content\":{\"customText\":\"57657657\",\"showIp\":true,\"showTime\":true,\"showUserId\":true,\"showUsername\":true},\"enabled\":true,\"security\":{\"antiDelete\":true,\"updateTimeInterval\":1000},\"style\":{\"ZIndex\":9999,\"fontColor\":\"#000000\",\"fontSize\":23,\"gapX\":200,\"gapY\":150,\"opacity\":0.15,\"rotate\":11}}','水印配置','2026-03-13 01:18:07','2026-03-15 10:53:04');
/*!40000 ALTER TABLE `system_config` ENABLE KEYS */;
UNLOCK TABLES;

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
-- Dumping data for table `uploadtask`
--

LOCK TABLES `uploadtask` WRITE;
/*!40000 ALTER TABLE `uploadtask` DISABLE KEYS */;
INSERT INTO `uploadtask` VALUES (1,'jpg','微信图片_20250812101452_79','/','1b8f603f324b6e7f67e84cef85887155',1,'2025-12-24 16:07:47',1),(2,'md','系统业务流程','/','a4ed297b987f18ca23c8f4ee129e01d3',1,'2025-12-24 22:35:05',1),(3,'jpg','mermaid-export','/','310aa11558cf9a082329f8ec14e2dedf',1,'2025-12-24 22:35:05',1),(4,'zip','automa-chrome-v1.29.12','/','de3197f121579b1f548ef4e18f88e823',1,'2025-12-26 00:18:49',1),(5,'json','LocalPrefs','/','6ed873111780a7ed6e0ff19f9106cef5',1,'2025-12-26 00:42:20',1),(6,'pdf','基于Spring Boot+检索增强生成（RAG）的智能医疗网盘系统设计与实现 (1)','/','9fcc4c5b607de95269e5f1a2909ed760',1,'2025-12-26 00:49:07',1),(7,'docx','基于Spring Boot+检索增强生成（RAG）的智能医疗网盘系统设计与实现_2025-11-26_00-32-53','/','5f909fc90558097dbbfe3ed1e5aa8a2f',1,'2025-12-26 00:49:18',1),(8,'txt','[1]  蔡磊,梁力中. 检索增强生成技术在医学领域的应用与挑战[J]','/','5f0d41532723c9a0ca749f0eb5af843e',2,'2026-02-08 18:28:41',1),(9,'png','电子签名','/','b459570b8f22fcc54392cc25f2f1635d',1,'2026-02-15 10:07:53',1),(10,'psd','电子签名','/A测试上传文件夹','5e7bc2c324d29ba4ad878afcb1be1a35',1,'2026-02-15 10:19:47',1),(11,'html','sample-1','/A测试上传文件夹','8fd223125312fbeac0c57d76a44e1c38',1,'2026-02-15 10:25:30',1),(12,'json','sample-1','/A测试上传文件夹','f0185dd24e9f239821a250c0cddb9c11',1,'2026-02-15 10:25:30',1),(13,'csv','sample-1','/A测试上传文件夹','b9de0d237457dc0a0cfa846c8499a774',1,'2026-02-15 10:25:30',1),(14,'mp3','file_example_MP3_1MG','/A测试上传文件夹','2aded9b378dde5cfab310ec69f59fd24',1,'2026-02-15 10:25:30',1),(15,'mp4','oceans','/A测试上传文件夹','2125298091532905922013119cc3d2e9',1,'2026-02-15 10:25:30',1),(16,'zip','sample-1','/A测试上传文件夹','7e617bf2406befc3c066f0bec80b490e',1,'2026-02-15 10:25:44',1),(17,'pptx','sample1','/A测试上传文件夹','c805ca59bad8e2a092f8545ad49adc53',1,'2026-02-15 10:25:44',1),(18,'docx','sample1','/A测试上传文件夹','d68b445ceb1befbcb6bdc357e6896edc',1,'2026-02-15 10:25:44',1),(19,'pdf','前端后端 开发实习-简洁','/A测试上传文件夹','fe03f5e8c568eaedd81bbdda6f1ec61e',1,'2026-02-15 10:25:45',1),(20,'png','屏幕截图 2025-07-11 142938','/','f2bc2f789566458d60ecbf1bfeb18fc1',1,'2026-02-28 17:42:43',1),(21,'md','需求分析文档（前端开发视角）','/','3811fee64d01e7b29cd6e3ecf549e5d2',1,'2026-03-11 18:36:46',1),(22,'md','技术指导文档-开题报告+任务书版','/yyy','ff7b7d740234666f179939072f12a4c6',1,'2026-03-12 02:04:44',1),(23,'docx','系统开发类论文撰写说明','/','14d185725156df843cb714b672b0b9fa',1,'2026-03-12 02:06:15',3),(24,'md','项目整体架构思路','/','85cc6342f89f5740c399b30e1f62a38a',1,'2026-03-15 03:31:46',1),(25,'md','项目融合关键点解决方案','/','6e206d305f8c08a06786bb970a8d3d28',1,'2026-03-15 08:50:58',1),(26,'md','frp穿透配置','/','209480096d1dce544b03309b81c0e5de',1,'2026-03-15 10:09:05',1),(27,'md','论文提纲11-25','/','1fb3ec9ef07c40ff9eb72e1ff10b42cc',1,'2026-03-17 01:25:39',1),(28,'txt','新建文本文档','/123123','60d12c887a20c29915212ad2833847cb',1,'2026-03-17 01:31:49',1),(29,'txt','学习低代码平台','/','266b49100b46196f75b51ef4bded2df9',1,'2026-03-18 00:35:06',1);
/*!40000 ALTER TABLE `uploadtask` ENABLE KEYS */;
UNLOCK TABLES;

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
-- Dumping data for table `uploadtaskdetail`
--

LOCK TABLES `uploadtaskdetail` WRITE;
/*!40000 ALTER TABLE `uploadtaskdetail` DISABLE KEYS */;
/*!40000 ALTER TABLE `uploadtaskdetail` ENABLE KEYS */;
UNLOCK TABLES;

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
-- Dumping data for table `user`
--

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
INSERT INTO `user` VALUES ('1',NULL,NULL,NULL,1,NULL,NULL,'admin',NULL,NULL,'active',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'df655ad8d3229f3269fad2a8bab59b6c',NULL,NULL,NULL,'admin',NULL,'admin','admin',NULL,NULL,'系统管理员'),('2',NULL,NULL,NULL,1,NULL,'doctor1@medcloud.com','doctor','内科','测试医院','active',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'8bdd2c3fb23c392cecce844e1b102d94',NULL,NULL,'2026-03-11 01:32:50','2931812035370799',NULL,'13800000001','doctor1',NULL,NULL,'张医生1'),('3',NULL,NULL,NULL,1,NULL,'patient1@medcloud.com','patient',NULL,NULL,'active',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'8bdd2c3fb23c392cecce844e1b102d94',NULL,NULL,'2026-03-11 01:32:50','2931812035370799',NULL,'13800000002','patient1',NULL,NULL,'李患者');
/*!40000 ALTER TABLE `user` ENABLE KEYS */;
UNLOCK TABLES;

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
-- Dumping data for table `user_role`
--

LOCK TABLES `user_role` WRITE;
/*!40000 ALTER TABLE `user_role` DISABLE KEYS */;
INSERT INTO `user_role` VALUES (1,2,'2031428310584111104'),(2,2,'2031447506877542400');
/*!40000 ALTER TABLE `user_role` ENABLE KEYS */;
UNLOCK TABLES;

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
-- Dumping data for table `userfile`
--

LOCK TABLES `userfile` WRITE;
/*!40000 ALTER TABLE `userfile` DISABLE KEYS */;
INSERT INTO `userfile` VALUES ('2031733439560540160','2026-03-11 22:06:14','1',NULL,0,0,1,NULL,'',NULL,NULL,'yyy','/',1,NULL,NULL,'2026-03-11 22:06:14',1,NULL,NULL),('2031793842835435520','2026-03-12 02:06:15','3',NULL,0,0,0,NULL,'docx',NULL,'2031793843087093760','系统开发类论文撰写说明','/',0,NULL,NULL,'2026-03-12 02:06:15',3,NULL,NULL),('2033002537942523904','2026-03-15 10:09:11','1',NULL,0,0,1,NULL,'md',NULL,'2033002538592641024','frp穿透配置','/',0,NULL,NULL,'2026-03-15 10:09:11',1,NULL,NULL),('2033071533958156288','2026-03-15 14:43:21','1',NULL,0,0,0,NULL,'csv',NULL,'2033071534377586688','sample-1','/A测试上传文件夹',0,NULL,NULL,'2026-03-15 14:43:21',1,NULL,NULL),('2033071534549553152','2026-03-15 14:43:21','1',NULL,0,0,1,NULL,'',NULL,NULL,'A测试上传文件夹','/',1,NULL,NULL,'2026-03-15 14:43:21',1,NULL,NULL),('2033071542137049088','2026-03-15 14:43:22','1',NULL,0,0,0,NULL,'html',NULL,'2033071542313209856','sample-1','/A测试上传文件夹',0,NULL,NULL,'2026-03-15 14:43:22',1,NULL,NULL),('2033071542703280128','2026-03-15 14:43:23','1',NULL,0,0,0,NULL,'json',NULL,'2033071542980104192','sample-1','/A测试上传文件夹',0,NULL,NULL,'2026-03-15 14:43:23',1,NULL,NULL),('2033071554577354752','2026-03-15 14:43:25','1',NULL,0,0,0,NULL,'psd',NULL,'2033071554740932608','电子签名','/A测试上传文件夹',0,NULL,NULL,'2026-03-15 14:43:25',1,NULL,NULL),('2033096462472589312','2026-03-15 16:22:24','1',NULL,0,0,1,NULL,'pdf',NULL,'2033071550886367232','前端后端 开发实习-简洁','/',0,NULL,NULL,'2026-03-15 16:22:24',1,NULL,NULL),('2033957343494422528','2026-03-18 01:23:17','1',NULL,0,0,0,NULL,'md',NULL,'2033957354231840768','论文提纲11-25','/',0,NULL,NULL,'2026-03-18 01:23:17',1,NULL,'2fbac4671b0211f1a031e298dcbb4c0b');
/*!40000 ALTER TABLE `userfile` ENABLE KEYS */;
UNLOCK TABLES;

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

--
-- Dumping data for table `userlogininfo`
--

LOCK TABLES `userlogininfo` WRITE;
/*!40000 ALTER TABLE `userlogininfo` DISABLE KEYS */;
INSERT INTO `userlogininfo` VALUES (59,'1','2025-12-24 22:34:46'),(88,'1','2025-12-25 23:55:58'),(132,'1','2025-12-26 22:21:06'),(133,'1','2025-12-27 22:14:04'),(134,'1','2025-12-30 22:29:32'),(354,'1','2026-02-08 23:18:24'),(356,'1','2026-02-14 01:33:04'),(454,'1','2026-02-15 11:18:02'),(518,'1','2026-02-26 20:01:57'),(523,'1','2026-03-07 22:08:48'),(526,'1','2026-03-11 22:05:41'),(527,'2','2026-03-12 01:21:07'),(528,'3','2026-03-12 02:06:22'),(529,'1','2026-03-12 03:55:11'),(531,'1','2026-03-15 17:05:51');
/*!40000 ALTER TABLE `userlogininfo` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-03-18 14:59:12
