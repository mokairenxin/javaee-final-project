<script setup>
import { PackageOpen, WifiOff, LoaderCircle } from 'lucide-vue-next'
defineProps({ loading: Boolean, failed: Boolean, empty: Boolean, message: String })
defineEmits(['retry'])
</script>
<template>
  <div v-if="loading || failed || empty" class="panel state" role="status">
    <template v-if="loading"><LoaderCircle class="spin" /> 正在加载…</template>
    <template v-else-if="failed">
      <WifiOff /> 数据加载失败
      <button class="btn sm" @click="$emit('retry')">重新加载</button>
    </template>
    <template v-else><PackageOpen />{{ message }}<slot name="empty" /></template>
  </div>
  <slot v-else />
</template>
<style scoped>
.state { display: grid; gap: 15px; place-content: center; justify-items: center; color: var(--muted); min-height: 245px; padding: 32px; text-align: center; }
.state .lucide { color: var(--accent); width: 39px; height: 39px; stroke-width: 1.4; }
.spin { animation: spin .8s linear infinite; }
@keyframes spin { to { transform: rotate(1turn); } }
</style>
