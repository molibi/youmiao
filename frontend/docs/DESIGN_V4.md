# 友喵 YOUMIAO · UI 双主题设计（日间 + 护眼）

> 起因：v3 的「纯白 #fff + 高饱和湖蓝 #0077be」看久了刺眼；参考米哈游官网与原神官网做了深色「黛夜 · 鎏金」。
> 最终形态：**两套主题共存、随时切换**——日间（冷白 · 电光青，默认）与护眼（黛夜 · 鎏金，深色）。

## 1. 主题机制

| 项 | 说明 |
| --- | --- |
| 状态载体 | `<html class="dark">`（同时驱动 Element Plus 官方暗色变量） |
| 默认 | 日间主题（无 `.dark` 类） |
| 持久化 | `localStorage["youmiao_theme"]`，值 `light` / `dark`，无记录按日间 |
| 防闪烁 | `index.html` `<head>` 内联脚本在首屏渲染前读取偏好并加类 |
| 逻辑 | `src/composables/useTheme.js`（`theme`、`setTheme`、`toggleTheme`、`initTheme`），`main.js` 挂载前调用 |
| 开关 | `src/components/ThemeToggle.vue`：图标按钮（默认）+ `with-label` 胶囊（登录页）；已放入用户端导航、用户端登录页右上、管理端顶栏、管理端登录页右上 |
| 图标语义 | 日间显示「月亮 · 护眼模式」，护眼显示「太阳 · 日间模式」，表示点击后进入的模式 |

## 2. 配色变量（`src/styles/tokens.css`）

| 角色 | 日间（默认） | 护眼（`html.dark`） |
| --- | --- | --- |
| 纸面 / 深雾 | `#ffffff` / `#f2f6f9` | `#0e1a22` / `#0b161d` |
| 卡片面 / 抬升面 | `#ffffff` / `#f7fafc` | `#152731` / `#1b303b` |
| 主文字 / 次文字 | `#0b1a2a` / `#33475b` | `#ede4d3` / `#c5bdac` |
| 细线 / 强线 | `#e4ecf2` / `#cbd9e4` | `rgba(231,214,178,.12)` / `.24` |
| 主色（行动 / 选中 / 重音） | `#0077be` 湖蓝 | `#d8b679` 香槟金 |
| 主色底上的文字 `--c-on-primary` | `#ffffff` | `#1a1409` |
| 辅助点缀 | `#00b8e6` 电光青 | `#6fd0e0` 湖青 |
| 价格 / 优惠 | `#ff4d2e` 朱橙 | `#e98c62` 暖珊瑚 |
| 语义色 | 绿 `#12936a` / 红 `#e0483c` / 金 `#e0961a` / 蓝 `#3f76a8` | 绿 `#7cc4a1` / 红 `#e07a6c` / 金 `#e0b56a` / 蓝 `#7fa9cf` |

除色板外，悬浮卡、轮播控件、页眉、页脚、滚动条、加载遮罩、Logo 猫脸等都有成对的 `--c-*` 语义 token（`--c-glass-*`、`--c-ctrl-*`、`--c-header-*`、`--c-footer-*`、`--c-scrollbar`、`--c-loading-mask`、`--c-logo-light-*` 等），组件 CSS 只引用 token，两套主题自动切换。

## 3. Element Plus

- `main.js` 引入 `element-plus/theme-chalk/dark/css-vars.css`；
- `tokens.css` 在 `:root` 写日间 `--el-*`（主色及派生色阶、底/字/线/填充），在 `html.dark` 写护眼版全套（色阶按深底混合计算）；
- 按钮、输入、弹窗、抽屉、表格、分页、下拉、消息、加载遮罩均随主题切换。

## 4. 已验证场景

- 日间：登录（桌面 / 移动）、首页、宠物好物、管理端登录
- 护眼：登录、首页（整页）
- 真实后端数据 + 登录态截图见 `output/youmiao-ui-dual/`
- `npm run build` 通过
