<script setup>
import { Search, X } from 'lucide-vue-next'
import { ref, watch } from 'vue'

const props = defineProps({ placeholder: String, modelValue: String })
const emit = defineEmits(['search'])
const input = ref(props.modelValue)
watch(() => props.modelValue, value => { input.value = value })
</script>
<template>
  <form class="input-icon search" role="search" @submit.prevent="emit('search', input.trim())">
    <input v-model="input" maxlength="100" :placeholder="placeholder" :aria-label="placeholder">
    <button v-if="input" type="button" class="icon-btn clear" aria-label="清空搜索" @click="input = ''; emit('search', '')"><X /></button>
    <button class="icon-btn go" aria-label="搜索"><Search /></button>
  </form>
</template>
<style scoped>
.search { width: min(314px,100%); }
.search input:not(.el-input__inner,[type=checkbox],[type=file]) { padding-right: 74px; }
.search .icon-btn { position: absolute; right: 5px; }
.search .clear { right: 38px; }
.search .clear svg { width:15px; }
.go { color: var(--ink); }
@media(max-width:660px) { .search { width: 100%; } }
</style>
