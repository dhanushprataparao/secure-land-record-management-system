-- MySQL dump 10.13  Distrib 26.10.0, for macos15 (arm64)
--
-- Host: localhost    Database: slrms_db
-- ------------------------------------------------------
-- Server version	26.10.0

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
-- Table structure for table `app_settings`
--

DROP TABLE IF EXISTS `app_settings`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `app_settings` (
  `setting_key` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `setting_value` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `description` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`setting_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `app_settings`
--

LOCK TABLES `app_settings` WRITE;
/*!40000 ALTER TABLE `app_settings` DISABLE KEYS */;
INSERT INTO `app_settings` VALUES ('app.initialized','true','Whether initial setup has been completed','2026-10-31 15:44:43','2026-10-31 15:44:43'),('app.name','SLRMS','Application name','2026-10-31 15:44:43','2026-10-31 15:44:43'),('app.version','1.0.0','Application version','2026-10-31 15:44:43','2026-10-31 15:44:43');
/*!40000 ALTER TABLE `app_settings` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `audit_logs`
--

DROP TABLE IF EXISTS `audit_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `audit_logs` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint DEFAULT NULL,
  `username` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `user_role` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `action` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `entity_type` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `entity_id` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ip_address` varchar(45) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `description` text COLLATE utf8mb4_unicode_ci,
  `previous_value` text COLLATE utf8mb4_unicode_ci,
  `new_value` text COLLATE utf8mb4_unicode_ci,
  `event_hash` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_audit_created` (`created_at`),
  KEY `idx_audit_user` (`user_id`),
  KEY `idx_audit_action` (`action`),
  KEY `idx_audit_entity` (`entity_type`,`entity_id`),
  CONSTRAINT `fk_audit_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=39 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `audit_logs`
--

LOCK TABLES `audit_logs` WRITE;
/*!40000 ALTER TABLE `audit_logs` DISABLE KEYS */;
INSERT INTO `audit_logs` VALUES (1,1,'admin','ROLE_SUPER_ADMIN','SYSTEM_INITIALIZATION','SYSTEM','1','127.0.0.1','Secure Land Record Management System database initialized with schema v2.0',NULL,NULL,NULL,'2026-10-31 15:55:17'),(2,2,'officer1','ROLE_LAND_OFFICER','LAND_REGISTRATION','LAND_RECORD','LR-2026-00101','127.0.0.1','Registered agricultural land record Survey 142/2A in Narsapur',NULL,NULL,NULL,'2026-10-31 15:55:17'),(3,2,'officer1','ROLE_LAND_OFFICER','LAND_REGISTRATION','LAND_RECORD','LR-2026-00102','127.0.0.1','Registered residential plot Survey 89/1B in Madhapur',NULL,NULL,NULL,'2026-10-31 15:55:17'),(4,1,'admin','ROLE_SUPER_ADMIN','LOGIN_FAILURE','USER','1','0:0:0:0:0:0:0:1','Failed login attempt (1/5) from IP: 0:0:0:0:0:0:0:1',NULL,NULL,'2e6f57a4f913904c34bd9c6ce85266385f5d5542f69e13a37a779453566a251f','2026-10-31 11:15:48'),(5,1,'admin','ROLE_SUPER_ADMIN','LOGIN_FAILURE','USER','1','0:0:0:0:0:0:0:1','Failed login attempt (2/5) from IP: 0:0:0:0:0:0:0:1',NULL,NULL,'74030847f65afb6b8292d3d3fae2556ee3112812b76c7072e358014739f6096b','2026-10-31 11:15:54'),(6,1,'admin','ROLE_SUPER_ADMIN','LOGIN_FAILURE','USER','1','0:0:0:0:0:0:0:1','Failed login attempt (3/5) from IP: 0:0:0:0:0:0:0:1',NULL,NULL,'e8f6e36045677e1e5297ac29121f9efb342960cf8569a1c6efd0fb55e1009760','2026-10-31 11:16:15'),(7,1,'admin','ROLE_SUPER_ADMIN','LOGIN_SUCCESS','USER','1','0:0:0:0:0:0:0:1','User logged in successfully from IP: 0:0:0:0:0:0:0:1',NULL,NULL,'a1ba392876bc1234ab6393fe595fcab893b4d0c4eb28fa08831500f23e695830','2026-10-31 11:18:50'),(8,2,'officer1','ROLE_LAND_OFFICER','LOGIN_SUCCESS','USER','2','0:0:0:0:0:0:0:1','User logged in successfully from IP: 0:0:0:0:0:0:0:1',NULL,NULL,'fc3117a46f4001bf3237492060927604846cad172471785d539e37266ad399ce','2026-10-31 11:18:59'),(9,3,'approver1','ROLE_APPROVING_OFFICER','LOGIN_SUCCESS','USER','3','0:0:0:0:0:0:0:1','User logged in successfully from IP: 0:0:0:0:0:0:0:1',NULL,NULL,'4f0d5ca17e3a588fed2853744716b65f7632969d1411011038611036100c4147','2026-10-31 11:19:06'),(10,4,'citizen1','ROLE_PUBLIC_USER','LOGIN_SUCCESS','USER','4','0:0:0:0:0:0:0:1','User logged in successfully from IP: 0:0:0:0:0:0:0:1',NULL,NULL,'572505a7ff39d81575f6ebc15d2281ab29347ce058d18ea8522d02d7869800d7','2026-10-31 11:19:15'),(11,4,'citizen1','ROLE_PUBLIC_USER','LOGIN_SUCCESS','USER','4','0:0:0:0:0:0:0:1','User logged in successfully from IP: 0:0:0:0:0:0:0:1',NULL,NULL,'fbf50954e483502c4205113ad7e0e7732025fd0f84b55bc14c8a95a27619b7de','2026-10-31 11:31:59'),(12,NULL,'SYSTEM','SYSTEM','LOGIN_FAILURE','USER','UNKNOWN','0:0:0:0:0:0:0:1','Failed login attempt for unknown username \' admin \' from IP: 0:0:0:0:0:0:0:1',NULL,NULL,'b88e5e8b539e29d4ef4d262de872a9533fb965047be995004e82d1274bd60f0d','2026-10-31 11:33:25'),(13,1,'admin','ROLE_SUPER_ADMIN','LOGIN_FAILURE','USER','1','0:0:0:0:0:0:0:1','Failed login attempt (1/5) from IP: 0:0:0:0:0:0:0:1',NULL,NULL,'568c3876c9f8ffe6b15e1859f430603a0bde0b1451ce6d03686f67bd522ae9cf','2026-10-31 11:33:45'),(14,2,'officer1','ROLE_LAND_OFFICER','LOGIN_SUCCESS','USER','2','0:0:0:0:0:0:0:1','User logged in successfully from IP: 0:0:0:0:0:0:0:1',NULL,NULL,'9812533ee35f9ada40a679af4ef9857d64c5004f95d487dfb0d46b62682b0940','2026-10-31 11:34:27'),(15,3,'approver1','ROLE_APPROVING_OFFICER','LOGIN_SUCCESS','USER','3','0:0:0:0:0:0:0:1','User logged in successfully from IP: 0:0:0:0:0:0:0:1',NULL,NULL,'811d522f002a62c63842bdec641fb19281400c8ff2d2f684a4bc37ffae690f28','2026-10-31 11:36:32'),(16,3,'approver1','ROLE_APPROVING_OFFICER','PROFILE_UPDATED','USER','3','127.0.0.1','User updated personal profile details',NULL,NULL,'9df699c09faa7a8c5b8cd75d5f83a1406958faba1370fa7b5f6fc726163e280e','2026-10-31 11:37:26'),(17,2,'officer1','ROLE_LAND_OFFICER','LOGIN_SUCCESS','USER','2','0:0:0:0:0:0:0:1','User logged in successfully from IP: 0:0:0:0:0:0:0:1',NULL,NULL,'8d050db5b17a2ee88f61b95a00ab41352718467b79f02d32a275857d65264683','2026-10-31 11:39:26'),(18,5,'ananya_citizen','ROLE_PUBLIC_USER','PUBLIC_USER_REGISTERED','USER','5','127.0.0.1','Citizen registered new public account \'ananya_citizen\'',NULL,NULL,'eaa7135da59dc14e609411f0eee82e0f18bf9873e8e406581a25bcbccd875849','2026-10-31 23:38:27'),(19,5,'ananya_citizen','ROLE_PUBLIC_USER','LOGIN_SUCCESS','USER','5','0:0:0:0:0:0:0:1','User logged in successfully from IP: 0:0:0:0:0:0:0:1',NULL,NULL,'42e7091b6c6ad58cac6f98569e8ac6570cbea8a390ec24588679e629dc08924d','2026-10-31 23:38:27'),(20,1,'admin','ROLE_SUPER_ADMIN','LOGIN_SUCCESS','USER','1','0:0:0:0:0:0:0:1','User logged in successfully from IP: 0:0:0:0:0:0:0:1',NULL,NULL,'1007fdc18376452eb5a40b7918ebe084b6b4cbaa10aaf0a366056fe4913dc14f','2026-10-31 23:43:07'),(21,1,'admin','ROLE_SUPER_ADMIN','LOGIN_FAILURE','USER','1','0:0:0:0:0:0:0:1','Failed login attempt (1/5) from IP: 0:0:0:0:0:0:0:1',NULL,NULL,'16a33af54bc61e5433d04ed2a0b66dc65226fb8edaa9687add9423cc1ef4a429','2026-10-31 23:43:07'),(22,1,'admin','ROLE_SUPER_ADMIN','LOGIN_SUCCESS','USER','1','0:0:0:0:0:0:0:1','User logged in successfully from IP: 0:0:0:0:0:0:0:1',NULL,NULL,'afd6651913dc225c307ff9ee6e65dd6624c5f0049ce180a2be92d26674deac43','2026-10-31 23:47:06'),(23,1,'admin','ROLE_SUPER_ADMIN','LOGIN_SUCCESS','USER','1','0:0:0:0:0:0:0:1','User logged in successfully from IP: 0:0:0:0:0:0:0:1',NULL,NULL,'c8a364a3ef6599cd5914725b3755adbee70e38e6737e156b258b8a5cfe238ab4','2026-10-31 23:47:13'),(24,1,'admin','ROLE_SUPER_ADMIN','LOGIN_SUCCESS','USER','1','0:0:0:0:0:0:0:1','User logged in successfully from IP: 0:0:0:0:0:0:0:1',NULL,NULL,'986e36bc3bd42a0712842599b74ba9de1c22a16ad926b639e1b171c4b8d92693','2026-11-01 00:07:34'),(25,1,'admin','ROLE_SUPER_ADMIN','LOGIN_SUCCESS','USER','1','0:0:0:0:0:0:0:1','User logged in successfully from IP: 0:0:0:0:0:0:0:1',NULL,NULL,'545b3e4d644ac0bc13750abe010b9cf2aa9d3c3117c8c43c0176b1a167fd0b97','2026-11-01 00:08:29'),(26,1,'admin','ROLE_SUPER_ADMIN','LOGIN_SUCCESS','USER','1','0:0:0:0:0:0:0:1','User logged in successfully from IP: 0:0:0:0:0:0:0:1',NULL,NULL,'e91c5b789240af4c048375c40af8a8414be8856fa7cd9f5e30ea96d3686192f3','2026-11-01 00:12:56'),(27,1,'admin','ROLE_SUPER_ADMIN','LOGIN_SUCCESS','USER','1','0:0:0:0:0:0:0:1','User logged in successfully from IP: 0:0:0:0:0:0:0:1',NULL,NULL,'8df9096869151dc877c2e098a56429617e78a35c5dd63bbf32a28f39ddda38ee','2026-11-01 00:17:25'),(28,1,'admin','ROLE_SUPER_ADMIN','LOGIN_SUCCESS','USER','1','0:0:0:0:0:0:0:1','User logged in successfully from IP: 0:0:0:0:0:0:0:1',NULL,NULL,'7eeca5222f591fd9668108ea0081110129350b43a2f8c767cac67ae095d9e152','2026-11-01 00:24:41'),(29,1,'admin','ROLE_SUPER_ADMIN','LOGIN_SUCCESS','USER','1','0:0:0:0:0:0:0:1','User logged in successfully from IP: 0:0:0:0:0:0:0:1',NULL,NULL,'836fa2b1a6b4c6bb43d4866ef1387f4290c57e9438f27872917c5a8f6ff0a71c','2026-11-01 00:26:41'),(30,1,'admin','ROLE_SUPER_ADMIN','LAND_RECORD_UPDATED','LAND_RECORD','LR-2026-00101','127.0.0.1','Updated permitted metadata for land record LR-2026-00101','description=Fertile wetland with borewell irrigation connection and coconut trees boundary., isPublic=true','description=Fertile wetland with borewell irrigation connection and coconut trees boundary., isPublic=true','ef28df2951cb1ceb0ca3b4a5fe297ab2716370055639cf3857bd36dd142cbe47','2026-11-01 00:28:00'),(31,4,'citizen1','ROLE_PUBLIC_USER','LOGIN_SUCCESS','USER','4','0:0:0:0:0:0:0:1','User logged in successfully from IP: 0:0:0:0:0:0:0:1',NULL,NULL,'1fc5faa754c187b6e99b9d8cc4e189a7c8a2e18163b3050dc13226d1591e547f','2026-11-01 00:33:17'),(32,1,'admin','ROLE_SUPER_ADMIN','LOGIN_FAILURE','USER','1','0:0:0:0:0:0:0:1','Failed login attempt (1/5) from IP: 0:0:0:0:0:0:0:1',NULL,NULL,'692251e4126ac6fc3d9c1e3f26354e9aa2bf71da2eb126edf7067155ba067bf0','2026-11-01 00:38:02'),(33,1,'admin','ROLE_SUPER_ADMIN','LOGIN_SUCCESS','USER','1','0:0:0:0:0:0:0:1','User logged in successfully from IP: 0:0:0:0:0:0:0:1',NULL,NULL,'58f5b5f1c52a431146bd5032aca5ced27c0a05107d6775699340f644ca9958da','2026-11-01 00:38:25'),(34,1,'admin','ROLE_SUPER_ADMIN','LOGIN_SUCCESS','USER','1','0:0:0:0:0:0:0:1','User logged in successfully from IP: 0:0:0:0:0:0:0:1',NULL,NULL,'51cb06e0e95b028602d039579cbfcce05881f2f66aeb9383db368ddf1fe1393e','2026-11-01 00:44:52'),(35,1,'admin','ROLE_SUPER_ADMIN','LOGIN_SUCCESS','USER','1','0:0:0:0:0:0:0:1','User logged in successfully from IP: 0:0:0:0:0:0:0:1',NULL,NULL,'eb258f95b7c489148c375c6a4081e30f7c7b8c00b0fbf1c19053febc2bb2c821','2026-11-01 00:49:09'),(36,2,'officer1','ROLE_LAND_OFFICER','LOGIN_SUCCESS','USER','2','0:0:0:0:0:0:0:1','User logged in successfully from IP: 0:0:0:0:0:0:0:1',NULL,NULL,'c2873559166ce08ab94d1e93402b27e8e2d4f51fe898405de25e1a5a26b4cb4e','2026-11-01 00:52:23'),(37,1,'admin','ROLE_SUPER_ADMIN','LOGIN_SUCCESS','USER','1','0:0:0:0:0:0:0:1','User logged in successfully from IP: 0:0:0:0:0:0:0:1',NULL,NULL,'8c310d7ffcc9ec5f303ebf664c70f14b4a0e81fd0cc145a97b4bd9af8f7d21d6','2026-11-01 01:01:49'),(38,2,'officer1','ROLE_LAND_OFFICER','LOGIN_SUCCESS','USER','2','0:0:0:0:0:0:0:1','User logged in successfully from IP: 0:0:0:0:0:0:0:1',NULL,NULL,'72470f1197e6c7326c1c1b39bd38605de21995c9100c49da4cded2b60e8cf566','2026-11-01 01:08:40');
/*!40000 ALTER TABLE `audit_logs` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `flyway_schema_history`
--

DROP TABLE IF EXISTS `flyway_schema_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `flyway_schema_history` (
  `installed_rank` int NOT NULL,
  `version` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `description` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL,
  `type` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `script` varchar(1000) COLLATE utf8mb4_unicode_ci NOT NULL,
  `checksum` int DEFAULT NULL,
  `installed_by` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `installed_on` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `execution_time` int NOT NULL,
  `success` tinyint(1) NOT NULL,
  PRIMARY KEY (`installed_rank`),
  KEY `flyway_schema_history_s_idx` (`success`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `flyway_schema_history`
--

LOCK TABLES `flyway_schema_history` WRITE;
/*!40000 ALTER TABLE `flyway_schema_history` DISABLE KEYS */;
INSERT INTO `flyway_schema_history` VALUES (1,'1','Initial Schema','SQL','V1__Initial_Schema.sql',-1761553565,'slrms_user','2026-10-31 15:44:43',5,1),(2,'2','Schema And Seed Data','SQL','V2__Schema_And_Seed_Data.sql',1219310958,'slrms_user','2026-10-31 15:55:17',69,1);
/*!40000 ALTER TABLE `flyway_schema_history` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `land_documents`
--

DROP TABLE IF EXISTS `land_documents`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `land_documents` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `document_name` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `file_name` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `file_path` varchar(500) COLLATE utf8mb4_unicode_ci NOT NULL,
  `content_type` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `file_size` bigint NOT NULL,
  `document_type` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `sha256_hash` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `land_record_id` bigint NOT NULL,
  `transfer_request_id` bigint DEFAULT NULL,
  `uploaded_by_user_id` bigint NOT NULL,
  `uploaded_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `fk_doc_uploaded_by` (`uploaded_by_user_id`),
  KEY `idx_doc_land` (`land_record_id`),
  KEY `idx_doc_transfer` (`transfer_request_id`),
  CONSTRAINT `fk_doc_land` FOREIGN KEY (`land_record_id`) REFERENCES `land_records` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_doc_transfer` FOREIGN KEY (`transfer_request_id`) REFERENCES `transfer_requests` (`id`) ON DELETE SET NULL,
  CONSTRAINT `fk_doc_uploaded_by` FOREIGN KEY (`uploaded_by_user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `land_documents`
--

LOCK TABLES `land_documents` WRITE;
/*!40000 ALTER TABLE `land_documents` DISABLE KEYS */;
/*!40000 ALTER TABLE `land_documents` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `land_owners`
--

DROP TABLE IF EXISTS `land_owners`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `land_owners` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `full_name` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  `guardian_name` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  `contact_number` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `email` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `address` text COLLATE utf8mb4_unicode_ci NOT NULL,
  `id_type` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `id_number_masked` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_owners_name` (`full_name`),
  KEY `idx_owners_contact` (`contact_number`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `land_owners`
--

LOCK TABLES `land_owners` WRITE;
/*!40000 ALTER TABLE `land_owners` DISABLE KEYS */;
INSERT INTO `land_owners` VALUES (1,'Aarav Patel','Mahesh Patel','+91 98450 12345','aarav.patel@example.com','Flat 402, Green Meadows, Gachibowli, Hyderabad, Telangana','AADHAAR','XXXXXXXX4582','2026-10-31 15:55:17','2026-10-31 15:55:17'),(2,'Priya Sharma','Anand Sharma','+91 97410 54321','priya.sharma@example.com','House 12-3/A, Gandhi Road, Tirupati, Andhra Pradesh','AADHAAR','XXXXXXXX8912','2026-10-31 15:55:17','2026-10-31 15:55:17'),(3,'Mohammad Farooq','Abdul Hameed','+91 99887 76655','m.farooq@example.com','Plot 88, Jubilee Hills, Hyderabad, Telangana','PAN','XXXXX3421K','2026-10-31 15:55:17','2026-10-31 15:55:17'),(4,'Lakshmi Devi','Narayana Swamy','+91 94401 22334','lakshmi.devi@example.com','Village No. 5, Rajahmundry Rural, East Godavari, Andhra Pradesh','VOTER_ID','XXX982341','2026-10-31 15:55:17','2026-10-31 15:55:17');
/*!40000 ALTER TABLE `land_owners` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `land_records`
--

DROP TABLE IF EXISTS `land_records`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `land_records` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `land_id` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `survey_number` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `subdivision_number` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `land_type` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `total_area` decimal(12,4) NOT NULL,
  `area_unit` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `property_description` text COLLATE utf8mb4_unicode_ci,
  `registration_date` date NOT NULL,
  `village` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `mandal` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `district` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `state` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `postal_code` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `status` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'ACTIVE',
  `is_public` tinyint(1) NOT NULL DEFAULT '1',
  `current_owner_id` bigint NOT NULL,
  `registered_by_user_id` bigint NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `land_id` (`land_id`),
  KEY `fk_land_current_owner` (`current_owner_id`),
  KEY `fk_land_registered_by` (`registered_by_user_id`),
  KEY `idx_land_id` (`land_id`),
  KEY `idx_land_survey` (`survey_number`,`subdivision_number`),
  KEY `idx_land_location` (`district`,`mandal`,`village`),
  KEY `idx_land_status` (`status`),
  KEY `idx_land_is_public` (`is_public`),
  CONSTRAINT `fk_land_current_owner` FOREIGN KEY (`current_owner_id`) REFERENCES `land_owners` (`id`),
  CONSTRAINT `fk_land_registered_by` FOREIGN KEY (`registered_by_user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `land_records`
--

LOCK TABLES `land_records` WRITE;
/*!40000 ALTER TABLE `land_records` DISABLE KEYS */;
INSERT INTO `land_records` VALUES (1,'LR-2026-00101','142','2A','AGRICULTURAL',3.5000,'ACRES','Fertile wetland with borewell irrigation connection and coconut trees boundary.','2026-01-15','Narsapur','Medak','Medak','Telangana','502313','ACTIVE',1,1,2,'2026-10-31 15:55:17','2026-11-01 06:29:46'),(2,'LR-2026-00102','89','1B','RESIDENTIAL',2400.0000,'SQ_FEET','Corner residential plot in approved layout with 40ft road facing North.','2026-02-10','Madhapur','Serilingampally','Rangareddy','Telangana','500081','ACTIVE',1,2,2,'2026-10-31 15:55:17','2026-11-01 06:29:46'),(3,'LR-2026-00103','310','4C','COMMERCIAL',1.2500,'ACRES','Commercial property on Highway frontage suitable for warehouse or logistics.','2026-03-05','Shamshabad','Shamshabad','Rangareddy','Telangana','501218','ACTIVE',1,3,2,'2026-10-31 15:55:17','2026-11-01 06:29:46'),(4,'LR-2026-00104','45','3','AGRICULTURAL',5.0000,'ACRES','Dry land parcel adjacent to canal with motor pump facility.','2026-04-12','Alwal','Malkajgiri','Medchal-Malkajgiri','Telangana','500010','ACTIVE',1,4,2,'2026-10-31 15:55:17','2026-11-01 06:29:46');
/*!40000 ALTER TABLE `land_records` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ownership_history`
--

DROP TABLE IF EXISTS `ownership_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ownership_history` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `land_record_id` bigint NOT NULL,
  `previous_owner_id` bigint NOT NULL,
  `new_owner_id` bigint NOT NULL,
  `transfer_request_id` bigint DEFAULT NULL,
  `transfer_date` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `approved_by_user_id` bigint NOT NULL,
  `remarks` text COLLATE utf8mb4_unicode_ci,
  `blockchain_hash` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_hist_prev_owner` (`previous_owner_id`),
  KEY `fk_hist_new_owner` (`new_owner_id`),
  KEY `fk_hist_transfer_req` (`transfer_request_id`),
  KEY `fk_hist_approved_by` (`approved_by_user_id`),
  KEY `idx_hist_land` (`land_record_id`),
  KEY `idx_hist_date` (`transfer_date`),
  CONSTRAINT `fk_hist_approved_by` FOREIGN KEY (`approved_by_user_id`) REFERENCES `users` (`id`),
  CONSTRAINT `fk_hist_land` FOREIGN KEY (`land_record_id`) REFERENCES `land_records` (`id`),
  CONSTRAINT `fk_hist_new_owner` FOREIGN KEY (`new_owner_id`) REFERENCES `land_owners` (`id`),
  CONSTRAINT `fk_hist_prev_owner` FOREIGN KEY (`previous_owner_id`) REFERENCES `land_owners` (`id`),
  CONSTRAINT `fk_hist_transfer_req` FOREIGN KEY (`transfer_request_id`) REFERENCES `transfer_requests` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ownership_history`
--

LOCK TABLES `ownership_history` WRITE;
/*!40000 ALTER TABLE `ownership_history` DISABLE KEYS */;
INSERT INTO `ownership_history` VALUES (1,1,1,1,NULL,'2026-01-15 05:00:00',3,'Initial registration and title deed verification',NULL),(2,2,2,2,NULL,'2026-02-10 06:15:00',3,'Initial registration upon layout plot allocation',NULL),(3,3,3,3,NULL,'2026-03-05 08:45:00',3,'Initial commercial registration',NULL),(4,4,4,4,NULL,'2026-04-12 04:00:00',3,'Initial agricultural record creation',NULL);
/*!40000 ALTER TABLE `ownership_history` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `roles`
--

DROP TABLE IF EXISTS `roles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `roles` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `description` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `name` (`name`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `roles`
--

LOCK TABLES `roles` WRITE;
/*!40000 ALTER TABLE `roles` DISABLE KEYS */;
INSERT INTO `roles` VALUES (1,'ROLE_SUPER_ADMIN','Full system administration, user management, audit review','2026-10-31 15:55:17'),(2,'ROLE_LAND_OFFICER','Land registration, record management, transfer requests','2026-10-31 15:55:17'),(3,'ROLE_APPROVING_OFFICER','Review and approve or reject land transfer requests','2026-10-31 15:55:17'),(4,'ROLE_PUBLIC_USER','Public land search with limited non-sensitive record view','2026-10-31 15:55:17');
/*!40000 ALTER TABLE `roles` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `transfer_requests`
--

DROP TABLE IF EXISTS `transfer_requests`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `transfer_requests` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `request_number` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `land_record_id` bigint NOT NULL,
  `current_owner_id` bigint NOT NULL,
  `new_owner_id` bigint NOT NULL,
  `requested_by_user_id` bigint NOT NULL,
  `reviewed_by_user_id` bigint DEFAULT NULL,
  `status` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'PENDING',
  `transfer_reason` text COLLATE utf8mb4_unicode_ci,
  `review_remarks` text COLLATE utf8mb4_unicode_ci,
  `request_date` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `review_date` timestamp NULL DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `request_number` (`request_number`),
  KEY `fk_transfer_curr_owner` (`current_owner_id`),
  KEY `fk_transfer_new_owner` (`new_owner_id`),
  KEY `fk_transfer_requested_by` (`requested_by_user_id`),
  KEY `fk_transfer_reviewed_by` (`reviewed_by_user_id`),
  KEY `idx_transfer_number` (`request_number`),
  KEY `idx_transfer_status` (`status`),
  KEY `idx_transfer_land_id` (`land_record_id`),
  CONSTRAINT `fk_transfer_curr_owner` FOREIGN KEY (`current_owner_id`) REFERENCES `land_owners` (`id`),
  CONSTRAINT `fk_transfer_land` FOREIGN KEY (`land_record_id`) REFERENCES `land_records` (`id`),
  CONSTRAINT `fk_transfer_new_owner` FOREIGN KEY (`new_owner_id`) REFERENCES `land_owners` (`id`),
  CONSTRAINT `fk_transfer_requested_by` FOREIGN KEY (`requested_by_user_id`) REFERENCES `users` (`id`),
  CONSTRAINT `fk_transfer_reviewed_by` FOREIGN KEY (`reviewed_by_user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `transfer_requests`
--

LOCK TABLES `transfer_requests` WRITE;
/*!40000 ALTER TABLE `transfer_requests` DISABLE KEYS */;
/*!40000 ALTER TABLE `transfer_requests` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user_roles`
--

DROP TABLE IF EXISTS `user_roles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_roles` (
  `user_id` bigint NOT NULL,
  `role_id` bigint NOT NULL,
  PRIMARY KEY (`user_id`,`role_id`),
  KEY `fk_user_roles_role` (`role_id`),
  CONSTRAINT `fk_user_roles_role` FOREIGN KEY (`role_id`) REFERENCES `roles` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_user_roles_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user_roles`
--

LOCK TABLES `user_roles` WRITE;
/*!40000 ALTER TABLE `user_roles` DISABLE KEYS */;
INSERT INTO `user_roles` VALUES (1,1),(2,2),(3,3),(4,4),(5,4);
/*!40000 ALTER TABLE `user_roles` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `password` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `full_name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `email` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `phone_number` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `enabled` tinyint(1) NOT NULL DEFAULT '1',
  `account_non_locked` tinyint(1) NOT NULL DEFAULT '1',
  `failed_login_attempts` int NOT NULL DEFAULT '0',
  `lock_time` timestamp NULL DEFAULT NULL,
  `last_login_at` timestamp NULL DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`),
  UNIQUE KEY `email` (`email`),
  KEY `idx_users_username` (`username`),
  KEY `idx_users_email` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,'admin','$2a$12$5gz2L0B6nSU6LsBVv5DVBubHwQJe7UO/QnETu0qmbsofDsqtisxJG','System Administrator','admin@slrms.gov.in','9876543210',1,1,0,NULL,'2026-11-01 01:01:49','2026-10-31 15:55:17','2026-11-01 01:01:49'),(2,'officer1','$2a$12$WSLCTYtt8hxquPwESn46q.q5e8iQ6aDmAth9/dbyId/7LSm8rXbL6','Rajesh Kumar (Land Officer)','rajesh.officer@slrms.gov.in','9876543211',1,1,0,NULL,'2026-11-01 01:08:40','2026-10-31 15:55:17','2026-11-01 01:08:40'),(3,'approver1','$2a$12$nw5Zb44rDcB9Mt.iRfKh4eKDXzz7/0z1/PBh1cxAcTtl.ncseIpE6','Dr. Suresh Varma (Approving Officer)','suresh.approver@slrms.gov.in','9876543212',1,1,0,NULL,'2026-10-31 11:36:32','2026-10-31 15:55:17','2026-11-01 01:01:33'),(4,'citizen1','$2a$12$KXaGVSNhYld1b.jcn2lq5eP7b2FoWkIYCQj2hIbWA5MEMNtn0i7kC','Venkatesh Rao (Citizen)','venkatesh.rao@gmail.com','9876543213',1,1,0,NULL,'2026-11-01 00:33:17','2026-10-31 15:55:17','2026-11-01 01:01:33'),(5,'ananya_citizen','$2a$12$bRNY5u68VhYuFawjInE93uizgSHLf2RtEyczpHf2Vsoyi1R972BB2','Ananya Sharma','ananya@citizen.in','9876543219',1,1,0,NULL,'2026-10-31 23:38:27','2026-10-31 23:38:27','2026-10-31 23:38:27');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-11-01 12:13:38
