--liquibase formatted sql

--changeset sdcp:001-01
-- 系统用户表
CREATE TABLE t_sys_user (
    id              BIGSERIAL       PRIMARY KEY,
    username        VARCHAR(64)     NOT NULL,
    password_hash   VARCHAR(128)    NOT NULL,
    phone           VARCHAR(20),
    email           VARCHAR(128),
    avatar          VARCHAR(256),
    role            VARCHAR(20)     NOT NULL DEFAULT 'user',
    data_status     SMALLINT        NOT NULL DEFAULT 0,
    create_time     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_sys_user_username UNIQUE (username)
);
CREATE INDEX idx_sys_user_role ON t_sys_user(role);
CREATE INDEX idx_sys_user_status ON t_sys_user(data_status);
COMMENT ON TABLE t_sys_user IS '系统用户表';

--changeset sdcp:001-02
-- 系统配置表
CREATE TABLE t_sys_config (
    id              BIGSERIAL       PRIMARY KEY,
    config_key      VARCHAR(128)    NOT NULL,
    config_value    TEXT,
    config_desc     VARCHAR(256),
    create_time     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_sys_config_key UNIQUE (config_key)
);
COMMENT ON TABLE t_sys_config IS '系统配置表(Key-Value)';

--changeset sdcp:001-03
-- 文件信息表
CREATE TABLE t_file_info (
    id              BIGSERIAL       PRIMARY KEY,
    file_name       VARCHAR(256)    NOT NULL,
    file_size       BIGINT          NOT NULL DEFAULT 0,
    file_type       VARCHAR(64),
    file_ext        VARCHAR(20),
    bucket_name     VARCHAR(128),
    object_name     VARCHAR(512)    NOT NULL,
    path_url        VARCHAR(512),
    uploader_id     BIGINT,
    data_status     SMALLINT        NOT NULL DEFAULT 0,
    create_time     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_file_info_uploader ON t_file_info(uploader_id);
COMMENT ON TABLE t_file_info IS '文件信息表(MinIO元数据)';

--changeset sdcp:001-04
-- 通用分类表
CREATE TABLE t_category (
    id              BIGSERIAL       PRIMARY KEY,
    parent_id       BIGINT          DEFAULT 0,
    category_type   VARCHAR(32)     NOT NULL,
    category_name   VARCHAR(128)    NOT NULL,
    sort_order      INT             NOT NULL DEFAULT 0,
    data_status     SMALLINT        NOT NULL DEFAULT 0,
    create_time     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_category_parent ON t_category(parent_id);
CREATE INDEX idx_category_type ON t_category(category_type);
CREATE INDEX idx_category_sort ON t_category(category_type, sort_order);
COMMENT ON TABLE t_category IS '通用分类表(树形, 多业务共用)';

--changeset sdcp:001-05
-- 算力产品表
CREATE TABLE t_product (
    id              BIGSERIAL       PRIMARY KEY,
    product_name    VARCHAR(256)    NOT NULL,
    shop_name       VARCHAR(256),
    category_id     BIGINT,
    region_id       BIGINT,
    price           NUMERIC(12,2)   NOT NULL DEFAULT 0,
    price_unit      VARCHAR(32)     DEFAULT '元',
    billing_type    VARCHAR(32),
    gpu_model       VARCHAR(128),
    gpu_count       INT             DEFAULT 0,
    cpu_spec        VARCHAR(128),
    memory_size     VARCHAR(64),
    storage_size    VARCHAR(64),
    bandwidth       VARCHAR(64),
    inventory       INT             NOT NULL DEFAULT 0,
    sales_count     INT             NOT NULL DEFAULT 0,
    description     TEXT,
    data_status     SMALLINT        NOT NULL DEFAULT 0,
    create_time     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_product_category ON t_product(category_id);
CREATE INDEX idx_product_region ON t_product(region_id);
CREATE INDEX idx_product_status ON t_product(data_status);
CREATE INDEX idx_product_price ON t_product(price);
CREATE INDEX idx_product_sales ON t_product(sales_count DESC);
COMMENT ON TABLE t_product IS '算力产品表';

--changeset sdcp:001-06
-- 产品规格明细表
CREATE TABLE t_product_spec (
    id              BIGSERIAL       PRIMARY KEY,
    product_id      BIGINT          NOT NULL REFERENCES t_product(id) ON DELETE CASCADE,
    spec_name       VARCHAR(128)    NOT NULL,
    spec_value      VARCHAR(256)    NOT NULL,
    sort_order      INT             NOT NULL DEFAULT 0
);
CREATE INDEX idx_product_spec_product ON t_product_spec(product_id);
COMMENT ON TABLE t_product_spec IS '产品规格明细(Key-Value对)';

--changeset sdcp:001-07
-- 用户收藏表
CREATE TABLE t_user_favorite (
    id              BIGSERIAL       PRIMARY KEY,
    user_id         BIGINT          NOT NULL,
    target_id       BIGINT          NOT NULL,
    target_type     VARCHAR(32)     NOT NULL DEFAULT 'product',
    create_time     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_user_favorite UNIQUE (user_id, target_id, target_type)
);
CREATE INDEX idx_user_favorite_user ON t_user_favorite(user_id);
COMMENT ON TABLE t_user_favorite IS '用户收藏表';

--changeset sdcp:001-08
-- 新闻/行业资讯表
CREATE TABLE t_news_article (
    id              BIGSERIAL       PRIMARY KEY,
    title           VARCHAR(512)    NOT NULL,
    summary         VARCHAR(1024),
    content         TEXT,
    category        VARCHAR(32)     NOT NULL DEFAULT 'news',
    category_id     BIGINT,
    cover_image     VARCHAR(512),
    publish_date    DATE,
    published       BOOLEAN         NOT NULL DEFAULT FALSE,
    data_status     SMALLINT        NOT NULL DEFAULT 0,
    create_time     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_news_category ON t_news_article(category);
CREATE INDEX idx_news_publish_date ON t_news_article(publish_date DESC);
CREATE INDEX idx_news_published ON t_news_article(published);
COMMENT ON TABLE t_news_article IS '新闻/行业资讯表(共用, category区分)';

--changeset sdcp:001-09
-- 政策文档表
CREATE TABLE t_policy_document (
    id              BIGSERIAL       PRIMARY KEY,
    title           VARCHAR(500)    NOT NULL,
    doc_no          VARCHAR(200),
    issued_by       VARCHAR(300),
    category_id     BIGINT,
    content         TEXT,
    publish_date    DATE,
    data_status     SMALLINT        NOT NULL DEFAULT 0,
    create_time     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_policy_category ON t_policy_document(category_id);
CREATE INDEX idx_policy_publish ON t_policy_document(publish_date DESC);
COMMENT ON TABLE t_policy_document IS '政策服务文档';

--changeset sdcp:001-10
-- 内容-附件关联表
CREATE TABLE t_content_attachment (
    id              BIGSERIAL       PRIMARY KEY,
    content_type    VARCHAR(50)     NOT NULL,
    content_id      BIGINT          NOT NULL,
    file_id         BIGINT          NOT NULL,
    sort_order      INT             NOT NULL DEFAULT 0
);
CREATE INDEX idx_content_attachment_content ON t_content_attachment(content_type, content_id);
CREATE INDEX idx_content_attachment_file ON t_content_attachment(file_id);
COMMENT ON TABLE t_content_attachment IS '内容-附件关联表(通用)';

--changeset sdcp:001-11
-- 操作指南表
CREATE TABLE t_instruction (
    id              BIGSERIAL       PRIMARY KEY,
    title           VARCHAR(500)    NOT NULL,
    category_id     BIGINT,
    content         TEXT,
    publish_date    DATE,
    data_status     SMALLINT        NOT NULL DEFAULT 0,
    create_time     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_instruction_category ON t_instruction(category_id);
CREATE INDEX idx_instruction_publish ON t_instruction(publish_date DESC);
COMMENT ON TABLE t_instruction IS '操作指南';

--changeset sdcp:001-12
-- 互动交流表
CREATE TABLE t_interact_thread (
    id              BIGSERIAL       PRIMARY KEY,
    title           VARCHAR(500)    NOT NULL,
    content         TEXT,
    author_id       BIGINT,
    author_name     VARCHAR(100),
    reply_content   TEXT,
    reply_by        VARCHAR(100),
    reply_time      TIMESTAMP,
    data_status     SMALLINT        NOT NULL DEFAULT 0,
    create_time     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_interact_author ON t_interact_thread(author_id);
CREATE INDEX idx_interact_create ON t_interact_thread(create_time DESC);
COMMENT ON TABLE t_interact_thread IS '互动交流帖子';

--changeset sdcp:001-13
-- 优秀案例表
CREATE TABLE t_example_case (
    id              BIGSERIAL       PRIMARY KEY,
    title           VARCHAR(500)    NOT NULL,
    industry_tag    VARCHAR(200),
    enterprise_name VARCHAR(300),
    cover_image     BIGINT,
    content         TEXT,
    outcomes        TEXT,
    publish_date    DATE,
    data_status     SMALLINT        NOT NULL DEFAULT 0,
    create_time     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_case_industry ON t_example_case(industry_tag);
CREATE INDEX idx_case_publish ON t_example_case(publish_date DESC);
COMMENT ON TABLE t_example_case IS '优秀案例';

--changeset sdcp:001-14
-- 入驻企业/生态合作伙伴表
CREATE TABLE t_eco_partner (
    id                    BIGSERIAL       PRIMARY KEY,
    unit_name             VARCHAR(300)    NOT NULL,
    uniform_code          VARCHAR(100),
    partner_type          VARCHAR(100),
    unit_nature           VARCHAR(100),
    industry_type         VARCHAR(200),
    contact_name          VARCHAR(100),
    contact_phone         VARCHAR(50),
    email                 VARCHAR(200),
    official_website_link VARCHAR(500),
    synopsis              TEXT,
    unit_id               VARCHAR(50),
    star_rating           SMALLINT        DEFAULT 0,
    is_promote            SMALLINT        DEFAULT 0,
    weight_level          INT             DEFAULT 0,
    audit_status          SMALLINT        NOT NULL DEFAULT 0,
    audit_remark          VARCHAR(1000),
    is_display            SMALLINT        DEFAULT 1,
    file_id_1             BIGINT,
    file_id_2             BIGINT,
    file_id_3             BIGINT,
    file_id_4             BIGINT,
    file_id_5             BIGINT,
    cover_file            BIGINT,
    user_id               BIGINT,
    data_status           SMALLINT        NOT NULL DEFAULT 0,
    create_time           TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time           TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_partner_audit ON t_eco_partner(audit_status);
CREATE INDEX idx_partner_user ON t_eco_partner(user_id);
CREATE INDEX idx_partner_promote ON t_eco_partner(is_promote, weight_level DESC);
COMMENT ON TABLE t_eco_partner IS '入驻企业/生态合作伙伴';

--changeset sdcp:001-15
-- 服务事项表
CREATE TABLE t_service_item (
    id              BIGSERIAL       PRIMARY KEY,
    title           VARCHAR(500)    NOT NULL,
    category_id     BIGINT,
    data_status     SMALLINT        NOT NULL DEFAULT 0,
    create_time     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_service_item_category ON t_service_item(category_id);
COMMENT ON TABLE t_service_item IS '办事窗口服务事项';

--changeset sdcp:001-16
-- 办事流程步骤表
CREATE TABLE t_service_step (
    id              BIGSERIAL       PRIMARY KEY,
    service_item_id BIGINT          NOT NULL,
    step_no         INT             NOT NULL,
    title           VARCHAR(300)    NOT NULL,
    description     TEXT,
    sort_order      INT             NOT NULL DEFAULT 0
);
CREATE INDEX idx_service_step_item ON t_service_step(service_item_id, sort_order);
COMMENT ON TABLE t_service_step IS '办事流程步骤';

--changeset sdcp:001-17
-- 办事所需材料表
CREATE TABLE t_service_required_doc (
    id              BIGSERIAL       PRIMARY KEY,
    service_item_id BIGINT          NOT NULL,
    doc_name        VARCHAR(500)    NOT NULL,
    sort_order      INT             NOT NULL DEFAULT 0
);
CREATE INDEX idx_service_doc_item ON t_service_required_doc(service_item_id);
COMMENT ON TABLE t_service_required_doc IS '办事所需材料';

--changeset sdcp:001-18
-- 首页轮播图表
CREATE TABLE t_banner (
    id              BIGSERIAL       PRIMARY KEY,
    title           VARCHAR(300),
    image_file_id   BIGINT          NOT NULL,
    link_url        VARCHAR(1000),
    sort_order      INT             NOT NULL DEFAULT 0,
    data_status     SMALLINT        NOT NULL DEFAULT 0,
    create_time     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_banner_sort ON t_banner(sort_order);
COMMENT ON TABLE t_banner IS '首页轮播图';

--changeset sdcp:001-19
-- 首页合作伙伴Logo表
CREATE TABLE t_partner_logo (
    id              BIGSERIAL       PRIMARY KEY,
    partner_name    VARCHAR(300)    NOT NULL,
    logo_file_id    BIGINT          NOT NULL,
    website         VARCHAR(500),
    sort_order      INT             NOT NULL DEFAULT 0,
    data_status     SMALLINT        NOT NULL DEFAULT 0,
    create_time     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_partner_logo_sort ON t_partner_logo(sort_order);
COMMENT ON TABLE t_partner_logo IS '首页合作伙伴Logo';

--changeset sdcp:001-20
-- 关于我们(单条内容)
CREATE TABLE t_about_content (
    id              BIGSERIAL       PRIMARY KEY,
    content         TEXT,
    data_status     SMALLINT        NOT NULL DEFAULT 0,
    create_time     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP
);
COMMENT ON TABLE t_about_content IS '关于我们(单条富文本)';

--changeset sdcp:001-21
-- 算力统计数据表
CREATE TABLE t_computing_statistics (
    id              BIGSERIAL       PRIMARY KEY,
    stat_key        VARCHAR(100)    NOT NULL,
    stat_value      VARCHAR(200),
    stat_unit       VARCHAR(50),
    stat_label      VARCHAR(200),
    sort_order      INT             NOT NULL DEFAULT 0,
    update_time     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE UNIQUE INDEX uk_computing_stat_key ON t_computing_statistics(stat_key);
COMMENT ON TABLE t_computing_statistics IS '算力统计数据(Key-Value)';
