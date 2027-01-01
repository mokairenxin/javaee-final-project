# 校园器材借还管理系统 · 开发记录

下表根据 main 分支上的真实 Git 提交生成，时间为北京时间。快照截至 041d45d，不含本页自身的提交。点击短编号可查看对应的代码差异。

[最新提交记录](https://github.com/mokairenxin/javaee-final-project/commits/main/) · [返回 Gitee 项目首页](https://gitee.com/mokairenxin/javaee-final-project)

| 提交时间 | 版本 | 改动 |
| --- | --- | --- |
| 2026-12-29 19:00:13 | [f605124](https://github.com/mokairenxin/javaee-final-project/commit/f605124d436c7efe6bc325f4e3918c22afb4095b) | 初始化 JavaEE 期末项目仓库，添加项目说明和 Git 忽略规则 |
| 2027-01-01 19:09:25 | [8c8d309](https://github.com/mokairenxin/javaee-final-project/commit/8c8d3095156afa945756bf4e17493b47bea490d3) | 搭建 Spring Boot 工程，配置 MyBatis 分页、环境变量和上传限制 |
| 2027-01-01 19:10:45 | [bb712f9](https://github.com/mokairenxin/javaee-final-project/commit/bb712f915f3f4b50acf14516eee8af3701fb34f9) | 建立五张关联表、库存约束和 BCrypt 演示账号，导入器材与借单样例 |
| 2027-01-01 19:11:35 | [ee93711](https://github.com/mokairenxin/javaee-final-project/commit/ee937118ecfeb220bf3315cda4a9fb0374f5ce9a) | 统一 API 响应、参数校验与错误码，封装分页查询及请求日志 |
| 2027-01-01 19:13:26 | [37aee4d](https://github.com/mokairenxin/javaee-final-project/commit/37aee4daf215150d67b19ce9cf403d2b6b8c9ac4) | 实现借单关联查询、附件映射与防超借库存更新 |
| 2027-01-01 19:14:36 | [d9b092e](https://github.com/mokairenxin/javaee-final-project/commit/d9b092e74b69c0ae8d25be880234e3e70122337a) | 实现学生注册、BCrypt 登录、JWT 注销与管理员账号管控 |
| 2027-01-01 19:15:17 | [91ad2ae](https://github.com/mokairenxin/javaee-final-project/commit/91ad2aef13651d7a018056e6e6f83e0fe0154334) | 搭建 Vue 权限路由和 Axios 请求层，完成登录、注册和个人中心 |
| 2027-01-01 19:15:17 | [a4e0de3](https://github.com/mokairenxin/javaee-final-project/commit/a4e0de3384c6f5778e5126b4ca032968b0cdfc7b) | 实现借单审批、取消、归还验收和按权限导出 Excel，增加映射与导出测试 |
| 2027-01-01 19:16:07 | [dfdd5e6](https://github.com/mokairenxin/javaee-final-project/commit/dfdd5e6a0b139667c61b3948832f25504ff6bb33) | 增加器材分类维护、Redis 字典缓存和失效回退 |
| 2027-01-01 19:17:30 | [6de1c20](https://github.com/mokairenxin/javaee-final-project/commit/6de1c20d842891964b21455aac5d2ce20d121901) | 完成器材档案增删改查、联表筛选、排序与库存调整校验 |
| 2027-01-01 19:18:06 | [e00ce6c](https://github.com/mokairenxin/javaee-final-project/commit/e00ce6c734f1a8b61c310aa64d6e09ffefeb7266) | 支持头像与封面上传、借单多附件上传、授权下载及事务清理 |
| 2027-01-01 19:20:08 | [128bd19](https://github.com/mokairenxin/javaee-final-project/commit/128bd194651fd420c31ff88838d56691138b0b21) | 将审批和验收入库限定为管理员接口并附可复用的 Postman 验证集合 |
| 2027-01-01 19:20:08 | [c2e1766](https://github.com/mokairenxin/javaee-final-project/commit/c2e176642479ef4496bcfeec945ca10028bf1e7c) | 封装搜索与排序分页，增加器材分类插画和借用接口 |
| 2027-01-01 19:21:38 | [a493f69](https://github.com/mokairenxin/javaee-final-project/commit/a493f69bde3bd54cbdb8f038934f9c02bad05db2) | 接入器材大厅和分类管理，支持上传封面和提交含凭证的申请 |
| 2027-01-01 19:23:07 | [005a4d7](https://github.com/mokairenxin/javaee-final-project/commit/005a4d736cb1fd5b4cad0d768aff2ea6c95dccfd) | 用真实接口验证双角色边界、上传回滚与最后一件器材的并发审批 |
| 2027-01-01 19:24:38 | [424338c](https://github.com/mokairenxin/javaee-final-project/commit/424338c74c81a9e0fde05a814c79305ae364d48c) | 修复 Postman 测试沙箱中的响应变量冲突 |
| 2027-01-01 19:24:38 | [b99b29a](https://github.com/mokairenxin/javaee-final-project/commit/b99b29a95d3001a733d34050a8572ba600954857) | 配置 MySQL、Redis、后端与 Nginx 容器编排，按需生成本机环境变量 |
| 2027-01-01 19:26:52 | [4765129](https://github.com/mokairenxin/javaee-final-project/commit/476512998e30d9249647bd8aa490f6f0a2e01ee8) | 打通借还管理、审批验收、个人借单、附件下载与用户启停界面 |
| 2027-01-01 19:30:56 | [34b7cd9](https://github.com/mokairenxin/javaee-final-project/commit/34b7cd929666be3aff7de28e38a11c488a679456) | 拒绝小数库存和借用量，统一通配符搜索与导出状态文案 |
| 2027-01-01 19:31:56 | [8c9b3c2](https://github.com/mokairenxin/javaee-final-project/commit/8c9b3c2ba11dc81dff6748d95bbe34b1c24fd2e0) | 完善项目说明、演示流程、环境配置和小组信息，附实测目录截图 |
| 2027-01-01 19:37:57 | [041d45d](https://github.com/mokairenxin/javaee-final-project/commit/041d45d4fccd7de1f6708b5fc97d07e207d4435e) | 补充 Gitee 拉取提示，隔离本机 npm 缓存并排除容器构建上下文 |
