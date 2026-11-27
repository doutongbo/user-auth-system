<template>
  <div class="container">
    <h1>用户登录</h1>

    <!-- 错误 / 成功提示 -->
    <div v-if="errorMsg" class="message error">{{ errorMsg }}</div>
    <div v-if="successMsg" class="message success">{{ successMsg }}</div>

    <form @submit.prevent="handleLogin" novalidate>
      <div class="form-group">
        <label for="username">登录名</label>
        <input
          id="username"
          v-model.trim="form.username"
          type="text"
          placeholder="请输入登录名"
          :class="{ error: fieldErrors.username }"
          autocomplete="username"
        />
        <div v-if="fieldErrors.username" class="field-error">{{ fieldErrors.username }}</div>
      </div>

      <div class="form-group">
        <label for="password">密码</label>
        <input
          id="password"
          v-model="form.password"
          type="password"
          placeholder="请输入密码"
          :class="{ error: fieldErrors.password }"
          autocomplete="current-password"
        />
        <div v-if="fieldErrors.password" class="field-error">{{ fieldErrors.password }}</div>
      </div>

      <button type="submit" class="btn btn-primary" :disabled="loading">
        {{ loading ? '登录中...' : '登录' }}
      </button>
    </form>

    <div class="link">
      还没有账号？<router-link to="/register">立即注册</router-link>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const form = reactive({
  username: '',
  password: ''
})

const fieldErrors = reactive({})
const errorMsg = ref('')
const successMsg = ref('')
const loading = ref(false)

/** 前端字段校验 */
function validate() {
  Object.keys(fieldErrors).forEach(k => delete fieldErrors[k])
  let ok = true
  if (!form.username) { fieldErrors.username = '登录名不能为空'; ok = false }
  if (!form.password) { fieldErrors.password = '密码不能为空'; ok = false }
  return ok
}

/** 提交登录 */
async function handleLogin() {
  errorMsg.value = ''
  if (!validate()) return

  loading.value = true
  try {
    await userStore.login({ username: form.username, password: form.password })
    successMsg.value = '登录成功，正在跳转...'
    // 跳回原页面或默认个人页
    const redirect = route.query.redirect || '/profile'
    setTimeout(() => router.push(redirect), 500)
  } catch (e) {
    // 后端返回统一错误提示（不会暴露账号是否存在）
    errorMsg.value = e.message || '登录失败'
  } finally {
    loading.value = false
  }
}
</script>