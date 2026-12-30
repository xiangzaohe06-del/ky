<template>
  <view class="page">
    <!-- Logo / 标题区域 -->
    <view class="brand">
      <view class="brand-icon">🎓</view>
      <view class="brand-name">教师助手</view>
      <view class="brand-desc">教学 · 科研 一站式助手</view>
    </view>

    <!-- 登录表单卡片 -->
    <view class="card">
      <view class="card-title">账号登录</view>

      <!-- 用户名 -->
      <view class="form-item">
        <view class="form-label">用户名</view>
        <input
          class="form-input"
          v-model="username"
          placeholder="请输入用户名"
          :disabled="loading"
        />
      </view>

      <!-- 密码 -->
      <view class="form-item">
        <view class="form-label">密码</view>
        <view class="input-wrapper">
          <input
            class="form-input"
            v-model="password"
            type="text"
            :password="!showPassword"
            placeholder="请输入密码"
            :disabled="loading"
          />
          <view class="eye-btn" @click="showPassword = !showPassword">
            <uni-icons :type="showPassword ? 'eye' : 'eye-slash'" size="22" color="#8c8c8c"></uni-icons>
          </view>
        </view>
      </view>

      <!-- 验证码 -->
      <view class="form-item">
        <view class="form-label">验证码</view>
        <view class="captcha-row">
          <input
            class="form-input captcha-input"
            v-model="captcha"
            placeholder="请输入验证码"
            :disabled="loading"
          />
          <view class="captcha-img" @click="loadCaptcha">
            <image
              v-if="captchaImg"
              :src="captchaImg"
              class="captcha-image"
              mode="scaleToFill"
            />
            <view v-else class="captcha-loading">加载中</view>
          </view>
        </view>
      </view>

      <!-- 登录按钮 -->
      <button
        class="login-btn"
        :class="{ 'login-btn--loading': loading }"
        :disabled="loading"
        @click="handleLogin"
      >
        {{ loading ? '登录中...' : '登 录' }}
      </button>
      <view class="student-entry" @click="goStudentCheckin">学生课堂签到（无需教师账号）</view>
      <view class="student-entry" @click="goStudentHomework">学生作业入口（无需教师账号）</view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { login, getCaptcha } from '@/common/api/auth'
import { setToken, setUser, isLoggedIn } from '@/common/utils/auth'
import { msgError, msgSuccess, msgInfo } from '@/common/utils/modal'

// ============ 已登录则跳过 ============
onMounted(() => {
  if (isLoggedIn()) {
    uni.reLaunch({ url: '/pages/research/index' })
    return
  }
  loadCaptcha()
})

// ============ 表单数据 ============
const username = ref('')
const password = ref('')
const captcha = ref('')
const captchaImg = ref('')
const captchaId = ref('')
const loading = ref(false)
const showPassword = ref(false)
function goStudentCheckin() { uni.navigateTo({ url: '/pages/checkin/index' }) }
function goStudentHomework() { uni.navigateTo({ url: '/pages/homework-submit/index' }) }

// ============ 获取验证码 ============
const loadCaptcha = async () => {
  try {
    const res = await getCaptcha()
    captchaImg.value = res.base64Captcha
    captchaId.value = res.captchaId
    captcha.value = ''
  } catch {
    // 错误已在 request 拦截器中处理
  }
}

// ============ 登录逻辑 ============
const handleLogin = async () => {
  // 校验
  if (!username.value.trim()) {
    msgError('请输入用户名')
    return
  }
  if (!password.value.trim()) {
    msgError('请输入密码')
    return
  }
  if (!captcha.value.trim()) {
    msgError('请输入验证码')
    return
  }

  loading.value = true
  try {
    const result = await login({
      username: username.value.trim(),
      password: password.value,
      captcha: captcha.value.trim(),
      captchaId: captchaId.value
    })
    if (result && result.token) {
      setToken(result.token)
      if (result.user) {
        setUser(result.user)
      }
      msgSuccess('登录成功')
      // 跳转到科研首页
      setTimeout(() => {
        uni.reLaunch({ url: '/pages/research/index' })
      }, 300)
    } else {
      msgInfo('登录失败，请稍后再试')
      loadCaptcha()
    }
  } catch {
    // 错误已在 request 拦截器中处理
    loadCaptcha()
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
page {
  padding: 0;
}

.page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  background: linear-gradient(160deg, $primary-color 0%, #022975 60%, $bg-color-page 60%);
}

// ============ 品牌区域 ============
.brand {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: calc(120rpx + env(safe-area-inset-top));
  padding-bottom: 60rpx;
}

.brand-icon {
  font-size: 96rpx;
  margin-bottom: 24rpx;
}

.brand-name {
  font-size: 56rpx;
  font-weight: 700;
  color: #ffffff;
  letter-spacing: 8rpx;
  margin-bottom: 16rpx;
}

.brand-desc {
  font-size: $font-size-sm;
  color: rgba(255, 255, 255, 0.85);
  letter-spacing: 4rpx;
}

// ============ 登录卡片 ============
.card {
  width: 640rpx;
  background: #ffffff;
  border-radius: 24rpx;
  box-shadow: 0 8rpx 32rpx rgba(0, 0, 0, 0.08);
  padding: 48rpx 40rpx 40rpx;
}

.card-title {
  font-size: 36rpx;
  font-weight: 600;
  color: $text-color-primary;
  text-align: center;
  margin-bottom: 40rpx;
}

.student-entry { margin-top: 32rpx; text-align: center; color: #d47c18; font-size: 28rpx; padding: 16rpx 0; }

// ============ 表单项 ============
.form-item {
  margin-bottom: 28rpx;
}

.form-label {
  font-size: $font-size-sm;
  color: $text-color-secondary;
  margin-bottom: 12rpx;
  padding-left: 4rpx;
}

.form-input {
  width: 100%;
  height: 88rpx;
  background: $bg-color-page;
  border-radius: 12rpx;
  padding: 0 24rpx;
  font-size: $font-size-base;
  color: $text-color-primary;
  box-sizing: border-box;

  &::placeholder {
    color: $text-color-placeholder;
  }
}

.input-wrapper {
  position: relative;
  width: 100%;
}

.input-wrapper .form-input {
  padding-right: 80rpx;
}

.eye-btn {
  position: absolute;
  right: 12rpx;
  top: 50%;
  transform: translateY(-50%);
  width: 64rpx;
  height: 64rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

// ============ 验证码 ============
.captcha-row {
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.captcha-input {
  flex: 1;
}

.captcha-img {
  width: 200rpx;
  height: 88rpx;
  border-radius: 12rpx;
  overflow: hidden;
  background: $bg-color-page;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.captcha-image {
  width: 100%;
  height: 100%;
}

.captcha-loading {
  font-size: $font-size-xs;
  color: $text-color-placeholder;
}

// ============ 登录按钮 ============
.login-btn {
  width: 100%;
  height: 96rpx;
  margin-top: 40rpx;
  background: $primary-color;
  color: #ffffff;
  font-size: $font-size-base;
  font-weight: 500;
  border-radius: 12rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border: none;
  transition: opacity 0.2s;

  &::after {
    border: none;
  }

  &:active {
    opacity: 0.85;
  }

  &--loading {
    opacity: 0.7;
  }
}
</style>
