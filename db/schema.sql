-- =============================================================
-- 知遇相亲交友平台 建表脚本（MySQL 8.0 / utf8mb4）
-- 对应《01-需求澄清文档》第 12 章实体清单 V2.1
-- 执行顺序：先 schema.sql 再 data.sql
-- =============================================================
CREATE DATABASE IF NOT EXISTS zhiyu_match
    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE zhiyu_match;

-- -------------------------------------------------------------
-- 1. 账号
-- -------------------------------------------------------------
DROP TABLE IF EXISTS t_user;
CREATE TABLE t_user (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    phone           VARCHAR(20)  NOT NULL COMMENT '手机号，注销后改写为 deleted_{id}_{ts}',
    password        VARCHAR(100) NOT NULL COMMENT 'BCrypt 哈希',
    status          TINYINT      NOT NULL DEFAULT 0 COMMENT '0正常 1封禁 2注销中 3已注销',
    verify_status   TINYINT      NOT NULL DEFAULT 0 COMMENT '0未提交 1待审 2通过 3驳回',
    role            VARCHAR(16)  NOT NULL DEFAULT 'USER' COMMENT 'USER / SUPER / OPER',
    member_level    TINYINT      NOT NULL DEFAULT 0 COMMENT '0非会员 1会员',
    member_expire_at DATETIME    NULL COMMENT '会员到期时间，NULL 或已过即非会员',
    mute_end_at     DATETIME     NULL COMMENT '禁言截止时间，NULL 或已过即未禁言',
    token_version   INT          NOT NULL DEFAULT 0 COMMENT '自增后旧 token 立即失效',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT      NOT NULL DEFAULT 0 COMMENT '0未删 1已删',
    PRIMARY KEY (id),
    UNIQUE KEY uk_phone (phone),
    KEY idx_status (status),
    KEY idx_verify_status (verify_status, created_at),
    KEY idx_member_expire (member_expire_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '账号';

-- -------------------------------------------------------------
-- 2. 资料
-- -------------------------------------------------------------
DROP TABLE IF EXISTS t_user_profile;
CREATE TABLE t_user_profile (
    id             BIGINT      NOT NULL AUTO_INCREMENT,
    user_id        BIGINT      NOT NULL,
    nickname       VARCHAR(30) NULL,
    gender         TINYINT     NULL COMMENT '1男 2女',
    birthday       DATE        NULL,
    height         SMALLINT    NULL COMMENT 'cm',
    education      VARCHAR(20) NULL,
    occupation     VARCHAR(30) NULL,
    income         VARCHAR(20) NULL COMMENT '收入区间，如 10-20w',
    city           VARCHAR(30) NULL,
    marital_status TINYINT     NULL COMMENT '1未婚 2离异 3丧偶',
    intro          VARCHAR(500) NULL,
    avatar         VARCHAR(255) NULL,
    completeness   TINYINT     NOT NULL DEFAULT 0 COMMENT '0-100',
    created_at     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_id (user_id),
    KEY idx_recommend (gender, completeness),
    KEY idx_city (city)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户资料';

-- 隐私设置
DROP TABLE IF EXISTS t_user_privacy;
CREATE TABLE t_user_privacy (
    id          BIGINT   NOT NULL AUTO_INCREMENT,
    user_id     BIGINT   NOT NULL,
    allow_search TINYINT NOT NULL DEFAULT 0 COMMENT '0否 1是',
    show_phone  TINYINT  NOT NULL DEFAULT 0,
    show_visit  TINYINT  NOT NULL DEFAULT 0,
    hide_online TINYINT  NOT NULL DEFAULT 1,
    updated_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_id (user_id),
    KEY idx_allow_search (allow_search)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '隐私设置';

-- 择偶条件
DROP TABLE IF EXISTS t_mate_condition;
CREATE TABLE t_mate_condition (
    id             BIGINT      NOT NULL AUTO_INCREMENT,
    user_id        BIGINT      NOT NULL,
    age_min        INT         NULL,
    age_max        INT         NULL,
    height_min     INT         NULL,
    height_max     INT         NULL,
    education      VARCHAR(20) NULL,
    city           VARCHAR(30) NULL,
    marital_status TINYINT     NULL,
    updated_at     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_id (user_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '择偶条件';

-- 相册
DROP TABLE IF EXISTS t_user_photo;
CREATE TABLE t_user_photo (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    user_id       BIGINT       NOT NULL,
    url           VARCHAR(255) NOT NULL COMMENT '相对路径 /upload/yyyy/MM/xxx.jpg',
    is_main       TINYINT      NOT NULL DEFAULT 0,
    audit_status  TINYINT      NOT NULL DEFAULT 0 COMMENT '0待审 1通过 2驳回',
    reject_reason VARCHAR(100) NULL,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_user (user_id, is_main),
    KEY idx_audit (audit_status, created_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户相册';

-- 实名认证
DROP TABLE IF EXISTS t_user_verify;
CREATE TABLE t_user_verify (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    user_id       BIGINT       NOT NULL,
    real_name     VARCHAR(30)  NOT NULL,
    id_card       VARCHAR(255) NOT NULL COMMENT 'AES 密文',
    photo_url     VARCHAR(255) NOT NULL COMMENT '证件照',
    status        TINYINT      NOT NULL DEFAULT 0 COMMENT '0待审 1通过 2驳回',
    reject_reason VARCHAR(100) NULL,
    auditor_id    BIGINT       NULL,
    audited_at    DATETIME     NULL,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_user (user_id, created_at),
    KEY idx_audit (status, created_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '实名认证记录';

-- -------------------------------------------------------------
-- 3. 匹配
-- -------------------------------------------------------------
DROP TABLE IF EXISTS t_like_record;
CREATE TABLE t_like_record (
    id           BIGINT   NOT NULL AUTO_INCREMENT,
    from_user_id BIGINT   NOT NULL,
    to_user_id   BIGINT   NOT NULL,
    created_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_from_to (from_user_id, to_user_id),
    KEY idx_to (to_user_id, created_at),
    KEY idx_from_time (from_user_id, created_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '心动记录';

DROP TABLE IF EXISTS t_match_record;
CREATE TABLE t_match_record (
    id         BIGINT   NOT NULL AUTO_INCREMENT,
    user_a_id  BIGINT   NOT NULL COMMENT '较小 id',
    user_b_id  BIGINT   NOT NULL COMMENT '较大 id',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_a_b (user_a_id, user_b_id),
    KEY idx_b (user_b_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '匹配记录';

-- -------------------------------------------------------------
-- 4. 沟通
-- -------------------------------------------------------------
DROP TABLE IF EXISTS t_chat_apply;
CREATE TABLE t_chat_apply (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    from_user_id BIGINT       NOT NULL,
    to_user_id   BIGINT       NOT NULL,
    message      VARCHAR(200) NULL COMMENT '招呼语，同意后作为会话首条消息',
    status       TINYINT      NOT NULL DEFAULT 0 COMMENT '0待处理 1同意 2拒绝 3已过期',
    expire_at    DATETIME     NOT NULL COMMENT '创建后 7 天',
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    handled_at   DATETIME     NULL,
    PRIMARY KEY (id),
    KEY idx_to (to_user_id, status, created_at),
    KEY idx_from (from_user_id, to_user_id, created_at),
    KEY idx_expire (status, expire_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '聊天申请';

DROP TABLE IF EXISTS t_conversation;
CREATE TABLE t_conversation (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    user_a_id    BIGINT       NOT NULL COMMENT '较小 id',
    user_b_id    BIGINT       NOT NULL COMMENT '较大 id',
    last_message VARCHAR(200) NULL,
    last_time    DATETIME     NULL,
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_a_b (user_a_id, user_b_id),
    KEY idx_a_time (user_a_id, last_time),
    KEY idx_b_time (user_b_id, last_time)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '会话';

DROP TABLE IF EXISTS t_message;
CREATE TABLE t_message (
    id              BIGINT        NOT NULL AUTO_INCREMENT,
    conversation_id BIGINT        NOT NULL,
    from_user_id    BIGINT        NOT NULL,
    type            TINYINT       NOT NULL DEFAULT 1 COMMENT '1文字 2图片 3系统',
    content         VARCHAR(1000) NOT NULL,
    client_msg_id   VARCHAR(64)   NULL COMMENT '客户端去重标识',
    is_read         TINYINT       NOT NULL DEFAULT 0,
    created_at      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_conv_client (conversation_id, client_msg_id),
    KEY idx_conv_id (conversation_id, id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '消息';

DROP TABLE IF EXISTS t_block;
CREATE TABLE t_block (
    id              BIGINT   NOT NULL AUTO_INCREMENT,
    user_id         BIGINT   NOT NULL,
    blocked_user_id BIGINT   NOT NULL,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_blocked (user_id, blocked_user_id),
    KEY idx_blocked (blocked_user_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '拉黑关系';

-- -------------------------------------------------------------
-- 5. 举报
-- -------------------------------------------------------------
DROP TABLE IF EXISTS t_report;
CREATE TABLE t_report (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    reporter_id   BIGINT       NOT NULL,
    target_type   TINYINT      NOT NULL COMMENT '1用户 2动态 3评论',
    target_id     BIGINT       NOT NULL,
    reason        VARCHAR(20)  NOT NULL COMMENT '欺诈/色情/骚扰/虚假资料/其他',
    description   VARCHAR(500) NULL,
    images        VARCHAR(1000) NULL COMMENT '逗号分隔，≤3 张',
    status        TINYINT      NOT NULL DEFAULT 0 COMMENT '0待处理 1处理中 2已处理 3已驳回',
    handle_type   VARCHAR(16)  NULL COMMENT 'warn/ban/mute/none',
    handle_result VARCHAR(255) NULL,
    handler_id    BIGINT       NULL,
    handled_at    DATETIME     NULL,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_status (status, created_at),
    KEY idx_target (target_type, target_id),
    KEY idx_reporter (reporter_id, created_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '举报工单';

-- -------------------------------------------------------------
-- 6. 动态社区
-- -------------------------------------------------------------
DROP TABLE IF EXISTS t_moment;
CREATE TABLE t_moment (
    id            BIGINT        NOT NULL AUTO_INCREMENT,
    user_id       BIGINT        NOT NULL,
    content       VARCHAR(500)  NULL,
    images        VARCHAR(1000) NULL COMMENT '逗号分隔，≤9 张',
    audit_status  TINYINT       NOT NULL DEFAULT 0 COMMENT '0待审 1通过 2驳回',
    reject_reason VARCHAR(100)  NULL,
    like_count    INT           NOT NULL DEFAULT 0,
    comment_count INT           NOT NULL DEFAULT 0,
    created_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted       TINYINT       NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_feed (audit_status, deleted, id),
    KEY idx_user (user_id, id),
    KEY idx_audit (audit_status, created_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '动态';

DROP TABLE IF EXISTS t_moment_like;
CREATE TABLE t_moment_like (
    id         BIGINT   NOT NULL AUTO_INCREMENT,
    moment_id  BIGINT   NOT NULL,
    user_id    BIGINT   NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_moment_user (moment_id, user_id),
    KEY idx_user (user_id, created_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '动态点赞';

DROP TABLE IF EXISTS t_moment_comment;
CREATE TABLE t_moment_comment (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    moment_id  BIGINT       NOT NULL,
    user_id    BIGINT       NOT NULL,
    content    VARCHAR(300) NOT NULL,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted    TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_moment (moment_id, id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '动态评论';

-- -------------------------------------------------------------
-- 7. 通知
-- -------------------------------------------------------------
DROP TABLE IF EXISTS t_notice;
CREATE TABLE t_notice (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    user_id    BIGINT       NOT NULL,
    type       TINYINT      NOT NULL COMMENT '1认证 2匹配 3聊天申请 4活动 5系统',
    title      VARCHAR(60)  NOT NULL,
    biz_id     BIGINT       NULL COMMENT '跳转业务 id，type=5 时为空',
    content    VARCHAR(500) NOT NULL,
    is_read    TINYINT      NOT NULL DEFAULT 0,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_user_read (user_id, is_read, id),
    KEY idx_created (created_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '站内通知';

-- -------------------------------------------------------------
-- 8. 会员
-- -------------------------------------------------------------
DROP TABLE IF EXISTS t_member_plan;
CREATE TABLE t_member_plan (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    name           VARCHAR(30)  NOT NULL,
    price          INT          NOT NULL COMMENT '单位：分',
    original_price INT          NULL COMMENT '划线价，单位：分',
    days           SMALLINT     NOT NULL,
    rights         VARCHAR(1000) NULL COMMENT '权益文案，分号或 JSON 数组',
    sort           TINYINT      NOT NULL DEFAULT 0,
    status         TINYINT      NOT NULL DEFAULT 1 COMMENT '1上架 0下架',
    created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted        TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_status_sort (status, sort)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '会员套餐';

DROP TABLE IF EXISTS t_member_order;
CREATE TABLE t_member_order (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    order_no   VARCHAR(32) NOT NULL,
    user_id    BIGINT      NOT NULL,
    plan_id    BIGINT      NOT NULL,
    plan_name  VARCHAR(30) NOT NULL COMMENT '下单时快照',
    amount     INT         NOT NULL COMMENT '单位：分',
    status     TINYINT     NOT NULL DEFAULT 0 COMMENT '0待支付 1已支付 2已关闭 3已退款(预留)',
    pay_type   VARCHAR(16) NULL COMMENT 'alipay/wechat/mock',
    trade_no   VARCHAR(64) NULL COMMENT '支付平台流水号',
    paid_at    DATETIME    NULL,
    created_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_user (user_id, status),
    KEY idx_timeout (status, created_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '会员订单';

-- -------------------------------------------------------------
-- 9. 活动
-- -------------------------------------------------------------
DROP TABLE IF EXISTS t_activity;
CREATE TABLE t_activity (
    id             BIGINT        NOT NULL AUTO_INCREMENT,
    title          VARCHAR(60)   NOT NULL,
    cover          VARCHAR(255)  NULL,
    description    VARCHAR(2000) NULL,
    city           VARCHAR(30)   NULL,
    location       VARCHAR(100)  NULL COMMENT '区级地址，报名后显示详细地址',
    address_detail VARCHAR(200)  NULL,
    start_time     DATETIME      NOT NULL,
    end_time       DATETIME      NOT NULL,
    max_count      INT           NOT NULL DEFAULT 0,
    joined_count   INT           NOT NULL DEFAULT 0,
    fee            INT           NOT NULL DEFAULT 0 COMMENT '单位：分，本期均为 0',
    created_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted        TINYINT       NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_start (start_time),
    KEY idx_city_time (city, start_time)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '线下活动';

DROP TABLE IF EXISTS t_activity_signup;
CREATE TABLE t_activity_signup (
    id          BIGINT   NOT NULL AUTO_INCREMENT,
    activity_id BIGINT   NOT NULL,
    user_id     BIGINT   NOT NULL,
    status      TINYINT  NOT NULL DEFAULT 1 COMMENT '1已报名 2候补 3已取消',
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    cancelled_at DATETIME NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_activity_user (activity_id, user_id),
    KEY idx_activity_status (activity_id, status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '活动报名';

-- -------------------------------------------------------------
-- 10. 访客
-- -------------------------------------------------------------
DROP TABLE IF EXISTS t_profile_visit;
CREATE TABLE t_profile_visit (
    id           BIGINT   NOT NULL AUTO_INCREMENT,
    visitor_id   BIGINT   NOT NULL,
    target_id    BIGINT   NOT NULL,
    visit_date   DATE     NOT NULL COMMENT '同一访客同一天只留一行',
    visit_count  INT      NOT NULL DEFAULT 1,
    visited_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_visitor_target_date (visitor_id, target_id, visit_date),
    KEY idx_target_time (target_id, visited_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '资料访客';

-- -------------------------------------------------------------
-- 11. 上传文件
-- -------------------------------------------------------------
DROP TABLE IF EXISTS t_upload_file;
CREATE TABLE t_upload_file (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    url         VARCHAR(255) NOT NULL COMMENT '相对路径',
    md5         CHAR(32)     NOT NULL,
    size        INT          NOT NULL COMMENT '字节',
    biz         VARCHAR(16)  NOT NULL DEFAULT 'other',
    uploader_id BIGINT       NOT NULL,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_md5_uploader (md5, uploader_id),
    KEY idx_uploader_time (uploader_id, created_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '上传文件';

-- -------------------------------------------------------------
-- 12. 后台
-- -------------------------------------------------------------
DROP TABLE IF EXISTS t_admin;
CREATE TABLE t_admin (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    username      VARCHAR(30)  NOT NULL,
    password      VARCHAR(100) NOT NULL COMMENT 'BCrypt 哈希',
    nickname      VARCHAR(30)  NULL,
    role          VARCHAR(16)  NOT NULL DEFAULT 'OPER' COMMENT 'SUPER / OPER',
    status        TINYINT      NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
    last_login_at DATETIME     NULL,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '管理员';

DROP TABLE IF EXISTS t_admin_log;
CREATE TABLE t_admin_log (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    admin_id   BIGINT       NOT NULL,
    admin_name VARCHAR(30)  NULL,
    type       VARCHAR(32)  NOT NULL COMMENT 'admin_login/verify_view/...',
    target_id  BIGINT       NULL,
    detail     VARCHAR(500) NULL COMMENT '参数摘要，不含敏感明文',
    ip         VARCHAR(45)  NULL,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_admin_time (admin_id, created_at),
    KEY idx_type_time (type, created_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '后台操作日志';

-- -------------------------------------------------------------
-- 可选：验证码持久化表
-- 当前 SmsCodeService 采用单机内存实现，需要重启保留或多实例共享时再启用本表
-- -------------------------------------------------------------
-- DROP TABLE IF EXISTS t_sms_code;
-- CREATE TABLE t_sms_code (
--     id         BIGINT      NOT NULL AUTO_INCREMENT,
--     phone      VARCHAR(20) NOT NULL,
--     code       CHAR(6)     NOT NULL,
--     scene      VARCHAR(20) NOT NULL COMMENT 'register/login/reset',
--     expired_at DATETIME    NOT NULL,
--     used       TINYINT     NOT NULL DEFAULT 0,
--     created_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
--     PRIMARY KEY (id),
--     KEY idx_phone_scene (phone, scene, created_at)
-- ) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '短信验证码';
