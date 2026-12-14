-- =====================================================================
-- 步骤 1：建 idp_account 表 + 迁移 sys_user 账号字段 + 数据校验
-- 依据：doc/架构演进/xht-auth与xht-admin服务边界方案.md 第二章
-- 特点：纯增量，不改动 sys_user 与任何现有代码；可重复执行
-- =====================================================================

-- ---------------------------------------------------------------------
-- 1. 建表
--    id 与 sys_user.id 同值（靠迁移保证，不新增主键）
--    基础字段与项目其它表对齐：del_flag / create_by / create_time / update_by / update_time
--    phone 用唯一索引：NULL 不参与唯一约束，空串必须转 NULL
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `idp_account`
(
    `id`            bigint       NOT NULL COMMENT '账号ID(与 sys_user.id 同值)',
    `username`      varchar(50)  NOT NULL COMMENT '登录账号',
    `password_hash` varchar(200) NOT NULL COMMENT '密码哈希',
    `phone`         varchar(11)  NULL DEFAULT NULL COMMENT '手机号(空值存 NULL, 不存空串)',
    `status`        tinyint      NOT NULL DEFAULT 0 COMMENT '账号状态(0:正常 1:未激活 2:禁用 3:锁定 4:过期)',
    `user_type`     tinyint      NULL     DEFAULT NULL COMMENT '用户类型(1:管理员 2:商家 3:普通)',
    `mfa_info`      varchar(255) NULL     DEFAULT NULL COMMENT 'MFA 信息(预留)',
    `del_flag`      tinyint      NULL     DEFAULT 0 COMMENT '删除标识(0:未删除;1:已删除)',
    `create_by`     varchar(32)  NULL     DEFAULT NULL COMMENT '创建人',
    `create_time`   datetime     NULL     DEFAULT NULL COMMENT '创建时间',
    `update_by`     varchar(32)  NULL     DEFAULT NULL COMMENT '更新人',
    `update_time`   datetime     NULL     DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE INDEX `uk_idp_account_username` (`username` ASC) USING BTREE,
    UNIQUE INDEX `uk_idp_account_phone` (`phone` ASC) USING BTREE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT ='IDP 账号主表';

-- ---------------------------------------------------------------------
-- 2. 迁移数据（INSERT IGNORE 保证可重跑）
--    除 mfa_info（新字段，留空）外，全部原值直取，不做任何转换
--    手机号空串 => NULL，否则多个空串会撞 phone 唯一索引
--    需要强制刷新时（表内已有数据不会被 INSERT IGNORE 覆盖）：
--        DELETE FROM `idp_account`;
-- ---------------------------------------------------------------------
INSERT IGNORE INTO `idp_account` (`id`, `username`, `password_hash`, `phone`, `status`, `user_type`,
                                  `del_flag`, `create_by`, `create_time`, `update_by`, `update_time`)
SELECT `id`,
       `user_name`,
       `pass_word`,
       NULLIF(TRIM(`user_phone`), ''),
       `user_status`,
       `user_type`,
       `del_flag`,
       `create_by`,
       `create_time`,
       `update_by`,
       `update_time`
FROM `sys_user`;

-- ---------------------------------------------------------------------
-- 3. 数据校验（每项输出 PASS / FAIL，全部 PASS 才算迁移成功）
-- ---------------------------------------------------------------------
SELECT '01_row_count' AS `check_item`,
       CONCAT(IF((SELECT COUNT(*) FROM `sys_user`) = (SELECT COUNT(*) FROM `idp_account`), 'PASS', 'FAIL'),
              '  sys_user=', (SELECT COUNT(*) FROM `sys_user`),
              '  idp_account=', (SELECT COUNT(*) FROM `idp_account`)) AS `detail`
UNION ALL
SELECT '02_id_diff',
       CONCAT(IF(COUNT(*) = 0, 'PASS', 'FAIL'), '  diff_rows=', COUNT(*))
FROM (SELECT `id` FROM `sys_user`
      EXCEPT
      SELECT `id` FROM `idp_account`) d
UNION ALL
SELECT '03_username_mismatch',
       CONCAT(IF(COUNT(*) = 0, 'PASS', 'FAIL'), '  diff_rows=', COUNT(*))
FROM `idp_account` a
         JOIN `sys_user` u ON u.`id` = a.`id`
WHERE NOT (a.`username` <=> u.`user_name`)
UNION ALL
SELECT '04_password_mismatch',
       CONCAT(IF(COUNT(*) = 0, 'PASS', 'FAIL'), '  diff_rows=', COUNT(*))
FROM `idp_account` a
         JOIN `sys_user` u ON u.`id` = a.`id`
WHERE NOT (a.`password_hash` <=> u.`pass_word`)
UNION ALL
SELECT '05_phone_mismatch',
       CONCAT(IF(COUNT(*) = 0, 'PASS', 'FAIL'), '  diff_rows=', COUNT(*))
FROM `idp_account` a
         JOIN `sys_user` u ON u.`id` = a.`id`
WHERE NOT (a.`phone` <=> NULLIF(TRIM(u.`user_phone`), ''))
UNION ALL
SELECT '06_status_mismatch',
       CONCAT(IF(COUNT(*) = 0, 'PASS', 'FAIL'), '  diff_rows=', COUNT(*))
FROM `idp_account` a
         JOIN `sys_user` u ON u.`id` = a.`id`
WHERE NOT (a.`status` <=> u.`user_status`)
UNION ALL
SELECT '07_user_type_mismatch',
       CONCAT(IF(COUNT(*) = 0, 'PASS', 'FAIL'), '  diff_rows=', COUNT(*))
FROM `idp_account` a
         JOIN `sys_user` u ON u.`id` = a.`id`
WHERE NOT (a.`user_type` <=> u.`user_type`)
UNION ALL
SELECT '08_username_unique',
       CONCAT(IF(COUNT(*) = 0, 'PASS', 'FAIL'), '  dup_groups=', COUNT(*))
FROM (SELECT `username` FROM `idp_account` GROUP BY `username` HAVING COUNT(*) > 1) t
UNION ALL
SELECT '09_phone_unique',
       CONCAT(IF(COUNT(*) = 0, 'PASS', 'FAIL'), '  dup_groups=', COUNT(*))
FROM (SELECT `phone` FROM `idp_account` WHERE `phone` IS NOT NULL GROUP BY `phone` HAVING COUNT(*) > 1) t
UNION ALL
SELECT '10_required_not_null',
       CONCAT(IF(COUNT(*) = 0, 'PASS', 'FAIL'), '  bad_rows=', COUNT(*))
FROM `idp_account`
WHERE `username` IS NULL OR `username` = ''
   OR `password_hash` IS NULL OR `password_hash` = ''
UNION ALL
SELECT '11_del_flag_mismatch',
       CONCAT(IF(COUNT(*) = 0, 'PASS', 'FAIL'), '  diff_rows=', COUNT(*))
FROM `idp_account` a
         JOIN `sys_user` u ON u.`id` = a.`id`
WHERE NOT (a.`del_flag` <=> u.`del_flag`)
UNION ALL
SELECT '12_create_by_mismatch',
       CONCAT(IF(COUNT(*) = 0, 'PASS', 'FAIL'), '  diff_rows=', COUNT(*))
FROM `idp_account` a
         JOIN `sys_user` u ON u.`id` = a.`id`
WHERE NOT (a.`create_by` <=> u.`create_by`)
UNION ALL
SELECT '13_update_by_mismatch',
       CONCAT(IF(COUNT(*) = 0, 'PASS', 'FAIL'), '  diff_rows=', COUNT(*))
FROM `idp_account` a
         JOIN `sys_user` u ON u.`id` = a.`id`
WHERE NOT (a.`update_by` <=> u.`update_by`)
UNION ALL
SELECT '14_deleted_rows',
       CONCAT('INFO  cnt=', COUNT(*), ' (del_flag=1 已同步, auth 查询按 del_flag=0 过滤)')
FROM `idp_account`
WHERE `del_flag` = 1;
