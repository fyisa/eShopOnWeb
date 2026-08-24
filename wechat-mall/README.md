# eShop 微信小程序商城

独立的微信小程序商城，后端使用 **Spring Boot 3 + Spring Data JPA + Spring Security JWT + H2**。浏览、加购、登录和下单走同一套 REST API。

```
wechat-mall/
  server/         Spring Boot 后端（端口 8080）
  miniprogram/    原生微信小程序（WXML / WXSS / JS）
  preview/        浏览器 H5 预览（方便不安装开发者工具时验证）
```

## 启动后端

需要 JDK 21 和 Maven：

```bash
cd wechat-mall/server
mvn test
mvn spring-boot:run
```

启动后：

- API：http://127.0.0.1:8080/api/health
- H2 控制台：http://127.0.0.1:8080/h2-console（JDBC URL 为 `jdbc:h2:file:./data/mall`）
- 商品图片：http://127.0.0.1:8080/images/products/1.png

演示账号：

- 用户名 `13800138000`
- 密码 `123456`

## 主要接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/home` | 首页 Banner、热销、上新 |
| GET | `/api/categories` | 分类 |
| GET | `/api/products` | 商品分页，支持 `categoryId`、`keyword` |
| GET | `/api/products/{id}` | 商品详情 |
| POST | `/api/auth/login` | 登录，返回 JWT |
| POST | `/api/auth/register` | 注册 |
| GET | `/api/cart` | 服务端购物车（需登录） |
| POST | `/api/orders` | 下单（需登录） |
| GET | `/api/orders` | 订单列表 |

小程序购物车默认存在本地，结算时带 JWT 调用 `/api/orders`。

## 打开微信小程序

1. 安装[微信开发者工具](https://developers.weixin.qq.com/miniprogram/dev/devtools/download.html)
2. 导入目录 `wechat-mall/miniprogram`
3. 使用测试号 / `touristappid`
4. 关闭域名校验（详情 → 本地设置 → 不校验合法域名）
5. 确认后端已启动

本地 API 地址在 `miniprogram/utils/config.js`：`http://127.0.0.1:8080/api`。

## 浏览器预览

```bash
cd wechat-mall/preview
python3 -m http.server 4173
```

打开 http://127.0.0.1:4173 ，可在手机框里走完首页 → 详情 → 加购 → 登录 → 下单。

## 小程序页面

- 首页：搜索、Banner、分类入口、热销 / 上新
- 分类：左侧类目 + 商品列表
- 商品详情：加购、立即购买
- 购物车：数量、全选、结算
- 确认订单：收货信息 + 提交
- 订单列表 / 详情：状态、取消
- 我的 / 登录
