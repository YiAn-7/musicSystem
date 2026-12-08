SET FOREIGN_KEY_CHECKS=0;

-- ----------------------------
-- Table structure for likelist
-- ----------------------------
DROP TABLE IF EXISTS `likelist`;
CREATE TABLE `likelist` (
  `userId` int(11) DEFAULT NULL,
  `listId` int(11) DEFAULT NULL,
  KEY `userId` (`userId`),
  KEY `listId` (`listId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------
-- Records of likelist
-- ----------------------------

-- ----------------------------
-- Table structure for list_music
-- ----------------------------
DROP TABLE IF EXISTS `list_music`;
CREATE TABLE `list_music` (
  `music` int(255) NOT NULL,
  `listid` int(255) NOT NULL,
  KEY `music` (`music`),
  KEY `listid` (`listid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------
-- Records of list_music
-- ----------------------------

-- ----------------------------
-- Table structure for log
-- ----------------------------
DROP TABLE IF EXISTS `log`;
CREATE TABLE `log` (
  `userName` varchar(255) DEFAULT NULL,
  `do_some` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `MusicName` varchar(255) DEFAULT NULL,
  `create_date` date DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------
-- Records of log
-- ----------------------------

-- ----------------------------
-- Table structure for msg
-- ----------------------------
DROP TABLE IF EXISTS `msg`;
CREATE TABLE `msg` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `title` varchar(255) DEFAULT NULL,
  `user_id` int(11) DEFAULT NULL,
  `msg` varchar(255) DEFAULT NULL,
  `create_time` date DEFAULT NULL,
  `isread` int(255) DEFAULT '1',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  CONSTRAINT `msg_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=235 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------
-- Records of msg
-- ----------------------------

-- ----------------------------
-- Table structure for music
-- ----------------------------
DROP TABLE IF EXISTS `music`;
CREATE TABLE `music` (
  `music_id` int(11) NOT NULL AUTO_INCREMENT,
  `from_singer` int(255) NOT NULL COMMENT '对应的用户',
  `music_name` varchar(255) NOT NULL COMMENT '歌曲名',
  `music_url` varchar(255) NOT NULL COMMENT '地址（对应UUID名）',
  `activation` int(255) NOT NULL COMMENT '是否激活（0激活 1用户锁定 2管理员锁定）',
  `listen_numb` int(255) NOT NULL DEFAULT '0' COMMENT '播放量',
  `image_url` varchar(255) NOT NULL,
  `timelength` int(11) DEFAULT NULL,
  `create_time` date DEFAULT NULL,
  `tags` varchar(255) DEFAULT NULL,
  `lyric` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`music_id`),
  KEY `music_name` (`music_name`) USING BTREE,
  KEY `from_singer` (`from_singer`),
  CONSTRAINT `music_ibfk_1` FOREIGN KEY (`from_singer`) REFERENCES `user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------
-- Records of music
-- ----------------------------

-- ----------------------------
-- Table structure for mylike
-- ----------------------------
DROP TABLE IF EXISTS `mylike`;
CREATE TABLE `mylike` (
  `music` int(255) NOT NULL,
  `user` int(255) NOT NULL,
  KEY `music` (`music`),
  KEY `user` (`user`),
  CONSTRAINT `mylike_ibfk_2` FOREIGN KEY (`user`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------
-- Records of mylike
-- ----------------------------

-- ----------------------------
-- Table structure for song_list
-- ----------------------------
DROP TABLE IF EXISTS `song_list`;
CREATE TABLE `song_list` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(255) DEFAULT NULL,
  `user` int(255) DEFAULT NULL,
  `image` varchar(255) DEFAULT NULL,
  `message` varchar(255) DEFAULT NULL,
  `create_date` date DEFAULT NULL,
  `tags` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user` (`user`),
  CONSTRAINT `song_list_ibfk_1` FOREIGN KEY (`user`) REFERENCES `user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=102 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------
-- Records of song_list
-- ----------------------------

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `username` varchar(255) NOT NULL COMMENT '用户名',
  `password` varchar(255) DEFAULT NULL COMMENT '密码',
  `email` varchar(255) DEFAULT NULL COMMENT '邮箱（不重）',
  `phone` varchar(255) DEFAULT NULL COMMENT '手机号（不重复）',
  `role` int(255) DEFAULT NULL COMMENT '规则（角色 0为管理员 1为歌手 2为普通用户）',
  `activation` int(255) DEFAULT '0' COMMENT '是否激活（针对歌手）',
  `create_time` date DEFAULT NULL,
  `image_url` varchar(255) DEFAULT NULL,
  `about` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES ('1', 'admin', 'e10adc3949ba59abbe56e057f20f883e', '1243@qq.com', '17811111133', '0', '0', '2022-02-09', '', '我是简介232');
