<template>
  <el-container class="layout">
    <el-aside width="220px" class="aside">
      <div class="logo">
        <img src="/assets/badge.png" alt="校徽" class="logo-img" />
        <div class="logo-text">
          <span class="logo-school">萍乡学院</span>
          <span class="logo-sys">活动报名系统</span>
        </div>
      </div>
      <el-menu :default-active="activeMenu" router background-color="#8f1616" text-color="#f5d7d7" active-text-color="#ffffff">
        <el-menu-item index="/activity">
          <span>活动列表</span>
        </el-menu-item>
        <el-menu-item index="/my-signup">
          <span>我的报名</span>
        </el-menu-item>
        <el-menu-item index="/my-checkin">
          <span>我的签到</span>
        </el-menu-item>

        <template v-if="userStore.isAdmin">
          <el-menu-item-group title="管理后台">
            <el-menu-item index="/admin/activity">活动管理</el-menu-item>
            <el-menu-item index="/admin/category">分类管理</el-menu-item>
            <el-menu-item index="/admin/location">地点管理</el-menu-item>
            <el-menu-item index="/admin/signup">报名管理</el-menu-item>
            <el-menu-item index="/admin/checkin">签到管理</el-menu-item>
          </el-menu-item-group>
        </template>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="header-title">{{ currentTitle }}</div>
        <div class="header-user">
          <el-dropdown @command="handleCommand">
            <span class="user-name">
              <el-upload
                class="avatar-upload"
                :show-file-list="false"
                :before-upload="handleAvatarUpload"
                accept="image/*"
              >
                <el-avatar :size="30" :src="userStore.userInfo?.avatar || ''">
                  {{ (userStore.userInfo?.nickname || userStore.userInfo?.username || '用').slice(0, 1) }}
                </el-avatar>
              </el-upload>
              {{ userStore.userInfo?.nickname || userStore.userInfo?.username || '用户' }}
              <el-tag size="small" :type="userStore.isAdmin ? 'danger' : 'info'">
                {{ userStore.isAdmin ? '管理员' : '学生' }}
              </el-tag>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowDown } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../store/user'
import { logout } from '../api/user'
import { uploadAvatar } from '../api/checkin'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)
const currentTitle = computed(() => route.meta.title || '')

// 头像上传：点击右上角头像选择图片，成功后立即回显并更新本地用户信息
const handleAvatarUpload = async (file) => {
  try {
    const res = await uploadAvatar(file)
    userStore.setUserInfo({ ...userStore.userInfo, avatar: res.data.url })
    ElMessage.success('头像上传成功')
  } catch (e) {
    // 错误提示由请求拦截器统一处理
  }
  return false
}

const handleCommand = async (command) => {
  if (command === 'logout') {
    try {
      await logout()
    } catch (e) {
      // 忽略
    }
    userStore.logout()
    router.push('/login')
  }
}
</script>

<style scoped>
.layout {
  height: 100%;
}
.aside {
  background-color: #8f1616;
}
.logo {
  height: 68px;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 0 18px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.12);
  white-space: nowrap;
  overflow: hidden;
}
.logo-img {
  height: 44px;
  width: auto;
  flex-shrink: 0;
  filter: drop-shadow(0 2px 6px rgba(0, 0, 0, 0.25));
}
.logo-text {
  display: flex;
  flex-direction: column;
  line-height: 1.35;
  white-space: nowrap;
}
.logo-school {
  color: #fff;
  font-size: 17px;
  font-weight: 700;
  letter-spacing: 1px;
}
.logo-sys {
  color: rgba(255, 255, 255, 0.78);
  font-size: 13px;
  letter-spacing: 1px;
}
.aside :deep(.el-menu) {
  border-right: none;
}
.aside :deep(.el-menu-item.is-active) {
  background-color: #b91c1c;
}
.aside :deep(.el-menu-item:hover) {
  background-color: #a31616;
}
.header {
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
}
.header-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}
.user-name {
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 6px;
  color: #303133;
}
.avatar-upload {
  display: inline-flex;
  align-items: center;
}
.avatar-upload :deep(.el-avatar) {
  cursor: pointer;
  background: #b91c1c;
  color: #fff;
}
.main {
  background: #f5f7fa;
}
</style>
