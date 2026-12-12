<div align="center">
  <img alt="WLDOS" src="http://gitee.com/wldos/wldos-cms/raw/master/modules/wldos-platform/src/main/resources/resources/store/logo.png" width="100" height="100">
  <h1>WLDOS-CMS 内容管理系统</h1>
  <p><strong>多站点内容创作、发布与门户运营</strong></p>
  <p>
    <a href="https://demo.wldos.com/product/trial?scenario=cms-portal">在线演示</a> ·
    <a href="#quick-start">快速开始</a> ·
    <a href="#community">加入社区</a> ·
    <a href="README.EN.md">English</a>
  </p>
  <p>
    <img src="https://img.shields.io/badge/WLDOS--CMS-V3.0.6.0-deepskyblue.svg" alt="version">
    <img src="https://img.shields.io/badge/SpringBoot-2.7-green.svg" alt="springboot">
    <img src="https://img.shields.io/badge/React-17-blue.svg" alt="react">
    <img src="https://img.shields.io/badge/License-Apache%202.0-blue.svg" alt="license">
    <a href="https://gitee.com/wldos/wldos-cms/stargazers"><img src="https://gitee.com/wldos/wldos-cms/badge/star.svg?theme=dark" alt="gitee star"></a>
    <a href="https://github.com/wldos/wldos-cms/stargazers"><img src="https://img.shields.io/github/stars/wldos/wldos-cms?style=flat&logo=github" alt="github star"></a>
  </p>
</div>

---

## 愿景与价值

WLDOS-CMS 在 WLDOS 支撑平台之上，提供内容创作工作台、发布治理与门户展示能力，并继承多租户、多站点与插件扩展体系。

- **单实例**：动态单体架构 + 插件热插拔，业务与运营能力可运行期扩展
- **多实例**：服务网格 / sidecar 方向的协同机制，支撑规模化部署与分工
- **结果导向**：用工程化方式把内容业务做成可持续演进的能力网络

## 核心能力

| 能力 | 说明 |
|------|------|
| **创作工作台** | `/space` 作品与章节编辑、草稿、排序、发布与权益配额 |
| **内容治理** | 管理端维护作品 / 章节 / 信息，可发现性、审核与数据权限 |
| **门户与检索** | 站点首页、分类、全文/混合检索、文档库 `/doc` |
| **互动** | 评论、收藏（前端门户与管理端审核） |
| **采集入库** | 采集内容与规则管理（对接 CMS 发布模型） |
| **多租户 · 多站点** | 依托支撑平台隔离租户与域名站点 |
| **系统管理** | 用户 / 组织 / 权限 / 资源等（`wldos-platform`） |

<a id="quick-start"></a>

## 快速开始

**开发环境**：JDK 8+、Maven 3.6+、MySQL 5.7+ / MariaDB（建议 8.0+）、Node.js + Yarn。

### Maven 启动（推荐）

```bash
# 1. 克隆（任选其一）
git clone https://gitee.com/wldos/wldos-cms.git
# git clone https://github.com/wldos/wldos-cms.git
cd wldos-cms

# 2. 配置数据库（必改）
# 编辑 wldos-web/src/main/resources/application-dev.properties
# 至少设置：database_host（如 localhost）、库名、username、password
# 默认驱动为 MariaDB JDBC（兼容 MySQL）

# 3. 启动后端（首次启动会自动执行 classpath:db/init.sql 初始化）
# 默认 -P dev：wldos-platform + wldos-cms
mvn clean install -pl com.wldos:wldos-web -am -DskipTests "-Dspring.profiles.active=dev" -P dev
mvn -pl com.wldos:wldos-web spring-boot:run "-Dspring.profiles.active=dev" -P dev

# 4. 启动前端（Yarn；锁文件为 yarn.lock。Node 21+ 已在 .yarnrc 设置 ignore-engines）
cd wldos-ui
yarn && yarn start

# 5. 访问 http://localhost:8000  账号：admin / admin
```

## 功能截图

<details>
<summary>点击展开截图</summary>

![CMS 门户与管理](wldos-web/store/dev/wldos-cms-portal.jpeg)
![系统管理](wldos-web/store/dev/wldos.jpeg)
![动态单体架构](wldos-web/store/dev/wldos2.0.jpeg)

</details>

<a id="community"></a>

## 技术交流

| 渠道 | 信息 |
|------|------|
| QQ 群 | 群一 792559964 · 群二 830355512 |
| 公众号 | 元悉世界（id: yuanxiyuzhou） |
| 开源站 | [www.wldos.org](https://www.wldos.org) |
| 仓库 | [Gitee](https://gitee.com/wldos/wldos-cms) · [GitHub](https://github.com/wldos/wldos-cms) |
| 问题反馈 | 请优先在 Gitee / GitHub Issues 提问 |

![元悉世界公众号](wldos-web/store/dev/元悉世界公众号.jpg)

---

## 详细文档

<details>
<summary>功能说明</summary>

### 功能说明

WLDOS 是软件家族：开发框架、云应用支撑平台，以及基于平台的业务系统。**本仓库为 WLDOS-CMS 开源代码**，包含 `wldos-cms` 与所依赖的 `wldos-platform`，需一并构建运行。

**开源版说明**：提供内容管理、创作发布与门户展示等 CMS 能力；**不包含**订单、支付、结算等商业插件模块（相关能力需商业版或插件扩展）。后台菜单中部分项（如媒体/页面/外观等）在开源版为占位路由，以本仓库实际页面与 API 为准。

动态单体架构（3.0）融合前后端分离与可扩展插件体系。示意：

#### CMS 门户与管理
![WLDOS CMS](wldos-web/store/dev/wldos-cms-portal.jpeg)

#### 支撑平台（系统管理）
![WLDOS支撑平台](wldos-web/store/dev/wldos.jpeg)

#### 动态单体架构
![WLDOS2.0动态单体](wldos-web/store/dev/wldos2.0.jpeg)

### 技术说明

**语言：** Java 8、React 17  
**框架：** Spring Boot 2.7.18（支持 Java 17，后期版本支持 Java 25）  
**ORM：** Spring Data JDBC 2.4.17；连接池 Hikari  
**前端：** React 17，Ant Design Pro V4.5（后期支持 React 18 / Ant Design Pro V5）  
**中间件：** Tomcat 9（可替换），Apache 或 Nginx  
**辅助：** 自带 cache、JWT、文件服务  
**兼容性：** 后端 JDK 1.8；前端现代浏览器（Chrome、Edge 等）

**应用架构：** 前后端分离，JWT 无状态认证；原生兼容 Spring Cloud，支持融入 service mesh。

**开源 CMS 已落地能力（对照代码）：**

| 层级 | 能力 |
|------|------|
| **后端 `wldos-cms`** | 管理端发布：`/admin/cms/pub`（作品 book、章节 chapter、信息 info）；创作工作台 `SpaceController`（`space/*`）；门户内容路由 `ProductController`（`content-*` 等）；供求信息 `InfoController`；文档库 `DocController`（`/doc`）；评论与审核；检索运维 `/admin/cms/search`；站点内容克隆 `DomainCloneAdminController`；可发现性 `visibility_scope` |
| **前端 `wldos-ui`** | 创作 `book/`、`/space/book`；门户 `home/`、`search/`、`book/detail`、`book/read`；文档 `doc/`；管理 `sys/book`、`sys/article`、`sys/info`、`sys/comment`、`sys/collector` |
| **依托 platform** | 租户、多域、RBAC、分类标签、文件服务等系统管理能力 |

作品类型覆盖文集、文章、图片、音视频、信息、页面、文档及多种扩展主类型（见 `PubTypeEnum`）。供求信息模块注明为**线下交易**，非在线支付链路。

### 开源版与商业版差异

| 能力 | 本仓库（开源 CMS） | 商业版 / 商业插件 |
|------|-------------------|------------------|
| 创作工作台、发布治理、门户展示、检索、文档库 | ✅ 源码在 `wldos-cms` / `wldos-ui` | ✅ |
| 评论、收藏、采集入库、站点内容克隆 | ✅ | ✅ |
| 多租户、多站点、RBAC（`wldos-platform`） | ✅ 随 CMS 依赖一并构建 | ✅ |
| 在线支付、订单、结算、付费墙与交付闭环 | ❌ 未随仓发布 | ✅（如商店/订单等商业模块） |
| 发布助手、多渠道一键分发等扩展 | ❌ 前端为占位/stub | ✅ |
| 后台菜单：媒体中心、单页、话题、外观、部分插件配置等 | ⚠️ 路由占位（`./sys/category`），无独立开源页 | ✅ 完整后台 |
| 云物互联、软件工厂等 3.0 扩展 | ❌ 未开放或仅商业版 | 按产品线提供 |

> 截图 `wldos-cms-portal.jpeg` 源自历史文件名 `KPayCMS`，内容为 **CMS 门户与管理**，不代表本仓含在线付费交易。

**2.0 能力方向：** 服务集成与开放、插件扩展、类 serviceMesh 协同。

**3.0 能力方向：** 软件工厂（未开放）、云物互联（商业版）、智能建模与机器人（未开放）。

### 模块介绍

- **wldos-sdk-api**：SDK 契约模块（Maven 中央仓库）
- **wldos-framework**：开发框架，已发布到 Maven 中央仓库，建议直接依赖

```xml
<dependency>
   <groupId>com.wldos</groupId>
   <artifactId>wldos-framework</artifactId>
   <version>${project.parent.version}</version>
</dependency>
```

- **wldos-platform**：云应用支撑平台，系统管理、租户、多站点等基础能力
- **wldos-cms**：内容管理 CMS，本仓库业务主模块（依赖 `wldos-platform`）
- **wldos-web**：项目入口模块，资源配置与打包（默认 `packaging=jar`，本地 `spring-boot:run`）
- **wldos-plugins**：插件示例（全栈 / 纯后端 demo）

### 安装教程

#### 启动后端

1. 克隆工程，用 IDEA 打开项目。
2. 准备 MySQL 5.7+ / MariaDB（建议 8.0+）。**无需手动执行 SQL**：首次启动自动加载 `classpath:db/init.sql`（源码在 `modules/wldos-platform/src/main/resources/db/`）。
3. 修改 `wldos-web/src/main/resources/application-dev.properties` 中的数据库连接。
4. 文件存储默认 `${project-root}/wldos-web/Temp`，可在 platform 相关 properties 中调整。
5. 安装并启动（默认端口 8080）：

```bash
mvn clean install -pl com.wldos:wldos-web -am -DskipTests "-Dspring.profiles.active=dev" -P dev
mvn -pl com.wldos:wldos-web spring-boot:run "-Dspring.profiles.active=dev" -P dev
```

6. 打包：

```bash
mvn clean package -pl com.wldos:wldos-web -am -DskipTests "-Dspring.profiles.active=prod" -P prod
```

#### 启动前端

1. 进入 `wldos-ui`，执行 `yarn install`。Node 20+ 时 `.yarnrc` 已设 `ignore-engines`。
2. 执行 `yarn start`，访问地址以终端输出为准（常见 http://localhost:8000）。
3. 登录：`admin` / `admin`。

#### 部署到服务器

1. 安装 MySQL / MariaDB 与 Nginx 或 Apache，配置 `application-*.properties`。
2. 打包后使用可执行 jar 部署（或按 profile 调整 WAR / 外置 Tomcat）。
3. 首次启动自动建库初始化；部署前端 `dist` 并配置反向代理。
4. 通过域名访问验证安装成功。

### 开源协议与商用许可

本项目采用**双许可证模式**：

#### 开源部分（Apache 2.0）

- 源代码已开放，可商用（无需魔改）
- 基础框架和 SDK 与商业版一致
- 功能不受限

**许可证**：Apache License 2.0

#### 非开源部分

- `wldos-platform` 模块中的非开源部分

**许可**：WLDOS® 商业授权协议

**说明**：不论主体，可免费用，分发需授权。

#### 版本说明

**社区开源版**：功能完整 · 契约一致的扩展能力 · 社区技术支持

**商业版**：功能完整 · 包含商业能力 · 提供线上技术支持

#### 如何选择许可证

**Apache 2.0**：个人学习与研究 · 开源项目使用 · 社区开源版

**商业许可证**：商业项目使用 · 需要商业支持

#### 联系方式

- 商业联系：306991142@qq.com
- 开源社区：[Gitee](https://gitee.com/wldos/wldos-cms) / [GitHub](https://github.com/wldos/wldos-cms)
- 开源官网：https://www.wldos.org

详细条款请参见 [LICENSE](LICENSE) 和 [term.md](term.md)

#### 项目结构（以实际为准）

```
wldos/
├── modules/
│   ├── wldos-platform/            # 云应用支撑平台（CMS 依赖）
│   └── wldos-cms/                 # 内容管理 CMS
├── wldos-integration-demo/        # 框架集成 demo
├── wldos-plugins/                 # 插件模块
├── wldos-ui/                      # 前端
└── wldos-web/                     # 入口模块
```

> `wldos-framework` / `wldos-sdk-api` 通过 Maven 中央仓库依赖，不再随仓发布源码。

#### 前端页面（wldos-ui 摘录）

```
wldos-ui/src/pages/
├── book/          # 创作工作台与门户阅读
├── doc/           # 文档库
├── home/          # 站点门户
├── search/        # 检索
├── sys/book|article|info|comment|collector  # CMS 管理端
└── user/          # 登录与账号
```

### 版本协议说明

- wldos 3.0.6.0+：开源协议为 Apache License 2.0，可自由分发、闭源商用
</details>

---

**如果觉得有帮助，请给个 ⭐ Star 支持！**