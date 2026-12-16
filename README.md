# 友喵 YOUMIAO · 宠物护理商城

猫咪专属的**宠物护理商城**：后端采用 Spring Boot + MyBatis + MySQL + Redis 分层架构，接口前缀保持 `/user`（用户端）与 `/admin`（管理端）；新增 Vue 3 + Element Plus 前端（用户端 `/user/*` + 管理端 `/admin/*`）。

> 图片素材来自 Unsplash（布偶猫、长毛猫、猫咪好物场景），统一整理后放在 `youmiao-server/src/main/resources/static/images/`，并镜像到 `frontend/public/images/`。支付为演示环境模拟支付。

---

## 1. 技术栈与目录

```
youmiao/
├── youmiao-common/                 # 通用工具、常量、异常、JWT、Result/PageResult
├── youmiao-pojo/                   # Entity / DTO / VO
├── youmiao-server/                 # Spring Boot 4 后端（端口 8080）
│   ├── src/main/java/com/youmiao/
│   │   ├── YouMiaoApplication.java  # 启动类
│   │   ├── controller/user/    # /user/**  用户端接口
│   │   ├── controller/admin/   # /admin/** 管理端接口
│   │   ├── service/ mapper/    # 业务与持久层
│   │   └── config/             # 拦截器、CORS、静态资源、上传目录、OpenAPI
│   └── src/main/resources/
│       ├── mapper/*.xml
│       └── static/images/      # 猫咪商品/护理/ Banner 图片
├── frontend/                   # Vue 3 + Vite + Element Plus + Pinia 前端（端口 5173）
│   ├── public/images/          # 与后端一致的图片副本（构建/预览时直接提供）
│   ├── docs/CONTRACT.md        # 前端接口/组件/字段契约
│   ├── docs/DESIGN_V2.md       # UI v2 设计规范（改版页面时必读）
│   └── src/
│       ├── api/ stores/ router/ utils/ styles/
│       ├── layouts/            # UserLayout（顶部导航 + 页脚）、AdminLayout（浅色侧边栏 + 面包屑顶栏）
│       ├── components/         # ProductCard、ServiceCard、SpecDialog、PaymentDialog 等
│       └── views/user/、views/admin/
└── db/
    ├── pet_mall.sql            # 完整建库脚本（创建 pet_shop 库 + 表 + 种子数据）
    └── seed_data.sql           # 仅数据部分（便于单独查看/修改）
```

**命名规范**：项目品牌为「友喵 YOUMIAO」，工程名 `youmiao`；Maven 坐标 `com.youmiao:youmiao`，模块 `youmiao-common / youmiao-pojo / youmiao-server`；Java 根包 `com.youmiao`，启动类 `com.youmiao.YouMiaoApplication`；后端配置前缀 `youmiao.*`（如 `youmiao.jwt`、`youmiao.datasource`、`youmiao.upload`）；前端包名 `youmiao-pet-mall`。

## 2. 数据模型与业务映射

| 数据模型 | 商城业务含义 | 说明 |
| --- | --- | --- |
| dish 商品 | 宠物好物 / 单项护理 | `category.type = 1` 的分类：主粮罐罐、冻干零食、猫砂清洁、洗护香氛、玩具出行、单项护理；`dish_flavor` 作为规格选择 |
| setmeal 套餐 | 上门护理套餐 | `category.type = 2` 的分类：洗护SPA、健康护理、到家轻护理；`setmeal_dish` 为套餐包含的护理项目 |
| 店铺 / 订单 | 友喵护理中心 / 上门护理订单 | 订单状态沿用 1 待付款、2 待接单、3 已接单（待派送）、4 服务中、5 已完成、6 已取消 |
| 员工 | 门店员工 / 护理师 | 管理端登录、增改、启停 |
| 用户 | 商城会员 | 新增管理端用户分页/启停，用户端个人资料维护 |

### 后端核心能力与改造要点
- **用户登录**：`POST /user/user/login` 使用「手机号 + 验证码」（演示验证码固定 `123456`，未注册手机号自动注册）；新增 `GET/PUT /user/user/info`。
- **公开浏览**：`/user/category/**`、`/user/dish/**`、`/user/setmeal/**` 无需登录即可访问；新增 `GET /user/dish/{id}`、`GET /user/setmeal/{id}` 详情接口，`/list` 不传分类时返回全部起售数据。
- **购物车**：新增 `POST /user/shoppingCart/sub`（数量减一，为 1 时移除）与 `DELETE /user/shoppingCart/delete?id=`。
- **管理端用户管理**：新增 `GET /admin/user/page`、`POST /admin/user/status/{status}`、`GET /admin/user/{id}`；`user` 表新增 `status` 字段。
- **图片上传**：`POST /admin/common/upload` 保存到本地 `./uploads` 并通过 `/uploads/**` 访问，无需第三方对象存储。
- **其他**：开放 CORS、用户下单写入 `estimated_delivery_time` / `delivery_status` / `user_name`、地址新增/编辑支持设为默认并补全省市区字段、新增分类与员工默认启用、店铺状态默认营业中、接口文档标题更新。

## 3. 数据库（独立库 `pet_shop`）

- 库名：`pet_shop`（本项目独立业务库，不与其他项目共用）
- 初始化 / 重置：

```bash
mysql -uroot -p < db/pet_mall.sql
# 或指定路径（Windows 示例）
"C:/Program Files/MySQL/MySQL Server 8.0/bin/mysql.exe" -uroot -p123456 --default-character-set=utf8mb4 < db/pet_mall.sql
```

- 种子数据：9 个分类、26 个商品/单项护理、17 组规格、7 个护理套餐（24 条套餐明细）、4 名员工、6 名用户、4 个地址、7 笔示例订单。
- 后端数据库配置见 `youmiao-server/src/main/resources/application-dev.yml`（默认 `root / 123456`，库名 `pet_shop`）。

## 4. 启动步骤

前置：JDK 17+（当前环境 JDK 23）、Maven 3.9+、MySQL 8、Redis、Node 18+。

1. **初始化数据库**：执行上面的 `mysql < db/pet_mall.sql`。
2. **启动 Redis**（默认 `localhost:6379`），在 Redis 安装目录执行：
   ```bash
   redis-server redis.conf
   ```
3. **构建并启动后端**（端口 8080）：
   ```bash
   cd youmiao
   mvn -DskipTests clean package
   java -Dfile.encoding=UTF-8 -jar youmiao-server/target/youmiao-server-1.0-SNAPSHOT.jar
   ```
   也可用 IDEA 直接运行 `com.youmiao.YouMiaoApplication`；接口文档：`http://localhost:8080/doc.html`。
4. **启动前端**（端口 5173，已在 `vite.config.js` 配好 `/api`、`/uploads` 代理）：
   ```bash
   cd youmiao/frontend
   npm install
   npm run dev
   ```
   访问：
   - 用户端：`http://localhost:5173/user/home`
   - 管理端：`http://localhost:5173/admin/login`
   生产构建：`npm run build`（产物在 `frontend/dist`）；`npm run preview` 同样带接口代理。

## 5. 演示账号

| 端 | 账号 | 密码 / 验证码 |
| --- | --- | --- |
| 用户端 | 手机号 `13800138000`（林小满，带 7 笔示例订单与 2 个地址） | 验证码 `123456`（任意 1 开头 11 位手机号均可自动注册登录） |
| 管理端 | `admin` | `123456` |

## 6. 页面与功能清单

### 设计系统（UI v2 · 暖调编辑感）
- 气质：**少装饰、强层级**。颜色只用于「行动」与「状态」，层级靠字重、字号、1px 细线与留白建立；不使用大面积渐变、光斑、贴纸、徽标叠徽标。
- 色板：暖纸白 `#faf6f1`、墨色 `#1c1613`、陶土橘主色 `#e0552b`、松绿辅助色 `#2f6b5e`（护理语境），语义色含琥珀 / 成功 / 危险 / 信息。
- 形状与阴影：卡片 16px、按钮与输入 8px、标签 6px；默认无阴影，仅 hover 使用极轻阴影。
- 全部变量与工具类定义在 `frontend/src/styles/tokens.css` 与 `global.css`，Element Plus 主题通过变量覆盖；改版规范见 `frontend/docs/DESIGN_V2.md`。

### 用户端（Vue3 + Element Plus，暖调编辑感设计系统）
- **顶部导航**：品牌字标、主导航（首页 / 宠物好物 / 护理套餐 / 关于友喵，当前项下划线指示）、搜索框、订单、购物车角标、用户下拉、预约护理按钮；营业状态在首页首屏展示。
- **首页 `/user/home`**：左右分栏 Hero（左文案 + 数据，右侧布偶猫大图）+ 服务承诺条 + 分类入口 + 编辑精选（大卡 + ProductCard 混排）+ 上门护理套餐与 4 步流程 + 品牌故事 `#story` + 喵友评价。
- **宠物好物 `/user/products`**：左分类栏（纯文字 + 计数）/ 移动端横滑筛选、关键词搜索、排序、网格商品卡、规格弹窗加购（当前一次性渲染全部商品，暂无分页）。
- **商品详情 `/user/product/:id`**：左图右信息、缩略图切换与放大预览、规格选择、数量、加入购物车 / 立即购买、保障说明、商品详情、评价、同类推荐。
- **护理套餐 `/user/services`**：标题区、分类筛选、本周推荐、套餐卡片（ServiceCard）、服务流程、FAQ 折叠。
- **套餐详情 `/user/service/:id`**：套餐包含项目细线列表（名称 / 说明 / 份数）、护理流程、预约须知、加入购物车 / 立即预约、推荐套餐。
- **登录 `/user/login`**：左品牌文案 + 猫图、右白底登录卡；手机号验证码登录（60s 倒计时、演示验证码快捷填入、演示账号一键登录）。
- **购物车 `/user/cart`**：两栏布局（左商品清单 / 右 sticky 摘要）、数量步进、删除、清空、去结算。
- **确认订单 `/user/checkout`**：地址选择/新增、预约时间或尽快安排、备注、支付方式、提交订单 → 模拟支付弹窗 → 订单详情。
- **我的订单 `/user/orders`**：细线 Tab（7 个状态）、分页、去支付 / 取消 / 再来一单 / 查看详情。
- **订单详情 `/user/order/:id`**：状态圆点 + 进度步骤、收货/订单信息、商品清单、支付 / 取消 / 再来一单。
- **收货地址 `/user/address`**：增删改、设为默认、标签。
- **个人中心 `/user/profile`**：左资料卡 + 右侧基本资料表单、订单概览、常用功能、退出登录。

### 管理端（`/admin/*`，浅色侧边栏 + 面包屑顶栏）
- **登录 `/admin/login`**：左品牌 + 右登录卡，演示账号快捷填入。
- **工作台 `/admin/dashboard`**：KPI 卡（订单/用户/商品/套餐，纯数字无装饰）、门店状态条、待处理事项、最近订单表、快捷操作、运营小贴士。
- **商品管理 `/admin/products`**：筛选、分页、批量删除、起售/停售、图片上传/素材快选、动态规格组编辑。
- **护理套餐 `/admin/services`**：筛选、分页、批量删除、启停、套餐包含护理项目勾选与份数配置。
- **分类管理 `/admin/categories`**：好物分类 / 护理套餐分类 Tab、分页、启停、增删改。
- **订单管理 `/admin/orders`**：状态 Tab（含统计计数）、订单号/手机号/时间范围筛选、接单/拒单/派送/完成/取消、订单详情抽屉。
- **用户管理 `/admin/users`**：搜索、分页、启用/禁用、查看详情。
- **员工管理 `/admin/employees`**：搜索、分页、新增/编辑、启用/禁用（新增默认密码 123456）。

## 7. 接口速览（均返回 `{ code, msg, data }`）

- 用户端：`POST /user/user/login`、`GET/PUT /user/user/info`、`GET /user/category/list`、`GET /user/dish/list`、`GET /user/dish/{id}`、`GET /user/setmeal/list`、`GET /user/setmeal/{id}`、`GET /user/setmeal/dish/{id}`、购物车 `/user/shoppingCart/*`、订单 `/user/order/*`、地址 `/user/addressBook/*`。
- 管理端：`POST /admin/employee/login`、员工 `/admin/employee/*`、分类 `/admin/category/*`、商品 `/admin/dish/*`、护理套餐 `/admin/setmeal/*`、订单 `/admin/order/*`、用户 `/admin/user/*`、店铺 `/admin/shop/*`、上传 `/admin/common/upload`。
- 鉴权：用户请求头 `authentication: <token>`，管理端请求头 `token: <token>`；浏览类接口无需登录。

## 8. 已验证

- 后端 `mvn clean package` 通过；`pet_shop` 初始化脚本重复执行成功。
- 前端 `npx vite build` 通过；全部 `.vue` 单文件编译校验通过。
- Playwright 巡检：用户端与管理端全部页面无控制台错误、无 pageerror；1440px 桌面端与 390px 移动端均无横向溢出。
- 已联调：登录 → 加购（规格）→ 购物车增减/删除 → 确认订单（地址/预约时间/备注）→ 模拟支付 → 订单详情；管理端登录 → 工作台 → 商品/套餐新增弹窗 → 订单接单 → 订单详情抽屉；上传接口与 `/uploads/**` 访问正常。
- UI v2 改版后复测：登录态加购 → 购物车 → 结算页提交按钮可用；管理端订单抽屉、新增商品弹窗可正常打开；未登录加购会提示「请先登录后再购买」。
