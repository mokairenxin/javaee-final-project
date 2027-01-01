<script setup>
import { inject, ref } from 'vue'
import { useRouter } from 'vue-router'
import { LogOut, Boxes, LayoutGrid, ClipboardList, UsersRound } from 'lucide-vue-next'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import { account } from './api/account'
import { session } from './api/http'
import Brand from './components/Brand.vue'
import Avatar from './components/Avatar.vue'

const router = useRouter()
const user = inject('user')
const busy = ref(false)

async function logout() {
  busy.value = true
  try {
    await account.logout()
    user.value = null
    session.clear()
    await router.replace('/login')
  } catch { /* 失败保留会话，允许重试 */ }
  finally { busy.value = false }
}
</script>

<template>
  <el-config-provider :locale="zhCn">
    <router-view v-if="$route.meta.guest" />
    <template v-else-if="user">
      <header class="app-top">
        <div class="wrap bar">
          <router-link to="/" aria-label="首页"><Brand /></router-link>
          <nav aria-label="主导航">
            <router-link to="/equipment"><LayoutGrid />{{ user.role === 1 ? '器材管理' : '器材大厅' }}</router-link>
            <router-link to="/loans"><ClipboardList />{{ user.role === 1 ? '借还管理' : '我的借还' }}</router-link>
            <router-link v-if="user.role === 1" to="/users"><UsersRound />用户管理</router-link>
            <router-link v-if="user.role === 1" to="/categories"><Boxes />分类管理</router-link>
          </nav>
          <router-link to="/profile" title="个人资料" class="me">
            <Avatar :person="user" /><span>{{ user.name }}</span>
          </router-link>
          <button class="icon-btn" title="退出登录" aria-label="退出登录" :disabled="busy" @click="logout"><LogOut /></button>
        </div>
      </header>
      <main class="wrap content"><router-view /></main>
    </template>
  </el-config-provider>
</template>
