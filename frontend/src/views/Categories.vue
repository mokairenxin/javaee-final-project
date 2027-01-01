<script setup>
import { computed, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Pencil, Trash2 } from 'lucide-vue-next'
import { catalog } from '../api/catalog'
import { confirm, useList } from '../useList'
import OrderBy from '../components/OrderBy.vue'
import ListState from '../components/ListState.vue'
import Pager from '../components/Pager.vue'

const editing = ref(null)
const busy = ref(false)
const touched = ref(false)
const { load, failed, rows, loading, query } = useList(async () => {
  const list = await catalog.categories()
  return { list, total: list.length }
}, {}, 100)

// 分类是器材表单的全量选项，最多 100 项，复用后在本地排序、分页。
const page = reactive({ pageNum: 1, pageSize: 9 })
const cards = computed(() => {
  const sign = query.order === 'asc' ? 1 : -1
  const start = (page.pageNum - 1) * page.pageSize
  return [...rows.value].sort((a, b) => (a.id - b.id) * sign).slice(start, start + page.pageSize)
})
function edit(row = { name: '', description: '' }) {
  touched.value = false
  editing.value = { ...row }
}
async function save() {
  const { id, name, description } = editing.value
  touched.value = true
  if (!name.trim() || busy.value) return
  busy.value = true
  try {
    await catalog.saveCategory(id, { name: name.trim(), description })
    ElMessage.success('分类已保存')
    editing.value = null
    if (!id) { page.pageNum = 1; query.order = 'desc' }
    await load()
  } catch { /* 保留表单 */ }
  finally { busy.value = false }
}
async function remove(row) {
  if (!await confirm('确定删除「' + row.name + '」？请先移出该分类下的所有器材。', '删除分类', '删除')) return
  busy.value = true
  try {
    await catalog.deleteCategory(row.id)
    ElMessage.success('分类已删除')
    if (cards.value.length === 1 && page.pageNum > 1) page.pageNum--
    await load()
  } catch { /* 接口统一提示 */ }
  finally { busy.value = false }
}
</script>

<template>
  <div class="between page-title">
    <h1>分类管理 <small>{{ rows.length }} 个分类</small></h1>
    <div class="inline">
      <span class="note">按编号</span>
      <OrderBy :query="query" @order="(_, order) => { query.order = order; page.pageNum = 1 }" />
      <button class="btn primary" @click="edit()"><Plus /> 新增分类</button>
    </div>
  </div>
  <ListState :loading="loading" :failed="failed" :empty="!rows.length" message="暂无分类，请先新增分类" @retry="load()">
    <div class="cards">
      <article class="panel" v-for="row in cards" :key="row.id">
        <div class="between"><h2>{{ row.name }}</h2><span class="note">#{{ row.id }}</span></div>
        <p class="minor">{{ row.description || '暂无分类说明' }}</p>
        <div class="actions">
          <button class="btn sm" @click="edit(row)"><Pencil /> 编辑</button>
          <button class="btn sm danger" :disabled="busy" @click="remove(row)"><Trash2 /> 删除</button>
        </div>
      </article>
    </div>
    <Pager :total="rows.length" :query="page" @change="n => page.pageNum = n" />
  </ListState>
  <el-dialog v-if="editing" :model-value="true" :title="editing.id ? '编辑分类' : '新增分类'" width="435px"
    :show-close="!busy" :close-on-click-modal="false" :close-on-press-escape="!busy" @close="editing = null">
    <form class="stack" @submit.prevent="save" novalidate>
      <label class="field">分类名称
        <input v-model="editing.name" maxlength="20" placeholder="例如：影像摄影" @input="touched = true" @blur="touched = true" required>
        <small class="error" v-if="touched && !editing.name.trim()">请填写分类名称</small>
      </label>
      <label class="field">分类说明<textarea v-model="editing.description" maxlength="150" rows="4" placeholder="可填写适用场景或器材范围" /></label>
      <div class="actions">
        <button class="btn" type="button" :disabled="busy" @click="editing = null">取消</button>
        <button class="btn primary" :disabled="busy">{{ busy ? '保存中…' : '保存分类' }}</button>
      </div>
    </form>
  </el-dialog>
</template>
<style scoped>
.cards { display: grid; grid-template-columns: repeat(auto-fill, minmax(min(320px, 100%),1fr)); gap: 18px; }
article { padding: 24px; display: flex; flex-direction: column; gap: 16px; overflow-wrap: anywhere; }
article p { flex: 1; min-height: 36px; }
</style>
