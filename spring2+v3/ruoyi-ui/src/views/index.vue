<template>
  <div class="app-container home">
    <el-card shadow="never" class="welcome-card">
      <div class="welcome-title">{{ title }}</div>
      <div class="welcome-desc">欢迎使用后台管理系统</div>
    </el-card>

    <div class="quick-wrap">
      <div class="quick-title">快捷入口</div>
      <div class="quick-list">
        <div
          v-for="item in shortcuts"
          :key="item.path"
          class="quick-item"
          @click="go(item.path)"
        >
          <svg-icon :icon-class="item.icon" class="quick-icon" />
          <span class="quick-name">{{ item.name }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts" name="Index">
const router = useRouter()
const title = import.meta.env.VITE_APP_TITLE || '后台管理'

const shortcuts = [
  { name: '协议管理', path: '/baseConfig/config', icon: 'system' },
  { name: '轮播图', path: '/baseConfig/banner', icon: 'component' },
  { name: '用户管理', path: '/system/user', icon: 'user' },
  { name: '角色管理', path: '/system/role', icon: 'peoples' },
  { name: '部门管理', path: '/system/dept', icon: 'tree' }
]

function go(path: string) {
  router.push(path)
}
</script>

<style scoped lang="scss">
.home {
  min-height: calc(100vh - 84px);
}

.welcome-card {
  max-width: 720px;
  margin: 48px auto 0;
  text-align: center;
  border: none;
  background: transparent;
}

.welcome-title {
  font-size: 28px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
}

.welcome-desc {
  font-size: 15px;
  color: #909399;
}

.quick-wrap {
  max-width: 880px;
  margin: 32px auto 0;
}

.quick-title {
  font-size: 15px;
  font-weight: 600;
  color: #606266;
  margin-bottom: 16px;
}

.quick-list {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 16px;
}

.quick-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
  height: 108px;
  background: #fff;
  border-radius: 10px;
  border: 1px solid #ebeef5;
  cursor: pointer;
  transition: box-shadow 0.2s, border-color 0.2s;

  &:hover {
    border-color: var(--el-color-primary-light-5);
    box-shadow: 0 6px 18px rgba(0, 0, 0, 0.06);
  }
}

.quick-icon {
  font-size: 28px;
  color: var(--el-color-primary);
}

.quick-name {
  font-size: 14px;
  color: #303133;
}

@media (max-width: 768px) {
  .quick-list {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
