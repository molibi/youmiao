# 友喵 YOUMIAO · UI v2 改版规范（子智能体必读）

> 目标：把现有页面从「装饰堆叠的暖色模板」改成 **暖调编辑感（warm editorial）**。
> 共享层（设计变量、全局样式、导航/页脚/布局、卡片与弹窗组件）**已经由主控改完**，你只需要改你被分配到的 `views/**` 文件。

## 0. 硬性规则

1. **只允许修改分配给你的文件**。禁止改：`src/styles/*`、`src/components/*`、`src/layouts/*`、`src/router/*`、`src/api/*`、`src/stores/*`、`src/utils/*`、`package.json`、`vite.config.js`、后端任何文件。
2. **不新增依赖**、不用 TypeScript、不用外链字体/图片/图标库（Element Plus 图标已全局注册）。
3. **`<script setup>` 里的业务逻辑必须原样保留**：API 调用、store 调用、路由跳转、表单校验、分页/筛选/上传等一律不动。可以新增纯展示用的 `computed` / 常量，或为了新模板调整 `ref` 的初值，但不得改变数据流与接口行为。
4. **不要删功能**：现有页面上的每个交互（加购、选规格、收藏、筛选、排序、分页、弹窗、抽屉、批量删除、状态切换、图片上传、规格组编辑、套餐项目勾选等）都必须保留。
5. 改完必须自检：确保修改后的 `.vue` 单文件可正常编译，全部通过后再交付。
6. 文案全部简体中文；统一使用「商品 / 护理套餐 / 护理师 / 上门服务 / 收货地址」等项目词汇。
7. 不得写「TODO / 示例数据」占位文案；页面必须对接真实接口。

## 1. 新设计语言（必须遵守）

### 核心原则
- **少装饰、强层级**。颜色只用于「行动（按钮/价格）」与「状态」；层级靠 **字重、字号、1px 细线、留白** 建立。
- **禁止**：大面积渐变、发光光斑（blob）、贴纸（sticker）、浮动徽标叠徽标、彩色胶囊按钮排排坐、超过 1 层的阴影、纯装饰性的圆形色块、`transform: translateY(-6px)` 这类夸张悬浮。
- **禁止**「紫色渐变 AI 模板」「玻璃拟态卡片」「居中大标题 + 三列 icon 卡片」套路。
- 圆角收敛：卡片 `var(--radius-lg)`(16px)，按钮/输入 `var(--radius-sm)`(8px)，标签 `var(--radius-xs)`(6px)。**不要全站胶囊圆角**（头像、开关、极少量的筛选 chip 除外）。
- 阴影极轻：默认无阴影，只有 hover 用 `var(--shadow-sm)`。

### 变量（`src/styles/tokens.css`，直接用 `var(--x)`）
```
中性：--c-bg #faf6f1  --c-bg-soft #f3ece4  --c-surface #fff  --c-surface-2 #fdfbf8
      --c-ink #1c1613  --c-ink-2 #4e423b  --c-muted #8c7f76  --c-faint #b3a79d
      --c-line #e8dfd5  --c-line-strong #d9cbbf
主色：--c-primary #e0552b  --c-primary-strong #c4431c  --c-primary-soft #fbe6dd  --c-primary-tint #fdf3ee
辅色：--c-accent #2f6b5e  --c-accent-soft #e4efea  --c-accent-deep #1c443c   （护理 / 服务语境）
语义：--c-sun #c98a1e / --c-sun-soft   --c-danger #d64545 / --c-danger-soft
      --c-success #2e8b5f / --c-success-soft   --c-info #4a6b8a / --c-info-soft
圆角：--radius-xl 20  --radius-lg 16  --radius 12  --radius-sm 8  --radius-xs 6
阴影：--shadow-xs / --shadow-sm / --shadow-md / --shadow-lg
字体：--font-sans / --font-display / --font-serif
尺度：--header-h 64px  --page-max 1280px  --sidebar-w 224px
```
**主色只用在关键行动上**：主按钮、价格、当前选中态。页面里大面积的色块请用 `--c-bg-soft` / `--c-surface` / `--c-accent-soft`。

### 全局工具类（`src/styles/global.css`，已就绪，直接用）
- `.page-container`（max 1280，左右 32px）、`.section`（上下 72px）、`.section-tight`
- `.section-head`（左标题右动作） + `.section-eyebrow`（11.5px 大写引导词）/ `.section-title`（30px/800，内部 `<em>` 用主色）/ `.section-sub` / `.head-link`（下划线文字链接）
- `.page-head`（列表页/详情页顶部标题区：`.crumb` 面包屑 + `h1` + `p`）
- 按钮：`.btn` + `.btn-primary` / `.btn-dark` / `.btn-accent` / `.btn-ghost` / `.btn-soft` / `.btn-text`；尺寸 `.btn-sm`(34) / `.btn-lg`(50)；`.btn-block`
- 标签：`.pill` + `.pill-primary|accent|sun|success|danger|info|ink|muted|line`
- `.dot`（状态点，`.on` / `.warn` / `.off`）
- `.card`、`.panel` + `.panel-head` + `.panel-body`、`.divide-list`
- `.price`（`<small>¥</small><strong>89</strong>`）、`.num`（tabular 数字）、`.empty-line`
- 响应式断点：≤1024 / ≤768 / ≤640，主布局不得横向溢出。

### 排版
- 页面主标题 28–34px / 800 / `letter-spacing: -0.02em`；区块标题 20–24px / 800；卡片标题 15–17px / 700–800；正文 13.5–14px / 400–500；辅助信息 12–12.5px / `--c-muted`。
- 数字一律 `font-variant-numeric: tabular-nums`。
- 英文点缀才用 `var(--font-serif)` 斜体，克制使用。

### 图片
- 路径必须 `/images/xxx.jpg`（`frontend/public/images` 下，共 38 张，**不要写外链**）。
- 列表/卡片图统一 `aspect-ratio` + `object-fit: cover` + `loading="lazy"`；hover 缩放不超过 `scale(1.04)`。

### Element Plus
- 直接用 `<el-table>` / `<el-dialog>` / `<el-form>` / `<el-pagination>` 等，主题已由 tokens 覆盖。
- **表格操作列**：用 `el-button link type="primary"` / `link type="danger"` 这类文字按钮，或 `.btn-text`；不要给每个操作套彩色实心/描边胶囊。
- 状态列：优先「圆点 + 文字」或 `.pill` 语义色，不要用大色块。
- 空态用 `@/components/EmptyState.vue`（props: `title` `desc` `image` `actionText`，emit `action`）。

## 2. 用户端页面语气

- 像一本宠物生活杂志：克制、留白、图片说话。
- 首屏（Home）**不要**做成「居中大标题 + 按钮 + 三列卡片」。用左右分栏：左侧文案（eyebrow + 大标题 + 一句说明 + 两个按钮 + 一行数据），右侧一张大图（可用 `/images/hero-ragdoll.jpg`），图上最多压 **一个** 轻量信息条。
- 商品卡/套餐卡统一用 `@/components/ProductCard.vue` / `@/components/ServiceCard.vue`（**不要改它们**，也不要自己再写一套卡片）。
- 列表页：左侧分类筛选（纯文字列表 + 计数，当前项用主色文字 + 左侧 2px 竖线），右侧商品网格；顶部用 `.page-head`。
- 详情页：左图右信息，规格选择用「描边方块，选中为墨色实心」，价格用 `.price`，主行动按钮只有一个。
- 购物车/结算/订单：两栏布局（左内容右 sticky 摘要），摘要用 `.panel`；金额用 `.price`；订单状态用 **进度条 + 步骤文字**。

## 3. 管理端页面语气

- 安静的专业后台：白底卡片、1px 细线、中性灰为主，主色只用于「主操作」和「选中态」。
- 页面顶部：`.page-head` 风格的标题区（标题 + 一句说明 + 右侧主操作按钮），不要大块橙色渐变横幅。
- 统计卡片：数字大（28–32px / 800 / tabular）、标签小、**无装饰色块**，用 1px 描边卡片；最多在数字旁放一个 11px 的趋势/说明文字。
- 筛选区：放在表格卡片内顶部，横向排列输入框 + 查询/重置按钮（`.btn-ghost` / `.btn-primary` `.btn-sm`）。
- 表格：表头 12px 灰色、斑马纹不要、行 hover 用 `--c-surface-2`；金额右对齐；长文本省略；操作列文字按钮。
- Tab 切换（如订单状态）：用细线 Tab 或 `.pill-line` 列表，选中态用墨色实心，不要五颜六色。
- 弹窗/抽屉：保持现有字段与校验，仅调整排版与间距。

## 4. 自检清单（提交前逐条确认）
- [ ] 没有大面积渐变 / 光斑 / 贴纸 / 装饰色块
- [ ] 圆角、按钮、标签都用的新变量，没有自造胶囊风
- [ ] 主色只出现在主按钮、价格、选中态上
- [ ] 原有交互一个不少，接口调用未改
- [ ] 1440px 与 390px 下不横向溢出
- [ ] `check-sfc.mjs` 全部 OK
