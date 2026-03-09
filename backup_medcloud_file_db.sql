-- MySQL dump 10.13  Distrib 8.0.44, for Win64 (x86_64)
--
-- Host: localhost    Database: file
-- ------------------------------------------------------
-- Server version	8.0.44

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
-- Current Database: `medcloud_file`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `medcloud_file` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `medcloud_file`;

--
-- Table structure for table `commonfile`
--

DROP TABLE IF EXISTS `commonfile`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `commonfile` (
  `commonFileId` varchar(20) COLLATE utf8mb4_general_ci NOT NULL,
  `userFileId` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鐢ㄦ埛鏂囦欢id',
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
-- Table structure for table `medcloud_file`
--

DROP TABLE IF EXISTS `medcloud_file`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `medcloud_file` (
  `fileId` varchar(20) COLLATE utf8mb4_general_ci NOT NULL,
  `createTime` varchar(25) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鍒涘缓鏃堕棿',
  `createUserId` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鍒涘缓鐢ㄦ埛id',
  `fileSize` bigint DEFAULT NULL COMMENT '鏂囦欢澶у皬',
  `fileStatus` int DEFAULT NULL COMMENT '鏂囦欢鐘舵€?0-澶辨晥锛?-鐢熸晥)',
  `fileUrl` varchar(500) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鏂囦欢url',
  `identifier` varchar(200) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT 'md5鍞竴鏍囪瘑',
  `modifyTime` varchar(25) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '淇敼鏃堕棿',
  `modifyUserId` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '淇敼鐢ㄦ埛id',
  `storageType` int DEFAULT NULL COMMENT '瀛樺偍绫诲瀷',
  PRIMARY KEY (`fileId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `medcloud_file`
--

LOCK TABLES `medcloud_file` WRITE;
/*!40000 ALTER TABLE `medcloud_file` DISABLE KEYS */;
INSERT INTO `medcloud_file` VALUES ('2030920774944563200','2026-03-09 16:17:00','1',313929,1,'files/file/2030920774449635328/鐢靛瓙绛惧悕.png','b459570b8f22fcc54392cc25f2f1635d',NULL,NULL,2);
/*!40000 ALTER TABLE `medcloud_file` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `fileclassification`
--

DROP TABLE IF EXISTS `fileclassification`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `fileclassification` (
  `fileClassificationId` bigint NOT NULL AUTO_INCREMENT,
  `fileExtendName` varchar(25) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鏂囦欢鎵╁睍鍚?,
  `fileTypeId` bigint DEFAULT NULL COMMENT '鏂囦欢绫诲瀷id',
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

DROP TABLE IF EXISTS `fileextend`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `fileextend` (
  `fileExtendName` varchar(25) COLLATE utf8mb4_general_ci NOT NULL,
  `fileExtendDesc` varchar(25) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鏂囦欢鎵╁睍鍚嶆弿杩?,
  `fileExtendImgUrl` varchar(100) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鏂囦欢鎵╁睍鍚嶉瑙堝浘',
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

DROP TABLE IF EXISTS `filepermission`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `filepermission` (
  `filePermissionId` bigint NOT NULL AUTO_INCREMENT,
  `commonFileId` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鍏变韩鏂囦欢id',
  `filePermissionCode` int DEFAULT NULL COMMENT '鐢ㄦ埛瀵规枃浠剁殑鏉冮檺鐮?,
  `userId` bigint DEFAULT NULL COMMENT '鐢ㄦ埛id',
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

DROP TABLE IF EXISTS `filetype`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `filetype` (
  `fileTypeId` int NOT NULL,
  `fileTypeName` varchar(50) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鏂囦欢绫诲瀷鍚?,
  `orderNum` int DEFAULT NULL COMMENT '娆″簭',
  PRIMARY KEY (`fileTypeId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `filetype`
--

LOCK TABLES `filetype` WRITE;
/*!40000 ALTER TABLE `filetype` DISABLE KEYS */;
INSERT INTO `filetype` VALUES (0,'鍏ㄩ儴',NULL),(1,'鍥剧墖',NULL),(2,'鏂囨。',NULL),(3,'瑙嗛',NULL),(4,'闊充箰',NULL),(5,'鍏朵粬',NULL);
/*!40000 ALTER TABLE `filetype` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hibernate_sequence`
--

DROP TABLE IF EXISTS `hibernate_sequence`;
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

DROP TABLE IF EXISTS `image`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `image` (
  `imageId` bigint NOT NULL AUTO_INCREMENT,
  `fileId` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鏂囦欢id',
  `imageHeight` int DEFAULT NULL COMMENT '鍥惧儚鐨勯珮',
  `imageWidth` int DEFAULT NULL COMMENT '鍥惧儚鐨勫',
  PRIMARY KEY (`imageId`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `image`
--

LOCK TABLES `image` WRITE;
/*!40000 ALTER TABLE `image` DISABLE KEYS */;
INSERT INTO `image` VALUES (1,'2003739368649138176',2544,1888),(2,'2003836847042338816',5262,13603),(3,'2004218343796346880',2544,1888),(4,'2022858033469235200',717,1729),(5,'2022858348541157376',2544,1888),(6,'2022870798749573120',717,1729),(7,'2027680860843479040',311,323),(8,'2030920774944563200',717,1729);
/*!40000 ALTER TABLE `image` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `kb_file_association`
--

DROP TABLE IF EXISTS `kb_file_association`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `kb_file_association` (
  `associationId` bigint NOT NULL,
  `createTime` varchar(25) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鍒涘缓鏃堕棿',
  `errorMessage` varchar(500) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '閿欒淇℃伅',
  `kbId` varchar(32) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鐭ヨ瘑搴揑D',
  `ragflowDocumentId` varchar(32) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT 'RAGFlow鏂囨。ID',
  `status` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鐘舵€?pending/syncing/synced/failed/removed)',
  `syncTime` varchar(25) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鍚屾鏃堕棿',
  `updateTime` varchar(25) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鏇存柊鏃堕棿',
  `userFileId` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鐢ㄦ埛鏂囦欢ID',
  PRIMARY KEY (`associationId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `kb_file_association`
--

LOCK TABLES `kb_file_association` WRITE;
/*!40000 ALTER TABLE `kb_file_association` DISABLE KEYS */;
/*!40000 ALTER TABLE `kb_file_association` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `music`
--

DROP TABLE IF EXISTS `music`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `music` (
  `musicId` bigint NOT NULL AUTO_INCREMENT,
  `album` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `albumArtist` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `albumImage` mediumblob,
  `artist` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `comment` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `composer` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `copyright` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `encoder` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `fileId` bigint DEFAULT NULL COMMENT '鏂囦欢id',
  `genre` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `lyrics` varchar(10000) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '姝岃瘝',
  `originalArtist` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `publicer` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `title` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `track` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `trackLength` float DEFAULT NULL,
  `url` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `year` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL,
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

DROP TABLE IF EXISTS `notice`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notice` (
  `noticeId` bigint NOT NULL AUTO_INCREMENT,
  `content` longtext COLLATE utf8mb4_general_ci COMMENT 'html鍐呭',
  `createTime` varchar(25) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鍒涘缓鏃堕棿',
  `createUserId` bigint DEFAULT NULL COMMENT '鍒涘缓鐢ㄦ埛id',
  `isLongValidData` int DEFAULT NULL COMMENT '鏄惁闀挎湡鏈夋晥(0-鍚?1-鏄?',
  `markdownContent` longtext COLLATE utf8mb4_general_ci COMMENT 'markdown鍘熸枃',
  `modifyTime` varchar(25) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '淇敼鏃堕棿',
  `modifyUserId` bigint DEFAULT NULL COMMENT '淇敼鐢ㄦ埛id',
  `platform` int DEFAULT NULL COMMENT '骞冲彴(1-绀惧尯,2-绠＄悊绔?3-缃戠洏,4-鑲＄エ)',
  `title` varchar(100) COLLATE utf8mb4_general_ci NOT NULL COMMENT '鏍囬',
  `validDateTime` varchar(25) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鏈夋晥鏃堕棿',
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
-- Table structure for table `operationlog`
--

DROP TABLE IF EXISTS `operationlog`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `operationlog` (
  `operationLogId` bigint NOT NULL AUTO_INCREMENT,
  `detail` varchar(100) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鎿嶄綔璇︽儏',
  `logLevel` int DEFAULT NULL,
  `operation` varchar(50) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鎿嶄綔',
  `operationObj` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `platform` int DEFAULT NULL COMMENT '骞冲彴(1-绀惧尯,2-绠＄悊绔?3-缃戠洏,4-鑲＄エ)',
  `requestMethod` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `requestURI` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `result` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鎿嶄綔缁撴灉',
  `source` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `terminal` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '缁堢ip鍦板潃',
  `time` varchar(25) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鎿嶄綔鏃堕棿',
  `userId` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鐢ㄦ埛id',
  PRIMARY KEY (`operationLogId`)
) ENGINE=InnoDB AUTO_INCREMENT=275 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `operationlog`
--

LOCK TABLES `operationlog` WRITE;
/*!40000 ALTER TABLE `operationlog` DISABLE KEYS */;
INSERT INTO `operationlog` VALUES (1,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2025-12-24 16:05:57','1'),(2,'鎿嶄綔鎴愬姛',NULL,'鍒涘缓鏂囦欢澶?,NULL,3,'POST','/file/createFold','鎴愬姛','鏂囦欢鎺ュ彛','127.0.0.1','2025-12-24 16:06:55','1'),(3,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2025-12-24 16:07:47','1'),(4,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2025-12-24 16:07:47','1'),(5,'鎿嶄綔鎴愬姛',NULL,'鍒嗕韩鏂囦欢',NULL,3,'POST','/share/sharefile','鎴愬姛','鏂囦欢鍒嗕韩','127.0.0.1','2025-12-24 17:42:22','1'),(6,'鎿嶄綔鎴愬姛',NULL,'鍒嗕韩鏂囦欢',NULL,3,'POST','/share/sharefile','鎴愬姛','鏂囦欢鍒嗕韩','127.0.0.1','2025-12-24 17:42:57','1'),(7,'鎿嶄綔鎴愬姛',NULL,'淇濆瓨鍒嗕韩鏂囦欢',NULL,3,'POST','/share/savesharefile','鎴愬姛','鏂囦欢鍒嗕韩','127.0.0.1','2025-12-24 17:43:13','1'),(8,'鎿嶄綔鎴愬姛',NULL,'鎵归噺鍒犻櫎鏂囦欢',NULL,3,'POST','/file/batchdeletefile','鎴愬姛','鏂囦欢鎺ュ彛','127.0.0.1','2025-12-24 17:43:33','1'),(9,'鎿嶄綔鎴愬姛',NULL,'鎵归噺鍒犻櫎鏂囦欢',NULL,3,'POST','/file/batchdeletefile','鎴愬姛','鏂囦欢鎺ュ彛','127.0.0.1','2025-12-24 17:43:39','1'),(10,'鎿嶄綔鎴愬姛',NULL,'鎵归噺鍒犻櫎鍥炴敹鏂囦欢',NULL,3,'POST','/recoveryfile/batchdelete','鎴愬姛','鍥炴敹绔欐枃浠舵帴鍙?,'127.0.0.1','2025-12-24 17:43:45','1'),(11,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2025-12-24 22:35:05','1'),(12,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2025-12-24 22:35:05','1'),(13,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2025-12-24 22:35:05','1'),(14,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2025-12-24 22:35:06','1'),(15,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2025-12-24 22:35:06','1'),(16,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2025-12-24 22:35:08','1'),(17,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2025-12-25 23:16:37','1'),(18,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2025-12-25 23:49:22','1'),(19,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2025-12-25 23:51:00','1'),(20,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2025-12-25 23:51:04','1'),(21,'鎿嶄綔鎴愬姛',NULL,'鍒犻櫎鏂囦欢',NULL,3,'POST','/file/deletefile','鎴愬姛','鏂囦欢鎺ュ彛','127.0.0.1','2025-12-25 23:51:09','1'),(22,'鎿嶄綔鎴愬姛',NULL,'鍒犻櫎鏂囦欢',NULL,3,'POST','/file/deletefile','鎴愬姛','鏂囦欢鎺ュ彛','127.0.0.1','2025-12-25 23:51:15','1'),(23,'鎿嶄綔鎴愬姛',NULL,'鍒犻櫎鍥炴敹鏂囦欢',NULL,3,'POST','/recoveryfile/deleterecoveryfile','鎴愬姛','鍥炴敹绔欐枃浠舵帴鍙?,'127.0.0.1','2025-12-25 23:55:45','1'),(24,'鎿嶄綔鎴愬姛',NULL,'鍒犻櫎鍥炴敹鏂囦欢',NULL,3,'POST','/recoveryfile/deleterecoveryfile','鎴愬姛','鍥炴敹绔欐枃浠舵帴鍙?,'127.0.0.1','2025-12-25 23:55:48','1'),(25,'鎿嶄綔鎴愬姛',NULL,'鍒犻櫎鏂囦欢',NULL,3,'POST','/file/deletefile','鎴愬姛','鏂囦欢鎺ュ彛','127.0.0.1','2025-12-26 00:17:54','1'),(26,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2025-12-26 00:18:49','1'),(27,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2025-12-26 00:18:50','1'),(28,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2025-12-26 00:18:53','1'),(29,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2025-12-26 00:35:25','1'),(30,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2025-12-26 00:41:46','1'),(31,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2025-12-26 00:42:20','1'),(32,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2025-12-26 00:47:25','1'),(33,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2025-12-26 00:48:23','1'),(34,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2025-12-26 00:48:27','1'),(35,'鎿嶄綔鎴愬姛',NULL,'鍒犻櫎鏂囦欢',NULL,3,'POST','/file/deletefile','鎴愬姛','鏂囦欢鎺ュ彛','127.0.0.1','2025-12-26 00:48:33','1'),(36,'鎿嶄綔鎴愬姛',NULL,'鍒犻櫎鏂囦欢',NULL,3,'POST','/file/deletefile','鎴愬姛','鏂囦欢鎺ュ彛','127.0.0.1','2025-12-26 00:48:38','1'),(37,'鎿嶄綔鎴愬姛',NULL,'鍒犻櫎鏂囦欢',NULL,3,'POST','/file/deletefile','鎴愬姛','鏂囦欢鎺ュ彛','127.0.0.1','2025-12-26 00:48:42','1'),(38,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2025-12-26 00:49:07','1'),(39,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2025-12-26 00:49:07','1'),(40,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2025-12-26 00:49:07','1'),(41,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2025-12-26 00:49:07','1'),(42,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2025-12-26 00:49:08','1'),(43,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2025-12-26 00:49:18','1'),(44,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2025-12-26 00:49:18','1'),(45,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-02-08 16:24:07','1'),(46,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-02-08 16:57:19','1'),(47,'鎿嶄綔鎴愬姛',NULL,'鍒犻櫎鍥炴敹鏂囦欢',NULL,3,'POST','/recoveryfile/deleterecoveryfile','鎴愬姛','鍥炴敹绔欐枃浠舵帴鍙?,'127.0.0.1','2026-02-08 18:27:51','1'),(48,'鎿嶄綔鎴愬姛',NULL,'鍒犻櫎鍥炴敹鏂囦欢',NULL,3,'POST','/recoveryfile/deleterecoveryfile','鎴愬姛','鍥炴敹绔欐枃浠舵帴鍙?,'127.0.0.1','2026-02-08 18:27:55','1'),(49,'鎿嶄綔鎴愬姛',NULL,'鍒犻櫎鍥炴敹鏂囦欢',NULL,3,'POST','/recoveryfile/deleterecoveryfile','鎴愬姛','鍥炴敹绔欐枃浠舵帴鍙?,'127.0.0.1','2026-02-08 18:27:59','1'),(50,'鎿嶄綔鎴愬姛',NULL,'鍒犻櫎鍥炴敹鏂囦欢',NULL,3,'POST','/recoveryfile/deleterecoveryfile','鎴愬姛','鍥炴敹绔欐枃浠舵帴鍙?,'127.0.0.1','2026-02-08 18:28:02','1'),(51,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-08 18:28:41','1'),(52,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-02-08 19:37:08','1'),(53,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-02-08 20:11:00','1'),(54,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-02-08 20:27:48','1'),(55,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-02-08 20:28:17','1'),(56,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-08 20:50:06','1'),(57,'鎿嶄綔鎴愬姛',NULL,'鍒涘缓鏂囦欢澶?,NULL,3,'POST','/file/createFold','鎴愬姛','鏂囦欢鎺ュ彛','127.0.0.1','2026-02-08 23:18:34','1'),(58,'鎿嶄綔鎴愬姛',NULL,'鏂囦欢绉诲姩',NULL,3,'POST','/file/movefile','鎴愬姛','鏂囦欢鎺ュ彛','127.0.0.1','2026-02-08 23:18:37','1'),(59,'鎵嬫満鍙锋垨瀵嗙爜閿欒锛?,NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','澶辫触','鐢ㄦ埛绠＄悊','127.0.0.1','2026-02-15 10:05:17',''),(60,'鎵嬫満鍙锋垨瀵嗙爜閿欒锛?,NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','澶辫触','鐢ㄦ埛绠＄悊','127.0.0.1','2026-02-15 10:05:32',''),(61,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-02-15 10:05:45','1'),(62,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:07:53','1'),(63,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:09:18','1'),(64,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:09:22','1'),(65,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:12:28','1'),(66,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:13:06','1'),(67,'鎿嶄綔鎴愬姛',NULL,'鍒犻櫎鏂囦欢',NULL,3,'POST','/file/deletefile','鎴愬姛','鏂囦欢鎺ュ彛','127.0.0.1','2026-02-15 10:18:12','1'),(68,'鎿嶄綔鎴愬姛',NULL,'鍒犻櫎鏂囦欢',NULL,3,'POST','/file/deletefile','鎴愬姛','鏂囦欢鎺ュ彛','127.0.0.1','2026-02-15 10:18:14','1'),(69,'鎿嶄綔鎴愬姛',NULL,'鍒犻櫎鏂囦欢',NULL,3,'POST','/file/deletefile','鎴愬姛','鏂囦欢鎺ュ彛','127.0.0.1','2026-02-15 10:18:19','1'),(70,'鎿嶄綔鎴愬姛',NULL,'鍒犻櫎鏂囦欢',NULL,3,'POST','/file/deletefile','鎴愬姛','鏂囦欢鎺ュ彛','127.0.0.1','2026-02-15 10:18:23','1'),(71,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:18:32','1'),(72,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:18:32','1'),(73,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:19:47','1'),(74,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:19:47','1'),(75,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:19:47','1'),(76,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:19:47','1'),(77,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,NULL,NULL,'鎴愬姛','鏂囦欢浼犺緭鎺ュ彛',NULL,'2026-02-15 10:19:47','1'),(78,'鎿嶄綔鎴愬姛',NULL,'鍒犻櫎鍥炴敹鏂囦欢',NULL,3,'POST','/recoveryfile/deleterecoveryfile','鎴愬姛','鍥炴敹绔欐枃浠舵帴鍙?,'127.0.0.1','2026-02-15 10:20:04','1'),(79,'鎿嶄綔鎴愬姛',NULL,'鍒犻櫎鍥炴敹鏂囦欢',NULL,3,'POST','/recoveryfile/deleterecoveryfile','鎴愬姛','鍥炴敹绔欐枃浠舵帴鍙?,'127.0.0.1','2026-02-15 10:20:07','1'),(80,'鎿嶄綔鎴愬姛',NULL,'鍒犻櫎鍥炴敹鏂囦欢',NULL,3,'POST','/recoveryfile/deleterecoveryfile','鎴愬姛','鍥炴敹绔欐枃浠舵帴鍙?,'127.0.0.1','2026-02-15 10:20:09','1'),(81,'鎿嶄綔鎴愬姛',NULL,'鍒犻櫎鍥炴敹鏂囦欢',NULL,3,'POST','/recoveryfile/deleterecoveryfile','鎴愬姛','鍥炴敹绔欐枃浠舵帴鍙?,'127.0.0.1','2026-02-15 10:20:12','1'),(82,'鎿嶄綔鎴愬姛',NULL,'鍒犻櫎鏂囦欢',NULL,3,'POST','/file/deletefile','鎴愬姛','鏂囦欢鎺ュ彛','127.0.0.1','2026-02-15 10:20:27','1'),(83,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:30','1'),(84,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:30','1'),(85,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:30','1'),(86,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:30','1'),(87,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:30','1'),(88,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:30','1'),(89,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:41','1'),(90,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:41','1'),(91,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:41','1'),(92,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:41','1'),(93,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:42','1'),(94,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:42','1'),(95,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:42','1'),(96,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:42','1'),(97,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:42','1'),(98,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:42','1'),(99,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:43','1'),(100,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:43','1'),(101,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:43','1'),(102,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:43','1'),(103,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:43','1'),(104,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:43','1'),(105,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:43','1'),(106,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:43','1'),(107,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:43','1'),(108,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:43','1'),(109,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:44','1'),(110,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:44','1'),(111,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:44','1'),(112,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:44','1'),(113,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:44','1'),(114,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:44','1'),(115,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:44','1'),(116,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:44','1'),(117,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:44','1'),(118,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:45','1'),(119,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:45','1'),(120,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:45','1'),(121,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:45','1'),(122,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 10:25:45','1'),(123,'鎿嶄綔鎴愬姛',NULL,'鍒犻櫎鏂囦欢',NULL,3,'POST','/file/deletefile','鎴愬姛','鏂囦欢鎺ュ彛','127.0.0.1','2026-02-15 10:27:05','1'),(124,'鎿嶄綔鎴愬姛',NULL,'鍒犻櫎鏂囦欢',NULL,3,'POST','/file/deletefile','鎴愬姛','鏂囦欢鎺ュ彛','127.0.0.1','2026-02-15 10:27:08','1'),(125,'鎿嶄綔鎴愬姛',NULL,'鍒犻櫎鍥炴敹鏂囦欢',NULL,3,'POST','/recoveryfile/deleterecoveryfile','鎴愬姛','鍥炴敹绔欐枃浠舵帴鍙?,'127.0.0.1','2026-02-15 10:27:13','1'),(126,'鎿嶄綔鎴愬姛',NULL,'鍒犻櫎鍥炴敹鏂囦欢',NULL,3,'POST','/recoveryfile/deleterecoveryfile','鎴愬姛','鍥炴敹绔欐枃浠舵帴鍙?,'127.0.0.1','2026-02-15 10:27:15','1'),(127,'鎿嶄綔鎴愬姛',NULL,'鍒犻櫎鍥炴敹鏂囦欢',NULL,3,'POST','/recoveryfile/deleterecoveryfile','鎴愬姛','鍥炴敹绔欐枃浠舵帴鍙?,'127.0.0.1','2026-02-15 10:27:18','1'),(128,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:15','1'),(129,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:16','1'),(130,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:29','1'),(131,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:29','1'),(132,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:29','1'),(133,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:29','1'),(134,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:29','1'),(135,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:29','1'),(136,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:30','1'),(137,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:30','1'),(138,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:30','1'),(139,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:30','1'),(140,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:30','1'),(141,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:30','1'),(142,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:30','1'),(143,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:30','1'),(144,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:30','1'),(145,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:30','1'),(146,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:31','1'),(147,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:31','1'),(148,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:31','1'),(149,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:31','1'),(150,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:31','1'),(151,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:31','1'),(152,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:32','1'),(153,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:32','1'),(154,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:32','1'),(155,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:32','1'),(156,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:32','1'),(157,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:32','1'),(158,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:33','1'),(159,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:33','1'),(160,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:33','1'),(161,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:33','1'),(162,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:33','1'),(163,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:33','1'),(164,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:33','1'),(165,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:33','1'),(166,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:34','1'),(167,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:34','1'),(168,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:34','1'),(169,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:34','1'),(170,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:09:34','1'),(171,'鎿嶄綔鎴愬姛',NULL,'鍒犻櫎鏂囦欢',NULL,3,'POST','/file/deletefile','鎴愬姛','鏂囦欢鎺ュ彛','127.0.0.1','2026-02-15 11:11:51','1'),(172,'鎿嶄綔鎴愬姛',NULL,'鍒犻櫎鏂囦欢',NULL,3,'POST','/file/deletefile','鎴愬姛','鏂囦欢鎺ュ彛','127.0.0.1','2026-02-15 11:11:55','1'),(173,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:12:05','1'),(174,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:12:17','1'),(175,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:12:17','1'),(176,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:12:17','1'),(177,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:12:17','1'),(178,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:12:17','1'),(179,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:12:17','1'),(180,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:12:17','1'),(181,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:12:18','1'),(182,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:12:18','1'),(183,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:12:18','1'),(184,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-15 11:12:18','1'),(185,'鎿嶄綔鎴愬姛',NULL,'鍒犻櫎鏂囦欢',NULL,3,'POST','/file/deletefile','鎴愬姛','鏂囦欢鎺ュ彛','127.0.0.1','2026-02-15 11:12:42','1'),(186,'鎿嶄綔鎴愬姛',NULL,'鍒嗕韩鏂囦欢',NULL,3,'POST','/share/sharefile','鎴愬姛','鏂囦欢鍒嗕韩','127.0.0.1','2026-02-15 11:13:04','1'),(187,'鎵嬫満鍙锋垨瀵嗙爜閿欒锛?,NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','澶辫触','鐢ㄦ埛绠＄悊','127.0.0.1','2026-02-26 01:59:45',''),(188,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-02-26 02:00:10','1'),(189,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-02-26 02:02:07','1'),(190,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-02-26 02:16:09','1'),(191,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-02-26 02:17:26','1'),(192,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-02-26 02:17:47','1'),(193,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-02-26 02:19:33','1'),(194,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-02-26 02:21:49','1'),(195,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-02-26 15:00:51','1'),(196,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-02-26 15:06:23','1'),(197,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-02-26 15:08:11','1'),(198,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-02-26 15:09:07','1'),(199,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-02-26 15:27:59','1'),(200,'鎿嶄綔鎴愬姛',NULL,'鎵归噺鍒犻櫎鏂囦欢',NULL,3,'POST','/file/batchdeletefile','鎴愬姛','鏂囦欢鎺ュ彛','127.0.0.1','2026-02-26 19:13:54','1'),(201,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-26 19:14:06','1'),(202,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-26 19:14:06','1'),(203,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-26 19:14:06','1'),(204,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-26 19:14:06','1'),(205,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-26 19:14:06','1'),(206,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-26 19:14:06','1'),(207,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-26 19:14:06','1'),(208,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-26 19:14:07','1'),(209,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-26 19:14:07','1'),(210,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-26 19:14:07','1'),(211,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-26 19:14:07','1'),(212,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-02-28 17:41:58','1'),(213,'鎿嶄綔鎴愬姛',NULL,'鎵归噺鍒犻櫎鏂囦欢',NULL,3,'POST','/file/batchdeletefile','鎴愬姛','鏂囦欢鎺ュ彛','127.0.0.1','2026-02-28 17:42:20','1'),(214,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-28 17:42:43','1'),(215,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-02-28 17:42:44','1'),(216,'鎵嬫満鍙锋垨瀵嗙爜閿欒锛?,NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','澶辫触','鐢ㄦ埛绠＄悊','127.0.0.1','2026-02-28 18:16:22',''),(217,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-02-28 18:16:35','1'),(218,'鎿嶄綔鎴愬姛',NULL,'鎵归噺鍒犻櫎鍥炴敹鏂囦欢',NULL,3,'POST','/recoveryfile/batchdelete','鎴愬姛','鍥炴敹绔欐枃浠舵帴鍙?,'127.0.0.1','2026-02-28 18:37:40','1'),(219,'鎵嬫満鍙锋垨瀵嗙爜閿欒锛?,NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','澶辫触','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-02 02:05:21',''),(220,'鎵嬫満鍙锋垨瀵嗙爜閿欒锛?,NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','澶辫触','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-02 02:06:18',''),(221,'鎵嬫満鍙锋垨瀵嗙爜閿欒锛?,NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','澶辫触','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-02 02:06:36',''),(222,'鎵嬫満鍙锋垨瀵嗙爜閿欒锛?,NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','澶辫触','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-02 02:06:43',''),(223,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-02 02:06:55','1'),(224,'鎵嬫満鍙锋垨瀵嗙爜閿欒锛?,NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','澶辫触','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-02 02:08:31',''),(225,'鎵嬫満鍙锋垨瀵嗙爜閿欒锛?,NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','澶辫触','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-02 02:10:07',''),(226,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-02 02:10:23','1'),(227,'鎵嬫満鍙锋垨瀵嗙爜閿欒锛?,NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','澶辫触','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-02 02:10:55',''),(228,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-02 02:14:23','1'),(229,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-02 02:14:50','1'),(230,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-02 02:15:22','1'),(231,'鎵嬫満鍙锋垨瀵嗙爜閿欒锛?,NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','澶辫触','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-02 02:15:39',''),(232,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-02 02:15:49','1'),(233,'鎿嶄綔鎴愬姛',NULL,'鍒犻櫎鏂囦欢',NULL,3,'POST','/file/deletefile','鎴愬姛','鏂囦欢鎺ュ彛','127.0.0.1','2026-03-02 02:16:08','1'),(234,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-03-02 02:29:49','1'),(235,'鎵嬫満鍙锋垨瀵嗙爜閿欒锛?,NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','澶辫触','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-07 00:53:42',''),(236,'鎵嬫満鍙锋垨瀵嗙爜閿欒锛?,NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','澶辫触','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-07 00:53:55',''),(237,'鎵嬫満鍙锋垨瀵嗙爜閿欒锛?,NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','澶辫触','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-07 00:54:47',''),(238,'鎵嬫満鍙锋垨瀵嗙爜閿欒锛?,NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','澶辫触','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-07 00:54:53',''),(239,'鎵嬫満鍙锋垨瀵嗙爜閿欒锛?,NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','澶辫触','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-07 01:01:36',''),(240,'鎵嬫満鍙锋垨瀵嗙爜閿欒锛?,NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','澶辫触','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-07 01:01:48',''),(241,'鎵嬫満鍙锋垨瀵嗙爜閿欒锛?,NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','澶辫触','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-07 01:07:11',''),(242,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','0:0:0:0:0:0:0:1','2026-03-07 01:12:31','1'),(243,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-07 01:14:26','1'),(244,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-07 01:14:27','1'),(245,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-07 22:12:55','1'),(246,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-09 01:48:23','1'),(247,'鎿嶄綔鎴愬姛',NULL,'鍒犻櫎鏂囦欢',NULL,3,'POST','/file/deletefile','鎴愬姛','鏂囦欢鎺ュ彛','127.0.0.1','2026-03-09 01:48:28','1'),(248,'鎿嶄綔鎴愬姛',NULL,'鍒犻櫎鍥炴敹鏂囦欢',NULL,3,'POST','/recoveryfile/deleterecoveryfile','鎴愬姛','鍥炴敹绔欐枃浠舵帴鍙?,'127.0.0.1','2026-03-09 01:48:34','1'),(249,'鎿嶄綔鎴愬姛',NULL,'鍒犻櫎鍥炴敹鏂囦欢',NULL,3,'POST','/recoveryfile/deleterecoveryfile','鎴愬姛','鍥炴敹绔欐枃浠舵帴鍙?,'127.0.0.1','2026-03-09 01:48:37','1'),(250,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-09 02:44:25','1'),(251,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-09 02:46:46','1'),(252,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-09 02:50:07','1'),(253,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-09 02:51:20','1'),(254,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-09 03:56:51','1'),(255,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-09 04:16:50','1'),(256,'鎵嬫満鍙锋垨瀵嗙爜閿欒锛?,NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','澶辫触','鐢ㄦ埛绠＄悊','0:0:0:0:0:0:0:1','2026-03-09 04:19:37',''),(257,'鎵嬫満鍙锋垨瀵嗙爜閿欒锛?,NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','澶辫触','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-09 04:20:53',''),(258,'鎵嬫満鍙锋垨瀵嗙爜閿欒锛?,NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','澶辫触','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-09 04:21:10',''),(259,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-09 04:22:19','1'),(260,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-03-09 04:26:53','1'),(261,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-09 04:29:25','1'),(262,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-09 04:31:27','1'),(263,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-09 04:47:54','1'),(264,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-09 04:48:03','1'),(265,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-09 05:06:02','1'),(266,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-09 14:57:12','1'),(267,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-03-09 14:59:22','1'),(268,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-09 15:20:17','1'),(269,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-03-09 15:24:05','1'),(270,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-09 15:59:30','1'),(271,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-03-09 15:59:38','1'),(272,'鎿嶄綔鎴愬姛',NULL,'鏋侀€熶笂浼?,NULL,3,'GET','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-03-09 16:16:58','1'),(273,'鎿嶄綔鎴愬姛',NULL,'涓婁紶鏂囦欢',NULL,3,'POST','/filetransfer/uploadfile','鎴愬姛','鏂囦欢浼犺緭鎺ュ彛','127.0.0.1','2026-03-09 16:17:00','1'),(274,'鎿嶄綔鎴愬姛',NULL,'鐢ㄦ埛鐧诲綍',NULL,3,'GET','/user/login','鎴愬姛','鐢ㄦ埛绠＄悊','127.0.0.1','2026-03-09 17:18:49','1');
/*!40000 ALTER TABLE `operationlog` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `permission`
--

DROP TABLE IF EXISTS `permission`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `permission` (
  `permissionId` bigint NOT NULL AUTO_INCREMENT,
  `createTime` varchar(30) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鍒涘缓鏃堕棿',
  `createUserId` bigint DEFAULT NULL COMMENT '鍒涘缓鐢ㄦ埛id',
  `modifyTime` varchar(30) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '淇敼鏃堕棿',
  `modifyUserId` bigint DEFAULT NULL COMMENT '淇敼鐢ㄦ埛id',
  `orderNum` int DEFAULT NULL COMMENT '娆″簭',
  `parentId` bigint DEFAULT NULL COMMENT '鐖剁紪鍙?,
  `permissionCode` varchar(30) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鏉冮檺鏍囪瘑鐮?,
  `permissionName` varchar(30) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鏉冮檺鍚嶇О',
  `resourceType` int DEFAULT NULL COMMENT '璧勬簮绫诲瀷',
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

DROP TABLE IF EXISTS `picturefile`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `picturefile` (
  `pictureFileId` bigint NOT NULL AUTO_INCREMENT,
  `createTime` varchar(25) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鍒涘缓鏃堕棿',
  `createUserId` bigint DEFAULT NULL COMMENT '鍒涘缓鐢ㄦ埛id',
  `extendName` varchar(100) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鎵╁睍鍚?,
  `fileName` varchar(100) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鏂囦欢鍚?,
  `fileSize` bigint DEFAULT NULL COMMENT '鏂囦欢澶у皬',
  `fileUrl` varchar(500) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鏂囦欢url',
  `modifyTime` varchar(25) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '淇敼鏃堕棿',
  `modifyUserId` bigint DEFAULT NULL COMMENT '淇敼鐢ㄦ埛id',
  `storageType` int DEFAULT NULL COMMENT '瀛樺偍绫诲瀷',
  `userId` bigint DEFAULT NULL COMMENT '鐢ㄦ埛id',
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

DROP TABLE IF EXISTS `recoveryfile`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `recoveryfile` (
  `recoveryFileId` bigint NOT NULL AUTO_INCREMENT,
  `deleteBatchNum` varchar(50) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鍒犻櫎鎵规鍙?,
  `deleteTime` varchar(25) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鍒犻櫎鏃堕棿',
  `userFileId` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鐢ㄦ埛鏂囦欢id',
  PRIMARY KEY (`recoveryFileId`),
  UNIQUE KEY `user_file_id_index3` (`userFileId`)
) ENGINE=InnoDB AUTO_INCREMENT=23 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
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

DROP TABLE IF EXISTS `role`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `role` (
  `roleId` bigint NOT NULL AUTO_INCREMENT,
  `available` int DEFAULT NULL COMMENT '鏄惁鍙敤(0-涓嶅彲鐢?1-鍙敤)',
  `createTime` varchar(30) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鍒涘缓鏃堕棿',
  `createUserId` bigint DEFAULT NULL COMMENT '鍒涘缓鐢ㄦ埛id',
  `description` varchar(100) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '瑙掕壊鎻忚堪',
  `modifyTime` varchar(30) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '淇敼鏃堕棿',
  `modifyUserId` bigint DEFAULT NULL COMMENT '淇敼鐢ㄦ埛id',
  `roleName` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '瑙掕壊鍚?,
  PRIMARY KEY (`roleId`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `role`
--

LOCK TABLES `role` WRITE;
/*!40000 ALTER TABLE `role` DISABLE KEYS */;
INSERT INTO `role` VALUES (1,1,NULL,NULL,'瓒呯骇绠＄悊鍛?,'2021-11-10 20:46:06',NULL,'瓒呯骇绠＄悊鍛?),(2,1,NULL,NULL,'鏅€氱敤鎴?,NULL,NULL,'鏅€氱敤鎴?);
/*!40000 ALTER TABLE `role` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `role_permission`
--

DROP TABLE IF EXISTS `role_permission`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `role_permission` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `permissionId` bigint DEFAULT NULL COMMENT '鏉冮檺id',
  `roleId` bigint DEFAULT NULL COMMENT '瑙掕壊id',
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

DROP TABLE IF EXISTS `share`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `share` (
  `shareId` varchar(255) COLLATE utf8mb4_general_ci NOT NULL,
  `endTime` varchar(30) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '澶辨晥鏃堕棿',
  `extractionCode` varchar(10) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鎻愬彇鐮?,
  `shareBatchNum` varchar(40) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鍒嗕韩鎵规鍙?,
  `shareStatus` int DEFAULT NULL COMMENT '鍒嗕韩鐘舵€?0姝ｅ父,1宸插け鏁?2宸叉挙閿€)',
  `shareTime` varchar(30) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鍒嗕韩鏃堕棿',
  `shareType` int DEFAULT NULL COMMENT '鍒嗕韩绫诲瀷(0鍏叡,1绉佸瘑,2濂藉弸)',
  `userId` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鐢ㄦ埛id',
  PRIMARY KEY (`shareId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `share`
--

LOCK TABLES `share` WRITE;
/*!40000 ALTER TABLE `share` DISABLE KEYS */;
INSERT INTO `share` VALUES ('2003763168329605120','2025-12-16 00:00:00','617927','be496f00187c4dfcb8d06d4f1882a203',0,'2025-12-24 17:42:22',1,'1'),('2003763317390974976','2025-12-31 00:00:00',NULL,'fd14877ad0994160a1739b611afd85ef',0,'2025-12-24 17:42:57',0,'1'),('2022871755520647168','2026-02-17 00:00:00','752253','97f104a4ebec4dfeb72e62f673fd5170',0,'2026-02-15 11:13:04',1,'1');
/*!40000 ALTER TABLE `share` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sharefile`
--

DROP TABLE IF EXISTS `sharefile`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sharefile` (
  `shareFileId` varchar(255) COLLATE utf8mb4_general_ci NOT NULL,
  `shareBatchNum` varchar(50) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鍒嗕韩鎵规鍙?,
  `shareFilePath` varchar(100) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鍒嗕韩鏂囦欢璺緞',
  `userFileId` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鐢ㄦ埛鏂囦欢id',
  PRIMARY KEY (`shareFileId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sharefile`
--

LOCK TABLES `sharefile` WRITE;
/*!40000 ALTER TABLE `sharefile` DISABLE KEYS */;
INSERT INTO `sharefile` VALUES ('2003763168371548160','be496f00187c4dfcb8d06d4f1882a203','/','2003739368665915392'),('2003763317466472448','fd14877ad0994160a1739b611afd85ef','/','2003739368665915392'),('2022871755755528192','97f104a4ebec4dfeb72e62f673fd5170','/','2022871560183521281');
/*!40000 ALTER TABLE `sharefile` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `storage`
--

DROP TABLE IF EXISTS `storage`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `storage` (
  `storageId` bigint NOT NULL AUTO_INCREMENT,
  `modifyTime` varchar(25) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '淇敼鏃堕棿',
  `modifyUserId` bigint DEFAULT NULL COMMENT '淇敼鐢ㄦ埛id',
  `storageSize` bigint DEFAULT NULL COMMENT '鍗犵敤瀛樺偍澶у皬',
  `totalStorageSize` bigint DEFAULT NULL COMMENT '鎬诲瓨鍌ㄥぇ灏?,
  `userId` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL,
  PRIMARY KEY (`storageId`),
  UNIQUE KEY `userid_index` (`userId`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `storage`
--

LOCK TABLES `storage` WRITE;
/*!40000 ALTER TABLE `storage` DISABLE KEYS */;
INSERT INTO `storage` VALUES (1,NULL,NULL,NULL,1024,'1');
/*!40000 ALTER TABLE `storage` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sysparam`
--

DROP TABLE IF EXISTS `sysparam`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sysparam` (
  `sysParamId` bigint NOT NULL AUTO_INCREMENT,
  `groupName` varchar(50) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `sysParamDesc` varchar(50) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `sysParamKey` varchar(50) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `sysParamValue` varchar(50) COLLATE utf8mb4_general_ci DEFAULT NULL,
  PRIMARY KEY (`sysParamId`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sysparam`
--

LOCK TABLES `sysparam` WRITE;
/*!40000 ALTER TABLE `sysparam` DISABLE KEYS */;
INSERT INTO `sysparam` VALUES (1,NULL,'鎬诲瓨鍌ㄥぇ灏忥紙鍗曚綅M锛?,'totalStorageSize','1024'),(2,NULL,'绯荤粺鍒濆鍖栨暟鎹爣璇?,'initDataFlag','1'),(3,NULL,'褰撳墠鑴氭湰鐨勭増鏈彿','version','1.1.2');
/*!40000 ALTER TABLE `sysparam` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `uploadtask`
--

DROP TABLE IF EXISTS `uploadtask`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `uploadtask` (
  `uploadTaskId` bigint NOT NULL AUTO_INCREMENT,
  `extendName` varchar(100) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鎵╁睍鍚?,
  `fileName` varchar(100) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鏂囦欢鍚嶇О',
  `filePath` varchar(500) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鏂囦欢璺緞',
  `identifier` varchar(200) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT 'md5鍞竴鏍囪瘑',
  `uploadStatus` int DEFAULT NULL COMMENT '涓婁紶鐘舵€?1-鎴愬姛,0-澶辫触鎴栨湭瀹屾垚)',
  `uploadTime` varchar(25) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '涓婁紶鏃堕棿',
  `userId` bigint DEFAULT NULL COMMENT '鐢ㄦ埛id',
  PRIMARY KEY (`uploadTaskId`)
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `uploadtask`
--

LOCK TABLES `uploadtask` WRITE;
/*!40000 ALTER TABLE `uploadtask` DISABLE KEYS */;
INSERT INTO `uploadtask` VALUES (1,'jpg','寰俊鍥剧墖_20250812101452_79','/','1b8f603f324b6e7f67e84cef85887155',1,'2025-12-24 16:07:47',1),(2,'md','绯荤粺涓氬姟娴佺▼','/','a4ed297b987f18ca23c8f4ee129e01d3',1,'2025-12-24 22:35:05',1),(3,'jpg','mermaid-export','/','310aa11558cf9a082329f8ec14e2dedf',1,'2025-12-24 22:35:05',1),(4,'zip','automa-chrome-v1.29.12','/','de3197f121579b1f548ef4e18f88e823',1,'2025-12-26 00:18:49',1),(5,'json','LocalPrefs','/','6ed873111780a7ed6e0ff19f9106cef5',1,'2025-12-26 00:42:20',1),(6,'pdf','鍩轰簬Spring Boot+妫€绱㈠寮虹敓鎴愶紙RAG锛夌殑鏅鸿兘鍖荤枟缃戠洏绯荤粺璁捐涓庡疄鐜?(1)','/','9fcc4c5b607de95269e5f1a2909ed760',1,'2025-12-26 00:49:07',1),(7,'docx','鍩轰簬Spring Boot+妫€绱㈠寮虹敓鎴愶紙RAG锛夌殑鏅鸿兘鍖荤枟缃戠洏绯荤粺璁捐涓庡疄鐜癬2025-11-26_00-32-53','/','5f909fc90558097dbbfe3ed1e5aa8a2f',1,'2025-12-26 00:49:18',1),(8,'txt','[1]  钄＄,姊佸姏涓? 妫€绱㈠寮虹敓鎴愭妧鏈湪鍖诲棰嗗煙鐨勫簲鐢ㄤ笌鎸戞垬[J]','/','5f0d41532723c9a0ca749f0eb5af843e',2,'2026-02-08 18:28:41',1),(9,'png','鐢靛瓙绛惧悕','/','b459570b8f22fcc54392cc25f2f1635d',1,'2026-02-15 10:07:53',1),(10,'psd','鐢靛瓙绛惧悕','/A娴嬭瘯涓婁紶鏂囦欢澶?,'5e7bc2c324d29ba4ad878afcb1be1a35',1,'2026-02-15 10:19:47',1),(11,'html','sample-1','/A娴嬭瘯涓婁紶鏂囦欢澶?,'8fd223125312fbeac0c57d76a44e1c38',1,'2026-02-15 10:25:30',1),(12,'json','sample-1','/A娴嬭瘯涓婁紶鏂囦欢澶?,'f0185dd24e9f239821a250c0cddb9c11',1,'2026-02-15 10:25:30',1),(13,'csv','sample-1','/A娴嬭瘯涓婁紶鏂囦欢澶?,'b9de0d237457dc0a0cfa846c8499a774',1,'2026-02-15 10:25:30',1),(14,'mp3','file_example_MP3_1MG','/A娴嬭瘯涓婁紶鏂囦欢澶?,'2aded9b378dde5cfab310ec69f59fd24',1,'2026-02-15 10:25:30',1),(15,'mp4','oceans','/A娴嬭瘯涓婁紶鏂囦欢澶?,'2125298091532905922013119cc3d2e9',1,'2026-02-15 10:25:30',1),(16,'zip','sample-1','/A娴嬭瘯涓婁紶鏂囦欢澶?,'7e617bf2406befc3c066f0bec80b490e',1,'2026-02-15 10:25:44',1),(17,'pptx','sample1','/A娴嬭瘯涓婁紶鏂囦欢澶?,'c805ca59bad8e2a092f8545ad49adc53',1,'2026-02-15 10:25:44',1),(18,'docx','sample1','/A娴嬭瘯涓婁紶鏂囦欢澶?,'d68b445ceb1befbcb6bdc357e6896edc',1,'2026-02-15 10:25:44',1),(19,'pdf','鍓嶇鍚庣 寮€鍙戝疄涔?绠€娲?,'/A娴嬭瘯涓婁紶鏂囦欢澶?,'fe03f5e8c568eaedd81bbdda6f1ec61e',1,'2026-02-15 10:25:45',1),(20,'png','灞忓箷鎴浘 2025-07-11 142938','/','f2bc2f789566458d60ecbf1bfeb18fc1',1,'2026-02-28 17:42:43',1);
/*!40000 ALTER TABLE `uploadtask` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `uploadtaskdetail`
--

DROP TABLE IF EXISTS `uploadtaskdetail`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `uploadtaskdetail` (
  `uploadTaskDetailId` bigint NOT NULL AUTO_INCREMENT,
  `chunkNumber` int DEFAULT NULL COMMENT '褰撳墠鍒嗙墖鏁?,
  `chunkSize` bigint DEFAULT NULL COMMENT '褰撳墠鍒嗙墖澶у皬',
  `filePath` varchar(500) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鏂囦欢璺緞',
  `filename` varchar(100) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鏂囦欢鍚嶇О',
  `identifier` varchar(200) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鏂囦欢md5鍞竴鏍囪瘑',
  `relativePath` varchar(500) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鏂囦欢鐩稿璺緞',
  `totalChunks` int DEFAULT NULL COMMENT '鏂囦欢鎬诲垎鐗囨暟',
  `totalSize` bigint DEFAULT NULL COMMENT '鏂囦欢鎬诲ぇ灏?,
  PRIMARY KEY (`uploadTaskDetailId`)
) ENGINE=InnoDB AUTO_INCREMENT=47 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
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

DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
  `userId` varchar(20) COLLATE utf8mb4_general_ci NOT NULL,
  `addrArea` varchar(10) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鍖?,
  `addrCity` varchar(10) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '甯?,
  `addrProvince` varchar(10) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鐪?,
  `available` int DEFAULT NULL COMMENT '鏄惁鍙敤(0-涓嶅彲鐢?1-鍙敤)',
  `birthday` varchar(30) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鐢熸棩',
  `email` varchar(100) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '閭',
  `imageUrl` varchar(100) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '澶村儚',
  `industry` varchar(50) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '琛屼笟',
  `intro` varchar(5000) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '涓汉绠€浠?,
  `lastLoginTime` varchar(30) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鏈€鍚庣櫥褰曟椂闂?,
  `modifyTime` varchar(30) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '淇敼鏃堕棿',
  `modifyUserId` bigint DEFAULT NULL COMMENT '淇敼鐢ㄦ埛id',
  `password` varchar(35) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '瀵嗙爜',
  `position` varchar(50) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鍦板尯',
  `registerTime` varchar(30) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '娉ㄥ唽鏃堕棿',
  `salt` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鐩?,
  `sex` varchar(3) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鎬у埆',
  `telephone` varchar(15) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鎵嬫満鍙?,
  `username` varchar(30) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鐢ㄦ埛鍚?,
  `wxOpenId` varchar(28) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT 'open id',
  PRIMARY KEY (`userId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user`
--

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
INSERT INTO `user` VALUES ('1',NULL,NULL,NULL,1,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,'df655ad8d3229f3269fad2a8bab59b6c',NULL,NULL,'admin',NULL,'admin','admin',NULL);
/*!40000 ALTER TABLE `user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user_role`
--

DROP TABLE IF EXISTS `user_role`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_role` (
  `userRoleId` bigint NOT NULL AUTO_INCREMENT,
  `roleId` bigint DEFAULT NULL,
  `userId` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL,
  PRIMARY KEY (`userRoleId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user_role`
--

LOCK TABLES `user_role` WRITE;
/*!40000 ALTER TABLE `user_role` DISABLE KEYS */;
/*!40000 ALTER TABLE `user_role` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `userfile`
--

DROP TABLE IF EXISTS `userfile`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `userfile` (
  `userFileId` varchar(20) COLLATE utf8mb4_general_ci NOT NULL,
  `createTime` varchar(30) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鍒涘缓鏃堕棿',
  `createUserId` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鍒涘缓鐢ㄦ埛id',
  `deleteBatchNum` varchar(50) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鍒犻櫎鎵规鍙?,
  `deleteFlag` int DEFAULT NULL COMMENT '鍒犻櫎鏍囪瘑(0-鏈垹闄わ紝1-宸插垹闄?',
  `deleteTime` varchar(25) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鍒犻櫎鏃堕棿',
  `extendName` varchar(100) COLLATE utf8mb4_general_ci DEFAULT '' COMMENT '鎵╁睍鍚?,
  `fileId` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鏂囦欢id',
  `fileName` varchar(100) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鏂囦欢鍚?,
  `filePath` varchar(500) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鏂囦欢璺緞',
  `isDir` int DEFAULT NULL COMMENT '鏄惁鏄洰褰?0-鍚?1-鏄?',
  `modifyTime` varchar(30) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '淇敼鏃堕棿',
  `modifyUserId` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '淇敼鐢ㄦ埛id',
  `uploadTime` varchar(25) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '淇敼鏃堕棿',
  `userId` bigint DEFAULT NULL COMMENT '鐢ㄦ埛id',
  PRIMARY KEY (`userFileId`),
  UNIQUE KEY `fileindex` (`userId`,`filePath`,`fileName`,`extendName`,`deleteFlag`,`isDir`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `userfile`
--

LOCK TABLES `userfile` WRITE;
/*!40000 ALTER TABLE `userfile` DISABLE KEYS */;
INSERT INTO `userfile` VALUES ('2030920774449635328','2026-03-09 16:17:00','1',NULL,0,NULL,'png','2030920774944563200','鐢靛瓙绛惧悕','/',0,NULL,NULL,'2026-03-09 16:17:00',1);
/*!40000 ALTER TABLE `userfile` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `userlogininfo`
--

DROP TABLE IF EXISTS `userlogininfo`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `userlogininfo` (
  `userLoginId` bigint NOT NULL AUTO_INCREMENT,
  `userId` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鐢ㄦ埛id',
  `userloginDate` varchar(30) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '鐢ㄦ埛鐧诲綍鏃ユ湡',
  PRIMARY KEY (`userLoginId`)
) ENGINE=InnoDB AUTO_INCREMENT=524 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `userlogininfo`
--

LOCK TABLES `userlogininfo` WRITE;
/*!40000 ALTER TABLE `userlogininfo` DISABLE KEYS */;
INSERT INTO `userlogininfo` VALUES (59,'1','2025-12-24 22:34:46'),(88,'1','2025-12-25 23:55:58'),(132,'1','2025-12-26 22:21:06'),(133,'1','2025-12-27 22:14:04'),(134,'1','2025-12-30 22:29:32'),(354,'1','2026-02-08 23:18:24'),(356,'1','2026-02-14 01:33:04'),(454,'1','2026-02-15 11:18:02'),(518,'1','2026-02-26 20:01:57'),(523,'1','2026-03-07 22:08:48');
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

-- Dump completed on 2026-03-09 18:34:05

