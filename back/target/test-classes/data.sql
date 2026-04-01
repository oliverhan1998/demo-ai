-- ============================================================
-- Minimal test data for SDCP Platform integration tests
-- ============================================================

-- Admin user (password: admin123)
-- BCrypt hash generated for 'admin123'
INSERT INTO t_sys_user (id, username, password_hash, phone, email, role, data_status, create_time, update_time)
VALUES (1, 'admin', '$2a$10$BMFsBYtF8wVMHUmjG/KewuWNZOmt9LK9pHWVexejGQB2KI.qx7Fj6', '13800000001', 'admin@sdcp.com', 'admin', 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Regular user (password: user123)
INSERT INTO t_sys_user (id, username, password_hash, phone, email, role, data_status, create_time, update_time)
VALUES (2, 'testuser', '$2a$10$3alFiuqteklhMDV/sFt/EeMqsMNVomsJ11l4CyYSxeSMEbImYormK', '13800000002', 'user@sdcp.com', 'user', 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Categories: product types
INSERT INTO t_category (id, parent_id, category_type, category_name, sort_order, data_status, create_time, update_time)
VALUES (1, 0, 'product', 'GPU算力', 1, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO t_category (id, parent_id, category_type, category_name, sort_order, data_status, create_time, update_time)
VALUES (2, 0, 'product', 'CPU算力', 2, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO t_category (id, parent_id, category_type, category_name, sort_order, data_status, create_time, update_time)
VALUES (3, 1, 'product', '训练算力', 1, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Categories: regions
INSERT INTO t_category (id, parent_id, category_type, category_name, sort_order, data_status, create_time, update_time)
VALUES (4, 0, 'region', '济南', 1, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO t_category (id, parent_id, category_type, category_name, sort_order, data_status, create_time, update_time)
VALUES (5, 0, 'region', '青岛', 2, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Products
INSERT INTO t_product (id, product_name, shop_name, category_id, region_id, price, price_unit, billing_type,
    gpu_model, gpu_count, cpu_spec, memory_size, storage_size, bandwidth, inventory, sales_count,
    description, data_status, create_time, update_time)
VALUES (1, 'A100 GPU云服务器', '济南智算中心', 1, 4, 9.90, '元/时', '按量',
    'NVIDIA A100', 8, 'Intel Xeon 8380', '512GB', '2TB NVMe', '25Gbps', 100, 56,
    '高性能GPU云服务器，适用于大模型训练与推理', 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO t_product (id, product_name, shop_name, category_id, region_id, price, price_unit, billing_type,
    gpu_model, gpu_count, cpu_spec, memory_size, storage_size, bandwidth, inventory, sales_count,
    description, data_status, create_time, update_time)
VALUES (2, 'V100 GPU云服务器', '青岛超算中心', 1, 5, 5.50, '元/时', '按量',
    'NVIDIA V100', 4, 'Intel Xeon 6248', '256GB', '1TB NVMe', '10Gbps', 200, 120,
    '高性价比GPU云服务器，适用于中小规模训练', 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Product specs
INSERT INTO t_product_spec (id, product_id, spec_name, spec_value, sort_order)
VALUES (1, 1, 'GPU型号', 'NVIDIA A100 80GB', 0);
INSERT INTO t_product_spec (id, product_id, spec_name, spec_value, sort_order)
VALUES (2, 1, '显存', '80GB HBM2e', 1);
INSERT INTO t_product_spec (id, product_id, spec_name, spec_value, sort_order)
VALUES (3, 1, '算力精度', 'FP32: 19.5 TFLOPS', 2);
INSERT INTO t_product_spec (id, product_id, spec_name, spec_value, sort_order)
VALUES (4, 2, 'GPU型号', 'NVIDIA V100 32GB', 0);
INSERT INTO t_product_spec (id, product_id, spec_name, spec_value, sort_order)
VALUES (5, 2, '显存', '32GB HBM2', 1);

-- News article
INSERT INTO t_news_article (id, title, summary, content, category, category_id, cover_image, publish_date,
    published, data_status, create_time, update_time)
VALUES (1, '山东省算力基础设施建设加速推进', '近日，山东省发布算力基础设施建设规划，全面推进智算中心建设。',
    '<p>近日，山东省发改委正式发布《山东省算力基础设施建设行动计划》，文件指出...</p>',
    'news', NULL, NULL, '2026-03-15', TRUE, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Industry info article (category = 'industry')
INSERT INTO t_news_article (id, title, summary, content, category, category_id, cover_image, publish_date,
    published, data_status, create_time, update_time)
VALUES (2, '人工智能行业发展趋势分析', '2026年人工智能行业发展趋势分析报告摘要。',
    '<p>随着大模型技术的快速发展，人工智能行业呈现出...</p>',
    'industry', NULL, NULL, '2026-03-20', TRUE, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Policy document
INSERT INTO t_policy_document (id, title, doc_no, issued_by, category_id, content, publish_date,
    data_status, create_time, update_time)
VALUES (1, '关于促进算力产业发展的若干政策措施', '鲁政发〔2026〕15号', '山东省人民政府', NULL,
    '<p>为深入贯彻落实国家关于加快发展数字经济的决策部署...</p>',
    '2026-02-28', 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Instruction
INSERT INTO t_instruction (id, title, category_id, content, publish_date, data_status, create_time, update_time)
VALUES (1, '算力资源申请操作指南', NULL,
    '<p>第一步：登录平台，进入算力市场...</p>',
    '2026-03-01', 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Interact thread
INSERT INTO t_interact_thread (id, title, content, author_id, author_name, reply_content, reply_by,
    reply_time, data_status, create_time, update_time)
VALUES (1, '如何申请GPU算力资源？', '请问平台上的GPU算力资源如何申请？需要什么条件？', 2, 'testuser',
    '您好，您可以在算力市场中选择合适的产品进行申请。', '管理员',
    CURRENT_TIMESTAMP, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Example case
INSERT INTO t_example_case (id, title, industry_tag, enterprise_name, cover_image, content, outcomes,
    publish_date, data_status, create_time, update_time)
VALUES (1, '某科技公司大模型训练案例', '人工智能', '山东某科技有限公司', NULL,
    '<p>该企业利用平台提供的A100算力资源，完成了千亿参数大模型的训练...</p>',
    '训练效率提升300%，成本降低60%',
    '2026-03-10', 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
