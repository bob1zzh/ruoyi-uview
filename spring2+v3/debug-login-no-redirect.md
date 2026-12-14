# Debug Session: login-no-redirect
- **Status**: [OPEN]
- **Issue**: 登录接口已经成功返回 token，但前端登录后没有完成跳转，仍停留在登录流程中。
- **Debug Server**: http://127.0.0.1:7777/event
- **Log File**: .dbg/trae-debug-log-login-no-redirect.ndjson

## Reproduction Steps
1. 打开 `ruoyi-v3ui` 登录页。
2. 输入账号、密码、验证码并点击登录。
3. `/login` 返回成功并带回 token。
4. 页面没有正确进入首页或后续流程异常中断。

## Hypotheses & Verification
| ID | Hypothesis | Likelihood | Effort | Evidence |
|----|------------|------------|--------|----------|
| A | `userStore.login()` 已拿到 token，但 `router.push()` 没有真正执行或被拒绝 | High | Low | Pending |
| B | 登录后 `getInfo()` 返回结构或异常导致守卫中断，页面未继续导航 | High | Low | Pending |
| C | `generateRoutes()` 过程中仍存在未捕获异常，虽然有 `Skip route`，但还有别的运行时错误 | High | Med | Pending |
| D | 目标路由 `/index` 成功命中，但首页组件渲染时报错，视觉上表现为“没跳转” | Med | Med | Pending |
| E | token 已写入，但后续请求头未正确带上或被覆盖，导致守卫再次回到未完成状态 | Med | Low | Pending |
| F | 点击应用管理菜单时，侧边栏解析出的目标路径或动态路由匹配结果异常，导致点击后进入 404/报错 | High | Low | Pending |

## Log Evidence
- `src/permission.js:beforeEach:entry` -> 进入 `/login` 路由守卫，`hasToken=false`，说明埋点链路正常，等待复现登录后的完整链路。
- 后端日志显示：`登录成功 -> selectMenuTreeAll 查询菜单 -> 退出成功`，说明认证本身成功，问题发生在前端菜单/动态路由处理阶段，且前端随后主动调用了 `/logout`。

## Verification Conclusion
- 初步确认 `C`：问题位于 `permission.js` 登录后守卫的菜单路由处理阶段，而不是 `/login` 接口本身。
