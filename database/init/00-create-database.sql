-- 在 MySQL 8 中创建项目空数据库。
-- 此脚本不会删除或覆盖已经存在的 music 数据库。
CREATE DATABASE IF NOT EXISTS `music`
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;
