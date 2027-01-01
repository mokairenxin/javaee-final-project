<script setup>
import { ref, inject, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, MapPin, ArrowUpRight, Pencil, Trash2, RefreshCw } from 'lucide-vue-next'
import { catalog } from '../api/catalog'
import { useList, confirm } from '../useList'
import SearchBox from '../components/SearchBox.vue'
import OrderBy from '../components/OrderBy.vue'
import ListState from '../components/ListState.vue'
import Pager from '../components/Pager.vue'
import KitImage from '../components/KitImage.vue'
import EquipmentForm from '../components/EquipmentForm.vue'
import LoanForm from '../components/LoanForm.vue'

const user = inject('user')
const admin = computed(() => user.value.role === 1)
const categories = ref([])
const editing = ref(null)
const borrowing = ref(null)
const detail = ref(null)
const busy = ref(false)
const { rows, loading, total, query, failed, load } = useList(async params => {
  const [page, list] = await Promise.all([catalog.list(params), catalog.categories()])
  categories.value = list
  return page
}, { sort: 'id', categoryId: undefined, onlyAvailable: false }, 12)

function filter(changes) {
  Object.assign(query, changes)
  load(1)
}
async function inspect(item) {
  if (busy.value) return
  busy.value = true
  try { detail.value = await catalog.detail(item.id) }
  catch { load() }
  finally { busy.value = false }
}
function select(item) {
  detail.value = null
  if (admin.value) editing.value = item
  else borrowing.value = item
}
async function remove(item) {
  if (!await confirm('确定删除「' + item.name + '」？已有借还记录的器材无法删除。', '删除器材', '确定删除')) return
  busy.value = true
  try {
    await catalog.delete(item.id)
    detail.value = null
    ElMessage.success('器材已删除')
    load()
  } catch { /* 失败时保留详情 */ }
  finally { busy.value = false }
}
function saved() {
  const added = !editing.value.id
  editing.value = null
  if (added) filter({ keyword: '', categoryId: undefined, onlyAvailable: false, sort: 'id', order: 'desc' })
  else load()
}
</script>

<template>
  <div class="between page-title">
    <h1>{{ admin ? '器材管理' : '器材大厅' }} <small v-if="!loading && !failed">{{ total }} 种器材</small></h1>
    <div class="inline commands">
      <SearchBox :model-value="query.keyword" placeholder="搜索器材名称或编号" @search="keyword => filter({keyword})" />
      <button v-if="admin" class="btn primary" @click="editing = {}"><Plus /> 新增器材</button>
    </div>
  </div>
  <div class="between filters">
    <div class="pills">
      <button :class="{ active: !query.categoryId }" @click="filter({ categoryId: undefined })">全部器材</button>
      <button v-for="category in categories" :key="category.id" :class="{ active: category.id === query.categoryId }"
        :title="category.description" @click="filter({ categoryId: category.id })">{{ category.name }}</button>
    </div>
    <div class="inline options">
      <label class="inline"><input type="checkbox" v-model="query.onlyAvailable" @change="load(1)">仅看可借</label>
      <OrderBy :query="query" :options="{id:'入库顺序', name:'器材名称', available:'可借数量'}" @order="(sort,order) => filter({sort,order})"/>
      <button class="icon-btn" title="刷新库存" aria-label="刷新库存" @click="load()"><RefreshCw /></button>
    </div>
  </div>
  <ListState :loading="loading" :failed="failed" :empty="!rows.length" message="没有找到符合条件的器材" @retry="load()">
    <template #empty>
      <button class="btn sm" @click="filter({ categoryId: undefined, keyword: '', onlyAvailable: false })">重置筛选</button>
    </template>
    <div class="catalog">
      <article v-for="item in rows" :key="item.id" class="panel kit">
        <button class="preview" :disabled="busy" :aria-label="'查看' + item.name + '详情'" @click="inspect(item)">
          <KitImage :item="item" />
          <span class="code">{{ item.code }}</span>
        </button>
        <div class="body">
          <button class="item-title" @click="inspect(item)" :title="item.name">{{ item.name }}</button>
          <p class="place minor"><MapPin /> <span :title="item.location">{{ item.location }}</span></p>
          <div class="footer between">
            <span :class="['stock', {out: !item.available}]">
              {{ item.available ? '可借 ' + item.available + ' / ' + item.total : '已借完' }}
            </span>
            <button v-if="admin" class="btn sm" @click="select(item)"><Pencil /> 编辑</button>
            <button v-else class="btn sm" :disabled="!item.available" @click="select(item)">借用 <ArrowUpRight /></button>
          </div>
        </div>
      </article>
    </div>
    <Pager :total="total" :query="query" @change="load"/>
  </ListState>

  <el-dialog v-if="detail" :model-value="true" title="器材详情" width="465px" @close="detail = null">
    <div class="stack">
      <KitImage :item="detail" style="height:188px;border-radius:12px" />
      <div>
        <h2>{{ detail.name }}</h2>
        <p class="note">{{ detail.categoryName }} · {{ detail.code }}</p>
      </div>
      <div class="between"><span class="inline"><MapPin /> {{ detail.location }}</span><b>可借 {{ detail.available }} / {{ detail.total }}</b></div>
      <p v-if="detail.description" class="prose">{{ detail.description }}</p>
      <div class="actions">
        <button v-if="admin" class="btn danger" :disabled="busy" @click="remove(detail)"><Trash2 /> 删除器材</button>
        <button class="btn primary" :disabled="busy || (!admin && !detail.available)" @click="select(detail)">
          {{ admin ? '编辑器材' : detail.available ? '申请借用' : '已借完' }}
        </button>
      </div>
    </div>
  </el-dialog>
  <EquipmentForm v-if="editing" :item="editing" :categories="categories" @close="editing = null" @saved="saved" />
  <LoanForm v-if="borrowing" :item="borrowing" @close="borrowing = null" @saved="borrowing = null; load()" />
</template>

<style scoped>
.options label { gap: 7px; font-size: 13px; cursor: pointer; }
.options input { width: 15px; height: 15px; margin: 0; accent-color: var(--accent); }
.catalog { display: grid; grid-template-columns: repeat(4,minmax(0,1fr)); gap: 22px; }
.kit { overflow: hidden; transition: box-shadow .2s; }
.kit:hover { box-shadow: 0 7px 20px #2833250c; }
.preview { width: 100%; position: relative; display: block; }
.picture { height: clamp(142px,12.5vw,196px); }
.code { position: absolute; top: 12px; left: 12px; border-radius: 6px; padding: 4px 7px; color: #495449; background: #ffffffb8; font: 600 11px/1.25 monospace; letter-spacing: .055em; max-width: calc(100% - 24px); }
.body { padding: 17px 19px; }
.item-title,.place span,.code { display: block; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.item-title { font-size: 18px; font-weight: 700; max-width: 100%; }
.item-title:hover { color: var(--rust); }
.place { display: flex; align-items: center; gap: 4px; margin-top: 5px; font-size: 13px; }
.place .lucide { width: 14px; }
.footer { border-top: 1px solid #f0f0eb; padding-top: 13px; margin-top: 15px; }
.stock { color: var(--green); font-size: 13px; display: flex; align-items: center; font-weight: 600; gap: 6px; }
.stock::before { content: ""; background: #4b9872; width: 7px; height: 7px; border-radius: 50%; }
.stock.out { color: var(--muted); }
.stock.out::before { background: #bebfba; }
.kit .btn { color: var(--rust); border-color: transparent; background: var(--tint); }
.kit .btn:hover:enabled { color: #fff; background: var(--accent); }
@media(max-width:1120px) { .catalog { grid-template-columns: repeat(3,minmax(0,1fr)); gap: 18px; } }
@media(max-width:840px) { .catalog { grid-template-columns: repeat(2,minmax(0,1fr)); gap: 14px; } }
@media(max-width:600px) {
  .catalog { gap: 10px; }
  .body { padding: 12px; }
  .item-title { font-size: 15px; }
  .footer { gap: 6px; margin-top: 9px; padding-top: 10px; }
  .kit .btn { padding: 0 9px; min-height: 30px; }
  .kit .btn .lucide { display:none; }
  .stock { font-size: 12px; gap: 4px; }
  .stock::before { display: none; }
  .picture { height: 120px; padding-top: 16px; }
  .picture:has(img) { padding-top: 0; }
  .code { font-size: 10px; top: 6px; left: 6px; }
  .options { width: 100%; }
  .options label { margin-right:auto; }
}
@media(max-width:353px) { .catalog { grid-template-columns: minmax(0,1fr); } }
</style>
