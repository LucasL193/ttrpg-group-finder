-- Audit columns: id of the user who created / last modified each row.
-- NULL means there was no logged-in user (registration, seeder, older rows).

ALTER TABLE `users`
    ADD COLUMN `created_by` bigint NULL,
    ADD COLUMN `modified_by` bigint NULL;

ALTER TABLE `game_systems`
    ADD COLUMN `created_by` bigint NULL,
    ADD COLUMN `modified_by` bigint NULL;

ALTER TABLE `game_groups`
    ADD COLUMN `created_by` bigint NULL,
    ADD COLUMN `modified_by` bigint NULL;

ALTER TABLE `group_members`
    ADD COLUMN `created_by` bigint NULL,
    ADD COLUMN `modified_by` bigint NULL;

ALTER TABLE `invites`
    ADD COLUMN `created_by` bigint NULL,
    ADD COLUMN `modified_by` bigint NULL;

ALTER TABLE `join_requests`
    ADD COLUMN `created_by` bigint NULL,
  ADD COLUMN `modified_by` bigint NULL;

ALTER TABLE `lfg_posts`
    ADD COLUMN `created_by` bigint NULL,
    ADD COLUMN `modified_by` bigint NULL;