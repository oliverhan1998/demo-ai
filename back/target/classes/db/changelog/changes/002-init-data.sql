--liquibase formatted sql

--changeset sdcp:002-01
-- 管理员账号 (密码: admin123, BCrypt hash)
INSERT INTO t_sys_user (username, password_hash, role, data_status)
VALUES ('admin', '$2a$10$IW1VAze2Tdkg0TJSqeELz.8ZYPnmhhncgyUukYrGREfM.p8pNQRwa', 'admin', 0);

-- 测试普通用户 (密码: user123)
INSERT INTO t_sys_user (username, password_hash, phone, role, data_status)
VALUES ('testuser', '$2a$10$piygK7Iuj5Lmkxq3B/bPFOQUWeVjoJT29R7Xq/aDcY2GHFy6f//Y6', '13800138000', 'user', 0);

--changeset sdcp:002-02
-- 产品分类
INSERT INTO t_category (id, parent_id, category_type, category_name, sort_order) VALUES
(1, 0, 'product', 'GPU算力', 1),
(2, 0, 'product', 'CPU算力', 2),
(3, 0, 'product', '智算服务', 3),
(4, 0, 'product', '超算服务', 4),
(5, 1, 'product', 'NVIDIA GPU', 1),
(6, 1, 'product', '华为昇腾', 2),
(7, 1, 'product', '寒武纪', 3),
(8, 2, 'product', '通用CPU', 1),
(9, 2, 'product', '高性能CPU', 2);

-- 区域分类
INSERT INTO t_category (id, parent_id, category_type, category_name, sort_order) VALUES
(10, 0, 'region', '济南', 1),
(11, 0, 'region', '青岛', 2),
(12, 0, 'region', '烟台', 3),
(13, 0, 'region', '潍坊', 4),
(14, 0, 'region', '淄博', 5),
(15, 0, 'region', '临沂', 6),
(16, 0, 'region', '济宁', 7),
(17, 0, 'region', '泰安', 8),
(18, 0, 'region', '威海', 9),
(19, 0, 'region', '德州', 10);

-- 操作指南分类
INSERT INTO t_category (id, parent_id, category_type, category_name, sort_order) VALUES
(20, 0, 'instruction', '入驻指南', 1),
(21, 0, 'instruction', '采购指南', 2),
(22, 0, 'instruction', '使用指南', 3);

-- 政策分类
INSERT INTO t_category (id, parent_id, category_type, category_name, sort_order) VALUES
(30, 0, 'policy', '国家政策', 1),
(31, 0, 'policy', '省级政策', 2),
(32, 0, 'policy', '行业规范', 3);

-- 新闻/资讯分类
INSERT INTO t_category (id, parent_id, category_type, category_name, sort_order) VALUES
(40, 0, 'news', '平台动态', 1),
(41, 0, 'news', '行业新闻', 2),
(42, 0, 'news', '技术前沿', 3);

-- 办事窗口分类
INSERT INTO t_category (id, parent_id, category_type, category_name, sort_order) VALUES
(50, 0, 'service', '企业入驻', 1),
(51, 0, 'service', '资源申请', 2),
(52, 0, 'service', '技术支持', 3);

--changeset sdcp:002-03
-- 重置序列
SELECT setval('t_category_id_seq', 100);

--changeset sdcp:002-04
-- 算力统计数据
INSERT INTO t_computing_statistics (stat_key, stat_value, stat_unit, stat_label, sort_order) VALUES
('totalPFLOPS', '120', 'PFLOPS', '算力总量', 1),
('gpuCardCount', '8600', '张', 'GPU卡数', 2),
('nodeCount', '1200', '个', '算力节点', 3),
('resourceProviderCount', '36', '家', '资源提供商', 4),
('userCount', '2800', '个', '注册用户', 5),
('serviceCount', '156', '个', '服务产品', 6);

--changeset sdcp:002-05
-- 系统配置
INSERT INTO t_sys_config (config_key, config_value, config_desc) VALUES
('site_name', '山东省一体化算力服务平台', '站点名称'),
('site_icp', '鲁ICP备XXXXXXXX号', 'ICP备案号'),
('site_phone', '0531-88888888', '联系电话'),
('site_email', 'service@sdsuanli.com', '联系邮箱'),
('site_address', '山东省济南市历下区XX路XX号', '联系地址'),
('footer_text', '版权所有 © 山东省一体化算力服务平台', '页脚文字');

--changeset sdcp:002-06
-- 示例新闻数据
INSERT INTO t_news_article (title, summary, content, category, publish_date, published) VALUES
('山东省一体化算力服务平台正式上线', '为加快推进我省算力基础设施建设，提升算力资源配置效率，山东省一体化算力服务平台于今日正式上线。', '<p>为加快推进我省算力基础设施建设，提升算力资源配置效率，山东省一体化算力服务平台于今日正式上线。平台整合全省算力资源，为企业和科研机构提供一站式算力服务。</p><p>平台主要功能包括：算力资源展示与交易、算力供需匹配、算力监测调度等。通过平台，用户可以便捷地查找和使用各类算力资源，降低算力使用门槛。</p>', 'news', '2024-01-15', true),
('平台新增多款GPU算力产品', '近期，平台新增了多款NVIDIA及华为昇腾系列GPU算力产品，满足不同用户的算力需求。', '<p>近期，平台新增了多款NVIDIA及华为昇腾系列GPU算力产品，涵盖A100、H100、昇腾910等主流型号。</p><p>新增产品支持按时、按天、按月等多种计费方式，价格透明，即开即用。欢迎广大用户前往算力市场了解详情。</p>', 'news', '2024-02-20', true),
('关于开展算力应用优秀案例征集活动的通知', '为推广算力应用优秀实践，展示行业标杆，现面向全省征集算力应用优秀案例。', '<p>为推广算力应用优秀实践，展示行业标杆，现面向全省征集算力应用优秀案例。</p><p>征集范围包括：人工智能、大数据分析、科学计算、工业仿真等领域的算力应用案例。</p>', 'news', '2024-03-10', true),
('人工智能算力需求持续增长', '据最新统计数据显示，2024年上半年全省人工智能领域算力需求同比增长超过200%。', '<p>据最新统计数据显示，2024年上半年全省人工智能领域算力需求同比增长超过200%，特别是大模型训练和推理领域的需求增长尤为显著。</p>', 'industry', '2024-03-15', true),
('国产算力芯片取得重大突破', '我国在算力芯片领域持续发力，多款国产GPU芯片性能达到国际先进水平。', '<p>我国在算力芯片领域持续发力，华为昇腾、寒武纪等企业推出的国产GPU芯片在性能和能效比方面取得重大突破。</p>', 'industry', '2024-04-01', true),
('边缘计算与云计算融合发展趋势分析', '随着5G和物联网技术的普及，边缘计算与云计算的融合发展成为算力行业的重要趋势。', '<p>随着5G和物联网技术的普及，边缘计算与云计算的融合发展成为算力行业的重要趋势。本文从技术架构、应用场景、市场前景等角度进行深入分析。</p>', 'industry', '2024-04-15', true);

--changeset sdcp:002-07
-- 示例政策数据
INSERT INTO t_policy_document (title, doc_no, issued_by, category_id, content, publish_date) VALUES
('山东省新型数据中心高质量发展行动方案', '鲁工信发〔2024〕12号', '山东省工业和信息化厅', 31, '<p>为贯彻落实国家关于加快构建全国一体化大数据中心协同创新体系的决策部署，推动我省新型数据中心高质量发展，制定本行动方案。</p><h3>主要目标</h3><p>到2025年，全省新型数据中心机架规模达到45万架以上，上架率达到65%以上。</p>', '2024-01-20'),
('关于促进算力基础设施高质量发展的实施意见', '鲁政办发〔2024〕5号', '山东省人民政府办公厅', 31, '<p>为加快推进算力基础设施建设，提升算力供给能力和使用效率，现提出以下实施意见。</p><h3>基本原则</h3><p>坚持需求引领、适度超前、绿色低碳、安全可靠。</p>', '2024-02-15'),
('新一代人工智能发展规划', '国发〔2023〕35号', '国务院', 30, '<p>人工智能发展进入新阶段，为抢抓人工智能发展的重大战略机遇，构筑我国人工智能发展的先发优势，制定本规划。</p>', '2023-12-01');

--changeset sdcp:002-08
-- 示例操作指南
INSERT INTO t_instruction (title, category_id, content, publish_date) VALUES
('算力市场用户注册指南', 20, '<h3>第一步：访问平台</h3><p>打开浏览器，访问山东省一体化算力服务平台首页。</p><h3>第二步：点击注册</h3><p>点击页面右上角"注册"按钮，进入注册页面。</p><h3>第三步：填写信息</h3><p>按要求填写用户名、密码、手机号等必要信息。</p><h3>第四步：完成注册</h3><p>提交注册信息后，系统将自动创建账号。</p>', '2024-01-10'),
('算力产品购买流程说明', 21, '<h3>第一步：浏览产品</h3><p>进入"算力市场"页面，浏览可用算力产品。</p><h3>第二步：选择产品</h3><p>根据您的需求选择合适的算力产品，点击"立即购买"。</p><h3>第三步：确认订单</h3><p>核对产品规格和价格，确认订单信息。</p><h3>第四步：完成支付</h3><p>选择支付方式完成支付，系统将自动开通服务。</p>', '2024-01-15'),
('企业入驻操作指南', 20, '<h3>第一步：登录平台</h3><p>使用已注册账号登录平台。</p><h3>第二步：申请入驻</h3><p>进入"入驻企业信息"页面，点击"申请入驻"按钮。</p><h3>第三步：填写企业信息</h3><p>按要求填写企业基本信息、联系人信息，上传营业执照等资质文件。</p><h3>第四步：等待审核</h3><p>提交申请后，平台将在3-5个工作日内完成审核。</p>', '2024-02-01');

--changeset sdcp:002-09
-- 示例互动交流
INSERT INTO t_interact_thread (title, content, author_id, author_name, reply_content, reply_by, reply_time) VALUES
('请问如何购买GPU算力资源？', '我们公司需要进行AI模型训练，请问如何在平台上购买GPU算力资源？需要什么条件？', 2, 'testuser', '您好！您可以在"算力市场"页面浏览和购买GPU算力产品。购买前需要先完成账号注册和实名认证。具体操作步骤请参考"操作指南"中的购买流程说明。', '管理员', '2024-03-01 10:30:00'),
('平台支持哪些GPU型号？', '想了解一下平台目前提供哪些GPU型号的算力资源？', 2, 'testuser', '目前平台提供NVIDIA A100、H100、V100及华为昇腾910、寒武纪MLU370等多种GPU算力资源，可在算力市场页面查看详细规格和价格。', '管理员', '2024-03-05 14:20:00'),
('企业入驻需要哪些资质？', '我们是一家算力服务提供商，想入驻平台，请问需要准备哪些资质材料？', 2, 'testuser', NULL, NULL, NULL);

--changeset sdcp:002-10
-- 示例优秀案例
INSERT INTO t_example_case (title, industry_tag, enterprise_name, content, outcomes, publish_date) VALUES
('某制造企业基于算力平台的工业仿真应用', '智能制造', '山东XX精密制造有限公司', '<p>山东XX精密制造有限公司利用平台提供的高性能算力资源，构建了数字孪生工业仿真系统，实现了产品设计到生产全流程的虚拟验证。</p><h3>项目背景</h3><p>传统的产品验证需要大量物理样机测试，周期长、成本高。通过算力平台，企业可以利用GPU加速仿真计算，大幅缩短产品开发周期。</p><h3>实施方案</h3><p>基于平台提供的NVIDIA A100 GPU集群，部署CAE仿真软件，对产品进行结构分析、流体仿真和热力学模拟。</p>', '产品开发周期缩短40%，样机制作成本降低60%，产品质量一次合格率提升至98%。', '2024-02-01'),
('某医疗机构AI辅助诊断系统建设', '医疗健康', '山东省XX医院', '<p>山东省XX医院依托算力平台的GPU资源，成功部署了AI辅助诊断系统，提升了影像诊断的效率和准确性。</p><h3>应用场景</h3><p>利用深度学习技术对CT、MRI等医学影像进行智能分析，辅助医生进行疾病早期筛查和诊断。</p>', '影像诊断效率提升300%，早期肺结节检出率提升25%，误诊率降低15%。', '2024-03-15');

--changeset sdcp:002-11
-- 示例算力产品
INSERT INTO t_product (product_name, shop_name, category_id, region_id, price, price_unit, billing_type, gpu_model, gpu_count, cpu_spec, memory_size, storage_size, bandwidth, inventory, sales_count, description) VALUES
('NVIDIA A100 GPU算力实例', '山东算力科技有限公司', 5, 10, 15.80, '元/时', 'hourly', 'NVIDIA A100 80GB', 1, 'Intel Xeon 8358P 32核', '256GB DDR4', '1TB NVMe SSD', '10Gbps', 50, 128, '高性能GPU算力实例，搭载NVIDIA A100 80GB GPU，适用于大模型训练、AI推理、科学计算等场景。'),
('NVIDIA H100 GPU算力实例', '青岛智算中心', 5, 11, 25.00, '元/时', 'hourly', 'NVIDIA H100 80GB', 1, 'Intel Xeon 8480+ 56核', '512GB DDR5', '2TB NVMe SSD', '25Gbps', 20, 56, '最新一代GPU算力实例，搭载NVIDIA H100 GPU，Transformer Engine加速，适用于大语言模型训练。'),
('华为昇腾910算力实例', '济南超算中心', 6, 10, 12.50, '元/时', 'hourly', '华为昇腾910B', 1, '鲲鹏920 48核', '256GB DDR4', '1TB NVMe SSD', '10Gbps', 100, 210, '国产高性能AI算力实例，搭载华为昇腾910B处理器，完全兼容PyTorch/TensorFlow框架。'),
('寒武纪MLU370算力实例', '烟台云计算中心', 7, 12, 8.00, '元/时', 'hourly', '寒武纪MLU370-X8', 1, 'Intel Xeon 6338 32核', '128GB DDR4', '500GB NVMe SSD', '10Gbps', 80, 95, '国产GPU算力实例，搭载寒武纪MLU370处理器，性价比优越，适用于AI推理和中等规模训练任务。'),
('通用CPU计算实例-标准型', '潍坊数据中心', 8, 13, 2.50, '元/时', 'hourly', NULL, 0, 'Intel Xeon 8358P 32核', '128GB DDR4', '500GB SSD', '5Gbps', 200, 350, '通用CPU计算实例，适用于Web服务、数据处理、中间件部署等通用计算场景。'),
('高性能CPU计算实例', '济南超算中心', 9, 10, 5.00, '元/时', 'hourly', NULL, 0, 'Intel Xeon 8480+ 56核', '512GB DDR5', '2TB NVMe SSD', '25Gbps', 30, 78, '高性能CPU计算实例，适用于科学计算、数值模拟、基因测序等高性能计算场景。'),
('NVIDIA A100 月租实例', '山东算力科技有限公司', 5, 10, 8800.00, '元/月', 'monthly', 'NVIDIA A100 80GB', 4, 'AMD EPYC 7763 64核', '1TB DDR4', '4TB NVMe SSD', '25Gbps', 10, 15, '月租型GPU算力实例，4卡A100配置，适用于持续性大规模训练任务。'),
('智算服务-大模型训练平台', '青岛智算中心', 3, 11, 50000.00, '元/月', 'monthly', 'NVIDIA H100 80GB', 8, 'Intel Xeon 8480+ 112核', '2TB DDR5', '16TB NVMe SSD', '100Gbps', 5, 8, '企业级大模型训练平台，8卡H100集群，含分布式训练框架和模型管理工具。');

--changeset sdcp:002-12
-- 示例产品规格
INSERT INTO t_product_spec (product_id, spec_name, spec_value, sort_order) VALUES
(1, 'GPU型号', 'NVIDIA A100 80GB HBM2e', 1),
(1, 'GPU数量', '1', 2),
(1, 'GPU显存', '80GB HBM2e', 3),
(1, 'CPU', 'Intel Xeon 8358P 32核', 4),
(1, '内存', '256GB DDR4 ECC', 5),
(1, '存储', '1TB NVMe SSD', 6),
(1, '网络带宽', '10Gbps', 7),
(1, '操作系统', 'Ubuntu 20.04 / CentOS 7.9', 8),
(1, 'CUDA版本', '11.8 / 12.0', 9),
(1, '框架支持', 'PyTorch / TensorFlow / PaddlePaddle', 10);

--changeset sdcp:002-13
-- 关于我们内容
INSERT INTO t_about_content (content) VALUES
('<h2>关于山东省一体化算力服务平台</h2><p>山东省一体化算力服务平台是由山东省工业和信息化厅指导建设的省级算力资源公共服务平台，旨在整合全省算力基础设施资源，构建统一的算力服务体系。</p><h3>平台定位</h3><p>平台作为全省算力资源的"总入口"，汇聚省内各类算力资源提供商，为企业、科研机构和政府部门提供便捷、高效、安全的算力服务。</p><h3>主要功能</h3><ul><li>算力资源展示与交易</li><li>算力供需智能匹配</li><li>全域算力监测</li><li>算力应用案例推广</li></ul><h3>联系我们</h3><p>地址：山东省济南市历下区XX路XX号</p><p>电话：0531-88888888</p><p>邮箱：service@sdsuanli.com</p>');

--changeset sdcp:002-14
-- 示例合作伙伴(首页Logo)
INSERT INTO t_partner_logo (partner_name, logo_file_id, website, sort_order) VALUES
('NVIDIA', 0, 'https://www.nvidia.com', 1),
('华为昇腾', 0, 'https://www.hiascend.com', 2),
('寒武纪', 0, 'https://www.cambricon.com', 3),
('浪潮信息', 0, 'https://www.inspur.com', 4),
('中国联通', 0, 'https://www.chinaunicom.com', 5),
('中国移动', 0, 'https://www.chinamobile.com', 6),
('阿里云', 0, 'https://www.aliyun.com', 7),
('百度智能云', 0, 'https://cloud.baidu.com', 8);

--changeset sdcp:002-15
-- 办事窗口示例数据
INSERT INTO t_service_item (id, title, category_id) VALUES
(1, '算力资源提供商入驻申请', 50),
(2, 'GPU算力资源申请', 51),
(3, '技术支持工单提交', 52);

INSERT INTO t_service_step (service_item_id, step_no, title, description, sort_order) VALUES
(1, 1, '在线注册', '访问平台首页，完成用户注册和登录', 1),
(1, 2, '填写入驻申请', '进入"入驻企业信息"页面，填写企业基本信息', 2),
(1, 3, '上传资质文件', '上传营业执照、资质证书等相关文件', 3),
(1, 4, '提交审核', '确认信息无误后提交审核', 4),
(1, 5, '等待审核', '平台将在3-5个工作日内完成审核', 5),
(2, 1, '登录平台', '使用已注册账号登录算力服务平台', 1),
(2, 2, '浏览算力市场', '在算力市场页面浏览可用的GPU算力产品', 2),
(2, 3, '选择产品', '根据需求选择合适的GPU算力产品', 3),
(2, 4, '确认订单', '核对产品规格和价格信息', 4),
(2, 5, '完成购买', '选择支付方式完成购买', 5);

INSERT INTO t_service_required_doc (service_item_id, doc_name, sort_order) VALUES
(1, '营业执照（副本）扫描件', 1),
(1, '法人身份证正反面扫描件', 2),
(1, '算力资源证明材料', 3),
(1, '入驻承诺书（盖章版）', 4),
(2, '用户实名认证信息', 1),
(2, '算力需求说明（可选）', 2);

SELECT setval('t_service_item_id_seq', 100);
