<script setup>
import { ArrowDownNarrowWide, ArrowUpWideNarrow } from 'lucide-vue-next'
const props = defineProps({ query: Object, options: Object })
defineEmits(['order'])
</script>
<template>
  <div class="order">
    <select v-if="options" aria-label="排序字段" :value="query.sort" @change="$emit('order', $event.target.value, query.order)">
      <option v-for="(label,key) in options" :key="key" :value="key">{{ label }}</option>
    </select>
    <button class="toggle" @click="$emit('order', query.sort, query.order === 'asc' ? 'desc' : 'asc')">
      <ArrowDownNarrowWide v-if="query.order === 'asc'" /><ArrowUpWideNarrow v-else />
      {{ query.order === 'asc' ? '升序' : '降序' }}
    </button>
  </div>
</template>
<style scoped>
.order,.toggle { display: inline-flex; gap: 8px; align-items: center; color:#525950; font-size: 13px; }
.order select { cursor: pointer; border: 0; background: transparent; padding: 6px 0; }
.toggle { padding: 6px 2px; gap: 4px; }
.toggle:hover { color: var(--rust); }
</style>
