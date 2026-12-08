# MusicDreamer 悦享音乐

悦享音乐是一个基于 Spring Cloud 微服务、Vue 和 MySQL 的音乐播放与管理系统，包含音乐前台、管理后台、用户/歌手服务、音乐服务、歌单、收藏、消息和上传服务。

## 目录

- `backend/musicback/`：Maven 多模块后端及 API 网关
- `frontend/music-web/`：听众使用的 Vue 3 + Vite 前台
- `frontend/admin-web/`：管理后台 Vue 2 项目
- `database/init/`：数据库建库脚本和原始结构/数据脚本
- `database/demo-media/`：配套演示封面、音频和歌词文件
- `docs/启动文档.md`：Windows 本地运行步骤
- `scripts/`：本地启动、停止辅助脚本
- `tests/`：接口回归及前端动作测试

## 快速开始

详细环境要求和逐步说明请看 [启动文档](docs/启动文档.md)。Windows 用户准备 JDK 8、Maven、Node.js、MySQL 8、Redis 和 Nacos 后，在 PowerShell 中运行：

```powershell
Set-ExecutionPolicy -Scope Process Bypass
.\scripts\start-local.ps1
```

数据库默认连接 `localhost:3306`，用户名 `root`、密码 `123456`。如本机凭据不同，请先按启动文档修改服务配置。首次启动需先构建后端和安装前端依赖。

访问地址：

- 音乐前台：<http://127.0.0.1:5173/>
- 管理后台：<http://127.0.0.1:9092/>
- Nacos：<http://127.0.0.1:8848/nacos/>

## 数据库说明

首次初始化时先创建空 `music` 库，再导入 `database/init/01-schema-and-original-data.sql`。原始 SQL 含 `DROP TABLE IF EXISTS`，会重建同名表；**只对新建空库运行，不要在已有数据的数据库上重复导入**。项目现有原始数据库记录均保存在初始化文件中，没有附加清库步骤。

## 目前可用的原始账号

数据库原始脚本只包含管理员账号 `admin`，初始密码为 `123456`。其他演示账号是否存在取决于导入的数据库内容；可以通过前台注册新听众，或使用管理员后台创建/管理账号。请首次登录后修改默认密码。

## 开发与验证

后端：

```powershell
mvn -f backend/musicback/pom.xml package -DskipTests
```

前端可分别在 `frontend/music-web` 和 `frontend/admin-web` 执行 `npm ci`，再运行 `npm run dev` 或 `npm run serve`。项目完整服务依赖 MySQL、Redis、Nacos 和网关，详见启动文档。

在服务启动后运行回归测试：

```powershell
python -m unittest discover -s tests -p 'test_*flows.py' -v
node --test tests/frontend-flows.cjs
```

最近一次开发环境验证：39 项接口回归和 5 项前端动作测试通过；Maven 后端构建、管理后台构建和音乐前台构建通过。运行环境差异可能需要调整本机数据库和服务地址配置。

