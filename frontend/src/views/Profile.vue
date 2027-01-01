<script setup>
import { inject, ref } from 'vue'
import { Camera, ArrowLeft } from 'lucide-vue-next'
import { ElMessage } from 'element-plus'
import { account } from '../api/account'
import Avatar from '../components/Avatar.vue'

const user = inject('user')
const name = ref(user.value.name)
const saving = ref(false)
const avatar = ref(null)

async function save(file) {
  if (saving.value) return
  if (file && (!/^image\/(png|jpeg|gif)$/.test(file.type) || file.size > 2 * 1024 ** 2)) {
    ElMessage.warning('请选择 2 MB 以内的 JPG、PNG 或 GIF 图片')
    return
  }
  if (!file && !name.value.trim()) return
  saving.value = true
  try {
    if (file) user.value = await account.changeAvatar(file)
    else {
      await account.changeName(name.value.trim())
      user.value = await account.current()
      name.value = user.value.name
    }
    ElMessage.success(file ? '头像已更新' : '姓名已保存')
  } catch { /* 统一错误提示 */ }
  finally { saving.value = false }
}
</script>

<template>
  <div class="profile">
    <router-link class="inline minor" to="/"><ArrowLeft /> 返回首页</router-link>
    <form class="panel stack" @submit.prevent="save()">
      <h1>个人资料</h1>
      <div class="inline">
        <Avatar :person="user" style="--size: 76px" />
        <div>
          <button class="btn sm" type="button" :disabled="saving" @click="avatar.click()"><Camera /> 更换头像</button>
          <input ref="avatar" hidden type="file" accept="image/png,image/jpeg,image/gif" @change="save($event.target.files[0]); $event.target.value = ''">
          <p class="note">JPG、PNG、GIF，最大 2 MB</p>
        </div>
      </div>
      <div class="field">账号<input :value="user.username" readonly></div>
      <div class="field">身份<input :value="user.role === 1 ? '管理员' : '学生'" readonly></div>
      <label class="field">姓名<input v-model="name" maxlength="30" required>
        <small v-if="!name.trim()" class="error">姓名不能为空</small>
      </label>
      <button class="btn primary" :disabled="saving || !name.trim() || user.name === name.trim()">保存修改</button>
    </form>
  </div>
</template>

<style scoped>
.profile { margin: auto; max-width: 520px; }
.panel { margin-top: 18px; padding: clamp(20px,4vw,38px); }
.note { margin-top: 8px; }
</style>
