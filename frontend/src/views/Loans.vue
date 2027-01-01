<script setup>
import { computed, inject, ref } from 'vue'
import { Download, RefreshCw, Paperclip } from 'lucide-vue-next'
import { ElMessage } from 'element-plus'
import { loans } from '../api/loans'
import { catalog } from '../api/catalog'
import { useList } from '../useList'
import SearchBox from '../components/SearchBox.vue'
import OrderBy from '../components/OrderBy.vue'
import ListState from '../components/ListState.vue'
import Pager from '../components/Pager.vue'
import KitImage from '../components/KitImage.vue'
import LoanDetail from '../components/LoanDetail.vue'
import LoanAction from '../components/LoanAction.vue'
import LoanForm from '../components/LoanForm.vue'

const user = inject('user')
const admin = computed(() => user.value.role === 1)
const labels = { PENDING: '待审批', BORROWED: '借用中', RETURNING: '待验收', RETURNED: '已归还', REJECTED: '已驳回', CANCELLED: '已撤回' }
const { rows, total, query, loading, failed, load } = useList(loans.list, { status: undefined, sort: 'id', order: 'desc' })
const selected = ref(null)
const modal = ref('')
const equipment = ref(null)
const exporting = ref(false)
const busy = ref(false)

function filter(params) {
  Object.assign(query, params)
  load(1)
}
function close() {
  modal.value = ''
  selected.value = null
}
function saved() {
  close()
  load()
}
function open(item, action = 'detail') {
  selected.value = item
  modal.value = action
}
function overdue(item) {
  return item.status === 'BORROWED' && Date.now() > new Date(item.dueDate + 'T23:59:59').getTime()
}
async function edit(item) {
  if (busy.value) return
  busy.value = true
  try {
    equipment.value = await catalog.detail(item.equipmentId)
    if (!equipment.value.available) return ElMessage.warning('当前可借数量为零，暂时无法修改')
    open(item, 'edit')
  } catch { load() }
  finally { busy.value = false }
}
async function exportSheet() {
  exporting.value = true
  try {
    const { status, keyword, sort, order } = query
    await loans.export({ keyword, status, sort, order })
    ElMessage.success('已导出当前筛选的全部借单')
  } catch { /* 接口错误已提示 */ }
  finally { exporting.value = false }
}
</script>
<template>
  <div class="between page-title">
    <h1>{{ admin ? '借还管理' : '我的借还' }} <small v-if="!loading && !failed">{{ total }} 条借单</small></h1>
    <div class="inline commands">
      <SearchBox :model-value="query.keyword" :placeholder="admin ? '搜索器材或借用人' : '搜索器材名称或编号'" @search="keyword => filter({keyword})" />
      <button class="btn" :disabled="exporting || failed || loading || !total" title="导出所有符合筛选条件的借单" @click="exportSheet">
        <Download /> {{ exporting ? '导出中…' : '导出 Excel' }}
      </button>
    </div>
  </div>
  <div class="between filters">
    <div class="pills">
      <button :class="{ active: !query.status }" @click="filter({status: undefined})">全部</button>
      <button v-for="(label,key) in labels" :key="key" :class="{ active: query.status === key }" @click="filter({status:key})">{{ label }}</button>
    </div>
    <div class="inline">
      <OrderBy :query="query" :options="{ id: '借单编号', dueDate: '应还日期' }" @order="(sort,order) => filter({sort,order})" />
      <button class="icon-btn" title="刷新借单" aria-label="刷新借单" @click="load()"><RefreshCw /></button>
    </div>
  </div>
  <ListState :loading="loading" :failed="failed" :empty="!rows.length" message="当前没有匹配的借单" @retry="load()">
    <template #empty>
      <button v-if="query.status || query.keyword" class="btn sm" @click="filter({status: undefined, keyword: ''})">查看全部借单</button>
      <router-link v-else-if="!admin" to="/equipment" class="btn sm">前往器材大厅</router-link>
    </template>
    <div class="panel records">
      <div class="loan-row heading">
        <span>器材 / 数量</span><span>{{ admin ? '借用人' : '取还地点' }}</span><span>应还日期</span><span>状态</span><span>操作</span>
      </div>
      <article v-for="item in rows" :key="item.id" class="loan-row">
        <button class="inline loan-item" @click="open(item)">
          <KitImage :item="item.equipment" />
          <span><b>{{ item.equipment.name }} × {{ item.quantity }}</b>
            <span class="sub note">#{{ item.id }} · {{ item.createdAt?.slice(0,10) }} 申请
              <Paperclip v-if="item.attachments.length"/>
            </span>
          </span>
        </button>
        <div class="who">
          <template v-if="admin">{{ item.user.name }} <p class="note">{{ item.user.username }}</p></template>
          <template v-else>{{ item.equipment.location }}</template>
        </div>
        <span class="due" :class="{late: overdue(item)}"><span class="mobile">应还 </span>{{ item.dueDate }}<small v-if="overdue(item)"> 已逾期</small></span>
        <span :class="['badge', item.status]">{{ labels[item.status] }}</span>
        <div class="actions">
          <button v-if="!admin || item.status !== 'PENDING'" class="btn sm" @click="open(item)">详情</button>
          <button v-if="admin && item.status === 'PENDING'" class="btn sm primary" @click="open(item)">审批</button>
          <button v-if="admin && item.status === 'RETURNING'" class="btn sm primary" @click="open(item, 'confirmReturn')">验收</button>
          <button v-if="!admin && item.status === 'PENDING'" class="btn sm" :disabled="busy" @click="edit(item)">修改</button>
          <button v-if="!admin && item.status === 'BORROWED'" class="btn sm dark" @click="open(item, 'requestReturn')">申请归还</button>
        </div>
      </article>
    </div>
    <Pager :total="total" :query="query" @change="load"/>
  </ListState>
  <LoanDetail v-if="modal === 'detail'" :loan="selected" :admin="admin" :label="labels[selected.status]" @close="close" @saved="saved">
    <template v-if="admin && selected.status === 'PENDING'">
      <button class="btn danger" @click="modal = 'reject'">驳回申请</button>
      <button class="btn primary" @click="modal = 'approve'">批准出借</button>
    </template>
    <button v-if="admin && selected.status === 'RETURNING'" class="btn primary" @click="modal = 'confirmReturn'">验收归还</button>
    <template v-if="!admin && selected.status === 'PENDING'">
      <button class="btn danger" @click="modal = 'delete'">删除</button>
      <button class="btn" @click="modal = 'cancel'">撤回申请</button>
      <button class="btn primary" @click="edit(selected)" :disabled="busy">修改申请</button>
    </template>
    <button v-if="!admin && selected.status === 'BORROWED'" class="btn primary" @click="modal = 'requestReturn'">申请归还</button>
  </LoanDetail>
  <LoanForm v-else-if="modal === 'edit'" :item="equipment" :loan="selected" @close="close" @saved="saved" />
  <LoanAction v-else-if="modal" :loan="selected" :action="modal" @close="close" @saved="saved" />
</template>
<style scoped>
.loan-row { grid-template-columns: minmax(0,2.2fr) minmax(0,1.2fr) 118px 82px 168px; }
.loan-item { text-align: left; overflow-wrap: anywhere; }
.picture { width: 72px; height: 54px; border-radius: 9px; flex: none; }
.sub { display:flex; align-items:center; gap:4px; font-size:12px; }
.sub svg { width:13px; }
.due { font-variant-numeric: tabular-nums; }
.due small { display: block; }
.mobile { display:none; }
.late { color: #bd3529; }
.heading span:last-child { text-align: right; }
@media(max-width:900px) {
  .loan-row.heading { display:none; }
  .loan-row { grid-template-columns: minmax(0,1fr) auto; grid-template-rows: auto auto auto; gap: 10px; padding: 18px; }
  .loan-row .badge { grid-column: 2; grid-row: 1; justify-self: end; }
  .who { grid-column: 1/-1; color: var(--muted); }
  .who p, .mobile { display: inline; }
  .due { font-size: 13px; }
  .actions { gap: 6px; }
  .actions .btn { padding: 0 10px; }
}
@media(max-width:420px) {
  .loan-row { padding: 14px 10px; }
  .loan-item { gap: 8px; }
  .picture { width: 48px; height: 42px; }
  .due { max-width: 105px; }
}
</style>
