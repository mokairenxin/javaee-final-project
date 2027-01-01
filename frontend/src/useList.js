import { reactive, ref, onMounted, onBeforeUnmount } from 'vue'
import { ElMessageBox } from 'element-plus'
import 'element-plus/es/components/message-box/style/css'

export function confirm(text, title, label) {
  return ElMessageBox.confirm(text, title, { confirmButtonText: label, cancelButtonText: '取消' })
    .then(() => true, () => false)
}

/** 只显示最后一次筛选的结果。删除当前页最后一条时自动回到上一页。 */
export function useList(fetch, defaults, pageSize = 10) {
  const rows = ref([])
  const loading = ref(true)
  const failed = ref(false)
  const total = ref(0)
  const query = reactive({ pageNum: 1, pageSize, keyword: '', order: 'asc', ...defaults })
  let sequence = 0
  async function load(page = query.pageNum) {
    const current = ++sequence
    query.pageNum = page
    loading.value = true
    failed.value = false
    try {
      const result = await fetch({ ...query })
      if (current !== sequence) return
      const pages = Math.max(1, Math.ceil(result.total / query.pageSize))
      if (page > pages) return load(pages)
      rows.value = result.list
      total.value = result.total
    } catch {
      if (current === sequence) failed.value = true
    } finally {
      if (current === sequence) loading.value = false
    }
  }
  const refresh = () => load()
  onMounted(() => {
    load()
    window.addEventListener('focus', refresh)
  })
  onBeforeUnmount(() => {
    sequence++
    window.removeEventListener('focus', refresh)
  })
  return { rows, loading, total, query, failed, load }
}
