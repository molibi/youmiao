# 友喵 YOUMIAO · 前端开发契约（子智能体必读）

> 友喵 YOUMIAO 宠物护理商城的契约文档。后端 Spring Boot 运行在 `http://localhost:8080`，前端 Vite 运行在 `http://localhost:5173`，通过 `/api` 代理转发到后端（已在 `vite.config.js` 配好）。
> 本项目所有页面**已经存在路由与 API 封装**，子智能体只需要按分配清单实现/修改对应页面文件，**不要改动** `package.json`、`vite.config.js`、`src/router/index.js`、`src/api/*`、`src/stores/*`、`src/styles/*`、已有 `src/components/*`、`src/layouts/UserLayout.vue`、后端任何文件。

## 1. 技术约定
- Vue 3 `<script setup>` + Composition API，CSS 写在 `<style scoped>`，不要引入新的 npm 依赖、不要用 TypeScript、不要用外部 CDN 字体或图片。
- Element Plus 已全局注册（`<el-button>`、`<el-dialog>`、`<el-table>`、`<el-form>`、`<el-input>`、`<el-select>`、`<el-upload>`、`<el-drawer>`、`<el-date-picker>`、`<el-pagination>`、`<el-switch>`、`<el-radio-group>` 等直接使用）；`ElMessage` / `ElMessageBox` 需 `import { ElMessage, ElMessageBox } from 'element-plus'`。
- Element Plus 图标已全局注册为组件（如 `<el-icon><Search /></el-icon>`），常用：`Search, ShoppingCart, Tickets, User, ArrowDown, ArrowRight, ArrowLeft, Plus, Minus, Delete, Edit, Check, Close, Location, Clock, Phone, Star, StarFilled, CircleCheck, CircleCheckFilled, Warning, Goods, ShoppingBag, PriceTag, CollectionTag, List, DataBoard, Odometer, Avatar, Shop, Box, Van, MagicStick, TrendCharts, Refresh, Upload, Picture, Filter, Grid, House, Lock, Message, Wallet, ChatDotRound, Timer, Ticket, SetUp, UserFilled, Histogram, Food, IceTea, Brush, Sunny`。
- 路径别名 `@` → `src`（如 `import { getDishes } from '@/api/user'`）。
- 金额显示用 `import { yuan, money } from '@/utils/format'`（`yuan(89)` → `"89"`，`yuan(19.9)` → `"19.90"`；`money` 固定两位）。价格统一 ¥ 符号 + 红色/主色。
- 图片：数据库里 `image` / `avatar` 字段是 `/images/xxx.jpg`，直接 `<img :src="x.image">` 即可（图片在 `frontend/public/images` 与后端静态目录各有一份；后台上传到 `/uploads` 的图片由 Vite 代理到后端）。**不要写外链图片 URL**。可用素材（都在 `youmiao-server/src/main/resources/static/images/`）：
  - 布偶猫主视觉：`/images/hero-ragdoll.jpg`（1100×1300 竖图，布偶幼猫）、`/images/svc-ragdoll-spa.jpg`（4:3 布偶）、`/images/p-ragdoll-food.jpg`（方形布偶）
  - 其他猫图：`/images/login-cat.jpg`（白长毛蓝底 1000×1200）、`/images/banner-spa.jpg`（长毛猫+蝴蝶 2:1）、`/images/banner-care.jpg`（被抚摸的猫 2:1）、`/images/story-cat.jpg`（系黄围巾微笑猫 4:3）、`/images/p-teaser.jpg`、`/images/p-can-chicken.jpg`、`/images/p-foam.jpg`、`/images/p-sunglasses.jpg`、`/images/p-cat-bed.jpg`、`/images/p-litter-deodor.jpg`、`/images/s-bubble-spa.jpg` 等（全部为正方形 900×900 猫图，适合头像/评价/装饰）
- 所有接口返回已由 axios 拦截器解包：`await getDishes()` 直接得到 `data`；`code !== 1` 会已弹错并 reject，页面里用 `try/catch` 或 `.catch` 兜底 loading 状态即可。HTTP 401 会自动跳登录页。
- 不要使用真实支付/外链跳转；支付是演示环境模拟支付。

## 2. 视觉规范（必须遵守，保持全站统一）
品牌名：**友喵 YOUMIAO**。气质：温暖奶油底 + 浓缩咖啡墨色 + 焦糖橘主色 + 护理青绿点缀；成熟商业产品感，编辑杂志式排版，**不要**套用常见的「紫色渐变 AI 模板」「大量发光/玻璃卡片」「居中大标题+三列 icon 卡片」的套路。信息层次可参考 bilibili（顶部导航 + 搜索 + 内容分区 + 横滑/网格混排 + 轻量徽标），但视觉必须是原创的暖色宠物品牌。

CSS 变量（`src/styles/tokens.css` 已定义，页面里直接用 `var(--c-primary)` 等）：
```
--c-bg #fff8f1; --c-bg-soft #fcefe3; --c-surface #fff; --c-surface-2 #fffdfa;
--c-ink #221a16; --c-ink-2 #5b4d45; --c-muted #94857b;
--c-line #efe2d6; --c-line-strong #e3d2c3;
--c-primary #f2683f; --c-primary-strong #d9532b; --c-primary-soft #ffe7dc; --c-primary-tint #fff1ea;
--c-accent #1f7a6c; --c-accent-soft #e1f2ee; --c-accent-deep #143f39;
--c-sun #f6b73c; --c-sun-soft #fdf0d4;
--c-danger #e5484d; --c-danger-soft #fdeaea; --c-success #2f9e6b; --c-success-soft #e5f5ee;
--radius-xl 28px; --radius-lg 20px; --radius 14px; --radius-sm 10px;
--shadow-sm/md/lg; --header-h 68px; --page-max 1240px;
--font-sans; --font-serif (Georgia 斜体用于英文点缀)
```
全局工具类（`src/styles/global.css`）：
- `.page-container`（max-width 1240，左右 24px 留白）
- `.section-eyebrow`（小号大写引导词，带短横线）、`.section-title`（32px/800，内部 `<em>` 为 Georgia 斜体主色）、`.section-sub`
- `.btn` 基础按钮 + `.btn-primary`（焦糖橘）/`.btn-dark`（墨色）/`.btn-accent`（青绿）/`.btn-ghost`（白底描边）/`.btn-soft`（浅橘）；尺寸 `.btn-sm` / `.btn-lg`；均为胶囊圆角。
- `.pill` + `.pill-primary/.pill-accent/.pill-sun/.pill-ink/.pill-line`
- `.card`（白底描边圆角 20px）
- `.page-enter-active` 等页面过渡已在 UserLayout 配好。
- 响应式断点：≤1024px、≤768px、≤640px 至少保证主布局不横向溢出（网格改 2 列/1 列，隐藏次要文字）。

已有公共组件（props/events 如下，按需复用，不要修改它们）：
- `@/components/ProductCard.vue`：props `product`（DishVO），emit `add(product)`；点击卡片跳 `/user/product/:id`。
- `@/components/ServiceCard.vue`：props `service`（Setmeal），`items`（DishItemVO[]，可空），点击跳 `/user/service/:id`。
- `@/components/SpecDialog.vue`：`v-model` 布尔 + `product`；内部自行解析 flavors、调用 cartStore.add 并提示，emit `added`。
- `@/components/QuantityStepper.vue`：`v-model` 数字，props `min`（默认1）`max`（默认99）。
- `@/components/PaymentDialog.vue`：props `v-model`、`orderNumber`、`amount`、`paying`；events `confirm(payMethod)`、`cancel`。内部自选微信/支付宝。
- `@/components/AddressFormDialog.vue`：props `v-model`、`address`（编辑时传地址对象，新增传 null）；emit `saved`（父组件收到后重新加载地址列表）。
- `@/components/EmptyState.vue`：props `title`、`desc`、`image`、`actionText`；emit `action`。

## 3. 路由一览（已在 `src/router/index.js` 配好）
用户端（`UserLayout`，含顶部导航与页脚，无需重复写 header/footer）：
- `/user/home` → `views/user/Home.vue`
- `/user/products`（query: `categoryId`, `keyword`）→ `views/user/Products.vue`
- `/user/product/:id` → `views/user/ProductDetail.vue`
- `/user/services`（query: `categoryId`）→ `views/user/Services.vue`
- `/user/service/:id` → `views/user/ServiceDetail.vue`
- `/user/cart`（需登录）→ `views/user/Cart.vue`
- `/user/checkout`（需登录）→ `views/user/Checkout.vue`
- `/user/orders`（需登录，query: `status`）→ `views/user/Orders.vue`
- `/user/order/:id`（需登录）→ `views/user/OrderDetail.vue`
- `/user/address`（需登录）→ `views/user/Address.vue`
- `/user/profile`（需登录）→ `views/user/Profile.vue`
- `/user/login`（独立整页，query: `redirect`）→ `views/user/Login.vue`
- 通配 404 → `views/NotFound.vue`

管理端（`AdminLayout` 侧边栏 + 顶栏）：
- `/admin/login` 独立整页 → `views/admin/AdminLogin.vue`
- `/admin/dashboard` → `views/admin/Dashboard.vue`
- `/admin/products` → `views/admin/Products.vue`（商品管理，对应 dish）
- `/admin/services` → `views/admin/Services.vue`（护理套餐管理，对应 setmeal）
- `/admin/categories` → `views/admin/Categories.vue`
- `/admin/orders` → `views/admin/Orders.vue`
- `/admin/users` → `views/admin/Users.vue`
- `/admin/employees` → `views/admin/Employees.vue`

## 4. Store
```js
// @/stores/user
const userStore = useUserStore()
userStore.token / userStore.info / userStore.isLogin
await userStore.login({ phone, code })  // 成功后自动拉取 info 和购物车
await userStore.fetchInfo()
userStore.setInfo({ name, sex, avatar })
userStore.logout()

// @/stores/cart
const cartStore = useCartStore()
cartStore.items // ShoppingCart[]
cartStore.count // 总件数
cartStore.amount // 总金额（已按 number 累加）
cartStore.hasService // 是否含护理套餐
await cartStore.load()
await cartStore.add(payload, qty=1) // payload: { dishId?, setmealId?, dishFlavor? }
await cartStore.sub(payload)        // 数量减一（为 1 时移除）
await cartStore.remove(id)          // 按购物车记录 id 删除
await cartStore.clean()
cartStore.reset()

// @/stores/admin
const adminStore = useAdminStore()
adminStore.isLogin / adminStore.profile / adminStore.displayName
await adminStore.login({ username, password })
adminStore.logout()
```
演示账号：用户端手机号 `13800138000`（或任意 1 开头 11 位手机号自动注册），验证码固定 `123456`；管理端 `admin / 123456`。

## 5. API 函数（已封装，直接 import 使用）
### `@/api/user`
```js
login(data) // {phone, code}
getUserInfo(); updateUserInfo({name, sex, avatar})
getShopStatus() // 1 营业中 / 0 休息中
getCategories(type) // type: 1 好物分类 / 2 护理套餐分类，不传返回全部启用分类
getDishes(categoryId?) // 不传返回全部起售商品/服务 DishVO[]
getDish(id) // DishVO（含 flavors）
getSetmeals(categoryId?) // Setmeal[]（不传返回全部起售套餐）
getSetmeal(id) // SetmealVO（含 setmealDishes）
getSetmealItems(id) // DishItemVO[]
getCart(); addCart({dishId?, setmealId?, dishFlavor?}); subCart(same); deleteCartItem(id); cleanCart()
submitOrder(data); payOrder({orderNumber, payMethod}); getOrders({page, pageSize, status?}); getOrderDetail(id); cancelOrder(id); repetitionOrder(id)
getAddresses(); getAddress(id); addAddress(data); updateAddress(data); setDefaultAddress({id}); deleteAddress(id); getDefaultAddress()
```
### `@/api/admin`
```js
adminLogin({username, password}); adminLogout()
getEmployees({page, pageSize, name?}); getEmployee(id); addEmployee(data); updateEmployee(data); setEmployeeStatus(status, id)
getCategoryPage({page, pageSize, name?, type?}); getCategoryList(type); addCategory(data); updateCategory(data); deleteCategory(id); setCategoryStatus(status, id)
getDishPage({page, pageSize, name?, categoryId?, status?}); getAdminDish(id); addDish(data); updateDish(data); deleteDish(ids); setDishStatus(status, id); getDishList(categoryId)
getSetmealPage({page, pageSize, name?, categoryId?, status?}); getAdminSetmeal(id); addSetmeal(data); updateSetmeal(data); deleteSetmeal(ids); setSetmealStatus(status, id)
searchOrders({page, pageSize, number?, phone?, status?, beginTime?, endTime?}) // beginTime/endTime 字符串 'YYYY-MM-DD HH:mm:ss'
getOrderStatistics() // {toBeConfirmed, confirmed, deliveryInProgress}
getAdminOrderDetail(id) // OrderVO
confirmOrder(id); rejectOrder({id, rejectionReason}); cancelOrderByAdmin({id, cancelReason}); deliverOrder(id); completeOrder(id)
getUserPage({page, pageSize, name?, phone?, status?}); setUserStatus(status, id)
getAdminShopStatus(); setAdminShopStatus(status) // 1 营业 / 0 休息
UPLOAD_URL // '/api/admin/common/upload'，el-upload 需带 :headers="{ token: localStorage.getItem('youmiao_admin_token') }"
```

## 6. 数据结构
```js
PageResult = { total: number, records: any[] }
Category = { id, type, name, sort, status, createTime, updateTime }
// 商品/单项护理（dish）
DishVO = { id, name, categoryId, price, image, description, status, updateTime, categoryName, flavors: [{ id, dishId, name, value }] }
// value 是 JSON 字符串数组，如 '["1.5kg","5kg"]'；用 parseFlavorGroups(dish.flavors) → [{name:'规格', options:['1.5kg','5kg']}]
DishDTO(新增/修改) = { id?, name, categoryId, price, image, description, status, flavors: [{ name, value: '["a","b"]' }] }
// 护理套餐（setmeal）
Setmeal = { id, categoryId, name, price, status, description, image, createTime, updateTime }
SetmealVO = Setmeal & { categoryName?, setmealDishes: [{ id?, setmealId?, dishId, name, price, copies }] }
SetmealDTO = { id?, categoryId, name, price, image, description, status, setmealDishes: [{ dishId, name, price, copies }] }
DishItemVO = { name, copies, image, description }
// 购物车
ShoppingCart = { id, name, userId, dishId, setmealId, dishFlavor, number, amount, image, createTime }
// 地址
AddressBook = { id, userId, consignee, sex('0'女/'1'男), phone, provinceName, cityName, districtName, detail, label, isDefault(0/1) }
// 订单
OrderVO = { id, number, status, userId, addressBookId, orderTime, checkoutTime, payMethod(1微信/2支付宝), payStatus(0未付/1已付/2退款),
  amount, remark, phone, address, userName, consignee, cancelReason, rejectionReason, cancelTime,
  estimatedDeliveryTime, deliveryStatus(1立即/0预约), deliveryTime, orderDishes?, orderDetailList: OrderDetail[] }
OrderDetail = { id, name, image, orderId, dishId, setmealId, dishFlavor, number, amount }
OrderSubmitVO = { id, orderNumber, orderAmount, orderTime }
// 用户
User = { id, name, phone, sex, avatar, createTime, status }
// 员工
Employee = { id, username, name, phone, sex, idNumber, status, createTime, updateTime }
```
状态字典：
- 订单状态：`1 待付款 / 2 待接单 / 3 已接单 / 4 服务中 / 5 已完成 / 6 已取消`（`@/utils/format` 导出 `ORDER_STATUS`、`statusText(status)`、`PAY_METHOD`、`formatDateTime(date)`、`seeded(id,min,max)`、`CATEGORY_COVER`）。
- 业务语义：`dish` = 宠物用品 + 单项护理（categoryId 16 为「单项护理」）；`setmeal` = 上门护理套餐；分类 type 1 = 好物/单项护理分类，type 2 = 护理套餐分类。订单的「配送/派送」在文案上可写作「上门/服务中」，但状态字段仍沿用数字。门店 = 广州天河「友喵护理中心」，支持上门护理。

## 7. 通用交互约定
- 所有列表/详情加载时给 loading 占位（骨架屏或 `v-loading` 或简单占位卡片），失败给错误态/重试。
- 加购：商品无规格直接 `cartStore.add({ dishId })`；有规格弹出 `SpecDialog`（或详情页内联选规格）。加购成功后 `ElMessage.success`，顶部购物车角标会自动更新。
- 需要登录的操作（加购、结算、下单、订单、地址）若未登录：`router.push({ path:'/user/login', query:{ redirect: route.fullPath } })`。路由守卫已拦截需登录页面，但列表页加购要手动判断 `userStore.isLogin`。
- 图片加 `loading="lazy"`，`object-fit: cover`。
- 文案全部简体中文，价格保留两位小数或 `yuan()`；统一使用项目词汇「商品 / 护理套餐 / 护理师 / 上门服务 / 收货地址」。

## 8. 禁止事项
- 不修改分配清单之外的文件；不新建 router/api/store/全局样式；不安装依赖；不启动/重启前后端服务；不执行数据库写入。
- 不删除或覆盖别人的文件；不改 `AppHeader.vue`、`AppFooter.vue`、`UserLayout.vue`、已有 components。
- 不要写占位文案「TODO」「示例数据」；页面必须能对接真实接口运行。
