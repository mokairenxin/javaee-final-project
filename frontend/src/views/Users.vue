<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { account } from '../api/account'
import { confirm, useList } from '../useList'
import Avatar from '../components/Avatar.vue'
import SearchBox from '../components/SearchBox.vue'
import OrderBy from '../components/OrderBy.vue'
import ListState from '../components/ListState.vue'
import Pager from '../components/Pager.vue'

const { rows, total, loading, failed, query, load } = useList(account.users, { order: 'desc' })
const busy = ref(false)
async function toggle(person) {
  const action = person.enabled ? '停用' : '启用'
  const warning = person.enabled ? '停用后，该用户将无法登录或操作借单。' : '启用后，该用户可重新登录。'
  if (!await confirm('确定' + action + '账号「' + person.username + '」？' + warning, action + '账号', '确认' + action)) return
  busy.value = true
  try {
    await account.setEnabled(person.id, !person.enabled)
    ElMessage.success('账号已' + action)
    await load()
  } catch { /* 后端拒绝操作时不修改本地状态 */ }
  finally { busy.value = false }
}
</script>

<template>
  <div class="between page-title">
    <h1>用户管理 <small v-if="!loading && !failed">{{ total }} 个账号</small></h1>
    <div class="inline commands">
      <SearchBox :model-value="query.keyword" placeholder="搜索姓名或账号" @search="keyword => { query.keyword = keyword; load(1) }"/>
      <span class="note">按编号</span>
      <OrderBy :query="query" @order="(_,order) => { query.order = order; load(1) }" />
    </div>
  </div>
  <ListState :loading="loading" :failed="failed" :empty="!rows.length" message="没有找到匹配的用户" @retry="load()">
    <div class="panel records">
      <div class="user-row heading"><span>编号</span><span>姓名 / 账号</span><span>身份</span><span>状态</span><span>操作</span></div>
      <div v-for="person in rows" :key="person.id" class="user-row">
        <span class="note serial">#{{ person.id }}</span>
        <div class="inline"><Avatar :person="person" /><div><b>{{ person.name }}</b><p class="note">{{ person.username }}</p></div></div>
        <span class="role">{{ person.role === 1 ? '管理员' : '学生' }}</span>
        <span :class="['badge', person.enabled && 'good']">{{ person.enabled ? '正常' : '已停用' }}</span>
        <div>
          <button v-if="person.role === 0" :disabled="busy" :class="['btn sm', person.enabled && 'danger']" @click="toggle(person)">{{ person.enabled ? '停用' : '启用' }}</button>
          <span v-else class="note">管理员</span>
        </div>
      </div>
    </div>
    <Pager :total="total" :query="query" @change="load" />
  </ListState>
</template>
<style scoped>
.user-row { grid-template-columns: .55fr 2.3fr 1fr 1fr 72px; }
@media(max-width:620px) {
  .user-row { grid-template-columns: minmax(0,1fr) auto 58px; padding: 14px 12px; gap: 8px; }
  .user-row .serial,.user-row .role,.user-row.heading { display:none; }
}
</style>
