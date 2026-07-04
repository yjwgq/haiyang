DROP TABLE IF EXISTS `ocean_device`;
CREATE TABLE `ocean_device` (
                                `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
                                `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                `device_code` varchar(200) UNIQUE COMMENT '设备编码',
                                `device_name` varchar(200) NOT NULL COMMENT '设备名称',
                                `device_location` varchar(200) DEFAULT NULL COMMENT '设备位置',
                                `device_status` varchar(50) DEFAULT '正常' COMMENT '设备状态',
                                `pictures` longtext COMMENT '设备图片',
                                `model` varchar(200) DEFAULT NULL COMMENT '型号',
                                `description` longtext COMMENT '设备说明',
    -- 补充之前添加的经纬度字段（若需要）
                                `latitude` DECIMAL(10, 6) COMMENT '纬度',
                                `longitude` DECIMAL(10, 6) COMMENT '经度',
                                PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='海洋设备';

DROP TABLE IF EXISTS `mission_booking`;
CREATE TABLE `mission_booking` (
                                   `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
                                   `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                   `device_code` varchar(200) NOT NULL COMMENT '设备编码',
                                   `time_window` varchar(200) DEFAULT NULL COMMENT '预约时间段',
                                   `start_time` datetime DEFAULT NULL COMMENT '预约开始',
                                   `end_time` datetime DEFAULT NULL COMMENT '预约结束',
                                   `username` varchar(200) DEFAULT NULL COMMENT '用户账号',
                                   `realname` varchar(200) DEFAULT NULL COMMENT '用户姓名',
                                   `status` varchar(50) DEFAULT '待审核' COMMENT '状态: 待审核/通过/拒绝/取消',
                                   `reply` longtext COMMENT '审核回复',
                                   PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务预约';

DROP TABLE IF EXISTS `mission_record`;
CREATE TABLE `mission_record` (
                                  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
                                  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                  `device_code` varchar(200) NOT NULL COMMENT '设备编码',
                                  `username` varchar(200) DEFAULT NULL COMMENT '用户账号',
                                  `begin_time` datetime DEFAULT NULL COMMENT '开始时间',
                                  `finish_time` datetime DEFAULT NULL COMMENT '结束时间',
                                  `duration_min` int DEFAULT NULL COMMENT '时长(分钟)',
                                  `remark` longtext COMMENT '备注',
                                  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='观测记录';

DROP TABLE IF EXISTS `news`;
CREATE TABLE `news` (
                        `id` bigint(20) NOT NULL AUTO_INCREMENT,
                        `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        `title` varchar(200) NOT NULL,
                        `introduction` longtext,
                        `picture` longtext,
                        `content` longtext,
                        PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='新闻资讯';

DROP TABLE IF EXISTS `syslog`;
CREATE TABLE `syslog` (
                          `id` bigint(20) NOT NULL AUTO_INCREMENT,
                          `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          `username` varchar(200) NOT NULL,
                          `operation` varchar(200) NOT NULL,
                          `method` varchar(200) DEFAULT NULL,
                          `params` longtext,
                          `time` bigint(20) DEFAULT NULL,
                          `ip` varchar(200) DEFAULT NULL,
                          PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志';

DROP TABLE IF EXISTS `users`;
CREATE TABLE `users` (
                         `id` bigint(20) NOT NULL AUTO_INCREMENT,
                         `username` varchar(200) NOT NULL UNIQUE,
                         `password` varchar(200) NOT NULL,
                         `role` varchar(50) DEFAULT '管理员',
                         PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员';

DROP TABLE IF EXISTS `yonghu`;
CREATE TABLE `yonghu` (
                          `id` bigint(20) NOT NULL AUTO_INCREMENT,
                          `zhanghao` varchar(200) NOT NULL UNIQUE COMMENT '账号',
                          `mima` varchar(200) NOT NULL COMMENT '密码',
                          `xingming` varchar(200) DEFAULT NULL COMMENT '姓名',
                          PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户';

DROP TABLE IF EXISTS `token`;
CREATE TABLE `token` (
                         `id` bigint(20) NOT NULL AUTO_INCREMENT,
                         `userid` bigint(20) NOT NULL,
                         `username` varchar(100) NOT NULL,
                         `tablename` varchar(100) DEFAULT NULL,
                         `role` varchar(100) DEFAULT NULL,
                         `token` varchar(200) NOT NULL,
                         `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         `expiratedtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='token表';

DROP TABLE IF EXISTS `storeup`;
CREATE TABLE `storeup` (
                           `id` bigint(20) NOT NULL AUTO_INCREMENT,
                           `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           `userid` bigint(20) NOT NULL COMMENT '用户id',
                           `refid` bigint(20) DEFAULT NULL COMMENT '收藏id',
                           `tablename` varchar(200) DEFAULT NULL COMMENT '表名',
                           `name` varchar(200) NOT NULL COMMENT '收藏名称',
                           `picture` longtext COMMENT '收藏图片',
                           `inteltype` varchar(200) DEFAULT NULL COMMENT '类型',
                           PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

-- 5. 初始化基础数据（管理员和测试用户）
INSERT INTO `users` (`username`, `password`, `role`) VALUES ('admin', '123456', '管理员');
INSERT INTO `yonghu` (`zhanghao`, `mima`, `xingming`) VALUES ('user', '123456', '测试用户');