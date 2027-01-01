<script setup>
import { reactive, ref, computed, watch, inject } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { User, LockKeyhole, IdCard, ArrowRight, Eye, EyeOff } from 'lucide-vue-next'
import { ElMessage } from 'element-plus'
import { account } from '../api/account'
import { session } from '../api/http'
import Brand from '../components/Brand.vue'

const user = inject('user')
const route = useRoute()
const router = useRouter()
const register = computed(() => route.path === '/register')
const form = reactive({ username: '', password: '', name: '' })
const touched = reactive({ username: false, password: false, name: false })
const show = ref(false)
const busy = ref(false)

const errors = computed(() => ({
  username: /^[a-zA-Z0-9_]{4,24}$/.test(form.username) ? '' : '请输入 4–24 位字母、数字或下划线',
  password: form.password.trim() && /^[ -~]{8,32}$/.test(form.password) ? '' : '请输入 8–32 位英文字母、数字或半角符号',
  name: !register.value || form.name.trim() ? '' : '请填写姓名'
}))

watch(register, () => {
  show.value = false
  form.password = ''
  form.name = ''
  Object.keys(touched).forEach(key => { touched[key] = false })
})

async function submit() {
  Object.keys(touched).forEach(key => { touched[key] = true })
  if (busy.value || Object.values(errors.value).some(Boolean)) return
  busy.value = true
  try {
    const { username, password, name } = form
    if (register.value) {
      await account.register({ username, password, name: name.trim() })
      ElMessage.success('账号已创建，请登录')
      await router.replace('/login')
    } else {
      const result = await account.login({ username, password })
      session.write(result.token)
      user.value = result.user
      await router.replace('/')
    }
  } catch { /* 错误已由响应拦截器提示，保留表单便于修正 */ }
  finally { busy.value = false }
}
</script>

<template>
  <main class="auth">
    <section class="poster">
      <div class="mast"><Brand /><span class="edition">CAMPUS KIT</span></div>
      <div class="hero">
        <h1>校园器材借还<br>管理系统<span>.</span></h1>
        <img src="/kit-poster.svg" alt="相机、篮球和耳机组成的器材插画">
      </div>
      <div class="baseline"><span>影像摄影</span><i />音频录制<i />演示教学<i />运动户外</div>
    </section>
    <section class="access">
      <form @submit.prevent="submit" novalidate>
        <h2>{{ register ? '创建学生账号' : '欢迎回来' }}</h2>
        <p class="sub">{{ register ? '填写以下信息，注册后即可申请借用器材。' : '登录后查看器材库存和借还进度。' }}</p>
        <div class="field">
          <label for="username">账号</label>
          <div class="input-icon">
            <User />
            <input v-model.trim="form.username" id="username" placeholder="请输入账号" autocomplete="username" maxlength="24"
              @input="touched.username = true" @blur="touched.username = true" required>
          </div>
          <small v-if="touched.username && errors.username" class="error">{{ errors.username }}</small>
        </div>
        <div v-if="register" class="field">
          <label for="name">姓名</label>
          <div class="input-icon">
            <IdCard />
            <input v-model="form.name" id="name" autocomplete="name" placeholder="请输入姓名" maxlength="30"
              @input="touched.name = true" @blur="touched.name = true" required>
          </div>
          <small v-if="touched.name && errors.name" class="error">{{ errors.name }}</small>
        </div>
        <div class="field">
          <label for="password">密码</label>
          <div class="input-icon">
            <LockKeyhole />
            <input v-model="form.password" id="password" :type="show ? 'text' : 'password'" :autocomplete="register ? 'new-password' : 'current-password'"
              :placeholder="register ? '8–32 位英文、数字或半角符号' : '请输入密码'" maxlength="32" required
              @input="touched.password = true" @blur="touched.password = true">
            <button class="icon-btn eye" type="button" :aria-label="show ? '隐藏密码' : '显示密码'" @click="show = !show">
              <EyeOff v-if="show" /><Eye v-else />
            </button>
          </div>
          <small v-if="touched.password && errors.password" class="error">{{ errors.password }}</small>
        </div>
        <button type="submit" class="btn primary submit" :disabled="busy">
          {{ busy ? '提交中…' : register ? '注册' : '登录' }} <ArrowRight />
        </button>
        <p class="switch">{{ register ? '已有账号？' : '还没有账号？' }}
          <router-link :to="register ? '/login' : '/register'">{{ register ? '返回登录' : '注册学生账号' }}</router-link>
        </p>
      </form>
    </section>
  </main>
</template>

<style scoped>
.auth { background: white; min-height: 100vh; min-height: 100dvh; display: grid; grid-template-columns: 52% 48%; }
.poster {
  background: #f5f0e3;
  background-image: radial-gradient(#e5decf 1px, transparent 1.25px);
  background-size: 18px 18px;
  padding: clamp(32px,5vh,70px) 5vw; display: flex; flex-direction: column; justify-content: space-between;
  color: #232926; overflow: hidden;
}
.mast,.baseline { display: flex; align-items: center; justify-content: space-between; gap: 10px; }
.edition { font: 700 12px monospace; letter-spacing: 2px; }
.baseline { justify-content: flex-start; gap: 16px; font-size: 13px; font-weight: 600; }
.baseline i { width: 4px; height: 4px; border-radius: 50%; background: var(--accent); }
.hero { position: relative; margin: 32px 0 12px; }
.hero h1 { position: relative; font-size: clamp(42px,min(4.7vw,7vh),94px); font-weight: 900; letter-spacing: -.045em; line-height: 1.14; }
.hero h1 span { color: var(--accent); }
.hero img { width: 114%; max-height: 52vh; margin: -6% -7% 0; display: block; }
.access { display: grid; place-items: center; padding: 44px clamp(24px,7vw,150px); }
form { max-width: 400px; width: 100%; }
h2 { font-size: 34px; font-weight: 800; letter-spacing: -.04em; }
.sub { color: var(--muted); margin: 10px 0 38px; font-size: 15px; }
.field { margin-bottom: 20px; }
.input-icon input { height: 50px; padding-right: 44px; }
.eye { position: absolute; right: 9px; top: 50%; transform: translateY(-50%); }
.submit { margin-top: 10px; width: 100%; min-height: 50px; font-size: 16px; }
.switch { text-align: center; margin-top: 26px; color: var(--muted); }
.switch a { color: var(--rust); font-weight: 700; }
@media(max-width:760px) {
  .auth { display: flex; flex-direction: column; }
  .poster { padding: 20px 7vw; position:relative; }
  .hero { margin: 18px 0 0; }
  .hero h1 { font-size: clamp(21px,5vw,28px); letter-spacing: 0; }
  .hero img { position: absolute; width: min(52vw,225px); right: 1vw; bottom: -28px; }
  .edition,.baseline { display: none; }
  .access { flex: 1; align-items: start; padding: 48px 7vw; }
  h2 { font-size: 28px; }
  .sub { margin-bottom: 28px; font-size: 14px; }
}
</style>
