---
name: sql
description: >-
  Controls whether database SQL is auto-executed or only exported as a script.
  Use when the user types /sql, asks to run/execute SQL, or when creating/updating
  schema, menu, or migration scripts under sql/ or *.sql files.
---

# SQL 执行策略（/sql）

## 模式判断（必须先做）

| 用户输入 | 模式 | 行为 |
|---------|------|------|
| 消息中含 `/sql`（可单独一行，也可夹在需求里） | **执行模式** | 写脚本 + **立刻对当前项目库执行** + 回报结果 |
| 未出现 `/sql` | **脚本模式（默认）** | **只**写/改 `.sql` 文件并给出完整脚本，**禁止**连库执行 |

禁止事项：
- 脚本模式下不得用 `mysql`、JDBC、Navicat CLI 等方式改远程/本地库
- 不得把数据库密码写进 skill、规则或提交到 git 的明文说明里（从项目配置读取即可）

---

## 默认：脚本模式

1. 在项目约定目录写增量脚本（本仓库优先：`投资咨询APP后台/sql/`）
2. 脚本须幂等（`IF NOT EXISTS` / `WHERE NOT EXISTS` / 列存在判断）
3. 含中文时脚本开头加：

```sql
SET NAMES utf8mb4;
```

4. 回复用户时：
   - 给出脚本路径
   - 用 markdown 代码块贴出完整可执行 SQL（或说明「见文件」+ 关键变更点）
   - 明确写一句：**未使用 `/sql`，请自行在客户端执行；需要我代执行请回复 `/sql`**

可参考同目录已有规范：`投资咨询APP后台/.cursor/rules/sql-scripts.mdc`

---

## `/sql`：执行模式

### 1. 准备脚本

- 先落盘到 `投资咨询APP后台/sql/`（UTF-8）
- 若用户只贴了一段 SQL、没有文件，先写入临时/正式 `.sql` 再执行

### 2. 读取连接信息

从后台配置读取，**不要写死密码到回复里**：

- 文件：`投资咨询APP后台/ruoyi-admin/src/main/resources/application-druid.yml`
- 字段：`spring.datasource.druid.master.url` / `username` / `password`
- 从 JDBC URL 解析：`host`、`port`、`database`

### 3. 执行方式（Windows PowerShell）

优先用 **文件 + utf8mb4**，避免管道导致中文乱码：

```powershell
$cfg = # 从 application-druid.yml 解析出的 host/port/user/password/db
mysql -h $host -P $port -u $user "-p$password" --default-character-set=utf8mb4 $db -e "source 绝对路径/xxx.sql"
```

若 `source` 不便，可用：

```powershell
Get-Content -Raw -Encoding UTF8 "绝对路径\xxx.sql" | mysql -h $host -P $port -u $user "-p$password" --default-character-set=utf8mb4 $db
```

注意：
- PowerShell 的 `<` 重定向不可用，不要用 bash 风格 `mysql < file.sql`
- 执行后用 `SELECT` 校验表/字段/菜单中文是否正常（无 `???`）
- 菜单类变更提醒用户：**重新登录后台**刷新权限

### 4. 执行后回复格式

```markdown
已按 `/sql` 执行：`sql/xxx.sql`

- 结果：成功 / 失败（附关键错误）
- 校验：…（表/字段/菜单抽查）
- 后续：若涉及菜单，请重新登录后台
```

失败时：保留脚本文件，说明错误与建议修复，**不要假装已成功**。

---

## 与功能开发的配合

涉及建表、加字段、插菜单时：

1. 先改代码所需的 SQL 脚本（脚本模式默认）
2. 若用户消息带 `/sql`，同一轮内写完脚本后立即执行并校验
3. 未带 `/sql` 时，完成代码后只交付脚本，等用户自行执行或下次 `/sql`

---

## 示例

**用户**：给文章表加 vip 字段  
→ 只写 `sql/xxx.sql`，不执行，提示可用 `/sql` 代执行。

**用户**：`/sql` 执行会员菜单脚本  
→ 读配置 → 执行 `app_vip.sql`（或指定文件）→ 校验菜单中文 → 回报。

**用户**：`/sql 把文章 vip_id 改成 varchar`  
→ 写增量 SQL → 立刻执行 → 校验 `SHOW COLUMNS`。
