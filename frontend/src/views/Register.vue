<template>
  <div class="container">
    <h1>用户注册</h1>

    <div v-if="errorMsg" class="message error">{{ errorMsg }}</div>
    <div v-if="successMsg" class="message success">{{ successMsg }}</div>

    <form @submit.prevent="handleRegister" novalidate>
      <div class="form-group">
        <label for="username">登录名（3-20位）</label>
        <input
          id="username"
          v-model.trim="form.username"
          type="text"
          placeholder="请输入登录名"
          :class="{ error: fieldErrors.username }"
        />
        <div v-if="fieldErrors.username" class="field-error">{{ fieldErrors.username }}</div>
      </div>

      <div class="form-group">
        <label for="nickname">昵称</label>
        <input
          id="nickname"
          v-model.trim="form.nickname"
          type="text"
          placeholder="请输入昵称"
          :class="{ error: fieldErrors.nickname }"
        />
        <div v-if="fieldErrors.nickname" class="field-error">{{ fieldErrors.nickname }}</div>
      </div>

      <div class="form-group">
        <label for="password">密码（6-20位）</label>
        <input
          id="password"
          v-model="form.password"
          type="password"
          placeholder="请输入密码"
          :class="{ error: fieldErrors.password }"
        />
        <div v-if="fieldErrors.password" class="field-error">{{ fieldErrors.password }}</div>
      </div>

      <div class="form-group">
        <label for="confirmPassword">确认密码</label>
        <input
          id="confirmPassword"
          v-model="form.confirmPassword"
          type="password"
          placeholder="请再次输入密码"
          :class="{ error: fieldErrors.confirmPassword }"
        />
        <div v-if="fieldErrors.confirmPassword" class="field-error">{{ fieldErrors.confirmPassword }}</div>
      </div>

      <div class="form-group">
        <label for="email">邮箱（可选）</label>
        <input
          id="email"
          v-model.trim="form.email"
          type="email"
          placeholder="选填"
        />
      </div>

      <button type="submit" class="btn btn-primary" :disabled="loading">
        {{ loading ? '注册中...' : '注册' }}
      </button>
    </form>

    <div class="link">
      已有账号？<router-link to="/login">去登录</router-link>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { register } from '../api/user'

const router = useRouter()

const form = reactive({
  username: '',
  nickname: '',
  password: '',
  confirmPassword: '',
  email: ''
})

const fieldErrors = reactive({})
const errorMsg = ref('')
const successMsg = ref('')
const loading = ref(false)

/** 前端字段校验 */
function validate() {
  Object.keys(fieldErrors).forEach(k => delete fieldErrors[k])
  let ok = true

  if (!form.username) {
    fieldErrors.username = '登录名不能为空'; ok = false
  } else if (form.username.length < 3 || form.username.length > 20) {
    fieldErrors.username = '登录名长度需在 3-20 之间'; ok = false
  }

  if (!form.nickname) {
    fieldErrors.nickname = '昵称不能为空'; ok = false
  }

  if (!form.password) {
    fieldErrors.password = '密码不能为空'; ok = false
  } else if (form.password.length < 6 || form.password.length > 20) {
    fieldErrors.password = '密码长度需在 6-20 之间'; ok = false
  }

  if (!form.confirmPassword) {
    fieldErrors.confirmPassword = '请再次输入密码'; ok = false
  } else if (form.password !== form.confirmPassword) {
    fieldErrors.confirmPassword = '两次输入的密码不一致'; ok = false
  }

  return ok
}

async function handleRegister() {
  errorMsg.value = ''
  successMsg.value = ''
  if (!validate()) return

  loading.value = true
  try {
    await register({ ...form })
    successMsg.value = '注册成功！即将跳转登录页...'
    setTimeout(() => router.push('/login'), 1500)
  } catch (e) {
    errorMsg.value = e.message || '注册失败'
  } finally {
    loading.value = false
  }
}
</script>