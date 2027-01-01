<script setup>
import { reactive, ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { loans } from '../api/loans'
import FilesPicker from './FilesPicker.vue'
import KitImage from './KitImage.vue'

const props = defineProps({ item: Object, loan: Object })
const emit = defineEmits(['close', 'saved'])
const busy = ref(false)
const files = ref([])
const touched = reactive({ purpose: false, dueDate: false })
const maxFiles = 5 - (props.loan?.attachments.length || 0)
function dateAfter(days) {
  const day = new Date()
  day.setDate(day.getDate() + days)
  return [day.getFullYear(), day.getMonth() + 1, day.getDate()].map(n => String(n).padStart(2, '0')).join('-')
}
const min = dateAfter(1)
const max = dateAfter(90)
const form = reactive({
  equipmentId: props.item.id,
  quantity: props.loan?.quantity ?? 1,
  dueDate: props.loan?.dueDate || dateAfter(7),
  purpose: props.loan?.purpose || ''
})
const invalidDate = computed(() => !form.dueDate || form.dueDate < min || form.dueDate > max)
const invalidCount = computed(() => !Number.isInteger(form.quantity) || form.quantity < 1 || form.quantity > props.item.available)

async function submit() {
  touched.dueDate = touched.purpose = true
  if (busy.value || !form.purpose.trim() || invalidDate.value || invalidCount.value) return
  busy.value = true
  try {
    const result = await loans.save(props.loan?.id, { ...form, purpose: form.purpose.trim() })
    if (files.value.length) {
      // 主单创建成功后即便附件请求失败，也不能重发主单。
      try { await loans.upload(result.id, files.value) }
      catch {
        ElMessage.warning('借单已保存，附件上传失败。请在「我的借还」中补传。')
        emit('saved')
        return
      }
    }
    ElMessage.success(props.loan ? '申请已修改' : '已提交申请，请在「我的借还」查看审批进度')
    emit('saved')
  } catch { /* 业务校验未通过时保留输入 */ }
  finally { busy.value = false }
}
</script>

<template>
  <el-dialog :model-value="true" :title="loan ? '修改借用申请' : '申请借用'" width="510px"
    :close-on-click-modal="false" :close-on-press-escape="!busy" :show-close="!busy" @close="emit('close')">
    <form class="stack" novalidate @submit.prevent="submit">
      <div class="inline">
        <KitImage :item="item" style="width:84px;height:62px;border-radius:10px;flex:none"/>
        <div><h3>{{ item.name }}</h3><p class="note">{{ item.location }} · 可借 {{ item.available }} 件</p></div>
      </div>
      <div class="form-pair">
        <label class="field">借用数量
          <input type="number" v-model.number="form.quantity" min="1" :max="item.available" required>
          <small class="error" v-if="invalidCount">数量应为 1 至 {{ item.available }} 的整数</small>
        </label>
        <label class="field">预计归还日期
          <input type="date" v-model="form.dueDate" :min="min" :max="max" @input="touched.dueDate = true" required>
          <small class="error" v-if="(touched.dueDate || loan) && invalidDate">请选择未来 1–90 天内的日期</small>
        </label>
      </div>
      <label class="field">借用用途
        <textarea v-model="form.purpose" rows="3" maxlength="200" placeholder="例如：为社团活动拍摄合照" @input="touched.purpose = true" @blur="touched.purpose = true" required />
        <small class="error" v-if="touched.purpose && !form.purpose.trim()">请填写借用用途</small>
      </label>
      <FilesPicker v-if="maxFiles > 0" v-model="files" :max="maxFiles" />
      <div class="actions">
        <button class="btn" type="button" :disabled="busy" @click="emit('close')">取消</button>
        <button class="btn primary" :disabled="busy || invalidCount">{{ busy ? '保存中…' : loan ? '保存修改' : '提交申请' }}</button>
      </div>
    </form>
  </el-dialog>
</template>
