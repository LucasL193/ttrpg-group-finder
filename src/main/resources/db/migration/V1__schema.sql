CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `account_status` enum('ACTIVATED','BANNED') NOT NULL,
  `country` varchar(100) DEFAULT NULL,
  `email` varchar(254) NOT NULL,
  `language` varchar(50) DEFAULT NULL,
  `name` varchar(100) NOT NULL,
  `password` varchar(255) NOT NULL,
  `surname` varchar(100) NOT NULL,
  `user_role` enum('ADMIN','USER') NOT NULL,
  `username` varchar(50) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `uuid` binary(16) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_users_username` (`username`),
  UNIQUE KEY `uk_users_email` (`email`),
  UNIQUE KEY `uk_users_uuid` (`uuid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `game_systems` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(255) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_game_systems_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `game_groups` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `description` varchar(2000) DEFAULT NULL,
  `game_frequency` enum('BIWEEKLY','FLEXIBLE','MONTHLY','ONESHOT','WEEKLY') NOT NULL,
  `group_member_limit` int NOT NULL,
  `group_name` varchar(255) NOT NULL,
  `location` varchar(255) DEFAULT NULL,
  `mode` enum('IN_PERSON','ONLINE') NOT NULL,
  `time` time NOT NULL,
  `timezone` varchar(255) NOT NULL,
  `uuid` binary(16) NOT NULL,
  `game_system_id` bigint NOT NULL,
  `owner_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_game_groups_game_system` (`game_system_id`),
  KEY `fk_game_groups_owner` (`owner_id`),
  CONSTRAINT `fk_game_groups_owner` FOREIGN KEY (`owner_id`) REFERENCES `users` (`id`),
  CONSTRAINT `fk_game_groups_game_system` FOREIGN KEY (`game_system_id`) REFERENCES `game_systems` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `game_group_days` (
  `game_group_id` bigint NOT NULL,
  `day_of_week` enum('FRIDAY','MONDAY','SATURDAY','SUNDAY','THURSDAY','TUESDAY','WEDNESDAY') NOT NULL,
  PRIMARY KEY (`game_group_id`,`day_of_week`),
  CONSTRAINT `fk_game_group_days_game_group` FOREIGN KEY (`game_group_id`) REFERENCES `game_groups` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `group_members` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `group_role` enum('GM','PLAYER') NOT NULL,
  `game_group_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_group_members_user_group` (`user_id`,`game_group_id`),
  KEY `fk_group_members_game_group` (`game_group_id`),
  CONSTRAINT `fk_group_members_game_group` FOREIGN KEY (`game_group_id`) REFERENCES `game_groups` (`id`),
  CONSTRAINT `fk_group_members_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `invites` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `invite_status` enum('ACCEPTED','PENDING','REJECTED') NOT NULL,
  `offered_role` enum('GM','PLAYER') NOT NULL,
  `uuid` binary(16) NOT NULL,
  `game_group_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_invites_uuid` (`uuid`),
  KEY `fk_invites_game_group` (`game_group_id`),
  KEY `fk_invites_user` (`user_id`),
  CONSTRAINT `fk_invites_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`),
  CONSTRAINT `fk_invites_game_group` FOREIGN KEY (`game_group_id`) REFERENCES `game_groups` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `join_requests` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `join_request_status` enum('ACCEPTED','PENDING','REJECTED') NOT NULL,
  `requested_role` enum('GM','PLAYER') NOT NULL,
  `uuid` binary(16) NOT NULL,
  `game_group_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_join_requests_uuid` (`uuid`),
  KEY `fk_join_requests_game_group` (`game_group_id`),
  KEY `fk_join_requests_user` (`user_id`),
  CONSTRAINT `fk_join_requests_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`),
  CONSTRAINT `fk_join_requests_game_group` FOREIGN KEY (`game_group_id`) REFERENCES `game_groups` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `lfg_posts` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `description` varchar(2000) DEFAULT NULL,
  `experience` enum('CASUAL','EXPERIENCED','FIRST_TIMER','VETERAN') DEFAULT NULL,
  `game_frequency` enum('BIWEEKLY','FLEXIBLE','MONTHLY','ONESHOT','WEEKLY') NOT NULL,
  `lfg_role` enum('EITHER','GM','PLAYER') NOT NULL,
  `location` varchar(255) DEFAULT NULL,
  `timezone` varchar(255) NOT NULL,
  `uuid` binary(16) NOT NULL,
  `user_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_lfg_posts_uuid` (`uuid`),
  UNIQUE KEY `uk_lfg_posts_user` (`user_id`),
  CONSTRAINT `fk_lfg_posts_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `lfg_post_days` (
  `lfg_post_id` bigint NOT NULL,
  `day_of_week` enum('FRIDAY','MONDAY','SATURDAY','SUNDAY','THURSDAY','TUESDAY','WEDNESDAY') NOT NULL,
  PRIMARY KEY (`lfg_post_id`,`day_of_week`),
  CONSTRAINT `fk_lfg_post_days_lfg_post` FOREIGN KEY (`lfg_post_id`) REFERENCES `lfg_posts` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `lfg_post_modes` (
  `lfg_post_id` bigint NOT NULL,
  `session_mode` enum('IN_PERSON','ONLINE') NOT NULL,
  PRIMARY KEY (`lfg_post_id`,`session_mode`),
  CONSTRAINT `fk_lfg_post_modes_lfg_post` FOREIGN KEY (`lfg_post_id`) REFERENCES `lfg_posts` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `lfg_post_systems` (
  `lfg_post_id` bigint NOT NULL,
  `game_system_id` bigint NOT NULL,
  PRIMARY KEY (`lfg_post_id`,`game_system_id`),
  KEY `fk_lfg_post_systems_game_system` (`game_system_id`),
  CONSTRAINT `fk_lfg_post_systems_lfg_post` FOREIGN KEY (`lfg_post_id`) REFERENCES `lfg_posts` (`id`),
  CONSTRAINT `fk_lfg_post_systems_game_system` FOREIGN KEY (`game_system_id`) REFERENCES `game_systems` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
