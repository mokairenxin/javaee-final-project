<script setup>
import { computed, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { ImageUp } from 'lucide-vue-next'
import { catalog } from '../api/catalog'

const props = defineProps({ item: Object, categories: Array })
const emit = defineEmits(['close', 'saved'])
const busy = ref(false)
const file = ref(null)
const touched = reactive({})
const { name = '', categoryId = '', code = '', location = '', total = 1, description = '' } = props.item
const form = reactive({ name, categoryId, code, location, total, description })
const minimum = Math.max(1, total - (props.item.available ?? total))
const errors = computed(() => ({
  name: !form.name.trim() && '请填写器材名称',
  code: !/^[\w-]{1,32}$/.test(form.code) && '编号仅允许英文、数字、下划线和短横线',
  categoryId: !form.categoryId && '请选择器材分类',
  location: !form.location.trim() && '请填写取还地点',
  total: (!Number.isInteger(form.total) || form.total < minimum || form.total > 9999) && '数量应为 ' + minimum + ' 至 9999 的整数'
}))
function pick(input) {
  const selected = input.files[0]
  input.value = ''
  if (!selected) return
  if (!/^image\/(png|jpeg|gif)$/.test(selected.type) || !selected.size || selected.size > 5 * 1024 ** 2) {
    ElMessage.warning('请选择 5 MB 以内的 JPG、PNG 或 GIF 图片')
    return
  }
  file.value = selected
}
async function save() {
  Object.keys(errors.value).forEach(key => { touched[key] = true })
  if (busy.value || Object.values(errors.value).some(Boolean)) return
  busy.value = true
  try {
    const saved = await catalog.save(props.item.id, form)
    if (file.value) {
      try { await catalog.cover(saved.id, file.value) }
      catch {
        ElMessage.warning('器材已保存，封面上传失败。请编辑器材重新上传。')
        emit('saved')
        return
      }
    }
    ElMessage.success('器材已保存')
    emit('saved')
  } catch { /* 保留表单 */ }
  finally { busy.value = false }
}
</script>

<template>
  <el-dialog :model-value="true" :title="item.id ? '编辑器材' : '新增器材'" width="560px"
    :close-on-click-modal="false" :close-on-press-escape="!busy" :show-close="!busy" @close="emit('close')">
    <form class="stack" novalidate @submit.prevent="save">
      <div class="form-pair">
        <label class="field">器材名称
          <input v-model.trim="form.name" maxlength="60" placeholder="例如：三脚架" @input="touched.name = true" @blur="touched.name = true">
          <small class="error" v-if="touched.name && errors.name">{{ errors.name }}</small>
        </label>
        <label class="field">器材编号
          <input v-model.trim="form.code" maxlength="32" placeholder="例如：CAM-03" @input="touched.code = true" @blur="touched.code = true">
          <small class="error" v-if="touched.code && errors.code">{{ errors.code }}</small>
        </label>
      </div>
      <div class="form-pair">
        <label class="field">分类
          <select v-model="form.categoryId" class="select" @blur="touched.categoryId = true">
            <option disabled value="">请选择分类</option>
            <option v-for="category in categories" :key="category.id" :value="category.id">{{ category.name }}</option>
          </select>
          <small class="error" v-if="touched.categoryId && errors.categoryId">{{ errors.categoryId }}</small>
          <router-link v-if="!categories.length" to="/categories">先建立分类 →</router-link>
        </label>
        <label class="field">库存总量
          <input type="number" v-model.number="form.total" :min="minimum" max="9999" @input="touched.total = true">
          <small class="error" v-if="touched.total && errors.total">{{ errors.total }}</small>
        </label>
      </div>
      <label class="field">取还地点
        <input v-model.trim="form.location" maxlength="60" placeholder="楼栋及房间号" @input="touched.location = true" @blur="touched.location = true">
        <small class="error" v-if="touched.location && errors.location">{{ errors.location }}</small>
      </label>
      <label class="field">器材说明
        <textarea v-model="form.description" maxlength="500" rows="3" placeholder="配件清单、保管及使用注意事项（选填）" />
      </label>
      <div class="field">
        <div class="inline">
          <button type="button" class="btn sm" @click="$refs.image.click()"><ImageUp /> {{ item.coverUrl ? '更换封面' : '上传封面' }}</button>
          <input type="file" accept=".jpg,.jpeg,.png,.gif" ref="image" hidden @change="pick($event.target)">
          <span class="note">{{ file?.name || 'JPG、PNG 或 GIF，最大 5 MB' }}</span>
        </div>
      </div>
      <div class="actions">
        <button type="button" class="btn" :disabled="busy" @click="emit('close')">取消</button>
        <button class="btn primary" :disabled="busy">{{ busy ? '保存中…' : '保存器材' }}</button>
      </div>
    </form>
  </el-dialog>
</template>
