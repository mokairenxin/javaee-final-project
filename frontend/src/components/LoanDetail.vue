<script setup>
import { ref, computed } from 'vue'
import { Download } from 'lucide-vue-next'
import { ElMessage } from 'element-plus'
import FilesPicker from './FilesPicker.vue'
import KitImage from './KitImage.vue'
import { loans } from '../api/loans'

const props = defineProps({ loan: Object, admin: Boolean, label: String })
const emit = defineEmits(['close','saved'])
const files = ref([])
const busy = ref(false)
const attachable = computed(() => !props.admin && ['PENDING', 'BORROWED'].includes(props.loan.status) && props.loan.attachments.length < 5)
async function upload() {
  if (!files.value.length || busy.value) return
  busy.value = true
  try {
    await loans.upload(props.loan.id, files.value)
    ElMessage.success('附件已上传')
    emit('saved')
  } catch { /* 保留可重试的选择 */ }
  finally { busy.value = false }
}
async function download(file) {
  busy.value = true
  try { await loans.download(file) }
  catch { /* 拦截器提示 */ }
  finally { busy.value = false }
}
</script>
<template>
  <el-dialog :model-value="true" :title="'借单详情 · #' + loan.id" width="518px" :show-close="!busy"
    :close-on-click-modal="!busy" :close-on-press-escape="!busy" @close="emit('close')">
    <div class="stack">
      <div class="inline">
        <KitImage :item="loan.equipment" style="width:90px; height:68px; border-radius:10px; flex:none" />
        <div><h3>{{ loan.equipment.name }} × {{ loan.quantity }}</h3><p class="note">{{ loan.equipment.code }} · {{ loan.equipment.location }}</p></div>
      </div>
      <dl>
        <dt>借单状态</dt><dd>{{ label }}</dd>
        <dt>申请人</dt><dd>{{ loan.user.name }}（{{ loan.user.username }}）</dd>
        <dt>申请时间</dt><dd>{{ loan.createdAt?.slice(0,16).replace('T', ' ') }}</dd>
        <dt>应还日期</dt><dd>{{ loan.dueDate }}</dd>
        <dt>最近更新</dt><dd>{{ loan.updatedAt?.slice(0,16).replace('T', ' ') }}</dd>
        <dt>借用用途</dt><dd class="prose">{{ loan.purpose }}</dd>
        <template v-if="loan.remark">
          <dt>{{ loan.status === 'REJECTED' ? '驳回原因' : '处理备注' }}</dt><dd class="prose">{{ loan.remark }}</dd>
        </template>
      </dl>
      <div v-if="loan.attachments.length">
        <b>已上传附件</b>
        <button v-for="file in loan.attachments" :key="file.id" class="inline download" @click="download(file)" :disabled="busy">
          <Download /> {{ file.name }}
        </button>
      </div>
      <FilesPicker v-if="attachable" v-model="files" :max="5 - loan.attachments.length" />
      <div class="actions" v-if="!busy">
        <button class="btn primary" v-if="files.length" @click="upload">上传附件</button>
        <slot v-else />
      </div>
      <p class="note" v-else>正在处理文件…</p>
    </div>
  </el-dialog>
</template>
<style scoped>
dl { display: grid; grid-template-columns: auto 1fr; gap: 11px 25px; margin: 0; }
dt { color: var(--muted); }
dd { margin: 0; }
.download { color: var(--rust); margin-top: 8px; text-align: left; }
</style>
