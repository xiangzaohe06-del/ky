<template>
  <view class="page">
    <NavBar title="设置" :show-back="true" /><view :style="{ height: contentPaddingTop }" />
    <view v-if="loading" class="card">加载中…</view>
    <view v-if="error" class="card">{{ error }}<button size="mini" @click="load">重新加载</button></view>
    <view v-if="loaded" class="card">
      <text class="title">个人资料</text><text class="hint">账号：{{ account.username || account.userName }}（不可修改）</text>
      <text class="label">昵称</text><input v-model="form.nickName" maxlength="30" :disabled="busy" />
      <text class="label">手机号码</text><input v-model="form.phone" type="number" maxlength="11" :disabled="busy" />
      <text class="label">邮箱</text><input v-model="form.email" maxlength="50" :disabled="busy" />
      <text class="label">性别</text><picker :range="sexLabels" :value="Number(form.sex)" :disabled="busy" @change="form.sex = String($event.detail.value)"><view class="select">{{ sexLabels[Number(form.sex)] }} ▾</view></picker>
      <button class="primary" :loading="busy" :disabled="busy" @click="save">保存资料</button>
    </view>
    <view class="card">
      <text class="title">修改密码</text><text class="hint">新密码为8～20位非空格英文字母、数字或符号。修改成功后重新登录。</text>
      <text class="label">当前密码</text><input v-model="password.oldPassword" password maxlength="128" :disabled="busy" />
      <text class="label">新密码</text><input v-model="password.newPassword" password maxlength="20" :disabled="busy" />
      <text class="label">确认新密码</text><input v-model="password.confirm" password maxlength="20" :disabled="busy" />
      <button :disabled="busy || !loaded" :loading="busy" @click="changePassword">修改密码</button>
    </view>
    <view v-if="loaded" class="card"><text class="title">账号信息</text><text class="hint">角色：{{ roleGroup || '未分配' }}</text><text class="hint">岗位：{{ postGroup || '未分配' }}</text></view>
    <view class="card"><text class="title">本机数据说明</text><text class="hint">退出登录会清除教师登录信息，学生作业回执会保留在本机。请妥善保存个人回执，避免清除小程序全部数据后无法找回。</text><button :disabled="busy" @click="logout">退出登录</button></view>
  </view>
</template>
<script setup>
import { ref, onUnmounted } from 'vue'
import { onLoad, onHide } from '@dcloudio/uni-app'
import NavBar from '@/components/nav-bar/nav-bar.vue'
import { useStatusBar } from '@/composables/useStatusBar'
import { getProfile, updateProfile, updatePassword } from '@/common/api/settings'
import { getUser, setUser, removeToken } from '@/common/utils/auth'
import { msgInfo, msgSuccess, confirm } from '@/common/utils/modal'
const { contentPaddingTop } = useStatusBar()
const loading = ref(false), loaded = ref(false), busy = ref(false), error = ref(''), account = ref({}), roleGroup = ref(''), postGroup = ref('')
const sexLabels = ['男', '女', '未知'], form = ref({nickName:'', phone:'', email:'', sex:'2'}), password = ref({oldPassword:'', newPassword:'', confirm:''})
onLoad(load)
function clearPasswords() { password.value = { oldPassword:'', newPassword:'', confirm:'' } }
onHide(clearPasswords); onUnmounted(clearPasswords)
function cacheUser(user) { setUser({ ...(getUser() || {}), ...user, username: user.username || user.userName }) }
async function load() {
  if (loading.value || busy.value) return
  loading.value = true; error.value = ''
  try { const result = await getProfile(); account.value = result.data; roleGroup.value = result.roleGroup; postGroup.value = result.postGroup
    form.value = { nickName: result.data.nickName || '', phone: result.data.phone || '', email: result.data.email || '', sex: ['0','1','2'].includes(String(result.data.sex)) ? String(result.data.sex) : '2' }; cacheUser(result.data); loaded.value = true
  } catch (e) { error.value = e.message || '资料加载失败' } finally { loading.value = false }
}
async function save() {
  if (busy.value) return
  const data = Object.fromEntries(Object.entries(form.value).map(([key,value]) => [key,String(value).trim()]))
  if (!data.nickName) return msgInfo('请填写昵称')
  if (data.phone && !/^1\d{10}$/.test(data.phone)) return msgInfo('请填写11位手机号码')
  if (data.email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(data.email)) return msgInfo('邮箱格式不正确')
  busy.value = true
  try { await updateProfile(data); account.value = { ...account.value, ...data }; cacheUser(account.value); msgSuccess('资料已保存') } catch { /* 请求已提示，保留输入 */ } finally { busy.value = false }
}
function exit() { removeToken(); uni.removeStorageSync('app_user'); clearPasswords(); uni.reLaunch({url:'/pages/login/index'}) }
async function logout() { if (!busy.value && await confirm('确定退出当前教师账号？学生作业回执将保留。')) exit() }
async function changePassword() {
  if (busy.value) return
  if (!password.value.oldPassword || !/^[\x21-\x7E]{8,20}$/.test(password.value.newPassword)) return msgInfo('请填写当前密码和符合要求的新密码')
  if (password.value.newPassword !== password.value.confirm) return msgInfo('两次新密码不一致')
  if (password.value.newPassword === password.value.oldPassword) return msgInfo('新密码不能与旧密码相同')
  busy.value = true
  try { if (!await confirm('确认修改密码并重新登录？')) return; await updatePassword({oldPassword:password.value.oldPassword,newPassword:password.value.newPassword}); msgSuccess('密码已修改，请重新登录'); exit() } catch { /* 请求已提示 */ } finally { busy.value = false }
}
</script>
<style>page { padding-top: 0; }</style>
<style scoped>
.page { padding-bottom: 40rpx; background:#f5f5f5; min-height:100vh; }.card { background:#fff; border-radius:22rpx; padding:28rpx; margin:24rpx; }.title { display:block; font-size:32rpx; font-weight:600; margin-bottom:16rpx; }.hint { display:block; font-size:25rpx; color:#888; line-height:1.8; overflow-wrap:anywhere; }.label { display:block; font-size:27rpx; margin:24rpx 0 12rpx; }input,.select { background:#f6f6f6; border-radius:12rpx; padding:20rpx; font-size:28rpx; }button { margin-top:28rpx; font-size:29rpx; }.primary { background:#ef9736; color:white; }
</style>
