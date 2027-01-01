<script setup>
defineProps({ person: { type: Object, required: true } })
</script>
<template>
  <span class="avatar">
    <img v-if="person.avatarUrl" :src="person.avatarUrl" alt="用户头像">
    <template v-else>{{ Array.from(person.name || person.username || '·')[0] }}</template>
  </span>
</template>
<style scoped>
.avatar { flex: none; width: var(--size,34px); aspect-ratio: 1; color: #884121; background: #f8dfc6; border-radius: 50%; font-size: calc(var(--size,34px) * 0.42); display: inline-grid; place-items: center; font-weight: 700; overflow: hidden; }
.avatar img { width: 100%; height: 100%; object-fit: cover; }
</style>
