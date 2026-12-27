CREATE TABLE `roles` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_roles_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `capabilities` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL,
  `description` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_capabilities_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `roles_capabilities` (
  `role_id` bigint NOT NULL,
  `capability_id` bigint NOT NULL,
  PRIMARY KEY (`role_id`, `capability_id`),
  CONSTRAINT `fk_roles_capabilities_role` FOREIGN KEY (`role_id`) REFERENCES `roles` (`id`),
  CONSTRAINT `fk_roles_capabilities_capability` FOREIGN KEY (`capability_id`) REFERENCES `capabilities` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO `roles` (`name`) VALUES ('ADMIN'), ('USER');

INSERT INTO `capabilities` (`name`, `description`) VALUES
  ('INSERT_GROUP', 'Create a game group'),
  ('INSERT_LFG_POST', 'Create an LFG post'),
  ('INSERT_GAME_SYSTEM', 'Add a game system'),
  ('BAN_USER', 'Ban or unban a user'),
  ('DELETE_ANY_GROUP', 'Delete any game group'),
  ('DELETE_ANY_LFG_POST', 'Delete any LFG post');

-- ADMIN gets every capability
INSERT INTO `roles_capabilities` (`role_id`, `capability_id`)
SELECT r.id, c.id
FROM `roles` r
CROSS JOIN `capabilities` c
WHERE r.name = 'ADMIN';

INSERT INTO `roles_capabilities` (`role_id`, `capability_id`)
SELECT r.id, c.id
FROM `roles` r
JOIN `capabilities` c ON c.name IN ('INSERT_GROUP', 'INSERT_LFG_POST')
WHERE r.name = 'USER';

-- users: replace the user_role enum with a reference to roles
ALTER TABLE `users` ADD COLUMN `role_id` bigint NULL;

UPDATE `users` u
JOIN `roles` r ON r.name = u.user_role
SET u.role_id = r.id;

ALTER TABLE `users`
  MODIFY COLUMN `role_id` bigint NOT NULL,
  ADD CONSTRAINT `fk_users_role` FOREIGN KEY (`role_id`) REFERENCES `roles` (`id`),
  DROP COLUMN `user_role`;
