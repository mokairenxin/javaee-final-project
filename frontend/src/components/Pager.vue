<script setup>
defineProps({ total: Number, query: Object })
defineEmits(['change'])
</script>
<template>
  <div v-if="total" class="pager">
    <span class="note">共 {{ total }} 条记录</span>
    <el-pagination :total="total" :page-size="query.pageSize" :current-page="query.pageNum"
      layout="prev, pager, next" :pager-count="5" background @current-change="$emit('change', $event)" />
  </div>
</template>
<style scoped>
.pager { margin-top: 26px; display: flex; gap: 10px; align-items: center; justify-content: space-between; flex-wrap: wrap; }
@media(max-width:520px) { .pager { justify-content: center; } .pager span { width:100%; text-align:center; } .pager :deep(.el-pagination) { --el-pagination-button-width:28px; } }
</style>
