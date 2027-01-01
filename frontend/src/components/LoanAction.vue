<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { loans } from '../api/loans'

const props = defineProps({ loan: Object, action: String })
const emit = defineEmits(['close','saved'])
const choices = {
  approve: ['批准出借', '请在现场交付器材时确认，系统将扣减可借数量。', '已批准出借'],
  reject: ['驳回申请', '请告知申请人驳回原因。', '申请已驳回'],
  requestReturn: ['申请归还', '请在提交后将器材送至取还地点，等待管理员验收。', '归还申请已提交'],
  confirmReturn: ['验收归还', '请核对器材和配件。确认验收后将恢复可借库存。', '已确认归还'],
  cancel: ['撤回申请', '撤回后将保留本次记录，如仍需借用请重新申请。', '借用申请已撤回'],
  delete: ['删除申请', '删除后将一并移除附件，且无法恢复。', '申请已删除']
}
const [label, hint, done] = choices[props.action]
const remark = ref('')
const touched = ref(false)
const busy = ref(false)
const required = props.action === 'reject'

async function apply() {
  touched.value = true
  if (busy.value || (required && !remark.value.trim())) return
  busy.value = true
  try {
    if (props.action === 'delete') await loans.delete(props.loan.id)
    else await loans.act(props.loan.id, props.action, remark.value.trim())
    ElMessage.success(done)
    emit('saved')
  } catch { /* 保留用户输入 */ }
  finally { busy.value = false }
}
</script>
<template>
  <el-dialog :model-value="true" :title="label" width="455px" :close-on-click-modal="false"
    :show-close="!busy" :close-on-press-escape="!busy" @close="emit('close')">
    <form class="stack" novalidate @submit.prevent="apply">
      <div>
        <h3>{{ loan.equipment.name }} × {{ loan.quantity }}</h3>
        <p class="note">#{{ loan.id }} · {{ loan.user.name }} · {{ loan.equipment.location }}</p>
      </div>
      <p>{{ hint }}</p>
      <label class="field" v-if="action !== 'delete'">
        {{ required ? '驳回原因' : '备注（选填）' }}
        <textarea v-model="remark" maxlength="200" :required="required" rows="3" @input="touched = true" @blur="touched = true" />
        <small class="error" v-if="required && touched && !remark.trim()">驳回原因不能为空</small>
      </label>
      <div class="actions">
        <button class="btn" type="button" @click="emit('close')" :disabled="busy">取消</button>
        <button class="btn primary" :disabled="busy">{{ busy ? '处理中…' : '确认' + label }}</button>
      </div>
    </form>
  </el-dialog>
</template>
