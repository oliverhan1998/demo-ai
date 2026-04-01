# 山东省一体化算力服务平台 — Phase 1 分析文档

> **版本**: 2.0 | **日期**: 2026-03-29 | **阶段**: Phase 1 — 全栈分析（前端 + 后端 + 管理后台 + 数据库）

---

## Context

基于 `prompt/ref/` 目录下通过 Chrome SingleFile 插件保存的20个参考HTML页面，对"山东省一体化算力服务平台"网站进行全面分析，输出复刻方案。本文档覆盖：
- **前端门户**: 页面结构拆分、组件层级关系、组件职责、核心功能、数据结构、样式规范
- **后端架构**: Spring Boot 包结构、REST API 接口设计、通用设计模式
- **后台管理界面**: 管理端路由、组件树、功能清单
- **数据库**: PostgreSQL 全部建表 DDL

---

## 1. 路由结构总览

基于参考页面中提取的实际URL：

| 路由路径 | 页面名称 | 组件文件 |
|---------|---------|---------|
| `/portal/index` | 首页 | `HomePage.vue` |
| `/portal/power-market` | 算力市场（列表） | `PowerMarketList.vue` |
| `/portal/powerMarket/computingPowerDetail/:id` | 算力产品详情 | `ComputingPowerDetail.vue` |
| `/portal/powerMarket/myCollection/:type` | 我的收藏 | `MyCollection.vue` |
| `/portal/instructions` | 操作指南 | `InstructionsPage.vue` |
| `/portal/about-us` | 关于我们 | `AboutUsPage.vue` |
| `/portal/interact` | 互动交流 | `InteractPage.vue` |
| `/portal/home/exampleDetail/:id` | 优秀案例详情 | `ExampleDetailPage.vue` |
| `/portal/industry-info` | 行业资讯 | `IndustryInfoPage.vue` |
| `/portal/policy-service` | 政策服务（列表） | `PolicyServiceList.vue` |
| `/portal/policyServiceInfo/view/:id` | 政策服务（详情） | `PolicyServiceDetail.vue` |
| `/portal/home/ecoPartnerInfo` | 入驻企业信息 | `EcoPartnerInfoPage.vue` |
| `/portal/ServiceWindow` | 办事窗口 | `ServiceWindowPage.vue` |

---

## 2. 全局/共享组件

### 2.1 布局组件

| 组件名 | 文件路径 | 描述 |
|--------|---------|------|
| `PortalLayout` | `layouts/PortalLayout.vue` | 全站主布局框架（Header + 内容区 + Footer） |
| `AppHeader` | `components/global/AppHeader.vue` | 顶部导航栏（Logo + 主导航 + 用户区） |
| `AppFooter` | `components/global/AppFooter.vue` | 底部页脚（版权、备案、联系信息） |
| `AppBreadcrumb` | `components/global/AppBreadcrumb.vue` | 面包屑导航（二级页面通用） |
| `ContentLayout` | `layouts/ContentLayout.vue` | 二级页面通用双栏布局（主内容区 + 侧边栏） |

### 2.2 通用业务组件

| 组件名 | 文件路径 | 描述 |
|--------|---------|------|
| `SearchBar` | `components/common/SearchBar.vue` | 通用搜索输入框 |
| `PaginationBar` | `components/common/PaginationBar.vue` | 通用分页（封装 el-pagination） |
| `ArticleListItem` | `components/common/ArticleListItem.vue` | 通用文章列表项（标题 + 日期 + 摘要） |
| `AttachmentList` | `components/common/AttachmentList.vue` | 附件列表（文件名 + 大小 + 下载按钮） |
| `CategorySidebar` | `components/common/CategorySidebar.vue` | 侧边栏分类导航 |
| `DetailPageHeader` | `components/common/DetailPageHeader.vue` | 详情页通用标题区 |
| `RichContentRenderer` | `components/common/RichContentRenderer.vue` | 富文本内容渲染器 |
| `EmptyState` | `components/common/EmptyState.vue` | 空状态占位 |
| `SvgIcon` | `components/common/SvgIcon.vue` | SVG图标封装 |

---

## 3. 页面级组件

### 3.1 首页 (`HomePage`)

| 组件名 | 描述 |
|--------|------|
| `HeroBanner` | 顶部大横幅（标题 + CTA按钮 + 背景图） |
| `FeatureHighlights` | 四大亮点网格区域 |
| `FeatureHighlightCard` | 单个亮点卡片（图标 + h3标题 + h6描述） |
| `StatisticsPanel` | 算力统计数据面板 |
| `StatisticsCounter` | 单个统计计数器（数字 + 单位 + 标签） |
| `NewsSection` | 新闻/公告区域 |
| `NewsCard` | 单条新闻卡片 |
| `PartnerLogos` | 合作伙伴Logo展示区 |

### 3.2 算力市场 — 列表页 (`PowerMarketList`)

| 组件名 | 描述 |
|--------|------|
| `MarketSearchHeader` | 市场顶部搜索区域 |
| `MarketFilterSidebar` | 左侧筛选面板（vue-treeselect 分类/区域选择器） |
| `MarketSortBar` | 排序栏（综合排序/销量/最新/价格） |
| `ProductCardGrid` | 产品卡片网格容器 |
| `ProductCard` | 单个产品卡片（名称、供应商、规格、价格、操作） |

### 3.3 算力市场 — 产品详情页 (`ComputingPowerDetail`)

| 组件名 | 描述 |
|--------|------|
| `ProductInfoHeader` | 产品信息头部（名称、供应商名） |
| `ProductSpecTable` | 产品规格参数表 |
| `ProductPricing` | 价格与计费方式 |
| `ProductActions` | 操作按钮组（收藏、预约、购买） |
| `ProviderInfo` | 供应商信息区域 |

### 3.4 算力市场 — 我的收藏 (`MyCollection`)

| 组件名 | 描述 |
|--------|------|
| `CollectionProductList` | 已收藏产品列表（复用 ProductCard） |

### 3.5 操作指南 (`InstructionsPage`)

| 组件名 | 描述 |
|--------|------|
| `InstructionsList` | 指南列表 |
| `InstructionItem` | 单个指南条目 |
| `InstructionDetail` | 指南详情内容（步骤 + 附件） |

### 3.6 关于我们 (`AboutUsPage`)

| 组件名 | 描述 |
|--------|------|
| `AboutContent` | 机构介绍、使命、联系方式等静态内容 |

### 3.7 互动交流 (`InteractPage`)

| 组件名 | 描述 |
|--------|------|
| `InteractThreadList` | 问答/留言列表 |
| `InteractThreadItem` | 单条问答帖（提问 + 回复） |
| `InteractSubmitForm` | 留言提交表单 |

### 3.8 优秀案例 (`ExampleDetailPage`)

| 组件名 | 描述 |
|--------|------|
| `ExampleContent` | 案例详情正文区域 |
| `ExampleMeta` | 案例元信息（行业标签、企业名称） |

### 3.9 行业资讯 (`IndustryInfoPage`)

| 组件名 | 描述 |
|--------|------|
| `InfoCategoryTabs` | 资讯分类Tab切换 |
| `InfoArticleList` | 文章列表 |
| `InfoArticleItem` | 单条资讯条目 |

### 3.10 政策服务 — 列表页 (`PolicyServiceList`)

| 组件名 | 描述 |
|--------|------|
| `PolicySearchFilter` | 政策搜索和筛选区 |
| `PolicyDocList` | 政策文档列表 |
| `PolicyDocItem` | 单条政策文档项（标题、文号、发布机构、日期） |

### 3.11 政策服务 — 详情页 (`PolicyServiceDetail`)

| 组件名 | 描述 |
|--------|------|
| `PolicyDocContent` | 政策正文内容区 |
| `PolicyDocMeta` | 政策元信息（文号、发布机构、日期） |
| `PolicyAttachments` | 政策附件下载区（复用 AttachmentList） |

### 3.12 入驻企业信息 (`EcoPartnerInfoPage`)

| 组件名 | 描述 |
|--------|------|
| `PartnerProfile` | 企业概况（Logo、名称、信用代码、行业） |
| `PartnerDescription` | 企业简介富文本 |
| `PartnerContactInfo` | 联系信息 |
| `PartnerCertificates` | 企业资质文件区 |

### 3.13 办事窗口 (`ServiceWindowPage`)

| 组件名 | 描述 |
|--------|------|
| `ServiceCatalog` | 服务事项目录列表 |
| `ServiceCatalogItem` | 单个服务事项卡片 |
| `ServiceProcessSteps` | 办事流程步骤展示 |
| `ServiceRequiredDocs` | 所需材料清单 |
| `ServiceFormDownload` | 表单/文件下载区 |

---

## 4. 完整组件层级树

```
App
├── PortalLayout
│   ├── AppHeader
│   │   ├── SvgIcon (Logo)
│   │   ├── MainNavigation (el-menu)
│   │   └── UserArea (登录/个人中心)
│   │
│   ├── <router-view> ─── 页面内容区
│   │   │
│   │   ├── 【首页】 HomePage
│   │   │   ├── HeroBanner
│   │   │   ├── FeatureHighlights
│   │   │   │   └── FeatureHighlightCard ×4
│   │   │   ├── StatisticsPanel
│   │   │   │   └── StatisticsCounter ×N
│   │   │   ├── NewsSection
│   │   │   │   └── NewsCard ×N
│   │   │   └── PartnerLogos
│   │   │
│   │   ├── 【算力市场-列表】 PowerMarketList
│   │   │   ├── AppBreadcrumb
│   │   │   ├── MarketSearchHeader → SearchBar
│   │   │   ├── el-row
│   │   │   │   ├── el-col (aside) → MarketFilterSidebar (vue-treeselect)
│   │   │   │   └── el-col (main)
│   │   │   │       ├── MarketSortBar
│   │   │   │       ├── ProductCardGrid → ProductCard ×N
│   │   │   │       └── PaginationBar
│   │   │   └── EmptyState
│   │   │
│   │   ├── 【算力市场-详情】 ComputingPowerDetail
│   │   │   ├── AppBreadcrumb
│   │   │   ├── ProductInfoHeader
│   │   │   ├── ProductSpecTable
│   │   │   ├── ProductPricing
│   │   │   ├── ProductActions
│   │   │   └── ProviderInfo
│   │   │
│   │   ├── 【算力市场-收藏】 MyCollection
│   │   │   ├── AppBreadcrumb
│   │   │   ├── CollectionProductList → ProductCard ×N
│   │   │   └── PaginationBar
│   │   │
│   │   ├── 【操作指南】 InstructionsPage
│   │   │   ├── AppBreadcrumb
│   │   │   └── ContentLayout
│   │   │       ├── main: InstructionsList → InstructionItem ×N / InstructionDetail
│   │   │       └── sidebar: CategorySidebar
│   │   │
│   │   ├── 【关于我们】 AboutUsPage
│   │   │   ├── AppBreadcrumb
│   │   │   └── AboutContent
│   │   │
│   │   ├── 【互动交流】 InteractPage
│   │   │   ├── AppBreadcrumb
│   │   │   └── ContentLayout
│   │   │       ├── main: InteractSubmitForm + InteractThreadList → InteractThreadItem ×N
│   │   │       └── sidebar: CategorySidebar
│   │   │
│   │   ├── 【优秀案例-详情】 ExampleDetailPage
│   │   │   ├── AppBreadcrumb
│   │   │   ├── DetailPageHeader
│   │   │   ├── ExampleMeta
│   │   │   └── ExampleContent → RichContentRenderer
│   │   │
│   │   ├── 【行业资讯】 IndustryInfoPage
│   │   │   ├── AppBreadcrumb
│   │   │   └── ContentLayout
│   │   │       ├── main: InfoCategoryTabs + InfoArticleList → InfoArticleItem ×N
│   │   │       └── sidebar: CategorySidebar
│   │   │
│   │   ├── 【政策服务-列表】 PolicyServiceList
│   │   │   ├── AppBreadcrumb
│   │   │   └── ContentLayout
│   │   │       ├── main: PolicySearchFilter + PolicyDocList → PolicyDocItem ×N
│   │   │       └── sidebar: CategorySidebar
│   │   │
│   │   ├── 【政策服务-详情】 PolicyServiceDetail
│   │   │   ├── AppBreadcrumb
│   │   │   ├── PolicyDocMeta
│   │   │   ├── PolicyDocContent → RichContentRenderer
│   │   │   └── PolicyAttachments → AttachmentList
│   │   │
│   │   ├── 【入驻企业信息】 EcoPartnerInfoPage
│   │   │   ├── AppBreadcrumb
│   │   │   ├── PartnerProfile
│   │   │   ├── PartnerDescription → RichContentRenderer
│   │   │   ├── PartnerContactInfo
│   │   │   └── PartnerCertificates → AttachmentList
│   │   │
│   │   └── 【办事窗口】 ServiceWindowPage
│   │       ├── AppBreadcrumb
│   │       └── ContentLayout
│   │           ├── main: ServiceCatalog → ServiceCatalogItem ×N
│   │           └── sidebar: CategorySidebar
│   │
│   └── AppFooter
```

---

## 5. 各组件职责说明

### 5.1 全局布局组件

| 组件 | 职责 |
|------|------|
| **PortalLayout** | 全站最外层布局框架，垂直排列 AppHeader → router-view → AppFooter |
| **AppHeader** | 左Logo + 中导航(el-menu水平) + 右用户区。导航项：首页、算力市场、操作指南、优秀案例、行业资讯、政策服务、互动交流、关于我们、入驻企业信息、办事窗口 |
| **AppFooter** | 版权声明、ICP备案号、联系方式、友情链接 |
| **AppBreadcrumb** | 面包屑导航 "首页 > 当前栏目 > 当前页面"，基于路由自动生成 |
| **ContentLayout** | 二级页面双栏模板：el-row > el-col(18)主内容 + el-col(6)侧边栏 |

### 5.2 通用业务组件

| 组件 | 职责 | Props/Emits |
|------|------|------------|
| **SearchBar** | 搜索输入框 | `placeholder`, `modelValue` → `search(keyword)` |
| **PaginationBar** | 封装 el-pagination | `total`, `currentPage`, `pageSize` → `page-change`, `size-change` |
| **ArticleListItem** | 文章列表行 | `title`, `date`, `summary`, `href` |
| **AttachmentList** | 附件下载列表 | `attachments: Attachment[]` |
| **CategorySidebar** | 侧边栏分类导航 | `categories`, `selectedId` → `select(id)` |
| **DetailPageHeader** | 详情页头部 | `title`, `publishDate`, `source`, `author` |
| **RichContentRenderer** | 富文本HTML渲染 | `htmlContent: string` (v-html + XSS防护) |
| **EmptyState** | 无数据占位 | `message` (默认"暂无数据") |
| **SvgIcon** | SVG图标引用 | `name`, `size`, `color` |

### 5.3 首页组件职责

| 组件 | 职责 |
|------|------|
| **HeroBanner** | 全宽蓝色渐变背景 + 主标题 + CTA按钮("进入算力市场") |
| **FeatureHighlights** | el-row > el-col(6)×4 排列四个亮点卡片 |
| **FeatureHighlightCard** | 图标 + h3标题 + h6描述。**固定4项**：①汇聚多品牌算力资源 ②全域算力监测 ③全链路算力服务 ④全场景灵活适配 |
| **StatisticsPanel** | 横向排列多个 StatisticsCounter，数据从后端API获取 |
| **StatisticsCounter** | 数字递增动画 + 单位 + 标签，如"XX PFLOPS 算力总量" |
| **NewsSection** | 最新N条新闻列表，每项为 NewsCard |
| **NewsCard** | 标题 + 日期 + 摘要，点击跳转详情 |
| **PartnerLogos** | 横向排列合作伙伴Logo（Nvidia、寒武纪、昇腾等） |

### 5.4 算力市场组件职责

| 组件 | 职责 |
|------|------|
| **MarketFilterSidebar** | vue-treeselect 实现分类树/地区树筛选，emit `filter-change` |
| **MarketSortBar** | 排序按钮："综合排序"、"销量"、"最新"、"价格"（可升降序） |
| **ProductCard** | 显示：产品名、供应商(shopName)、规格(GPU/CPU/内存/存储/带宽)、价格(¥/时|天|月)、库存。操作：收藏、立即预约、立即购买 |
| **ProductSpecTable** | 详情页规格参数表格（GPU型号/数量、CPU、内存、存储、带宽） |
| **ProductPricing** | 价格数字 + 计费方式(按时/按天/按月) |
| **ProductActions** | 三个按钮：收藏、立即预约、立即购买 |

### 5.5 二级页面组件职责（简述）

| 页面 | 核心组件 | 职责要点 |
|------|---------|---------|
| 操作指南 | InstructionsList/Detail | 指南列表+详情，支持附件下载 |
| 关于我们 | AboutContent | 静态机构介绍内容 |
| 互动交流 | InteractSubmitForm/ThreadList | 留言表单提交 + 问答列表展示 |
| 优秀案例 | ExampleContent/Meta | 案例富文本正文 + 行业/企业元信息 |
| 行业资讯 | InfoCategoryTabs/ArticleList | 分类Tab + 文章列表 |
| 政策服务 | PolicyDocList/Detail | 政策文档列表 + 详情(含文号/机构) + 附件下载 |
| 入驻企业 | PartnerProfile/Description/Contact/Certificates | 企业Logo/名称/信用代码 + 简介 + 联系 + 资质文件 |
| 办事窗口 | ServiceCatalog/ProcessSteps/RequiredDocs | 服务目录 + 流程步骤 + 材料清单 + 表单下载 |

---

## 6. 页面核心功能清单

### 首页
- H-01: Hero横幅展示 + CTA跳转算力市场
- H-02: 四大平台亮点展示
- H-03: 算力统计数据动态展示（PFLOPS、GPU卡数等）
- H-04: 最新新闻/公告动态加载
- H-05: 合作伙伴Logo展示
- H-06: 顶部导航跳转各频道
- H-07: 用户登录入口

### 算力市场 — 列表
- M-01: 关键词搜索 | M-02: 分类筛选(树形) | M-03: 区域筛选(树形)
- M-04: 排序切换(综合/销量/最新/价格)
- M-05: 分页浏览
- M-06: 查看产品详情 | M-07: 收藏 | M-08: 预约 | M-09: 购买

### 算力市场 — 详情
- D-01: 完整规格参数展示 | D-02: 价格计费展示
- D-03: 收藏 | D-04: 预约 | D-05: 购买 | D-06: 供应商信息

### 算力市场 — 收藏
- C-01: 收藏列表分页 | C-02: 取消收藏 | C-03: 跳转详情

### 二级页面通用功能
- 列表分页、分类筛选、搜索、附件下载、富文本详情展示

### 互动交流特有
- I-01: 问答列表 | I-02: 留言提交 | I-03: 查看管理员回复

---

## 7. 数据结构定义（TypeScript Interfaces）

### 7.1 通用类型

```typescript
interface PaginationParams { page: number; pageSize: number; }
interface PaginatedResponse<T> { records: T[]; total: number; page: number; pageSize: number; }
interface ApiResponse<T> { code: number; message: string; data: T; }

interface Attachment {
  fileId: string; fileName: string; size: number; fileType: string;
  uploadDate: string; pathUrl: string; dataStatus: string;
}

interface CategoryNode { id: string | number; label: string; children?: CategoryNode[]; }
```

### 7.2 用户

```typescript
interface UserInfo { userId: string; userName: string; avatar?: string; token: string; }
```

### 7.3 首页

```typescript
interface ComputingStatistics {
  totalPFLOPS: number; gpuCardCount: number; nodeCount: number; resourceProviderCount: number;
}
interface NewsItem { id: string; title: string; summary: string; publishDate: string; category?: string; link?: string; }
interface Partner { id: string; name: string; logoUrl: string; website?: string; }
```

### 7.4 算力市场

```typescript
interface MarketFilters {
  keyword?: string; categoryId?: string; regionId?: string;
  sortField: 'comprehensive' | 'sales' | 'newest' | 'price'; sortOrder: 'asc' | 'desc';
}

interface Product {
  productId: string; productName: string; shopName: string;
  price: number; priceUnit: string; billingType: string;
  gpuModel?: string; gpuCount?: number; cpuSpec?: string;
  memorySize?: string; storageSize?: string; bandwidth?: string;
  inventory: number; isFavorited: boolean;
}

interface ProductDetail extends Product {
  description?: string; specList: ProductSpec[]; provider: ProviderBrief;
}
interface ProductSpec { label: string; value: string; }
interface ProviderBrief { shopName: string; contactInfo?: string; }
```

### 7.5 操作指南

```typescript
interface Instruction {
  id: string; title: string; categoryId: string; categoryName: string;
  publishDate: string; content: string; attachments: Attachment[];
}
```

### 7.6 互动交流

```typescript
interface InteractThread {
  id: string; title: string; content: string; authorName: string;
  createTime: string; reply?: InteractReply;
}
interface InteractReply { content: string; replyTime: string; replyBy: string; }
interface InteractSubmitRequest { title: string; content: string; }
```

### 7.7 优秀案例

```typescript
interface ExampleCase {
  id: number; title: string; industryTag: string; enterpriseName?: string;
  coverImage?: string; content: string; publishDate: string; outcomes?: string;
}
```

### 7.8 行业资讯

```typescript
interface IndustryInfoArticle {
  id: string; title: string; category: string; publishDate: string;
  summary: string; content?: string; coverImage?: string;
}
```

### 7.9 政策服务

```typescript
interface PolicyDocument {
  id: number; title: string; docNo: string; issuedBy: string;
  publishDate: string; content: string; attachments: Attachment[]; categoryId?: string;
}
```

### 7.10 入驻企业

```typescript
interface EcoPartner {
  partnerId: string; unitName: string; uniformCode: string;
  partnerType: string; unitNature: string; industryType: string;
  contactName: string; contactPhone: string; email: string;
  officialWebsiteLink?: string; synopsis: string; // 富文本HTML
  starRating: string; auditStatus: string;
  fileId2?: string; // Logo文件ID
  fileList1?: Attachment[]; // 营业执照
  fileList5?: Attachment[]; // 承诺书
  coverFile: string; createTime: string;
}
```

### 7.11 办事窗口

```typescript
interface ServiceItem {
  id: string; title: string; categoryId?: string;
  processSteps: ProcessStep[]; requiredDocuments: string[];
  downloadableForms: Attachment[];
}
interface ProcessStep { stepNo: number; title: string; description: string; }
```

---

## 8. 样式规范

### 8.1 色彩体系

| 变量 | 色值 | 用途 |
|------|------|------|
| `--color-primary` | `#257CFF` | 主色：按钮、链接、导航激活态 |
| `--color-primary-dark` | `#2B68C0` | 深色主调：Header背景 |
| `--color-secondary` | `#4176B4` | 辅助蓝色 |
| `--color-bg-light` | `#D5E3EC` | 浅色背景：统计面板区块底色 |
| `--color-bg-page` | `#F5F7FA` | 页面默认背景 |
| `--color-text-primary` | `#303133` | 主文字色 |
| `--color-text-regular` | `#606266` | 常规文字色 |
| `--color-text-secondary` | `#909399` | 次要文字色 |
| `--color-price` | `#FF6600` | 价格高亮色（保守推测） |

### 8.2 布局规范

| 规则 | 值 |
|------|-----|
| 页面最大宽度 | 1200px 居中 |
| 栅格系统 | el-row/el-col (24列) |
| 双栏布局 | 主内容18列 : 侧边栏6列 |
| 市场布局 | 筛选6列 : 产品区18列 |
| 首页亮点 | el-col-6 ×4（四等分） |
| 卡片间距 | gutter=20px |
| 区块间距 | 40-60px |

### 8.3 关键组件样式

- **AppHeader**: 蓝色背景`#2B68C0`，高64-80px，白色Logo+导航文字，固定/粘性定位
- **HeroBanner**: 全宽蓝色渐变，高300-400px，白色大字标题
- **ProductCard**: 白色背景，圆角4-8px，轻阴影，hover阴影加深，价格醒目橙色大字
- **AppFooter**: 深色背景(#2B3A4E)，浅灰/白色文字

### 8.4 第三方UI依赖

| 库 | 用途 |
|----|------|
| Element Plus | UI组件库 |
| vue-treeselect (Vue3版) | 树形选择器（市场筛选） |
| Quill Editor v2 | 富文本（后台管理用，前端仅渲染） |

---

## 9. 组件统计

| 类别 | 数量 |
|------|------|
| 布局组件 | 5 |
| 通用组件 | 9 |
| 首页组件 | 9 |
| 算力市场组件 | 14 |
| 二级页面组件 | 36 |
| **总计** | **~73** |

---

## 10. 保守推测说明

以下内容属于合理推断，参考中未直接观察到完整证据：

1. **优秀案例列表页**: 仅捕获到详情页URL，推测存在列表页但未保存，暂不定义
2. **行业资讯详情页**: 仅捕获到列表页URL，推测存在详情页，暂不定义
3. **登录/注册流程**: Header中可见"登录"文字，但完整流程未捕获
4. **价格颜色**: 推测为橙色系（电商惯例），未从CSS精确提取
5. **统计数据字段**: 具体counter数量需参照实际截图确认
6. **文件下载**: 基于 EcoPartner 数据发现 `/api/minio/downloadFile?fileId=xxx` 模式，推测全站共用

---

## 附录：参考页面URL映射

| 文件名(简) | 对应URL | 页面类型 |
|------------|---------|---------|
| 首页-16:11:28 | `https://www.sdsuanli.com/` | 首页 |
| 首页-16:14:25 | `/portal/index` | 首页 |
| 算力市场-16:15:24 | `/portal/power-market` | 市场列表 |
| 算力市场-16:21:02 | `/portal/powerMarket/computingPowerDetail/6180000001` | 产品详情 |
| 算力市场-16:21:05 | `/portal/powerMarket/myCollection/1` | 我的收藏 |
| 操作指南-16:20:56 | `/portal/instructions` | 操作指南 |
| 关于我们-16:21:12 | `/portal/about-us` | 关于我们 |
| 互动交流-16:21:05 | `/portal/interact` | 互动交流 |
| 优秀案例-16:21:06 | `/portal/home/exampleDetail/10` | 案例详情 |
| 行业资讯-16:21:08 | `/portal/industry-info` | 行业资讯 |
| 政策服务-16:21:11 | `/portal/policyServiceInfo/view/24` | 政策详情 |
| 政策服务-16:21:16 | `/portal/policy-service` | 政策列表 |
| 入驻企业-16:21:16 | `/portal/home/ecoPartnerInfo?row={...}` | 企业详情 |
| 办事窗口-16:21:11 | `/portal/ServiceWindow` | 办事窗口 |

---

# Part B: 后端架构设计 (Spring Boot 2.x + Java 1.8)

---

## 11. 后端项目包结构

```
back/
├── pom.xml
└── src/main/
    ├── java/com/sdcp/
    │   ├── SdcpApplication.java                  # Spring Boot 启动类
    │   │
    │   ├── common/                                # ===== 公共模块 =====
    │   │   ├── result/
    │   │   │   ├── R.java                         # 统一响应包装 { code, message, data, timestamp }
    │   │   │   ├── ResultCode.java                # 响应码枚举
    │   │   │   └── PageResult.java                # 分页响应 { records, total, pageNum, pageSize, totalPages }
    │   │   ├── exception/
    │   │   │   ├── BizException.java              # 业务异常
    │   │   │   ├── UnauthorizedException.java     # 认证异常
    │   │   │   └── GlobalExceptionHandler.java    # @RestControllerAdvice 全局异常处理
    │   │   ├── constant/
    │   │   │   ├── AppConstant.java               # 全局常量
    │   │   │   └── DataStatus.java                # 数据状态枚举(0=正常/1=禁用/2=删除)
    │   │   ├── util/
    │   │   │   ├── JwtUtil.java                   # JWT 工具类
    │   │   │   ├── SecurityUtil.java              # 获取当前登录用户
    │   │   │   └── PageHelper.java                # 分页参数辅助
    │   │   └── base/
    │   │       ├── BaseEntity.java                # 实体基类(id, createTime, updateTime, dataStatus)
    │   │       └── BasePageQuery.java             # 分页查询基类(pageNum, pageSize, orderBy, orderDir)
    │   │
    │   ├── config/                                # ===== 配置 =====
    │   │   ├── CorsConfig.java                    # CORS 跨域
    │   │   ├── WebMvcConfig.java                  # 拦截器注册
    │   │   ├── MinioConfig.java                   # MinIO 连接
    │   │   ├── RedisConfig.java                   # Redis(可选)
    │   │   └── SwaggerConfig.java                 # Swagger/Knife4j 文档
    │   │
    │   ├── security/                              # ===== 安全/认证 =====
    │   │   ├── JwtAuthInterceptor.java            # JWT 拦截器
    │   │   ├── LoginUser.java                     # 登录用户上下文(ThreadLocal)
    │   │   ├── RequireLogin.java                  # @RequireLogin 注解
    │   │   └── RequireAdmin.java                  # @RequireAdmin 注解
    │   │
    │   └── module/                                # ===== 业务模块(按模块分包) =====
    │       ├── auth/          controller/ service/ dto/
    │       ├── user/          controller/ service/ repository/ entity/ dto/
    │       ├── product/       controller/ service/ repository/ entity/ dto/
    │       ├── category/      controller/ service/ repository/ entity/ dto/
    │       ├── favorite/      controller/ service/ repository/ entity/ dto/
    │       ├── news/          controller/ service/ repository/ entity/ dto/
    │       ├── policy/        controller/ service/ repository/ entity/ dto/
    │       ├── instruction/   controller/ service/ repository/ entity/ dto/
    │       ├── interact/      controller/ service/ repository/ entity/ dto/
    │       ├── example/       controller/ service/ repository/ entity/ dto/
    │       ├── partner/       controller/ service/ repository/ entity/ dto/
    │       ├── service_window/ controller/ service/ repository/ entity/ dto/
    │       ├── banner/        controller/ service/ repository/ entity/ dto/
    │       ├── statistics/    controller/ service/ dto/
    │       ├── file/          controller/ service/ repository/ entity/ dto/
    │       ├── about/         controller/ service/ repository/ entity/ dto/
    │       └── system/        controller/ service/ repository/ entity/ dto/
    │
    └── resources/
        ├── application.yml / application-dev.yml / application-prod.yml
        └── db/migration/
            └── V1__init_schema.sql
```

> **设计理念**: 按业务模块分包(module-first)，每个模块包含 controller/service/repository/entity/dto，便于后续拆分微服务。每个模块有门户端Controller和管理端AdminController。

---

## 12. 通用设计模式

### 12.1 统一响应 `R<T>`
```java
R.ok(data)              → { code: 200, message: "操作成功", data: {...}, timestamp: ... }
R.ok()                  → { code: 200, message: "操作成功", data: null }
R.fail(code, message)   → { code: 1001, message: "用户不存在", data: null }
```

### 12.2 响应码
| 码 | 含义 |
|----|------|
| 200 | 成功 |
| 400 | 参数错误 |
| 401 | 未认证 |
| 403 | 无权限 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |
| 1001-1010 | 业务错误（用户不存在、密码错误、产品不存在、库存不足、文件上传失败等） |

### 12.3 分页
```java
// 请求: BasePageQuery { pageNum=1, pageSize=10, orderBy="createTime", orderDir="DESC" }
// 响应: PageResult<T> { records: [...], total: 100, pageNum: 1, pageSize: 10, totalPages: 10 }
```

### 12.4 JWT 认证
| 项 | 设计 |
|----|------|
| 登录返回 | accessToken(2h) + refreshToken(7d) |
| Token位置 | `Authorization: Bearer <token>` |
| 拦截器 | `JwtAuthInterceptor` 解析token → `LoginUser` 存入ThreadLocal |
| 注解 | `@RequireLogin` 需登录; `@RequireAdmin` 需管理员 |
| 无需认证 | `/api/auth/login`, `/api/auth/register`, `/api/portal/**`(大部分GET), `/api/file/download/**` |

### 12.5 文件上传/下载 (MinIO)
| 方法 | 路径 | 认证 | 说明 |
|------|------|------|------|
| POST | `/api/file/upload` | Login | 上传 → 返回 `{ fileId, fileName, size, pathUrl }` |
| GET | `/api/file/download/{fileId}` | No | 下载/预览 |
| DELETE | `/api/file/{fileId}` | Admin | 删除文件 |

---

## 13. REST API 接口设计

**约定**: 门户端 `/api/portal/**`; 管理端 `/api/admin/**`; 公共 `/api/**`

### 13.1 认证模块 `/api/auth`

| # | Method | Path | Auth | Request | Response |
|---|--------|------|------|---------|----------|
| A1 | POST | `/api/auth/login` | No | `{ username, password }` | `{ token, refreshToken, userInfo }` |
| A2 | POST | `/api/auth/register` | No | `{ username, password, confirmPassword, phone? }` | `UserInfoDTO` |
| A3 | POST | `/api/auth/refresh` | No | `{ refreshToken }` | `{ token, refreshToken }` |
| A4 | POST | `/api/auth/logout` | Login | — | — |
| A5 | PUT | `/api/auth/password` | Login | `{ oldPassword, newPassword }` | — |
| A6 | GET | `/api/auth/current-user` | Login | — | `UserInfoDTO` |

### 13.2 门户 — 首页 `/api/portal/home`

| # | Method | Path | Auth | Params | Response |
|---|--------|------|------|--------|----------|
| H1 | GET | `/api/portal/home/banners` | No | — | `List<BannerDTO>` |
| H2 | GET | `/api/portal/home/statistics` | No | — | `List<StatisticsDTO>` |
| H3 | GET | `/api/portal/home/news` | No | `?limit=6` | `List<NewsListDTO>` |
| H4 | GET | `/api/portal/home/partners` | No | — | `List<PartnerLogoDTO>` |
| H5 | GET | `/api/portal/home/cases` | No | `?limit=4` | `List<ExampleCaseListDTO>` |

### 13.3 门户 — 算力市场 `/api/portal/product`

| # | Method | Path | Auth | Params | Response |
|---|--------|------|------|--------|----------|
| P1 | GET | `/api/portal/product/list` | No | `pageNum, pageSize, keyword?, categoryId?, regionId?, sortBy, sortDir` | `PageResult<ProductListDTO>` |
| P2 | GET | `/api/portal/product/{id}` | No | — | `ProductDetailDTO` |
| P3 | GET | `/api/portal/product/categories` | No | — | `List<CategoryTreeDTO>` |
| P4 | GET | `/api/portal/product/regions` | No | — | `List<CategoryTreeDTO>` |

### 13.4 门户 — 收藏 `/api/portal/favorite`

| # | Method | Path | Auth | Body/Params | Response |
|---|--------|------|------|-------------|----------|
| F1 | GET | `/api/portal/favorite/list` | Login | `pageNum, pageSize, type=product` | `PageResult<ProductListDTO>` |
| F2 | POST | `/api/portal/favorite` | Login | `{ targetId, targetType }` | — |
| F3 | DELETE | `/api/portal/favorite` | Login | `{ targetId, targetType }` | — |
| F4 | GET | `/api/portal/favorite/check` | Login | `?targetId=&targetType=` | `{ isFavorited }` |

### 13.5 门户 — 操作指南 `/api/portal/instruction`

| # | Method | Path | Auth | Params | Response |
|---|--------|------|------|--------|----------|
| I1 | GET | `/api/portal/instruction/list` | No | `pageNum, pageSize, categoryId?, keyword?` | `PageResult<InstructionListDTO>` |
| I2 | GET | `/api/portal/instruction/{id}` | No | — | `InstructionDetailDTO` |
| I3 | GET | `/api/portal/instruction/categories` | No | — | `List<CategoryTreeDTO>` |

### 13.6 门户 — 关于我们 `/api/portal/about`

| # | Method | Path | Auth | Response |
|---|--------|------|------|----------|
| AB1 | GET | `/api/portal/about` | No | `AboutContentDTO` |

### 13.7 门户 — 互动交流 `/api/portal/interact`

| # | Method | Path | Auth | Body/Params | Response |
|---|--------|------|------|-------------|----------|
| IT1 | GET | `/api/portal/interact/list` | No | `pageNum, pageSize, keyword?` | `PageResult<InteractListDTO>` |
| IT2 | POST | `/api/portal/interact` | Login | `{ title, content }` | `InteractListDTO` |
| IT3 | GET | `/api/portal/interact/{id}` | No | — | `InteractListDTO` |

### 13.8 门户 — 优秀案例 `/api/portal/case`

| # | Method | Path | Auth | Params | Response |
|---|--------|------|------|--------|----------|
| C1 | GET | `/api/portal/case/list` | No | `pageNum, pageSize, industryTag?, keyword?` | `PageResult<ExampleCaseListDTO>` |
| C2 | GET | `/api/portal/case/{id}` | No | — | `ExampleCaseDetailDTO` |

### 13.9 门户 — 行业资讯 `/api/portal/industry-info`

| # | Method | Path | Auth | Params | Response |
|---|--------|------|------|--------|----------|
| II1 | GET | `/api/portal/industry-info/list` | No | `pageNum, pageSize, category?, keyword?` | `PageResult<NewsListDTO>` |
| II2 | GET | `/api/portal/industry-info/{id}` | No | — | `NewsDetailDTO` |

### 13.10 门户 — 政策服务 `/api/portal/policy`

| # | Method | Path | Auth | Params | Response |
|---|--------|------|------|--------|----------|
| PL1 | GET | `/api/portal/policy/list` | No | `pageNum, pageSize, categoryId?, keyword?` | `PageResult<PolicyListDTO>` |
| PL2 | GET | `/api/portal/policy/{id}` | No | — | `PolicyDetailDTO` |
| PL3 | GET | `/api/portal/policy/categories` | No | — | `List<CategoryTreeDTO>` |

### 13.11 门户 — 入驻企业 `/api/portal/partner`

| # | Method | Path | Auth | Params/Body | Response |
|---|--------|------|------|-------------|----------|
| EP1 | GET | `/api/portal/partner/list` | No | `pageNum, pageSize, partnerType?, keyword?` | `PageResult<PartnerListDTO>` |
| EP2 | GET | `/api/portal/partner/{id}` | No | — | `PartnerDetailDTO` |
| EP3 | POST | `/api/portal/partner/apply` | Login | `PartnerApplyDTO` | — |

### 13.12 门户 — 办事窗口 `/api/portal/service-window`

| # | Method | Path | Auth | Params | Response |
|---|--------|------|------|--------|----------|
| SW1 | GET | `/api/portal/service-window/list` | No | `categoryId?` | `List<ServiceItemListDTO>` |
| SW2 | GET | `/api/portal/service-window/{id}` | No | — | `ServiceItemDetailDTO` |

### 13.13 管理端 — 仪表盘 `/api/admin/dashboard`

| # | Method | Path | Auth | Response |
|---|--------|------|------|----------|
| AD1 | GET | `/api/admin/dashboard/overview` | Admin | `{ userCount, productCount, pendingInteractCount, pendingPartnerCount }` |
| AD2 | GET | `/api/admin/dashboard/statistics` | Admin | `List<StatisticsDTO>` |
| AD3 | PUT | `/api/admin/dashboard/statistics` | Admin | `List<StatisticsDTO>` → — |

### 13.14 管理端 — 用户管理 `/api/admin/user`

| # | Method | Path | Auth | Params/Body | Response |
|---|--------|------|------|-------------|----------|
| AU1 | GET | `/api/admin/user/list` | Admin | `pageNum, pageSize, keyword?, status?` | `PageResult<UserInfoDTO>` |
| AU2 | PUT | `/api/admin/user/{id}/status` | Admin | `{ dataStatus }` | — |
| AU3 | PUT | `/api/admin/user/{id}/reset-password` | Admin | — | `{ tempPassword }` |

### 13.15 管理端 — 产品管理 `/api/admin/product`

| # | Method | Path | Auth | Body | Response |
|---|--------|------|------|------|----------|
| AP1 | GET | `/api/admin/product/list` | Admin | `pageNum, pageSize, keyword?, categoryId?, status?` | `PageResult<ProductListDTO>` |
| AP2 | GET | `/api/admin/product/{id}` | Admin | — | `ProductDetailDTO` |
| AP3 | POST | `/api/admin/product` | Admin | `ProductSaveDTO` | `ProductDetailDTO` |
| AP4 | PUT | `/api/admin/product/{id}` | Admin | `ProductSaveDTO` | `ProductDetailDTO` |
| AP5 | DELETE | `/api/admin/product/{id}` | Admin | — | — |
| AP6 | PUT | `/api/admin/product/{id}/status` | Admin | `{ dataStatus }` | — |

### 13.16 管理端 — 分类管理 `/api/admin/category`

| # | Method | Path | Auth | Params/Body | Response |
|---|--------|------|------|-------------|----------|
| AC1 | GET | `/api/admin/category/tree` | Admin | `?type=product\|region\|instruction\|policy\|news\|service` | `List<CategoryTreeDTO>` |
| AC2 | POST | `/api/admin/category` | Admin | `{ parentId, categoryType, categoryName, sortOrder }` | `CategoryTreeDTO` |
| AC3 | PUT | `/api/admin/category/{id}` | Admin | `CategorySaveDTO` | `CategoryTreeDTO` |
| AC4 | DELETE | `/api/admin/category/{id}` | Admin | — | — |

### 13.17 管理端 — 新闻管理 `/api/admin/news`

| # | Method | Path | Auth | Body | Response |
|---|--------|------|------|------|----------|
| AN1 | GET | `/api/admin/news/list` | Admin | `pageNum, pageSize, keyword?, category?, status?` | `PageResult<NewsListDTO>` |
| AN2 | POST | `/api/admin/news` | Admin | `NewsSaveDTO` | `NewsDetailDTO` |
| AN3 | PUT | `/api/admin/news/{id}` | Admin | `NewsSaveDTO` | `NewsDetailDTO` |
| AN4 | DELETE | `/api/admin/news/{id}` | Admin | — | — |
| AN5 | PUT | `/api/admin/news/{id}/publish` | Admin | `{ published }` | — |

> 新闻和行业资讯共用 `t_news_article` 表，通过 `category` 字段区分 `'news'` / `'industry'`

### 13.18 管理端 — 政策管理 `/api/admin/policy`

| # | Method | Path | Auth | Body | Response |
|---|--------|------|------|------|----------|
| APO1 | GET | `/api/admin/policy/list` | Admin | `pageNum, pageSize, keyword?, categoryId?` | `PageResult<PolicyListDTO>` |
| APO2 | POST | `/api/admin/policy` | Admin | `PolicySaveDTO { title, docNo, issuedBy, categoryId, content, publishDate, attachmentFileIds[] }` | `PolicyDetailDTO` |
| APO3 | PUT | `/api/admin/policy/{id}` | Admin | `PolicySaveDTO` | `PolicyDetailDTO` |
| APO4 | DELETE | `/api/admin/policy/{id}` | Admin | — | — |

### 13.19 管理端 — 操作指南 `/api/admin/instruction`

| # | Method | Path | Auth | Body | Response |
|---|--------|------|------|------|----------|
| AI1 | GET | `/api/admin/instruction/list` | Admin | `pageNum, pageSize, keyword?, categoryId?` | `PageResult<InstructionListDTO>` |
| AI2 | POST | `/api/admin/instruction` | Admin | `InstructionSaveDTO { title, categoryId, content, publishDate, attachmentFileIds[] }` | `InstructionDetailDTO` |
| AI3 | PUT | `/api/admin/instruction/{id}` | Admin | `InstructionSaveDTO` | `InstructionDetailDTO` |
| AI4 | DELETE | `/api/admin/instruction/{id}` | Admin | — | — |

### 13.20 管理端 — 互动交流 `/api/admin/interact`

| # | Method | Path | Auth | Body | Response |
|---|--------|------|------|------|----------|
| AIT1 | GET | `/api/admin/interact/list` | Admin | `pageNum, pageSize, keyword?, hasReply?` | `PageResult<InteractListDTO>` |
| AIT2 | POST | `/api/admin/interact/{id}/reply` | Admin | `{ replyContent }` | `InteractListDTO` |
| AIT3 | DELETE | `/api/admin/interact/{id}` | Admin | — | — |

### 13.21 管理端 — 优秀案例 `/api/admin/case`

| # | Method | Path | Auth | Body | Response |
|---|--------|------|------|------|----------|
| ACE1 | GET | `/api/admin/case/list` | Admin | `pageNum, pageSize, keyword?, industryTag?` | `PageResult<ExampleCaseListDTO>` |
| ACE2 | POST | `/api/admin/case` | Admin | `ExampleCaseSaveDTO` | `ExampleCaseDetailDTO` |
| ACE3 | PUT | `/api/admin/case/{id}` | Admin | `ExampleCaseSaveDTO` | `ExampleCaseDetailDTO` |
| ACE4 | DELETE | `/api/admin/case/{id}` | Admin | — | — |

### 13.22 管理端 — 合作伙伴 `/api/admin/partner`

| # | Method | Path | Auth | Body | Response |
|---|--------|------|------|------|----------|
| APT1 | GET | `/api/admin/partner/list` | Admin | `pageNum, pageSize, keyword?, auditStatus?, partnerType?` | `PageResult<PartnerListDTO>` |
| APT2 | GET | `/api/admin/partner/{id}` | Admin | — | `PartnerDetailDTO` |
| APT3 | PUT | `/api/admin/partner/{id}/audit` | Admin | `{ auditStatus, auditRemark }` | — |
| APT4 | PUT | `/api/admin/partner/{id}` | Admin | `PartnerApplyDTO` | — |
| APT5 | DELETE | `/api/admin/partner/{id}` | Admin | — | — |

### 13.23 管理端 — 轮播图 `/api/admin/banner`

| # | Method | Path | Auth | Body | Response |
|---|--------|------|------|------|----------|
| ABN1 | GET | `/api/admin/banner/list` | Admin | — | `List<BannerDTO>` |
| ABN2 | POST | `/api/admin/banner` | Admin | `{ title, imageFileId, linkUrl, sortOrder }` | `BannerDTO` |
| ABN3 | PUT | `/api/admin/banner/{id}` | Admin | `BannerSaveDTO` | `BannerDTO` |
| ABN4 | DELETE | `/api/admin/banner/{id}` | Admin | — | — |

### 13.24 管理端 — 办事窗口 `/api/admin/service-window`

| # | Method | Path | Auth | Body | Response |
|---|--------|------|------|------|----------|
| ASW1 | GET | `/api/admin/service-window/list` | Admin | `pageNum, pageSize, keyword?, categoryId?` | `PageResult<ServiceItemListDTO>` |
| ASW2 | POST | `/api/admin/service-window` | Admin | `ServiceItemSaveDTO { title, categoryId, processSteps[], requiredDocs[], formFileIds[] }` | `ServiceItemDetailDTO` |
| ASW3 | PUT | `/api/admin/service-window/{id}` | Admin | `ServiceItemSaveDTO` | `ServiceItemDetailDTO` |
| ASW4 | DELETE | `/api/admin/service-window/{id}` | Admin | — | — |

### 13.25 管理端 — 关于我们 `/api/admin/about`

| # | Method | Path | Auth | Body | Response |
|---|--------|------|------|------|----------|
| AAB1 | GET | `/api/admin/about` | Admin | — | `AboutContentDTO` |
| AAB2 | PUT | `/api/admin/about` | Admin | `{ content }` | — |

### 13.26 管理端 — 系统配置 `/api/admin/system`

| # | Method | Path | Auth | Body | Response |
|---|--------|------|------|------|----------|
| AS1 | GET | `/api/admin/system/config` | Admin | — | `Map<String, String>` |
| AS2 | PUT | `/api/admin/system/config` | Admin | `Map<String, String>` | — |

---

# Part C: 后台管理界面设计

---

## 14. 管理端路由结构

```
/admin                                        # 管理后台根
├── /login                                    # 管理员登录
└── / (AdminLayout)                           # 主布局 (左侧菜单 + 顶栏 + 内容区)
    ├── /dashboard                            # 仪表盘
    │
    ├── /content                              # 内容管理
    │   ├── /banner                           #   轮播图管理
    │   ├── /news                             #   新闻管理
    │   │   └── /news/edit/:id?               #   新增/编辑新闻
    │   ├── /industry-info                    #   行业资讯管理
    │   │   └── /industry-info/edit/:id?
    │   ├── /policy                           #   政策管理
    │   │   └── /policy/edit/:id?
    │   ├── /instruction                      #   操作指南管理
    │   │   └── /instruction/edit/:id?
    │   ├── /case                             #   优秀案例管理
    │   │   └── /case/edit/:id?
    │   └── /about                            #   关于我们编辑
    │
    ├── /product                              # 产品管理
    │   ├── /list
    │   └── /edit/:id?
    │
    ├── /interact                             # 互动管理
    │   └── /list
    │
    ├── /partner                              # 合作伙伴管理
    │   ├── /list
    │   └── /detail/:id                       #   详情 + 审核
    │
    ├── /service-window                       # 办事窗口管理
    │   ├── /list
    │   └── /edit/:id?
    │
    ├── /category                             # 分类管理（Tab切换类型）
    │
    ├── /user                                 # 用户管理
    │
    └── /system                               # 系统设置
        └── /config
```

---

## 15. 管理端组件层级树

```
AdminApp
├── AdminLogin                                  # 登录页
└── AdminLayout                                 # 主布局
    ├── AdminSidebar                            #   左侧菜单(el-menu vertical)
    │   └── AdminMenuItem (recursive)
    ├── AdminHeader                             #   顶部栏
    │   ├── BreadcrumbNav                       #     面包屑
    │   └── AdminUserDropdown                   #     管理员下拉(退出)
    └── AdminContent (<router-view>)            #   内容区
        │
        ├── 【仪表盘】 DashboardPage
        │   ├── StatCard ×4                     #   统计卡片
        │   └── ComputingStatsEditor            #   算力统计在线编辑
        │
        ├── 【轮播图】 BannerListPage
        │   └── BannerEditDialog                #   弹窗编辑
        │
        ├── 【新闻】 NewsListPage → NewsEditPage
        ├── 【行业资讯】 IndustryInfoListPage → IndustryInfoEditPage
        ├── 【政策】 PolicyListPage → PolicyEditPage
        ├── 【操作指南】 InstructionListPage → InstructionEditPage
        ├── 【优秀案例】 CaseListPage → CaseEditPage
        ├── 【关于我们】 AboutEditPage           #   单例富文本编辑
        │
        ├── 【产品】 ProductListPage → ProductEditPage
        │
        ├── 【互动交流】 InteractListPage
        │   └── InteractReplyDialog             #   回复弹窗
        │
        ├── 【合作伙伴】 PartnerListPage → PartnerAuditPage
        │
        ├── 【办事窗口】 ServiceWindowListPage → ServiceWindowEditPage
        │
        ├── 【分类】 CategoryManagePage
        │   ├── CategoryTypeTab                 #   类型Tab切换
        │   └── CategoryTreeEditor              #   树形编辑器
        │
        ├── 【用户】 UserListPage
        │
        └── 【系统配置】 SystemConfigPage
```

### 管理端通用组件

| 组件 | 描述 |
|------|------|
| `AdminTable` | 通用数据表格（封装搜索栏 + el-table + 分页 + 操作列） |
| `AdminSearch` | 搜索栏（关键词 + 筛选下拉） |
| `RichTextEditor` | 富文本编辑器（封装 WangEditor 或 TinyMCE） |
| `FileUploader` | 文件上传（单/多文件） |
| `ImageUploader` | 图片上传（预览 + 裁剪） |
| `AttachmentManager` | 附件列表管理（上传 + 排序 + 删除） |
| `CategoryTreeSelect` | 分类树形选择器 |
| `ConfirmDialog` | 确认对话框 |
| `StatusTag` | 状态标签（正常/禁用/待审核） |
| `ProcessStepEditor` | 流程步骤编辑器（增删排序） |

---

## 16. 管理端功能清单

| # | 页面 | 路由 | 功能 |
|---|------|------|------|
| 1 | **仪表盘** | `/admin/dashboard` | 统计卡片(用户数/产品数/待回复留言/待审核伙伴); 算力统计展示与在线编辑 |
| 2 | **轮播图** | `/admin/content/banner` | 列表+排序; 新增/编辑(标题、图片、链接、权重); 删除 |
| 3 | **新闻** | `/admin/content/news` | 带筛选列表; 新增/编辑(标题、摘要、富文本、发布日期); 发布/撤回; 删除 |
| 4 | **行业资讯** | `/admin/content/industry-info` | 带筛选列表; 新增/编辑(标题、分类、摘要、封面、富文本); 删除 |
| 5 | **政策** | `/admin/content/policy` | 带筛选列表; 新增/编辑(标题、文号、发文机关、分类、富文本、附件); 删除 |
| 6 | **操作指南** | `/admin/content/instruction` | 带筛选列表; 新增/编辑(标题、分类、富文本、附件); 删除 |
| 7 | **优秀案例** | `/admin/content/case` | 带筛选列表; 新增/编辑(标题、行业标签、企业名、封面、富文本、成果); 删除 |
| 8 | **关于我们** | `/admin/content/about` | 富文本编辑(单条内容); 保存 |
| 9 | **产品** | `/admin/product/list` | 带筛选列表; 新增/编辑(产品名、店铺名、价格/计费、规格、库存、描述); 上/下架; 删除 |
| 10 | **互动交流** | `/admin/interact/list` | 带筛选列表(已回复/未回复); 查看详情; 回复(弹窗); 删除 |
| 11 | **合作伙伴** | `/admin/partner/list` | 带筛选列表(审核状态); 查看详情+证照; 审核(通过/驳回+备注); 编辑; 删除 |
| 12 | **办事窗口** | `/admin/service-window/list` | 带筛选列表; 新增/编辑(标题、分类、步骤编辑器、材料清单、表格管理); 删除 |
| 13 | **分类** | `/admin/category` | Tab切换类型(product/region/instruction/policy/news/service); 树形展示; 增删改节点; 排序 |
| 14 | **用户** | `/admin/user` | 带筛选列表; 启用/禁用; 重置密码 |
| 15 | **系统配置** | `/admin/system/config` | Key-Value表单(站点名/Logo/备案号/电话/地址/页脚); 保存 |

---

# Part D: 数据库表结构 (PostgreSQL 15+)

---

## 17. 建表 DDL

### 命名约定
- 表名前缀: `t_`
- 主键: `id BIGSERIAL`
- 软删除: `data_status SMALLINT DEFAULT 0` (0=正常, 1=禁用, 2=删除)
- 时间戳: `create_time`, `update_time`
- 索引前缀: `idx_{table}_{column}`

### 17.1 系统表

```sql
-- 系统用户表
CREATE TABLE t_sys_user (
    id              BIGSERIAL       PRIMARY KEY,
    username        VARCHAR(64)     NOT NULL,
    password_hash   VARCHAR(128)    NOT NULL,
    phone           VARCHAR(20),
    email           VARCHAR(128),
    avatar          VARCHAR(256),
    role            VARCHAR(20)     NOT NULL DEFAULT 'user',  -- user / admin
    data_status     SMALLINT        NOT NULL DEFAULT 0,
    create_time     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_sys_user_username UNIQUE (username)
);
CREATE INDEX idx_sys_user_role ON t_sys_user(role);
CREATE INDEX idx_sys_user_status ON t_sys_user(data_status);
COMMENT ON TABLE t_sys_user IS '系统用户表';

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
```

### 17.2 通用分类表

```sql
CREATE TABLE t_category (
    id              BIGSERIAL       PRIMARY KEY,
    parent_id       BIGINT          DEFAULT 0,
    category_type   VARCHAR(32)     NOT NULL,  -- product/region/instruction/policy/news/service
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
```

### 17.3 算力产品表

```sql
CREATE TABLE t_product (
    id              BIGSERIAL       PRIMARY KEY,
    product_name    VARCHAR(256)    NOT NULL,
    shop_name       VARCHAR(256),
    category_id     BIGINT,
    region_id       BIGINT,
    price           NUMERIC(12,2)   NOT NULL DEFAULT 0,
    price_unit      VARCHAR(32)     DEFAULT '元',
    billing_type    VARCHAR(32),     -- hourly/daily/monthly
    gpu_model       VARCHAR(128),
    gpu_count       INT             DEFAULT 0,
    cpu_spec        VARCHAR(128),
    memory_size     VARCHAR(64),
    storage_size    VARCHAR(64),
    bandwidth       VARCHAR(64),
    inventory       INT             NOT NULL DEFAULT 0,
    sales_count     INT             NOT NULL DEFAULT 0,
    description     TEXT,
    data_status     SMALLINT        NOT NULL DEFAULT 0,  -- 0=上架 1=下架 2=删除
    create_time     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_product_category ON t_product(category_id);
CREATE INDEX idx_product_region ON t_product(region_id);
CREATE INDEX idx_product_status ON t_product(data_status);
CREATE INDEX idx_product_price ON t_product(price);
CREATE INDEX idx_product_sales ON t_product(sales_count DESC);
COMMENT ON TABLE t_product IS '算力产品表';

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
```

### 17.4 收藏表

```sql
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
```

### 17.5 新闻/行业资讯表（共用）

```sql
CREATE TABLE t_news_article (
    id              BIGSERIAL       PRIMARY KEY,
    title           VARCHAR(512)    NOT NULL,
    summary         VARCHAR(1024),
    content         TEXT,
    category        VARCHAR(32)     NOT NULL DEFAULT 'news',  -- news / industry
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
```

### 17.6 政策文档表

```sql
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
```

### 17.7 内容-附件关联表

```sql
CREATE TABLE t_content_attachment (
    id              BIGSERIAL       PRIMARY KEY,
    content_type    VARCHAR(50)     NOT NULL,  -- policy / instruction / service_window
    content_id      BIGINT          NOT NULL,
    file_id         BIGINT          NOT NULL,
    sort_order      INT             NOT NULL DEFAULT 0
);
CREATE INDEX idx_content_attachment_content ON t_content_attachment(content_type, content_id);
CREATE INDEX idx_content_attachment_file ON t_content_attachment(file_id);
COMMENT ON TABLE t_content_attachment IS '内容-附件关联表(通用)';
```

### 17.8 操作指南表

```sql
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
```

### 17.9 互动交流表

```sql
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
```

### 17.10 优秀案例表

```sql
CREATE TABLE t_example_case (
    id              BIGSERIAL       PRIMARY KEY,
    title           VARCHAR(500)    NOT NULL,
    industry_tag    VARCHAR(200),
    enterprise_name VARCHAR(300),
    cover_image     BIGINT,          -- 文件ID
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
```

### 17.11 入驻企业/生态合作伙伴表

```sql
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
    synopsis              TEXT,                          -- 企业简介(富文本HTML)
    unit_id               VARCHAR(50),                   -- 所属区域编码
    star_rating           SMALLINT        DEFAULT 0,
    is_promote            SMALLINT        DEFAULT 0,     -- 0=否 1=是
    weight_level          INT             DEFAULT 0,
    audit_status          SMALLINT        NOT NULL DEFAULT 0, -- 0=待审核 1=驳回 2=通过
    audit_remark          VARCHAR(1000),
    is_display            SMALLINT        DEFAULT 1,     -- 0=隐藏 1=展示
    file_id_1             BIGINT,                        -- 营业执照
    file_id_2             BIGINT,                        -- Logo
    file_id_3             BIGINT,
    file_id_4             BIGINT,
    file_id_5             BIGINT,                        -- 承诺书
    cover_file            BIGINT,
    user_id               BIGINT,                        -- 申请用户
    data_status           SMALLINT        NOT NULL DEFAULT 0,
    create_time           TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time           TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_partner_audit ON t_eco_partner(audit_status);
CREATE INDEX idx_partner_user ON t_eco_partner(user_id);
CREATE INDEX idx_partner_promote ON t_eco_partner(is_promote, weight_level DESC);
COMMENT ON TABLE t_eco_partner IS '入驻企业/生态合作伙伴';
```

### 17.12 办事窗口表

```sql
-- 服务事项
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

-- 办事流程步骤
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

-- 办事所需材料
CREATE TABLE t_service_required_doc (
    id              BIGSERIAL       PRIMARY KEY,
    service_item_id BIGINT          NOT NULL,
    doc_name        VARCHAR(500)    NOT NULL,
    sort_order      INT             NOT NULL DEFAULT 0
);
CREATE INDEX idx_service_doc_item ON t_service_required_doc(service_item_id);
COMMENT ON TABLE t_service_required_doc IS '办事所需材料';
```

### 17.13 首页内容表

```sql
-- 首页轮播图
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

-- 首页合作伙伴Logo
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

-- 关于我们(单条内容)
CREATE TABLE t_about_content (
    id              BIGSERIAL       PRIMARY KEY,
    content         TEXT,
    data_status     SMALLINT        NOT NULL DEFAULT 0,
    create_time     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP
);
COMMENT ON TABLE t_about_content IS '关于我们(单条富文本)';

-- 算力统计数据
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
```

---

## 18. 数据库表统计

| 分类 | 表名 | 说明 |
|------|------|------|
| 系统 | `t_sys_user` | 用户 |
| 系统 | `t_sys_config` | 系统配置 |
| 系统 | `t_file_info` | 文件元数据 |
| 通用 | `t_category` | 通用分类(树形) |
| 通用 | `t_content_attachment` | 内容-附件关联 |
| 产品 | `t_product` | 算力产品 |
| 产品 | `t_product_spec` | 产品规格明细 |
| 产品 | `t_user_favorite` | 用户收藏 |
| 内容 | `t_news_article` | 新闻/行业资讯 |
| 内容 | `t_policy_document` | 政策文档 |
| 内容 | `t_instruction` | 操作指南 |
| 内容 | `t_interact_thread` | 互动交流 |
| 内容 | `t_example_case` | 优秀案例 |
| 企业 | `t_eco_partner` | 入驻企业 |
| 办事 | `t_service_item` | 服务事项 |
| 办事 | `t_service_step` | 流程步骤 |
| 办事 | `t_service_required_doc` | 所需材料 |
| 首页 | `t_banner` | 轮播图 |
| 首页 | `t_partner_logo` | 合作伙伴Logo |
| 首页 | `t_about_content` | 关于我们 |
| 首页 | `t_computing_statistics` | 算力统计 |
| **总计** | **21张表** | |
