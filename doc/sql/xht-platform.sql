SET NAMES utf8mb4;
SET
    FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for b_log
-- ----------------------------
DROP TABLE IF EXISTS `b_log`;
CREATE TABLE `b_log`
(
    `id`                bigint                                                         NOT NULL COMMENT '主键ID',
    `title`             varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NULL DEFAULT NULL COMMENT '日志名称（@BLog.value）',
    `log_desc`          varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '日志描述（@BLog.description）',
    `trace_id`          varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NULL DEFAULT NULL COMMENT '链路ID（全局唯一，如UUID）',
    `service_name`      varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NOT NULL COMMENT '服务名称（如demo-service）',
    `class_method`      varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '类名加方法名（如com.demo.controller.UserController.queryUser）',
    `request_params`    text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci          NULL COMMENT '调用参数（GET/POST参数，JSON格式）',
    `server_addr`       varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NULL DEFAULT NULL COMMENT '服务器地址（如127.0.0.1）',
    `request_url`       varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '请求URL',
    `request_ip`        varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NULL DEFAULT NULL COMMENT '请求IP（客户端真实IP）',
    `request_headers`   text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci          NULL COMMENT '请求头信息（JSON格式）',
    `request_type`      varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NULL DEFAULT NULL COMMENT '请求类型（GET/POST/PUT/DELETE等）',
    `execute_account`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NULL DEFAULT NULL COMMENT '请求账号（未登录为匿名）',
    `execute_time`      datetime                                                       NOT NULL COMMENT '执行时间（请求开始时间）',
    `execute_cost`      bigint                                                         NULL DEFAULT 0 COMMENT '执行耗时（单位：毫秒）',
    `execute_status`    tinyint(1)                                                     NOT NULL COMMENT '执行状态（success：成功，fail：失败）',
    `execute_exception` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '执行异常信息（失败时存储异常堆栈）',
    PRIMARY KEY (`id`) USING BTREE,
    INDEX `idx_b_log_execute_time` (`execute_time` ASC) USING BTREE,
    INDEX `idx_b_log_trace_id` (`trace_id` ASC) USING BTREE,
    INDEX `idx_b_log_service_name` (`service_name` ASC) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '系统日志表'
  ROW_FORMAT = Dynamic;
-- ----------------------------
-- Table structure for sys_area
-- ----------------------------
DROP TABLE IF EXISTS `sys_area`;
CREATE TABLE `sys_area`
(
    `id`               bigint                                                        NOT NULL COMMENT '主键',
    `area_code`        varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL COMMENT '区划编码',
    `parent_area_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '上级区划编码',
    `area_name`        varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '区划名称',
    `area_post_code`   varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '邮政编码',
    `area_longitude`   varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '经度',
    `area_latitude`    varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '纬度',
    `area_sort`        int                                                           NULL DEFAULT 0 COMMENT '排序',
    `has_child`        varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '是否存在下级',
    `del_flag`         tinyint                                                       NULL DEFAULT 0 COMMENT '删除标识(0:未删除;1:已删除)',
    `create_by`        varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '创建人',
    `create_time`      datetime                                                      NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`        varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '更新人',
    `update_time`      datetime                                                      NULL DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '系统管理 - 行政区划'
  ROW_FORMAT = Dynamic;
-- ----------------------------
-- Table structure for sys_dept
-- ----------------------------
DROP TABLE IF EXISTS `sys_dept`;
CREATE TABLE `sys_dept`
(
    `id`          bigint                                                        NOT NULL COMMENT '部门id',
    `parent_id`   bigint                                                        NULL     DEFAULT 0 COMMENT '父部门id',
    `dept_code`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL     DEFAULT NULL COMMENT '部门编码',
    `dept_name`   varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL     DEFAULT NULL COMMENT '部门名称',
    `dept_level`  int                                                           NOT NULL COMMENT '树层级',
    `dept_status` tinyint                                                       NOT NULL DEFAULT 0 COMMENT '状态(0:正常;1:停用)',
    `dept_sort`   int UNSIGNED                                                  NULL     DEFAULT 0 COMMENT '显示顺序',
    `ancestors`   varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL     DEFAULT NULL COMMENT '祖级列表',
    `phone`       varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL     DEFAULT NULL COMMENT '联系电话',
    `email`       varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL     DEFAULT NULL COMMENT '邮箱',
    `remark`      varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL     DEFAULT NULL COMMENT '备注',
    `del_flag`    tinyint                                                       NULL     DEFAULT 0 COMMENT '删除标识(0:未删除;1:已删除)',
    `create_by`   varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL     DEFAULT NULL COMMENT '创建人',
    `create_time` datetime                                                      NULL     DEFAULT NULL COMMENT '创建时间',
    `update_by`   varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL     DEFAULT NULL COMMENT '更新人',
    `update_time` datetime                                                      NULL     DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '系统管理-部门信息表'
  ROW_FORMAT = DYNAMIC;
-- ----------------------------
-- Table structure for sys_dict
-- ----------------------------
DROP TABLE IF EXISTS `sys_dict`;
CREATE TABLE `sys_dict`
(
    `id`            bigint                                                        NOT NULL COMMENT '字典ID',
    `dict_code`     varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL COMMENT '字典编码',
    `dict_name`     varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '字典名称',
    `sort_order`    int                                                           NULL DEFAULT 0 COMMENT '排序序号',
    `remark`        varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '字典描述',
    `status`        tinyint                                                       NULL DEFAULT 1 COMMENT '状态(0:正常;1:停用)',
    `show_disabled` tinyint                                                       NULL DEFAULT NULL COMMENT '子节点是否显示禁用状态',
    `del_flag`      tinyint                                                       NULL DEFAULT 0 COMMENT '删除标识(0:未删除;1:已删除)',
    `create_by`     varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '创建人',
    `create_time`   datetime                                                      NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`     varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '更新人',
    `update_time`   datetime                                                      NULL DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE INDEX `uk_dict_code` (`dict_code` ASC) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '系统管理-字典表'
  ROW_FORMAT = DYNAMIC;
-- ----------------------------
-- Table structure for sys_dict_item
-- ----------------------------
DROP TABLE IF EXISTS `sys_dict_item`;
CREATE TABLE `sys_dict_item`
(
    `id`          bigint                                                        NOT NULL COMMENT '字典项ID',
    `dict_id`     bigint                                                        NOT NULL COMMENT '所属字典ID',
    `dict_code`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL COMMENT '字典项编码',
    `item_label`  varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '字典项标签',
    `item_value`  varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '字典项值',
    `item_color`  varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '显示颜色',
    `sort_order`  int                                                           NULL DEFAULT 0 COMMENT '排序序号',
    `remark`      varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '字典项描述',
    `status`      tinyint                                                       NULL DEFAULT 1 COMMENT '状态(0:正常;1:停用)',
    `del_flag`    tinyint                                                       NULL DEFAULT 0 COMMENT '删除标识(0:未删除;1:已删除)',
    `create_by`   varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '创建人',
    `create_time` datetime                                                      NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`   varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '更新人',
    `update_time` datetime                                                      NULL DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE,
    INDEX `idx_dict_id` (`dict_id` ASC) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '系统管理-字典项表'
  ROW_FORMAT = DYNAMIC;
-- ----------------------------
-- Table structure for sys_file
-- ----------------------------
DROP TABLE IF EXISTS `sys_file`;
CREATE TABLE `sys_file`
(
    `id`                  bigint                                                        NOT NULL COMMENT '文件ID',
    `file_original_name`  varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件原始名称（超长截断）',
    `file_size`           bigint                                                        NULL DEFAULT NULL COMMENT '文件大小（单位：字节）',
    `file_size_info`      varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '文件大小信息（人类可读）',
    `file_hash`           varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '文件hash（SHA-256）',
    `file_type`           varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件类型（探测MIME）',
    `file_suffix`         varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '文件后缀',
    `file_status`         tinyint                                                       NULL DEFAULT 1 COMMENT '文件状态(1:已上传;2:已关联业务;99:已删除)',
    `file_used`           varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '文件用途',
    `file_storage_type`   varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '文件存储类型',
    `file_storage_key`    varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL COMMENT '文件存储key',
    `file_storage_name`   varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件存储名称',
    `file_storage_path`   varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件存储路径',
    `file_upload_time`    datetime                                                      NULL DEFAULT NULL COMMENT '文件上传时间',
    `file_upload_user`    varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '文件上传用户',
    `file_associate_time` datetime                                                      NULL DEFAULT NULL COMMENT '文件关联时间',
    `file_preview_type`   varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '文件预览类型',
    `file_desc`           varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件备注',
    `del_flag`            tinyint                                                       NULL DEFAULT 0 COMMENT '删除标识(0:未删除;1:已删除)',
    `create_by`           varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '创建人',
    `create_time`         datetime                                                      NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`           varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '更新人',
    `update_time`         datetime                                                      NULL DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE INDEX `uk_file_storage_key` (`file_storage_key` ASC) USING BTREE,
    INDEX `idx_file_hash` (`file_hash` ASC) USING BTREE,
    INDEX `idx_file_used` (`file_used` ASC) USING BTREE,
    INDEX `idx_create_time` (`create_time` ASC) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '系统管理-文件信息表'
  ROW_FORMAT = DYNAMIC;
-- ----------------------------
-- Table structure for sys_file_type
-- ----------------------------
DROP TABLE IF EXISTS `sys_file_type`;
CREATE TABLE `sys_file_type`
(
    `id`           bigint                                                       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `preview_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '预览类型编码(image/pdf/video/audio/text/json/other)',
    `preview_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '预览类型名称(图片/PDF/视频/音频/文本/JSON/其他)',
    `file_suffix`  varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL COMMENT '文件后缀，单个，不带点，如：jpg',
    `sort`         int                                                          NOT NULL DEFAULT 0 COMMENT '排序',
    `del_flag`     tinyint                                                      NOT NULL DEFAULT 0 COMMENT '删除标识，0：未删除，1：已删除',
    `create_by`    varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL COMMENT '创建人',
    `create_time`  datetime                                                     NULL     DEFAULT NULL COMMENT '创建时间',
    `update_by`    varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL     DEFAULT NULL COMMENT '更新人',
    `update_time`  datetime                                                     NULL     DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE INDEX `uk_suffix` (`file_suffix` ASC, `del_flag` ASC) USING BTREE
) ENGINE = InnoDB
  AUTO_INCREMENT = 112
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '文件预览类型配置表'
  ROW_FORMAT = Dynamic;
-- ----------------------------
-- Table structure for sys_login_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_login_log`;
CREATE TABLE `sys_login_log`
(
    `id`                  bigint                                                         NOT NULL COMMENT '主键ID',
    `trace_id`            varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  NULL DEFAULT NULL COMMENT '链路追踪ID',
    `application_name`    varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  NULL DEFAULT NULL COMMENT '应用名称（英文标识）',
    `app_name`            varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  NULL DEFAULT NULL COMMENT '应用名称（中文名称）',
    `user_name`           varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci   NULL DEFAULT NULL COMMENT '登录账号',
    `access_token`        varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  NULL DEFAULT NULL COMMENT '登录令牌Token',
    `login_type`          varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci   NULL DEFAULT NULL COMMENT '登录类型：PASSWORD-密码登录 PHONE-手机号登录',
    `login_ip`            varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci   NULL DEFAULT NULL COMMENT '登录IP地址',
    `user_agent`          varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '浏览器/客户端标识',
    `login_time`          datetime                                                       NULL DEFAULT NULL COMMENT '登录时间',
    `login_status`        varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci   NULL DEFAULT NULL COMMENT '登录状态：0-失败 1-成功',
    `login_fail_reason`   varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '登录失败原因',
    `login_request_info`  json                                                           NULL COMMENT '登录请求信息（参数+请求头+请求体）',
    `login_response_info` json                                                           NULL COMMENT '登录响应信息',
    `del_flag`            tinyint                                                        NULL DEFAULT 0 COMMENT '删除标识(0:未删除;1:已删除)',
    PRIMARY KEY (`id`) USING BTREE,
    INDEX `idx_user_name` (`user_name` ASC) USING BTREE,
    INDEX `idx_login_time` (`login_time` ASC) USING BTREE,
    INDEX `idx_trace_id` (`trace_id` ASC) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT = '登录日志'
  ROW_FORMAT = Dynamic;
-- ----------------------------
-- Table structure for sys_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu`
(
    `id`               bigint                                                        NOT NULL COMMENT '菜单ID',
    `parent_id`        bigint                                                        NOT NULL COMMENT '父菜单ID',
    `menu_type`        char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      NOT NULL COMMENT '类型',
    `menu_name`        varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '菜单名称',
    `menu_icon`        varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL     DEFAULT NULL COMMENT '菜单图标',
    `menu_path`        varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL     DEFAULT NULL COMMENT '路由地址',
    `menu_hidden`      tinyint                                                       NULL     DEFAULT 1 COMMENT '显示状态',
    `menu_cache`       tinyint                                                       NULL     DEFAULT 0 COMMENT '是否缓存',
    `menu_status`      tinyint                                                       NOT NULL DEFAULT 0 COMMENT '菜单状态',
    `menu_authority`   varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL     DEFAULT NULL COMMENT '菜单权限字符串',
    `menu_sort`        int                                                           NULL     DEFAULT NULL COMMENT '菜单排序',
    `view_name`        varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL     DEFAULT NULL COMMENT '组件视图名称',
    `view_path`        varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL     DEFAULT NULL COMMENT '组件视图路径',
    `active_menu_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL     DEFAULT NULL COMMENT '菜单显示(菜单隐藏时填写)',
    `affix_status`     tinyint                                                       NULL     DEFAULT NULL COMMENT 'tag固定',
    `frame_flag`       tinyint                                                       NULL     DEFAULT 0 COMMENT '是否为外链',
    `del_flag`         tinyint                                                       NULL     DEFAULT 0 COMMENT '删除标识(0:未删除;1:已删除)',
    `create_by`        varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL     DEFAULT NULL COMMENT '创建人',
    `create_time`      datetime                                                      NULL     DEFAULT NULL COMMENT '创建时间',
    `update_by`        varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL     DEFAULT NULL COMMENT '更新人',
    `update_time`      datetime                                                      NULL     DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE,
    INDEX `idx_parent_id` (`parent_id` ASC) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '系统管理-菜单表'
  ROW_FORMAT = DYNAMIC;


-- ----------------------------
-- Table structure for sys_message
-- ----------------------------
DROP TABLE IF EXISTS `sys_message`;
CREATE TABLE `sys_message`
(
    `id`              bigint                                                        NOT NULL COMMENT '主键ID',
    `sender_id`       bigint                                                        NULL DEFAULT NULL COMMENT '发件人ID（0表示系统）',
    `sender_name`     varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '发件人名称',
    `message_type`    tinyint                                                       NULL DEFAULT NULL COMMENT '消息类型：1-系统通知 2-业务提醒',
    `message_title`   varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '消息标题',
    `message_content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci         NULL COMMENT '消息内容（支持富文本）',
    `message_extend`  json                                                          NULL COMMENT '消息扩展信息（如关联订单ID、跳转链接）',
    `del_flag`        tinyint                                                       NULL DEFAULT 0 COMMENT '删除标识(0:未删除;1:已删除)',
    `create_by`       varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '创建人',
    `create_time`     datetime                                                      NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by`       varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '更新人',
    `update_time`     datetime                                                      NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '系统管理-站内信主表'
  ROW_FORMAT = DYNAMIC;
-- ----------------------------
-- Table structure for sys_message_info
-- ----------------------------
DROP TABLE IF EXISTS `sys_message_info`;
CREATE TABLE `sys_message_info`
(
    `id`             bigint                                                       NOT NULL COMMENT '主键ID',
    `message_id`     bigint                                                       NULL DEFAULT NULL COMMENT '关联主表的消息唯一编号',
    `recipient_id`   bigint                                                       NULL DEFAULT NULL COMMENT '收件人ID',
    `recipient_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '收件人名称',
    `message_status` tinyint                                                      NULL DEFAULT 1 COMMENT '消息状态：1-未读 2-已读 3-已删除（收件人侧）4-已撤回（发件人侧）',
    `message_top`    tinyint                                                      NULL DEFAULT 0 COMMENT '信息置顶：0-否 1-是',
    `message_star`   tinyint                                                      NULL DEFAULT NULL COMMENT '信息收藏',
    `read_time`      datetime                                                     NULL DEFAULT NULL COMMENT '阅读时间',
    `remove_time`    datetime                                                     NULL DEFAULT NULL COMMENT '删除时间',
    `del_flag`       tinyint                                                      NULL DEFAULT 0 COMMENT '删除标识(0:未删除;1:已删除)',
    `create_by`      varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人',
    `create_time`    datetime                                                     NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by`      varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人',
    `update_time`    datetime                                                     NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '系统管理-站内信收件人明细表'
  ROW_FORMAT = DYNAMIC;
-- ----------------------------
-- Table structure for sys_notice
-- ----------------------------
DROP TABLE IF EXISTS `sys_notice`;
CREATE TABLE `sys_notice`
(
    `id`                   bigint UNSIGNED                                               NOT NULL COMMENT '通知ID',
    `notice_type_id`       bigint                                                        NULL DEFAULT NULL COMMENT '通知类型（如：系统公告、活动通知等）',
    `notice_title`         varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '通知标题',
    `notice_summary`       varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '通知摘要',
    `notice_content`       longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci     NULL COMMENT '通知内容',
    `notice_status`        tinyint UNSIGNED                                              NULL DEFAULT 0 COMMENT '通知状态(0:未发布;1:已发布;2:已下架;3:已过期)',
    `notice_order`         int UNSIGNED                                                  NULL DEFAULT 0 COMMENT '通知排序（值越大越靠前）',
    `notice_top`           tinyint UNSIGNED                                              NULL DEFAULT 0 COMMENT '是否置顶(0:否;1:是)',
    `notice_timed_publish` tinyint UNSIGNED                                              NULL DEFAULT 0 COMMENT '是否定时发布(0:否(立即发布);1:是(按发布时间生效))',
    `notice_publish_time`  datetime                                                      NULL DEFAULT NULL COMMENT '发布时间（正式生效时间）',
    `notice_expire_time`   datetime                                                      NULL DEFAULT NULL COMMENT '过期时间（自动失效，到期后不再展示）',
    `notice_offline_time`  datetime                                                      NULL DEFAULT NULL COMMENT '下架时间（手动操作下架的时间）',
    `notice_jump_type`     tinyint UNSIGNED                                              NULL DEFAULT 0 COMMENT '跳转类型(0:无跳转;1:内部页面;2:外部链接)',
    `notice_jump_url`      varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '跳转地址（内部页面路径/外部URL）',
    `notice_read_count`    int UNSIGNED                                                  NULL DEFAULT 0 COMMENT '已读人数',
    `notice_click_count`   int UNSIGNED                                                  NULL DEFAULT 0 COMMENT '点击次数',
    `notice_remark`        text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci         NULL COMMENT '备注（通知背景、修改说明等）',
    `del_flag`             tinyint                                                       NULL DEFAULT 0 COMMENT '删除标识(0:未删除;1:已删除)',
    `create_by`            varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '创建人',
    `create_time`          datetime                                                      NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`            varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '更新人',
    `update_time`          datetime                                                      NULL DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE,
    INDEX `idx_notice_status` (`notice_status` ASC) USING BTREE,
    INDEX `idx_notice_publish_time` (`notice_publish_time` ASC) USING BTREE,
    INDEX `idx_notice_top_order` (`notice_top` DESC, `notice_order` DESC) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '系统管理-通知详情'
  ROW_FORMAT = DYNAMIC;
-- ----------------------------
-- Table structure for sys_notice_attachment
-- ----------------------------
DROP TABLE IF EXISTS `sys_notice_attachment`;
CREATE TABLE `sys_notice_attachment`
(
    `id`                   bigint UNSIGNED                                               NOT NULL COMMENT '附件ID',
    `notice_id`            bigint UNSIGNED                                               NOT NULL COMMENT '关联通知ID（关联sys_notice.id）',
    `attachment_name`      varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '附件原始名称（文件上传时的原名，如：20260122公告.pdf）',
    `attachment_show_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '附件显示名称（自定义展示名，为空则显示原始名称）',
    `attachment_path`      varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '附件存储路径（服务器绝对路径/OSS地址）',
    `attachment_size`      bigint UNSIGNED                                               NULL DEFAULT 0 COMMENT '附件大小（单位：字节）',
    `attachment_type`      varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '附件类型（如：pdf、doc、jpg、zip等）',
    `attachment_order`     tinyint UNSIGNED                                              NULL DEFAULT 0 COMMENT '附件排序（值越大越靠前）',
    `del_flag`             tinyint                                                       NULL DEFAULT 0 COMMENT '删除标识(0:未删除;1:已删除)',
    `create_by`            varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '创建人',
    `create_time`          datetime                                                      NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`            varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '更新人',
    `update_time`          datetime                                                      NULL DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE,
    INDEX `idx_notice_id` (`notice_id` ASC) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '系统管理-通知附件'
  ROW_FORMAT = DYNAMIC;
-- ----------------------------
-- Table structure for sys_notice_type
-- ----------------------------
DROP TABLE IF EXISTS `sys_notice_type`;
CREATE TABLE `sys_notice_type`
(
    `id`                 bigint                                                        NOT NULL COMMENT '通知类型',
    `notice_type_name`   varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '类型名称',
    `notice_type_status` tinyint                                                       NULL DEFAULT NULL COMMENT '通知类型状态',
    `notice_type_sort`   int UNSIGNED                                                  NULL DEFAULT 0 COMMENT '通知类型',
    `del_flag`           tinyint                                                       NULL DEFAULT 0 COMMENT '删除标识(0:未删除;1:已删除)',
    `create_by`          varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '创建人',
    `create_time`        datetime                                                      NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`          varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '更新人',
    `update_time`        datetime                                                      NULL DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '系统管理-通知类型'
  ROW_FORMAT = DYNAMIC;
-- ----------------------------
-- Table structure for sys_notice_user_operate
-- ----------------------------
DROP TABLE IF EXISTS `sys_notice_user_operate`;
CREATE TABLE `sys_notice_user_operate`
(
    `id`           bigint UNSIGNED  NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `notice_id`    bigint UNSIGNED  NOT NULL COMMENT '通知ID',
    `user_id`      bigint           NOT NULL COMMENT '用户ID',
    `operate_type` tinyint UNSIGNED NOT NULL COMMENT '操作类型(1:阅读;2:点击)',
    `operate_time` datetime         NULL DEFAULT NULL COMMENT '操作时间',
    `del_flag`     tinyint          NULL DEFAULT 0 COMMENT '删除标识',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE INDEX `uk_notice_user_operate` (`notice_id` ASC, `user_id` ASC, `operate_type` ASC) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '系统管理-用户操作记录(防重复统计)'
  ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for sys_oauth2_client
-- ----------------------------
DROP TABLE IF EXISTS `sys_oauth2_client`;
CREATE TABLE `sys_oauth2_client`
(
    `id`                            bigint                                                         NOT NULL COMMENT 'ID',
    `client_id`                     varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL COMMENT '客户端标识',
    `client_id_issued_at`           timestamp                                                      NULL DEFAULT NULL COMMENT '客户端发布时间',
    `client_secret`                 varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL COMMENT '客户端密钥',
    `client_secret_expires_at`      timestamp                                                      NULL DEFAULT NULL COMMENT '客户端过期时间',
    `client_name`                   varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL COMMENT '客户端名称',
    `client_authentication_methods` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户认证方式',
    `authorization_grant_types`     varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户端授权类型',
    `redirect_uris`                 varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '授权后重定向URI',
    `post_logout_redirect_uris`     varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '登出后重定向URI',
    `scopes`                        varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户端作用域',
    `access_token_validity`         int                                                            NULL DEFAULT NULL COMMENT '请求令牌有效时间',
    `refresh_token_validity`        int                                                            NULL DEFAULT NULL COMMENT '刷新令牌有效时间',
    `additional_information`        varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展信息',
    `auto_approve`                  tinyint(1)                                                     NULL DEFAULT NULL COMMENT '是否自动放行',
    `remark`                        varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '备注',
    `del_flag`                      tinyint                                                        NULL DEFAULT 0 COMMENT '删除标识(0:未删除;1:已删除)',
    `create_by`                     varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NULL DEFAULT NULL COMMENT '创建人',
    `create_time`                   datetime                                                       NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`                     varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NULL DEFAULT NULL COMMENT '更新人',
    `update_time`                   datetime                                                       NULL DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '系统管理-客户端管理'
  ROW_FORMAT = DYNAMIC;
-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role`
(
    `id`           bigint                                                        NOT NULL COMMENT '主键',
    `role_type_id` bigint                                                        NULL DEFAULT NULL COMMENT '角色类型ID',
    `role_code`    varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '角色编码',
    `role_name`    varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '角色名称',
    `role_status`  tinyint                                                       NULL DEFAULT NULL COMMENT '角色状态(0:正常;1:停用)',
    `role_sort`    int                                                           NULL DEFAULT NULL COMMENT '显示顺序',
    `remark`       varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '角色描述',
    `del_flag`     tinyint                                                       NULL DEFAULT 0 COMMENT '删除标识(0:未删除;1:已删除)',
    `create_by`    varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '创建人',
    `create_time`  datetime                                                      NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`    varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '更新人',
    `update_time`  datetime                                                      NULL DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE INDEX `idx_role_code` (`role_code` ASC) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '系统管理-角色表'
  ROW_FORMAT = DYNAMIC;
-- ----------------------------
-- Table structure for sys_role_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu`
(
    `role_id`     bigint                                                       NOT NULL COMMENT '角色id',
    `menu_id`     bigint                                                       NOT NULL COMMENT '菜单id',
    `create_by`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人',
    `create_time` datetime                                                     NULL DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (`role_id`, `menu_id`) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '系统管理-角色菜单关联表'
  ROW_FORMAT = DYNAMIC;
-- ----------------------------
-- Table structure for sys_role_type
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_type`;
CREATE TABLE `sys_role_type`
(
    `id`          bigint                                                        NOT NULL COMMENT '主键',
    `type_code`   varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '类型编码',
    `type_name`   varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL COMMENT '类型名称',
    `type_status` tinyint                                                       NULL DEFAULT 0 COMMENT '类型状态(0:正常;1:停用)',
    `type_sort`   int                                                           NULL DEFAULT NULL COMMENT '显示顺序',
    `max_role_count` int                                                        NULL DEFAULT NULL COMMENT '最多可分配角色数(NULL:不限制)',
    `remark`      varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '描述',
    `del_flag`    tinyint                                                       NULL DEFAULT 0 COMMENT '删除标识(0:未删除;1:已删除)',
    `create_by`   varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '创建人',
    `create_time` datetime                                                      NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`   varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '更新人',
    `update_time` datetime                                                      NULL DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE INDEX `idx_type_code` (`type_code` ASC) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '系统管理-角色类型表'
  ROW_FORMAT = DYNAMIC;

-- 增量升级（已存在 sys_role_type 表的环境可执行以下语句）：
-- ALTER TABLE `sys_role_type` ADD COLUMN `max_role_count` int NULL DEFAULT NULL COMMENT '最多可分配角色数(NULL:不限制)' AFTER `type_sort`;

-- ----------------------------
-- Table structure for sys_role_type_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_type_menu`;
CREATE TABLE `sys_role_type_menu`
(
    `role_type_id` bigint                                                       NOT NULL COMMENT '角色类型id',
    `menu_id`      bigint                                                       NOT NULL COMMENT '菜单id',
    `create_by`    varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人',
    `create_time`  datetime                                                     NULL DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (`role_type_id`, `menu_id`) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '系统管理-角色类型菜单关联表'
  ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`
(
    `id`                   bigint                                                        NOT NULL COMMENT '用户ID',
    `user_type`            tinyint                                                       NULL     DEFAULT NULL COMMENT '用户类型',
    `user_name`            varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL COMMENT '用户账号',
    `nick_name`            varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL COMMENT '用户昵称',
    `pass_word`            varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户密码',
    `pass_word_plain_text` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL     DEFAULT NULL COMMENT '密码明文',
    `user_status`          tinyint                                                       NOT NULL DEFAULT 1 COMMENT '账号状态',
    `user_phone`           varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL     DEFAULT NULL COMMENT '手机号码',
    `user_avatar`          varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL     DEFAULT NULL COMMENT '头像地址',
    `dept_id`              bigint                                                        NULL     DEFAULT NULL COMMENT '部门id',
    `dept_name`            varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL     DEFAULT NULL COMMENT '部门名称',
    `del_flag`             tinyint                                                       NULL     DEFAULT 0 COMMENT '删除标识(0:未删除;1:已删除)',
    `create_by`            varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL     DEFAULT NULL COMMENT '创建人',
    `create_time`          datetime                                                      NULL     DEFAULT NULL COMMENT '创建时间',
    `update_by`            varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL     DEFAULT NULL COMMENT '更新人',
    `update_time`          datetime                                                      NULL     DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE INDEX `idx_user_account` (`user_name` ASC) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '系统管理-用户表'
  ROW_FORMAT = DYNAMIC;
-- ----------------------------
-- Table structure for sys_user_detail
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_detail`;
CREATE TABLE `sys_user_detail`
(
    `user_id`           bigint                                                        NOT NULL COMMENT '用户ID',
    `real_name`         varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '真实姓名',
    `id_card`           varchar(18) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '身份证号',
    `gender`            tinyint                                                       NULL DEFAULT NULL COMMENT '用户性别',
    `birth_date`        date                                                          NULL DEFAULT NULL COMMENT '出生日期',
    `age`               tinyint                                                       NULL DEFAULT NULL COMMENT '用户年龄',
    `address`           varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户地址',
    `emergency_contact` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '紧急联系人',
    `emergency_phone`   varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '紧急联系人电话',
    `nation`            varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '用户民族',
    `del_flag`          tinyint                                                       NULL DEFAULT 0 COMMENT '删除标识(0:未删除;1:已删除)',
    `create_by`         varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '创建人',
    `create_time`       datetime                                                      NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`         varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NULL DEFAULT NULL COMMENT '更新人',
    `update_time`       datetime                                                      NULL DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`user_id`) USING BTREE,
    UNIQUE INDEX `idx_user_id` (`user_id` ASC) USING BTREE,
    UNIQUE INDEX `idx_id_card` (`id_card` ASC) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '系统管理-用户信息表'
  ROW_FORMAT = DYNAMIC;
-- ----------------------------
-- Table structure for sys_user_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role`
(
    `user_id`     bigint                                                       NOT NULL COMMENT '用户id',
    `role_id`     bigint                                                       NOT NULL COMMENT '角色id',
    `create_by`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人',
    `create_time` datetime                                                     NULL DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (`user_id` DESC, `role_id`) USING BTREE,
    UNIQUE INDEX `sys_user_role` (`role_id` ASC, `user_id` ASC) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT = '系统管理-用户角色关联表'
  ROW_FORMAT = DYNAMIC;

SET
    FOREIGN_KEY_CHECKS = 1;
