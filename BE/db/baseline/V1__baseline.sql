-- MySQL dump 10.13  Distrib 8.0.41, for Win64 (x86_64)
--
-- Host: 127.0.0.1    Database: restaurants_management
-- ------------------------------------------------------
-- Server version	9.2.0

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `cart_items`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cart_items` (
  `id` int NOT NULL AUTO_INCREMENT,
  `quantity` int NOT NULL,
  `cart_id` int NOT NULL,
  `food_id` int NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKhj8d72h9jd0ihubew84o6ryfj` (`cart_id`,`food_id`),
  KEY `FKfgj1vb0wkn2gf7iowbxsgon5h` (`food_id`),
  CONSTRAINT `FKfgj1vb0wkn2gf7iowbxsgon5h` FOREIGN KEY (`food_id`) REFERENCES `foods` (`id`),
  CONSTRAINT `FKpcttvuq4mxppo8sxggjtn5i2c` FOREIGN KEY (`cart_id`) REFERENCES `carts` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `carts`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `carts` (
  `id` int NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `shop_id` int NOT NULL,
  `user_id` int NOT NULL,
  `last_added_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKfr7prl3ujgn4ebv6gnmx40k3k` (`user_id`,`shop_id`),
  UNIQUE KEY `UK3k3rpdjiwg6w6yb0w6frntbn8` (`user_id`,`shop_id`),
  KEY `FK16hvudeg0ba0n445fw9yfggoi` (`shop_id`),
  CONSTRAINT `FK16hvudeg0ba0n445fw9yfggoi` FOREIGN KEY (`shop_id`) REFERENCES `shops` (`id`),
  CONSTRAINT `fk_cart_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `categories`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `categories` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(255) NOT NULL,
  `image` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `name_UNIQUE` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `conversations`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `conversations` (
  `id` int NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `last_message_at` datetime(6) DEFAULT NULL,
  `buyer_id` int DEFAULT NULL,
  `shop_id` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKt1pd0a0mi2xr49oskhlvdxq4` (`buyer_id`,`shop_id`),
  UNIQUE KEY `UK2rl5cm91qijaj1p7oxxpnxnb9` (`buyer_id`,`shop_id`),
  KEY `FK3ony4ouq53626cyhxj0s95ost` (`shop_id`),
  CONSTRAINT `FK3ony4ouq53626cyhxj0s95ost` FOREIGN KEY (`shop_id`) REFERENCES `shops` (`id`),
  CONSTRAINT `FKfmun2pxhxbdd64a2fg8bgvu6o` FOREIGN KEY (`buyer_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `food_daily_stock`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `food_daily_stock` (
  `food_id` int NOT NULL,
  `service_date` date NOT NULL,
  `reserved` int NOT NULL DEFAULT '0',
  `capacity_override` int DEFAULT NULL,
  PRIMARY KEY (`food_id`,`service_date`),
  CONSTRAINT `fk_fds_food` FOREIGN KEY (`food_id`) REFERENCES `foods` (`id`),
  CONSTRAINT `chk_fds_override` CHECK (((`capacity_override` is null) or (`capacity_override` >= 0))),
  CONSTRAINT `chk_fds_reserved` CHECK ((`reserved` >= 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `food_versions`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `food_versions` (
  `id` int NOT NULL AUTO_INCREMENT,
  `version` int NOT NULL,
  `price` double DEFAULT NULL,
  `food_id` int NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_food_version` (`food_id`,`version`),
  UNIQUE KEY `UKpto0ulqr0p1b57s39qad49biw` (`food_id`,`version`),
  CONSTRAINT `fk_food_version_food` FOREIGN KEY (`food_id`) REFERENCES `foods` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `foods`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `foods` (
  `id` int NOT NULL AUTO_INCREMENT,
  `description` varchar(255) DEFAULT NULL,
  `food_name` varchar(255) NOT NULL,
  `image` varchar(255) NOT NULL,
  `rating` double DEFAULT NULL,
  `category_id` int NOT NULL,
  `shop_id` int NOT NULL,
  `deleted` tinyint(1) NOT NULL DEFAULT '0',
  `current_version_id` int DEFAULT NULL,
  `default_capacity` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FK8utdxgv5fcrhd2vv0aw5pdvq0` (`category_id`),
  KEY `FKkdqk66ao5gcbq0mcbjv5gs4jg` (`shop_id`),
  KEY `fk_food_current_version` (`current_version_id`),
  CONSTRAINT `FK8utdxgv5fcrhd2vv0aw5pdvq0` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`),
  CONSTRAINT `fk_food_current_version` FOREIGN KEY (`current_version_id`) REFERENCES `food_versions` (`id`),
  CONSTRAINT `FKkdqk66ao5gcbq0mcbjv5gs4jg` FOREIGN KEY (`shop_id`) REFERENCES `shops` (`id`),
  CONSTRAINT `chk_foods_default_capacity` CHECK (((`default_capacity` is null) or (`default_capacity` >= 0)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `messages`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `messages` (
  `id` int NOT NULL AUTO_INCREMENT,
  `content` varchar(500) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `read_at` datetime(6) DEFAULT NULL,
  `conversation_id` int NOT NULL,
  `sender_id` int NOT NULL,
  `client_sequence` bigint NOT NULL,
  `sent_at` timestamp(6) NOT NULL,
  `client_message_id` varchar(36) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_message_sender_client_message_id` (`sender_id`,`client_message_id`),
  KEY `idx_message_unread_by_conversation` (`conversation_id`,`read_at`,`sender_id`),
  CONSTRAINT `FK6yskk3hxw5sklwgi25y6d5u1l` FOREIGN KEY (`conversation_id`) REFERENCES `conversations` (`id`),
  CONSTRAINT `FKbi5avhe69aol2mb1lnm6r4o2p` FOREIGN KEY (`sender_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `order_items`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_items` (
  `id` int NOT NULL AUTO_INCREMENT,
  `quantity` int NOT NULL,
  `food_id` int NOT NULL,
  `order_id` int NOT NULL,
  `food_version_id` int NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKe9nt87g91fucwk50k8fe4u9gh` (`food_id`),
  KEY `FKqa7i0ev3xqm2d6t93n9blxef1` (`order_id`),
  KEY `fk_order_item_food_version` (`food_version_id`),
  CONSTRAINT `fk_order_item_food_version` FOREIGN KEY (`food_version_id`) REFERENCES `food_versions` (`id`),
  CONSTRAINT `FKe9nt87g91fucwk50k8fe4u9gh` FOREIGN KEY (`food_id`) REFERENCES `foods` (`id`),
  CONSTRAINT `FKqa7i0ev3xqm2d6t93n9blxef1` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `order_status_history`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_status_history` (
  `id` int NOT NULL AUTO_INCREMENT,
  `order_id` int NOT NULL,
  `from_status` varchar(20) DEFAULT NULL,
  `to_status` varchar(20) NOT NULL,
  `actor_type` varchar(20) DEFAULT NULL,
  `actor_user_id` int DEFAULT NULL,
  `cancellation_reason_code` varchar(50) DEFAULT NULL,
  `cancellation_note` varchar(500) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKnmcbg3mmbt8wfva97ra40nmp3` (`order_id`),
  CONSTRAINT `FKnmcbg3mmbt8wfva97ra40nmp3` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `orders`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `orders` (
  `id` int NOT NULL AUTO_INCREMENT,
  `delivered_to` varchar(255) NOT NULL,
  `total_amount` double NOT NULL,
  `shipping_fee` double DEFAULT NULL,
  `note` varchar(255) DEFAULT NULL,
  `user_id` int NOT NULL,
  `shop_id` int NOT NULL,
  `distance` double NOT NULL,
  `subtotal` double NOT NULL,
  `from_lat` double NOT NULL,
  `from_longitude` double NOT NULL,
  `to_lat` double NOT NULL,
  `to_longitude` double NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `version` int DEFAULT NULL,
  `status` enum('CANCELLED','COMPLETED','PENDING','PROCESSING','SHIPPING') NOT NULL,
  `estimated_delivery_time` double NOT NULL,
  `idempotency_key` varchar(100) DEFAULT NULL,
  `service_date` date NOT NULL,
  `cancelled_by` varchar(20) DEFAULT NULL,
  `cancellation_reason_code` varchar(50) DEFAULT NULL,
  `cancellation_note` varchar(500) DEFAULT NULL,
  `completed_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_orders_user_idem` (`user_id`,`idempotency_key`),
  KEY `orders_ibfk_2` (`shop_id`),
  CONSTRAINT `orders_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`),
  CONSTRAINT `orders_ibfk_2` FOREIGN KEY (`shop_id`) REFERENCES `shops` (`id`),
  CONSTRAINT `chk_orders_cancelled` CHECK ((((`cancelled_by` is null) and (`cancellation_reason_code` is null) and (`cancellation_note` is null)) or (`status` = _utf8mb4'CANCELLED'))),
  CONSTRAINT `chk_orders_completed` CHECK (((`completed_at` is null) or (`status` = _utf8mb4'COMPLETED')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `ratings`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ratings` (
  `id` int NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `rating` int NOT NULL,
  `order_id` int NOT NULL,
  `shop_id` int NOT NULL,
  `user_id` int NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKqcisigimdrcv5g5tphxkb69ac` (`order_id`),
  KEY `FK7r684pybo9m9yq6i3glaxtsmx` (`shop_id`),
  KEY `FKf68lgbsbxl310n0jifwpfqgfh` (`user_id`),
  CONSTRAINT `FK7r684pybo9m9yq6i3glaxtsmx` FOREIGN KEY (`shop_id`) REFERENCES `shops` (`id`),
  CONSTRAINT `FKcbqyot4tns9edjdo7tsegs8nb` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`),
  CONSTRAINT `FKf68lgbsbxl310n0jifwpfqgfh` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `roles`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `roles` (
  `id` int NOT NULL AUTO_INCREMENT,
  `description` varchar(2083) DEFAULT NULL,
  `role_name` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK716hgxp60ym1lifrdgp67xt5k` (`role_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `shops`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `shops` (
  `id` int NOT NULL AUTO_INCREMENT,
  `latitude` double DEFAULT NULL,
  `longitude` double DEFAULT NULL,
  `shop_name` varchar(50) NOT NULL,
  `user_id` int DEFAULT NULL,
  `shop_image` varchar(255) DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL,
  `address` varchar(255) DEFAULT NULL,
  `rating_avg` double NOT NULL,
  `rating_count` int NOT NULL,
  `version` int DEFAULT NULL,
  `open_time` time NOT NULL DEFAULT '00:00:00',
  `close_time` time NOT NULL DEFAULT '23:59:59',
  `temporarily_closed` tinyint(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKjbr0o7opga1xq2mv292onp42` (`shop_name`),
  UNIQUE KEY `UKfrcvw4bjeifsxtwi7udccb03u` (`user_id`),
  CONSTRAINT `FK34po7mmli7wotimo70r6640ap` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`),
  CONSTRAINT `chk_shops_hours` CHECK ((`open_time` < `close_time`))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `shops_categories`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `shops_categories` (
  `shop_id` int NOT NULL,
  `category_id` int NOT NULL,
  PRIMARY KEY (`shop_id`,`category_id`),
  KEY `category_id` (`category_id`),
  CONSTRAINT `shops_categories_ibfk_1` FOREIGN KEY (`shop_id`) REFERENCES `shops` (`id`) ON DELETE CASCADE,
  CONSTRAINT `shops_categories_ibfk_2` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `users`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` int NOT NULL AUTO_INCREMENT,
  `email` varchar(50) NOT NULL,
  `full_name` varchar(255) NOT NULL,
  `password` varchar(2083) NOT NULL,
  `role_id` int NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK6dotkott2kjsp8vw4d0m25fb7` (`email`),
  KEY `FKp56c1712k691lhsyewcssf40f` (`role_id`),
  CONSTRAINT `FKp56c1712k691lhsyewcssf40f` FOREIGN KEY (`role_id`) REFERENCES `roles` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-24 10:28:41
