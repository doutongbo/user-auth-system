<template>
  <div class="profile-page">
    <div class="profile-card">
      <!-- 顶部导航 -->
      <div class="navbar">
        <div class="brand">👤 用户中心</div>
        <div class="user-info">
          <span class="username">欢迎，{{ userStore.nickname || userStore.username }}</span>
          <button class="logout-btn" @click="handleLogout">退出登录</button>
        </div>
      </div>

      <!-- 用户头像头部 -->
      <div class="profile-header">
        <div class="profile-avatar">{{ avatarText }}</div>
        <h2>{{ user?.nickname || '加载中...' }}</h2>
        <div style="opacity:.85;font-size:14px;margin-top:4px;">@{{ user?.username }}</div>
      </div>

      <!-- 详细信息 -->
      <div class="profile-body">
        <div v-if="loading" style="text-align:center;color:#999;">加载中...</div>
        <div v-else-if="errorMsg" class="message error">{{ errorMsg }}</div>
        <template v-else-if="user">
          <div class="info-item">
            <div class="info-label">用户 ID</div>
            <div class="info-value">#{{ user.id }}</div>
          </div>
          <div class="info-item">
            <div class="info-label">登录名</div>
            <div class="info-value">{{ user.username }}</div>
          </div>
          <div class="info-item">
            <div class="info-label">昵称</div>
            <div class="info-value">{{ user.nickname }}</div>
          </div>
          <div class="info-item">
            <div class="info-label">邮箱</div>
            <div class="info-value">{{ user.email || '未填写' }}</div>
          </div>
          <div class="info-item">
            <div class="info-label">注册时间</div>
            <div class="info-value">{{ formatTime(user.createTime) }}</div>
          </div>
        </template>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()

const user = ref(null)
const loading = ref(false)
const errorMsg = ref('')

/** 头像显示文字（昵称首字大写） */
const avatarText = computed(() => {
  const name = user.value?.nickname || user.value?.username || '?'
  return name.charAt(0).toUpperCase()
})

/** 时间格式化 */
function formatTime(t) {
  if (!t) return '-'
  // 后端返回可能是字符串或 Date
  const d = new Date(t)
  if (isNaN(d.getTime())) return t
  const pad = n => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}

/** 页面加载时从后端拉取最新信息 */
async function loadProfile() {
  loading.value = true
  errorMsg.value = ''
  try {
    const data = await userStore.fetchUserInfo()
    user.value = data
  } catch (e) {
    errorMsg.value = e.message || '加载用户信息失败'
  } finally {
    loading.value = false
  }
}

/** 退出登录 */
async function handleLogout() {
  if (!confirm('确定要退出登录吗？')) return
  await userStore.logout()
  router.push('/login')
}

onMounted(loadProfile)
</script>