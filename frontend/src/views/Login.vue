<template>
  <div class="login-page">
    <!-- 校园风光背景 + 品牌氛围层 -->
    <div class="bg-layer">
      <div class="bg-image"></div>
      <div class="bg-mask"></div>
    </div>

    <div class="login-container">
      <!-- 左侧：品牌与场景介绍 -->
      <div class="brand-panel">
        <div class="brand-inner">
          <div class="brand-logo">
            <img src="/assets/badge.png" alt="萍乡学院校徽" class="logo-img" />
          </div>
          <div class="school-name">萍乡学院</div>
          <div class="school-en">PINGXIANG UNIVERSITY</div>
          <div class="motto">
            <span class="motto-line"></span>
            <span class="motto-text">厚德至善 · 励学笃行</span>
            <span class="motto-line"></span>
          </div>

          <div class="divider"></div>

          <h1 class="system-title">校园讲座·活动报名平台</h1>
          <p class="system-desc">
            汇聚学术讲座、文体赛事、社团活动与志愿服务<br />
            一站式完成活动浏览、在线报名与现场签到
          </p>

          <ul class="feature-list">
            <li class="feature-item">
              <span class="feature-icon">📚</span>
              <div>
                <div class="feature-name">学术讲座</div>
                <div class="feature-sub">名师分享，拓展视野</div>
              </div>
            </li>
            <li class="feature-item">
              <span class="feature-icon">🎤</span>
              <div>
                <div class="feature-name">文体赛事</div>
                <div class="feature-sub">舞台竞技，绽放青春</div>
              </div>
            </li>
            <li class="feature-item">
              <span class="feature-icon">🌱</span>
              <div>
                <div class="feature-name">社团公益</div>
                <div class="feature-sub">志愿服务，实践成长</div>
              </div>
            </li>
          </ul>
        </div>
      </div>

      <!-- 右侧：登录 / 注册表单卡片 -->
      <div class="form-panel">
        <div class="form-card">
          <h2 class="form-title">{{ activeTab === 'login' ? '欢迎回来' : '加入我们' }}</h2>
          <p class="form-subtitle">{{ activeTab === 'login' ? '登录后浏览并报名感兴趣的校园活动' : '注册账号，开启你的校园活动之旅' }}</p>

          <el-tabs v-model="activeTab" class="auth-tabs" stretch>
            <el-tab-pane label="登录" name="login">
              <el-form :model="loginForm" :rules="loginRules" ref="loginRef" label-position="top">
                <el-form-item label="用户名" prop="username">
                  <el-input v-model="loginForm.username" placeholder="请输入用户名" size="large">
                    <template #prefix><el-icon><User /></el-icon></template>
                  </el-input>
                </el-form-item>
                <el-form-item label="密码" prop="password">
                  <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" size="large" show-password @keyup.enter="handleLogin">
                    <template #prefix><el-icon><Lock /></el-icon></template>
                  </el-input>
                </el-form-item>
                <el-button type="primary" size="large" class="submit-btn" :loading="loading" @click="handleLogin">登 录</el-button>
              </el-form>
              <div class="tip">
                <el-icon><InfoFilled /></el-icon>
                <span>演示账号：管理员 admin / admin123　学生 zhangsan / 123456</span>
              </div>
            </el-tab-pane>

            <el-tab-pane label="注册" name="register">
              <el-form :model="regForm" :rules="regRules" ref="regRef" label-position="top">
                <el-form-item label="用户名" prop="username">
                  <el-input v-model="regForm.username" placeholder="学号 / 用户名" size="large">
                    <template #prefix><el-icon><User /></el-icon></template>
                  </el-input>
                </el-form-item>
                <el-form-item label="昵称" prop="nickname">
                  <el-input v-model="regForm.nickname" placeholder="你的昵称" size="large">
                    <template #prefix><el-icon><Avatar /></el-icon></template>
                  </el-input>
                </el-form-item>
                <el-form-item label="密码" prop="password">
                  <el-input v-model="regForm.password" type="password" placeholder="至少 6 位" size="large" show-password>
                    <template #prefix><el-icon><Lock /></el-icon></template>
                  </el-input>
                </el-form-item>
                <el-button type="primary" size="large" class="submit-btn" :loading="loading" @click="handleRegister">注 册</el-button>
              </el-form>
            </el-tab-pane>
          </el-tabs>

          <div class="footer-note">萍乡学院 · 校园活动服务平台</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Avatar, InfoFilled } from '@element-plus/icons-vue'
import { login, register } from '../api/user'
import { useUserStore } from '../store/user'

const router = useRouter()
const userStore = useUserStore()
const activeTab = ref('login')
const loading = ref(false)
const loginRef = ref()
const regRef = ref()

const loginForm = reactive({ username: '', password: '' })
const regForm = reactive({ username: '', nickname: '', password: '' })

const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}
const regRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  password: [{ required: true, min: 6, message: '密码至少 6 位', trigger: 'blur' }]
}

const handleLogin = () => {
  loginRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const res = await login(loginForm)
      userStore.setToken(res.data.token)
      userStore.setUserInfo(res.data.user)
      ElMessage.success('登录成功')
      router.push('/activity')
    } finally {
      loading.value = false
    }
  })
}

const handleRegister = () => {
  regRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      await register(regForm)
      ElMessage.success('注册成功，请登录')
      activeTab.value = 'login'
      loginForm.username = regForm.username
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.login-page {
  position: relative;
  height: 100%;
  overflow: hidden;
}

/* ===== 背景层：校园风光 + 遮罩 ===== */
.bg-layer {
  position: absolute;
  inset: 0;
  z-index: 0;
}
.bg-image {
  position: absolute;
  inset: 0;
  /* 校园主题渐变 + 几何纹理，营造庄重学术氛围 */
  background:
    radial-gradient(circle at 15% 20%, rgba(198, 40, 40, 0.55), transparent 45%),
    radial-gradient(circle at 85% 80%, rgba(120, 20, 20, 0.5), transparent 50%),
    linear-gradient(135deg, #7f1d1d 0%, #b91c1c 35%, #a61e2e 65%, #5f1414 100%);
}
.bg-mask {
  position: absolute;
  inset: 0;
  background:
    linear-gradient(180deg, rgba(0, 0, 0, 0.25) 0%, rgba(0, 0, 0, 0.05) 40%, rgba(0, 0, 0, 0.35) 100%);
}

/* ===== 主体容器 ===== */
.login-container {
  position: relative;
  z-index: 1;
  height: 100%;
  max-width: 1080px;
  margin: 0 auto;
  padding: 40px 24px;
  display: grid;
  grid-template-columns: 1.1fr 1fr;
  gap: 48px;
  align-items: center;
}

/* ===== 左侧品牌区 ===== */
.brand-panel {
  color: #fff;
}
.brand-inner {
  max-width: 460px;
}
.brand-logo {
  margin-bottom: 16px;
}
.logo-img {
  height: 96px;
  filter: drop-shadow(0 4px 16px rgba(0, 0, 0, 0.35));
}
.school-name {
  font-size: 34px;
  font-weight: 700;
  letter-spacing: 4px;
  margin-bottom: 4px;
}
.school-en {
  font-size: 13px;
  letter-spacing: 2px;
  color: rgba(255, 255, 255, 0.75);
  text-transform: uppercase;
  margin-bottom: 22px;
}
.motto {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 28px;
}
.motto-line {
  flex: 1;
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.5));
}
.motto-line:last-child {
  background: linear-gradient(90deg, rgba(255, 255, 255, 0.5), transparent);
}
.motto-text {
  font-size: 16px;
  letter-spacing: 3px;
  white-space: nowrap;
  color: rgba(255, 255, 255, 0.95);
}
.divider {
  width: 56px;
  height: 3px;
  background: #fbbf24;
  border-radius: 2px;
  margin-bottom: 28px;
}
.system-title {
  font-size: 30px;
  font-weight: 700;
  letter-spacing: 1px;
  margin-bottom: 14px;
  line-height: 1.3;
}
.system-desc {
  font-size: 15px;
  line-height: 1.9;
  color: rgba(255, 255, 255, 0.85);
  margin-bottom: 32px;
}
.feature-list {
  list-style: none;
  display: flex;
  flex-direction: column;
  gap: 18px;
}
.feature-item {
  display: flex;
  align-items: center;
  gap: 14px;
}
.feature-icon {
  width: 46px;
  height: 46px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.22);
  border-radius: 12px;
  backdrop-filter: blur(4px);
}
.feature-name {
  font-size: 15px;
  font-weight: 600;
}
.feature-sub {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.72);
  margin-top: 2px;
}

/* ===== 右侧表单区 ===== */
.form-panel {
  display: flex;
  justify-content: flex-end;
}
.form-card {
  width: 420px;
  max-width: 100%;
  background: #fff;
  border-radius: 16px;
  padding: 40px 36px;
  box-shadow: 0 24px 60px rgba(0, 0, 0, 0.3);
}
.form-title {
  font-size: 26px;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 6px;
}
.form-subtitle {
  font-size: 14px;
  color: #909399;
  margin-bottom: 20px;
}
.auth-tabs :deep(.el-tabs__item) {
  font-size: 15px;
  font-weight: 600;
}
.auth-tabs :deep(.el-tabs__active-bar) {
  height: 3px;
  border-radius: 2px;
}
.submit-btn {
  width: 100%;
  height: 46px;
  font-size: 16px;
  letter-spacing: 4px;
  margin-top: 8px;
}
.tip {
  margin-top: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  font-size: 12px;
  color: #909399;
}
.footer-note {
  margin-top: 24px;
  text-align: center;
  font-size: 12px;
  color: #c0c4cc;
  letter-spacing: 1px;
}

/* ===== 响应式 ===== */
@media (max-width: 860px) {
  .brand-panel {
    display: none;
  }
  .login-container {
    grid-template-columns: 1fr;
    justify-items: center;
  }
  .form-panel {
    justify-content: center;
  }
}
</style>
