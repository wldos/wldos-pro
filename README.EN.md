<div align="center">
  <img alt="WLDOS" src="http://gitee.com/wldos/wldos-cms/raw/master/modules/wldos-platform/src/main/resources/resources/store/logo.png" width="100" height="100">
  <h1>WLDOS-CMS Content Management</h1>
  <p><strong>Multi-site content authoring, publishing, and portal operations</strong></p>
  <p>
    <a href="https://demo.wldos.com/product/trial?scenario=cms-portal">Live Demo</a> ·
    <a href="#quick-start">Quick Start</a> ·
    <a href="#community">Community</a> ·
    <a href="README.md">中文</a>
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

## Vision & Value

WLDOS-CMS on the WLDOS support platform provides a creator workbench, publishing governance, and portal presentation, with multi-tenant sites and pluggable extensions.

- **Single instance**: Dynamic monolith + hot-pluggable plugins
- **Multi instance**: Service-mesh / sidecar-oriented scale-out
- **Outcome-driven**: A sustainable content capability network

## Core Features

| Feature | Description |
|---------|-------------|
| **Creator workbench** | `/space` — works & chapters, drafts, ordering, publish workflow, policy limits |
| **Content governance** | Admin APIs for books / chapters / info, visibility scope, review, data permissions |
| **Portal & search** | Site home, taxonomy, hybrid search, doc center `/doc` |
| **Engagement** | Comments and favorites (portal + admin moderation) |
| **Ingestion** | Collector lists & rules tied to the CMS pub model |
| **Multi-tenant · multi-site** | Via `wldos-platform` |
| **System admin** | Users, orgs, RBAC, resources (`wldos-platform`) |

<a id="quick-start"></a>

## Quick Start

**Dev environment**: JDK 8+, Maven 3.6+, MySQL 5.7+ / MariaDB (8.0+ recommended), Node.js + Yarn.

### Maven (recommended)

```bash
# 1. Clone (either mirror)
git clone https://gitee.com/wldos/wldos-cms.git
# git clone https://github.com/wldos/wldos-cms.git
cd wldos-cms

# 2. Configure database (required)
# Edit wldos-web/src/main/resources/application-dev.properties
# Set at least: database_host, database name, username, password
# Default driver: MariaDB JDBC (MySQL-compatible)

# 3. Start backend (first run auto-loads classpath:db/init.sql)
# Default -P dev: wldos-platform + wldos-cms
mvn clean install -pl com.wldos:wldos-web -am -DskipTests "-Dspring.profiles.active=dev" -P dev
mvn -pl com.wldos:wldos-web spring-boot:run "-Dspring.profiles.active=dev" -P dev

# 4. Start frontend (Yarn; yarn.lock)
cd wldos-ui
yarn && yarn start

# 5. Visit http://localhost:8000  Account: admin / admin
```

## Screenshots

<details>
<summary>Click to expand</summary>

![CMS portal and admin](wldos-web/store/dev/wldos-cms-portal.jpeg)
![System management](wldos-web/store/dev/wldos.jpeg)
![Dynamic monolith](wldos-web/store/dev/wldos2.0.jpeg)

</details>

<a id="community"></a>

## Community

| Channel | Info |
|---------|------|
| QQ Group | Group 1: 792559964 · Group 2: 830355512 |
| WeChat Official Account | Yuanxi World (id: yuanxiyuzhou) |
| Site | [www.wldos.org](https://www.wldos.org) |
| Repositories | [Gitee](https://gitee.com/wldos/wldos-cms) · [GitHub](https://github.com/wldos/wldos-cms) |
| Feedback | Prefer Gitee / GitHub Issues |

![Yuanxi World WeChat](wldos-web/store/dev/元悉世界公众号.jpg)

---

## Documentation

<details>
<summary>Function Description</summary>

### Function Description

WLDOS is a software family: framework, cloud support platform, and business systems. **This repo ships open-source WLDOS-CMS**, including `wldos-cms` and dependency `wldos-platform` — build and run together.

**Open-source scope**: CMS authoring, publishing, portal, and search.**Not included**: orders, payments, settlement, or other commercial plugin modules (commercial edition or plugins). Some admin menu entries (media, page, appearance, etc.) are placeholder routes in OSS — trust the pages and APIs in this repo.

#### CMS portal and admin
![WLDOS CMS](wldos-web/store/dev/wldos-cms-portal.jpeg)

#### Support platform
![WLDOS Support Platform](wldos-web/store/dev/wldos.jpeg)

#### Dynamic monolithic architecture
![WLDOS Dynamic Monolith](wldos-web/store/dev/wldos2.0.jpeg)

### Technical Stack

**Language:** Java 8, React 17  
**Framework:** Spring Boot 2.7.18  
**ORM:** Spring Data JDBC 2.4.17; Hikari  
**Frontend:** React 17, Ant Design Pro V4.5  
**Middleware:** Tomcat 9, Apache / Nginx  
**Built-in:** cache, JWT, file service  

**Architecture:** JWT stateless API; Spring Cloud–compatible; service mesh ready.

**Implemented in open-source CMS (code-aligned):**

| Layer | Capabilities |
|-------|----------------|
| **`wldos-cms` backend** | Admin pub: `/admin/cms/pub` (book, chapter, info); workbench `SpaceController` (`space/*`); portal `ProductController` (`content-*` routes); supply/demand `InfoController`; docs `DocController` (`/doc`); comments; search ops `/admin/cms/search`; domain content clone; `visibility_scope` discovery |
| **`wldos-ui` frontend** | Authoring `book/`, `/space/book`; portal `home/`, `search/`, read/detail routes; `doc/`; admin `sys/book`, `sys/article`, `sys/info`, `sys/comment`, `sys/collector` |
| **Via platform** | Tenants, domains, RBAC, taxonomy/tags, file storage |

Work types include books, posts, media, info, pages, docs, and more (`PubTypeEnum`). The info module is documented as **offline trade**, not an online payment flow.

### Open source vs commercial

| Capability | This repo (open CMS) | Commercial / plugins |
|------------|----------------------|----------------------|
| Workbench, publishing, portal, search, docs | ✅ in `wldos-cms` / `wldos-ui` | ✅ |
| Comments, favorites, collector, domain content clone | ✅ | ✅ |
| Multi-tenant, multi-site, RBAC (`wldos-platform`) | ✅ built with CMS | ✅ |
| Online pay, orders, settlement, paywall & delivery | ❌ not shipped here | ✅ (store/order modules, etc.) |
| Publish assistant, multi-channel distribution | ❌ UI stubs | ✅ |
| Admin menus: media, pages, topics, appearance, some plugin settings | ⚠️ placeholder routes (`./sys/category`) | ✅ full UI |
| Cloud interconnect, software factory (3.0) | ❌ not open / commercial only | per product line |

> Screenshot `wldos-cms-portal.jpeg` (legacy name `KPayCMS`) shows **CMS portal & admin**, not in-repo payment checkout.

**2.0 direction:** Integration, plugins, ad-hoc service-mesh style support.

**3.0 direction:** Software factory (not open) · cloud–device interconnect (commercial) · intelligent modeling & robotics (not open).

### Module Introduction

- **wldos-sdk-api** / **wldos-framework**: Maven Central
- **wldos-platform**: Support platform (tenants, sites, RBAC)
- **wldos-cms**: Content management CMS (main business module)
- **wldos-web**: Entry / packaging
- **wldos-plugins**: Plugin demos

```xml
<dependency>
   <groupId>com.wldos</groupId>
   <artifactId>wldos-framework</artifactId>
   <version>${project.parent.version}</version>
</dependency>
```

### Installation

#### Backend

1. Clone and open in IDE.
2. MySQL / MariaDB; **no manual SQL** — first start runs `classpath:db/init.sql`.
3. Configure `application-dev.properties`.
4. Build and run:

```bash
mvn clean install -pl com.wldos:wldos-web -am -DskipTests "-Dspring.profiles.active=dev" -P dev
mvn -pl com.wldos:wldos-web spring-boot:run "-Dspring.profiles.active=dev" -P dev
```

5. Package: `mvn clean package -pl com.wldos:wldos-web -am -DskipTests "-Dspring.profiles.active=prod" -P prod`

#### Frontend

`cd wldos-ui` → `yarn install` → `yarn start` → http://localhost:8000 · `admin` / `admin`

#### Server deployment

Package, deploy jar, deploy `dist` behind reverse proxy, verify via your domain.

### License & Commercial Terms

Dual-license: Apache 2.0 for open parts; non-open portions in `wldos-platform` under WLDOS® commercial terms.

**Contact**: 306991142@qq.com · [Gitee](https://gitee.com/wldos/wldos-cms) · [GitHub](https://github.com/wldos/wldos-cms) · https://www.wldos.org

See [LICENSE](LICENSE) and [term.md](term.md).

#### Project structure

```
wldos/
├── modules/
│   ├── wldos-platform/
│   └── wldos-cms/
├── wldos-integration-demo/
├── wldos-plugins/
├── wldos-ui/
└── wldos-web/
```

> `wldos-framework` / `wldos-sdk-api` from Maven Central only.

#### Frontend pages (excerpt)

```
wldos-ui/src/pages/
├── book/          # Workbench & portal reading
├── doc/           # Doc center
├── home/          # Portal
├── search/        # Search
├── sys/book|article|info|comment|collector
└── user/          # Login & account
```

### Version & license notes

- wldos 3.0.6.0+: Apache License 2.0
</details>

---

**If helpful, please give us a ⭐ Star!**