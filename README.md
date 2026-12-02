<div align="center">

# **省钱兄JAVA国际图文交友三端开源系统（JAVA + Uni-app + Vue2）**

**服务端 · 管理端 · 用户端**

[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)
[![JDK](https://img.shields.io/badge/JDK-1.8-orange.svg)](server/pom.xml)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.1.8-6DB33F.svg)](server/pom.xml)
[![Vue](https://img.shields.io/badge/Vue-2.5-42b883.svg)](admin/package.json)
[![uni-app](https://img.shields.io/badge/uni--app-用户端-2b9939.svg)](user/uniapp-video_jiaoyougjh-cf51ad901d69d493c582278e9f7191a60d10dea9/manifest.json)

八年沉淀，分批次开源由 AI 辅助开发的系统源码。  
开源为生态，服务才是根基。欢迎各位开发者一同交流。

</div>

---
⭐ 如果觉得项目不错，请点击右上角 Star 收藏支持！您的 Star 是我们持续开源迭代的最大动力！

## **1. 项目简介**

**省钱兄JAVA国际图文交友三端开源系统**是一套面向图文征友、动态和即时沟通的社交业务系统，采用前后端分离架构，服务端、管理端、用户端全套代码开源。

服务端基于 **Spring Boot 2.1.8**（**Java 8**）构建，负责接口、数据库，以及支付、短信、文件上传和实时消息。启动后控制台会打印「视频交友项目启动成功」。
管理端基于 **Vue 2.5** 与 **Element UI** 开发，窗口标题是「码兄一对一国际交友系统」。工作人员在电脑浏览器里管理用户和征友资料、审核认证与动态、配置礼物和充值，并填写微信、支付宝、PayPal、Stripe、短信等参数。
用户端基于 **uni-app**（Vue 2）开发，应用名是「JiaoYou」，覆盖 H5、App 与小程序。底部五个栏目是 **首页**、**动态**、**视频特惠**、**消息**、**我的**。用户可以按推荐、附近、新人、高颜浏览征友，按年龄和性别筛选，发布图文动态，收发消息和礼物；也可以切换语言，用手机号或邮箱登录。

本仓库为服务端、管理端、用户端全套源码。仓库初始数据里的用户端 H5 域名是 [https://spjy.xianmxkj.com](https://spjy.xianmxkj.com)。用户端源码 [`common/config.js`](user/uniapp-video_jiaoyougjh-cf51ad901d69d493c582278e9f7191a60d10dea9/common/config.js) 里当前写的接口是 [https://spjygj.xianmxkj.com/sqx_fast](https://spjygj.xianmxkj.com/sqx_fast)。管理端请求地址写在 [`admin/src/utils/httpRequest.js`](admin/src/utils/httpRequest.js)，当前是 [https://spjygjadmin.xianmxkj.com/sqx_fast](https://spjygjadmin.xianmxkj.com/sqx_fast)。

- **官方网站开源计划**：[https://www.xiansqx.com](https://www.xiansqx.com)
- **线上 H5**：[https://spjy.xianmxkj.com](https://spjy.xianmxkj.com)
- **Gitee 仓库**：[https://gitee.com/maxiaodong1996/sqx-gjtuwenjiaoyou.git](https://gitee.com/maxiaodong1996/sqx-gjtuwenjiaoyou.git)
- **GitHub 仓库**：[https://github.com/yuyang7816/sqx-gjtuwenjiaoyou.git](https://github.com/yuyang7816/sqx-gjtuwenjiaoyou.git)

## **2. 移动端界面预览**

截图来自本仓库初始数据里配置的线上 H5（`https://spjy.xianmxkj.com`），按手机视口截取。未登录时「我的」显示登录入口。下面是动态、征友详情、消息和我的。

<div align="center">

| 动态 | 征友详情 | 消息 | 我的 |
| :---: | :---: | :---: | :---: |
| <img src="https://spjy.xianmxkj.com/file/uploadPath/2026/11/13/15b1df44d9ebcf18fdf415e6769517e3.png" width="160" alt="动态" /> | <img src="https://spjy.xianmxkj.com/file/uploadPath/2026/11/13/64f9895dc8d9398df4552616122c3d86.png" width="160" alt="征友详情" /> | <img src="https://spjy.xianmxkj.com/file/uploadPath/2026/11/13/821fbaa692c283a75f0a1fb87b4a7e01.png" width="160" alt="消息" /> | <img src="https://spjy.xianmxkj.com/file/uploadPath/2026/11/13/2b1e33202c2cff25b5db437b08a76501.png" width="160" alt="我的" /> |

</div>

## **3. 开源说明**

> **【省钱兄科技｜开源计划启动】**
>
> 八年沉淀，我们将分批次开源全套由 AI 辅助开发的系统源码。  
> 本项目采用 **Apache 2.0** 许可协议，源码供学习、技术研究、商业使用、二次开发与参考使用。  
> **开源为生态，服务才是根基；** 欢迎各位开发者一同交流。

## **4. 快速开始**

建议顺序：**先服务端，再管理端，最后用户端。** 要登录本机数据、审核征友和动态，需要服务端已经启动，并且管理端、用户端的接口地址改到这台服务端。

**说明：** 管理端目录 **`admin`** 克隆或下载后要先执行一次 `npm install`，再启动开发命令。用户端用 HBuilderX 打开下面这一层目录运行，工程里没有 `npm run dev:h5` 这类脚本。一步一步的点击说明在 [docs](docs/服务端-运行教程.md)。

### **4.1 服务端**

安装 **JDK 8**、**Maven**、**MySQL**（5.7 或 8.0，字符集 `utf8mb4`）。新建数据库 `shipinjiaoyou-gj`，导入 [`server/db/shipinjiaoyou.sql`](server/db/shipinjiaoyou.sql)。这一份脚本里已经包含用户、征友、动态、消息、礼物、菜单等表和初始数据，但不会自动建库。

[`server/src/main/resources/application.yml`](server/src/main/resources/application.yml) 里 `spring.profiles.active` 当前是 **`prod`**。本地运行请改成 **`dev`**，实际连库读的是 [`application-dev.yml`](server/src/main/resources/application-dev.yml)。把其中的地址、`username`、`password` 改成你自己的 MySQL。示例文件写的是 `127.0.0.1:3308/shipinjiaoyou-gj`，用户名 `root`。库名或端口如果和你的环境不一样，这里要一起改。不要把 `application-prod.yml` 里的线上账号抄到文档或公开仓库之外的地方再扩散。

当前这份配置里 Redis 是关闭的（`spring.redis.open` 与 `sqx.redis.open` 都是 `false`），按现有配置启动时可以不先开 Redis。以后若把开关改成 `true`，再启动本机 `6379`。

在 `server` 目录用 Maven 启动，或用 IDEA 运行启动类 `com.sqx.SqxApplication`。默认 **端口 8380**，上下文路径 **`/sqx_fast`**。控制台出现「视频交友项目启动成功」即表示起来了。接口注解是 Swagger 2，静态页在 `server/src/main/resources/static/swagger/`，可试 `http://127.0.0.1:8380/sqx_fast/swagger/index.html`。

导入脚本后的管理端初始账号是 `admin`，初始密码是 `123456`。

### **4.2 管理端**

安装 **Node.js 18**。进入 `admin` 目录，**首次运行前**安装依赖并启动：

```bash
cd admin
npm install
npm run dev
```

开发服务端口是 **8001**。浏览器打开 `http://127.0.0.1:8001`，窗口标题为「码兄一对一国际交友系统」。账号 `admin`，密码 `123456`。

本机联调时，把 [`admin/src/utils/httpRequest.js`](admin/src/utils/httpRequest.js) 里 `adornUrl`、`adornUrlUp`、`adornUrlUpImg` 的返回地址改成 `http://127.0.0.1:8380/sqx_fast/`，`adornWss` 改成你的 WebSocket 地址。文件里现在写死的是线上管理端域名。[`admin/static/config/index.js`](admin/static/config/index.js) 的 `baseUrl` 也是同一套线上地址，打包或直接读这份配置时要一起改。[`admin/config/index.js`](admin/config/index.js) 的开发代理默认也指向线上，只有请求走 `/sqx_fast` 代理时才需要改 `proxy.target`。页面技术是 **Vue 2.5.16**、**Element UI 2.8.2**、**Webpack 3**。`npm run dev` 已带 `NODE_OPTIONS=--openssl-legacy-provider`，给 Node 18 用。

### **4.3 用户端**

安装 **HBuilderX**。用「文件 → 打开目录」选中 **`user/uniapp-video_jiaoyougjh-cf51ad901d69d493c582278e9f7191a60d10dea9`** 这一层（里面能看到 `pages.json`、`manifest.json`），不要选整个三端根目录。然后「运行 → 运行到浏览器」。

`package.json` 里只有依赖，没有 `dev:h5` 脚本，所以不要在这个目录执行 `npm run dev:h5`。应用名是「JiaoYou」，见 `manifest.json`。打开后底部应能看到 **首页、动态、视频特惠、消息、我的**。

接口地址在 [`common/config.js`](user/uniapp-video_jiaoyougjh-cf51ad901d69d493c582278e9f7191a60d10dea9/common/config.js)。现在生效的是线上地址。连本机时，把文件顶部的 `ROOTPATH` 系列改成注释里那种写法，端口用 **8380**：

- 接口：`http://127.0.0.1:8380/sqx_fast`
- 客服 WebSocket：`ws://127.0.0.1:8380/sqx_fast/websocket/`
- 聊天 WebSocket：`ws://127.0.0.1:8380/sqx_fast/chatSocket/`

界面组件是 **uView UI 2.0.36**。首页要先拿到经纬度才会拉征友列表；浏览器拿不到定位时，列表会是空的，这是页面逻辑，不是接口没写。

微信小程序、支付宝小程序、抖音小程序需各自的开发者工具，并在 `manifest.json` 里换成你自己的 AppId。App 端还接了 Google 登录、Apple 登录、PayPal 和 Stripe，密钥要换成你自己的。

## **5. 文档**

| 文档 | 内容 |
|---|---|
| [服务端运行教程](docs/服务端-运行教程.md) | 安装 JDK、建库、导入脚本、改成 dev、怎样算启动成功 |
| [管理端运行教程](docs/管理端-运行教程.md) | 安装 Node、把接口改到本机、`npm run dev`、登录后台 |
| [用户端运行教程](docs/用户端-运行教程.md) | 用 HBuilderX 打开用户端目录，把接口从线上改到本机 |
| [服务端功能说明](docs/服务端-功能说明.md) | 端口、登录方式、征友、动态、消息、支付各自做什么 |
| [管理端功能说明](docs/管理端-功能说明.md) | 左侧菜单、用户、征友、动态、礼物、充值每个页面能做什么 |
| [用户端功能说明](docs/用户端-功能说明.md) | 五个底部栏目、征友详情、动态、消息、充值和支付 |

## **6. 目录结构**

```text
.
├── server/                  服务端。Spring Boot，启动类 com.sqx.SqxApplication
│   ├── db/
│   │   └── shipinjiaoyou.sql
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/sqx/    启动类，以及 app、talk、chat、gift、pay 等业务包
│       └── resources/       application.yml、mapper、swagger 静态页
├── admin/                   管理端。Vue 2 + Element UI + Webpack，开发端口 8001
├── user/
│   └── uniapp-video_jiaoyougjh-cf51ad901d69d493c582278e9f7191a60d10dea9/
│                            用户端。uni-app，应用名「JiaoYou」
├── docs/                    三端运行教程和功能说明，移动端预览图在 docs/images
├── LICENSE
└── README.md
```

## **7. 核心特性与技术栈**

### **7.1 产品能力**

**用户端**

- **首页**：搜索，以及推荐、附近、新人、高颜。可以按年龄、性别筛选。点进用户看征友详情，再私信或发起语音、视频。未拿到定位时列表为空。
- **动态**：推荐、关注、附近。可以发布图文动态，点赞和评论。
- **视频特惠**：偏好用户列表，底部栏名称是「视频特惠」。
- **消息**：互动信息、打赏信息、系统通知、官方公告、在线客服，以及会话列表。聊天走 WebSocket。
- **我的**：登录入口、关注、粉丝、谁看过我、收益、金币、征友资料、实名认证、动态管理、礼物记录、邀请好友、客服、团队、帮助中心、意见反馈、设置。右上角可以切换语言。
- **登录与支付**：手机号、邮箱，区号选择，注册和找回密码。App 端还有 Google、Apple。支付侧有微信、支付宝、PayPal、Stripe，密钥在管理端或配置里自行填写后才会真正拉起。

**管理端**

导入脚本后，左侧能看到这些入口（以数据库菜单为准）：

- **用户与内容**：用户中心、征友列表、认证管理、动态管理、评价中心、违规记录、注销信息。
- **交易**：财务中心、充值管理、礼物管理。
- **运营**：消息中心、首页装修、系统配置。
- **系统**：数据中心、安全中心、日志管理、系统管理（管理员、角色、菜单）。

菜单存在数据库里。导入的是脚本中的初始菜单，后台改过菜单后，以库里的为准。

### **7.2 服务端**

| 类别 | 技术 | 版本 | 用来做什么 |
|---|---|---|---|
| 语言 | **Java** | **1.8** | 整个服务端。按 `pom.xml` 使用 JDK 8 |
| 框架 | **Spring Boot** | **2.1.8** | 提供接口，端口 `8380`，路径 `/sqx_fast` |
| 构建 | **Maven** | 3.6 及以上 | 下载依赖、编译、启动 |
| 数据库 | **MySQL** | 5.7 或 8.0 | 业务数据。库名 `shipinjiaoyou-gj`，脚本是 `db/shipinjiaoyou.sql` |
| 数据库访问 | **MyBatis-Plus** | 3.2.0 | 读写表 |
| 连接池 | **Druid** | 1.1.10 | 管理数据库连接 |
| 缓存 | **Redis** | 可选 | 当前 `application.yml` 里是关闭的 |
| 管理端登录 | **Apache Shiro** | 1.6.0 | 后台账号、角色、菜单权限 |
| 用户端登录 | **JWT** | 配置在 `application.yml` | 用户登录后的凭证 |
| 接口文档 | **Swagger** | 2.7.0 | 静态页在 `resources/static/swagger/` |
| 对象存储 | **阿里云 OSS**、**腾讯云 COS**、**七牛** | 可选 | 不填密钥时，按上传接口的实现处理文件 |
| 实时通信 | **Spring WebSocket**、**腾讯云 TRTC** | WebSocket 5.1.2 | 客服、聊天、活动房间 |

### **7.3 管理端**

| 类别 | 技术 | 版本 | 用来做什么 |
|---|---|---|---|
| 运行环境 | **Node.js** | 18 | 安装依赖、启动开发网站 |
| 页面框架 | **Vue** | 2.5.16 | 后台每一个页面 |
| 构建 | **Webpack** | 3.6 | 开发时热更新，默认端口 `8001` |
| 界面组件 | **Element UI** | 2.8.2 | 表格、表单、弹窗、菜单 |
| 页面跳转 | **Vue Router** | 3.0.1 | 登录页和各业务页的地址 |
| 状态 | **Vuex** | 3.0.1 | 记住登录状态和菜单 |
| 请求 | **Axios** | 0.17 | 把操作发给服务端 |
| 图表 | **ECharts** | 5.4.3 | 数据统计页上的图 |

### **7.4 用户端**

| 类别 | 技术 | 版本 | 用来做什么 |
|---|---|---|---|
| 框架 | **uni-app**（Vue 2） | `manifest.json` 里 `vueVersion` 为 2 | 同一套页面可运行到浏览器、App、小程序 |
| 开发工具 | **HBuilderX** | 正式版 | 编译并运行到 Chrome 或各端开发者工具 |
| 界面组件 | **uView UI** | 2.0.36 | 按钮、输入框、选项卡、弹窗 |
| 状态 | **Vuex** | 4.1 | 记住登录和页面状态 |
| 音视频 | **TRTC SDK** | 5.8.2 | 语音、视频通话 |
| 应用名 | JiaoYou | 1.0.6，见 `manifest.json` | 底部栏目：首页、动态、视频特惠、消息、我的 |

## **8. 开源协议**

<div align="center">

本仓库使用 **Apache License 2.0**

全文见 [LICENSE](LICENSE)

</div>

## **9. 社区与支持**

运行、二次开发或商务合作，可以联系 **省钱兄科技**。

使用过程中如果接口起不来、页面打不开，先按本文 **4. 快速开始** 排查：服务端是否已改成 `dev` 并连上自己的库，管理端和用户端是否还在请求线上域名。短信、微信、支付宝、PayPal、Stripe 等密钥需要自行申请，并在管理端系统配置中填写。仍解决不了时，可通过官方渠道说明你的环境和报错。

当前项目正在测试中，如遇到 BUG，可自行修复或者留言反馈，我们将第一时间进行版本迭代。  
欢迎一起交流学习。开源是把源码开放出来，具体落地、定制和长期维护仍由服务来承接。

<div align="center">

<img src="docs/images/community-qr.jpg" alt="省钱兄科技二维码" width="220" />

**省钱兄科技**

</div>
