# 借物所 · 校园器材借还管理系统

JavaEE 课程期末项目。学生可查询器材、提交借用申请、补交附件和申请归还。管理员维护器材与分类，办理出借和验收，管理学生账号，按条件导出借还台账。

[后端源码](https://gitee.com/mokairenxin/javaee-final-project/tree/main/backend/src/main/java/cn/campus/kit) · [前端源码](https://gitee.com/mokairenxin/javaee-final-project/tree/main/frontend/src) · [数据库脚本](https://gitee.com/mokairenxin/javaee-final-project/blob/main/database/init.sql) · [接口集合](https://gitee.com/mokairenxin/javaee-final-project/blob/main/docs/CampusKit.postman_collection.json) · [开发记录](https://gitee.com/mokairenxin/javaee-final-project/blob/main/docs/development.md)

若 Gitee 提示登录，可在 [GitHub 备用仓库](https://github.com/mokairenxin/javaee-final-project) 获取同版本代码，或直接浏览[完整提交历史](https://github.com/mokairenxin/javaee-final-project/commits/main/)。

![学生端器材大厅](docs/catalog.png)

## 技术路线

| 项目 | 方案 |
| --- | --- |
| 后端 | SpringBoot 路线，Spring Boot 3.5、Spring MVC、MyBatis XML、PageHelper，RESTful JSON API |
| 前端 | Vue.js 3、Vite、Vue Router、Element Plus、Axios，前后端分离 |
| 认证方式 | Token（JWT），请求头 `Authorization: Bearer <token>`，密码用 BCrypt 哈希存储 |
| 数据库 | MySQL 8.0，InnoDB 事务、行锁、外键和库存约束 |
| 其他 | Redis 分类缓存、Apache POI 导出 Excel、SLF4J、Maven、Docker Compose |

## 运行方式

若 Gitee 在克隆时提示身份验证，可登录 Gitee 或执行下列备用命令。两种方式均可保留提交记录。

```bash
git clone https://github.com/mokairenxin/javaee-final-project.git
cd javaee-final-project
```

项目端口为前端 **5173**、后端 **8080**。前端通过 `/api` 代理访问后端。两种部署方式任选一种。

```bash
git clone https://gitee.com/mokairenxin/javaee-final-project.git
cd javaee-final-project
```

### 本机启动

开发环境使用 JDK 21（编译目标 Java 17）、Maven 3.9、Node.js 22.12 及以上、MySQL 8.0.16 及以上。可以先运行 `mvn -v` 和 `node -v` 核对版本。

1. 从仓库根目录运行 `mysql --default-character-set=utf8mb4 -u root -p`，在 MySQL 客户端内执行下列命令。请使用独立的空环境。脚本建库建表并插入样例，只需运行一次，已有同名库时请先核对内容。

```sql
SOURCE database/init.sql;
USE campus_kit;
SHOW TABLES;
SELECT id, code, total, available FROM equipment ORDER BY id;
```

2. 在有权读写 `campus_kit` 的 MySQL 用户下运行后端。以下为 PowerShell 示例，使用交互式输入，口令只传给当前进程。也可在 IDE 的启动配置中设置相同的环境变量，运行 `cn.campus.kit.KitApplication`。

```powershell
cd backend
$env:DB_USER = Read-Host 'MySQL 用户名'
$env:DB_PASSWORD = [Net.NetworkCredential]::new('', (Read-Host 'MySQL 口令' -AsSecureString)).Password
mvn spring-boot:run
```

也可执行 `mvn clean package`，再执行 `java -jar target/campus-kit.jar`。不需要额外安装 Tomcat。

3. 在另一个终端从仓库根目录启动前端。首次安装推荐使用锁文件，日常添加新依赖时可用 `npm install`。

```bash
cd frontend
npm ci
npm run dev
```

在浏览器打开 [http://localhost:5173](http://localhost:5173)。若本机默认 npm 缓存目录不可写，可将安装命令改成 `npm ci --cache ./.npm-cache`。构建静态文件用 `npm run build`。

### Docker Compose 启动

安装支持 Linux 容器的 Docker Compose v2。在仓库根目录执行以下命令。首次运行用 Node.js 生成随机口令与签名密钥，已有 `.env` 时跳过第一条。也可自行在 `.env` 设置 `DB_PASSWORD`、`MYSQL_ROOT_PASSWORD` 和 `JWT_SECRET`。

```bash
node scripts/init-env.mjs
docker compose config --quiet
docker compose up -d --build
docker compose ps
```

MySQL 首次启动时自动导入脚本。等待后端就绪后访问 [http://127.0.0.1:5173](http://127.0.0.1:5173)。Nginx 转发 API 并支持前端路由刷新。使用 `docker compose logs backend` 查阅启动日志，用 `docker compose down` 停止。请保留数据卷和对应的 `.env`。

### 配置项

| 环境变量 | 本机默认值及用途 |
| --- | --- |
| `DB_HOST` / `DB_PORT` | `127.0.0.1` / `3306` |
| `DB_USER` / `DB_PASSWORD` | 默认用户名 `campus`，必须提供数据库口令。手动导入时需自行指定有权限的已有用户 |
| `JWT_SECRET` | 本机未设置时每次启动生成临时密钥。固定密钥请使用至少 32 字节的随机值 |
| `UPLOAD_DIR` | `./uploads`，相对于后端进程工作目录 |
| `REDIS_ENABLED` / `REDIS_HOST` / `REDIS_PORT` | 本机默认关闭，打开时默认访问 `127.0.0.1:6379`。容器部署自动开启 |
| `FRONTEND_ORIGINS` | 允许 localhost 和 127.0.0.1 的 5173 端口，可传逗号分隔的源白名单 |
| `SERVER_PORT` / `VITE_API_TARGET` | 修改后端端口时同步修改 Vite 代理目标，默认目标为 `http://127.0.0.1:8080` |

## 演示账号

下列账号只供本机演示。不要将含演示账号的实例直接对外提供服务。

| 身份 | 用户名 | 演示密码 | 访问范围 |
| --- | --- | --- | --- |
| 学生 | `student` | `Student123!` | 自己的申请、借还记录与附件 |
| 学生 | `student2` | `Student123!` | 用于验证学生间的数据隔离 |
| 管理员 | `admin` | `Admin123!` | 分类、器材、全部借单、学生账号管理 |

学生自行注册时服务器固定授予普通角色。登录凭证有效期为 8 小时。账号注销或被停用后，之前颁发的凭证全部失效。

## 借还演示

1. 学生在器材大厅搜索 `CAM-01`。初始有 4 台相机，其中 1 台已出借。提交新的 1 台借用申请时，选择未来 1 至 90 天内的归还日期。
2. 在另一窗口以管理员身份打开「借还管理」，核对用途与附件。实际交付后点击「批准出借」，可借数量从 3 变为 2。若驳回则填写原因，库存不变。
3. 学生在「我的借还」点击「申请归还」，此时仍有 2 台可借。管理员清点器材并验收后，可借数量恢复至 3。
4. 按「已归还」筛选并导出 Excel。服务器按当前身份返回全部符合条件的记录，单次上限 5000 条。

待审批的申请允许本人修改、删除或撤回。删除会清除该申请的附件，撤回保留历史。头像支持 JPG、PNG、GIF，最大 2 MB。器材封面限同类图片，最大 5 MB。借单可一次上传多份图片或 PDF，单个最大 5 MB，每单至多 5 份。原始附件只允许借用人或管理员下载。头像和器材封面通过图片地址展示，请使用无敏感信息的图片。

## 数据库与实现

初始化脚本为 [database/init.sql](database/init.sql)，包含 3 个账号、4 个分类、12 种器材、4 张示例借单。

| 数据表 | 主要字段与关联 |
| --- | --- |
| `users` | 用户名唯一，`role` 为 0 或 1，`token_version` 控制凭证失效 |
| `categories` | 分类名称唯一，供器材筛选和录入使用 |
| `equipment` | 关联分类，编号唯一，可借数介于 0 和库存总量之间 |
| `loans` | 关联用户与器材，保存数量、应还日、用途、状态和最近处理备注 |
| `attachments` | 关联借单，保存原名和随机存储键 |

[借用服务](backend/src/main/java/cn/campus/kit/service/impl/LoanServiceImpl.java) 在事务内锁定借单，再通过[条件更新](backend/src/main/resources/mapper/LoanMapper.xml)扣减或恢复库存。两个申请竞争最后一件库存时，只有一次扣减能够成功。分类缓存有效期为 120 秒，分类变更后清除。库存始终读取 MySQL。

## 验证方式

- 在 `backend` 内运行 `mvn test`，检查动态 SQL 分支和工作簿的单元格类型。
- 在 `frontend` 内运行 `npm run build`，检查前端生产构建。
- 在本机独立演示库启动后端，从仓库根目录运行 `node tests/verify.mjs`。脚本会写入测试数据，检查访问控制、增删改查、多附件回滚、并发审批、归还与注销。
- 也可导入 [Postman 接口集合](docs/CampusKit.postman_collection.json) 依次执行。文件场景需要按集合说明选取本机测试文件。请勿对真实业务库运行上述写入测试。

## 小组成员

| 姓名 | 学号 | 角色 |
| --- | --- | --- |
| 王文鑫 | 231124014 | 组长 |
