<script setup>
import { ref } from 'vue'
import { Paperclip, X } from 'lucide-vue-next'
const files = defineModel({ default: () => [] })
const props = defineProps({ max: { type: Number, default: 5 } })
const error = ref('')
function choose(event) {
  const added = [...event.target.files]
  event.target.value = ''
  if (files.value.length + added.length > props.max) error.value = '还可添加 ' + (props.max - files.value.length) + ' 个附件'
  else if (added.some(file => !/^(image\/(jpeg|gif|png)|application\/pdf)$/.test(file.type) || !file.size || file.size > 5 * 1024 ** 2))
    error.value = '请选择非空的 JPG、PNG、GIF 或 PDF 文件，单个最大 5 MB'
  else {
    files.value = files.value.concat(added)
    error.value = ''
  }
}
</script>

<template>
  <div class="field">
    <div class="between">
      <button type="button" class="btn sm" :disabled="files.length >= max" @click="$refs.picker.click()">
        <Paperclip /> 添加附件（{{ files.length }}/{{ max }}）
      </button>
      <input ref="picker" type="file" accept=".jpg,.jpeg,.gif,.png,.pdf" multiple hidden @change="choose">
    </div>
    <p class="note">支持 JPG、PNG、GIF 或 PDF，每个文件最大 5 MB。</p>
    <p v-if="error" class="error">{{ error }}</p>
    <div v-for="(file,i) in files" :key="i" class="inline">
      <button type="button" class="icon-btn" aria-label="移除" @click="files = files.filter((_,n) => n !== i); error = ''"><X /></button>
      {{ file.name }}
    </div>
  </div>
</template>
