# 友喵 YOUMIAO · 宠物护理商城

> 本项目为**个人学习项目**，仅用于学习与技术实践，不作商业用途。

基于 Spring Boot + Vue 3 的宠物护理商城，包含用户端（宠物好物 / 护理套餐 / 购物车 / 下单 / 订单）与管理端（商品 / 套餐 / 分类 / 订单 / 用户 / 员工）。支付为演示环境模拟支付，用户登录使用手机号 + 演示验证码。

## 技术栈

- **后端**：Spring Boot 4、MyBatis、MySQL、Redis、JWT、Druid、Springdoc
- **前端**：Vue 3、Vite、Element Plus、Pinia、Axios
- **界面主题**：默认日间冷白 + 湖蓝主色，支持切换深色护眼主题（黛青 + 香槟金）

## 目录结构

```
youmiao/
├── youmiao-common/   # 通用工具、常量、异常、JWT、统一返回结果
├── youmiao-pojo/     # Entity / DTO / VO
├── youmiao-server/   # 后端服务（端口 8080）
├── frontend/         # 前端 Vue 3 项目（端口 5173）
│   ├── src/          # 用户端与管理端源码
│   └── public/       # 静态图片资源
└── db/               # 数据库初始化脚本（pet_mall.sql）
```

## 快速启动

前置环境：JDK 17+、Maven 3.9+、MySQL 8、Redis、Node 18+。

1. **初始化数据库**（库名 `pet_shop`，脚本内含表结构与演示数据）：

   ```bash
   mysql -uroot -p < db/pet_mall.sql
   ```

   默认数据库配置见 `youmiao-server/src/main/resources/application-dev.yml`（`root / 123456`），如不一致请自行修改。

2. **启动 Redis**（默认 `localhost:6379`）：

   ```bash
   redis-server redis.conf
   ```

3. **启动后端**（端口 8080）：

   ```bash
   mvn -DskipTests clean package
   java -Dfile.encoding=UTF-8 -jar youmiao-server/target/youmiao-server-1.0-SNAPSHOT.jar
   ```

   也可直接运行启动类 `com.youmiao.YouMiaoApplication`。接口文档：`http://localhost:8080/doc.html`。

4. **启动前端**（端口 5173）：

   ```bash
   cd frontend
   npm install
   npm run dev
   ```

   - 用户端：`http://localhost:5173/user/home`
   - 管理端：`http://localhost:5173/admin/login`

## 演示账号

| 端 | 账号 | 密码 / 验证码 |
| --- | --- | --- |
| 用户端 | 手机号 `13800138000` | 验证码 `123456`（任意 1 开头 11 位手机号可自动注册登录） |
| 管理端 | `admin` | `123456` |

## 其他说明

- 所有演示手机号、身份证号、地址、订单均为虚构测试数据。
- 图片素材来自 Unsplash，仅用于项目演示。
- 图片上传保存在本地 `./uploads` 目录，通过 `/uploads/**` 访问。
