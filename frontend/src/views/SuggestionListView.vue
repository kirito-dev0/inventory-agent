<template>
  <section>
    <div class="page-head">
      <div>
        <h2>补货建议单</h2>
        <p>后台可按默认规则生成建议单，确认前不会改库存。</p>
      </div>
      <button class="btn btn-primary" @click="createOne">按默认规则生成建议单</button>
    </div>
    <p v-if="error" class="alert alert-error">{{ error }}</p>
    <div class="panel">
      <div v-if="!list.length && !error" class="empty">还没有建议单，可以先生成一张。</div>
      <div v-else class="table-wrap">
        <table>
          <thead>
            <tr><th>建议单号</th><th>来源</th><th>状态</th><th class="num">明细数</th><th></th></tr>
          </thead>
          <tbody>
            <tr v-for="item in list" :key="item.suggestionNo">
              <td class="sku-code">{{ item.suggestionNo }}</td>
              <td>{{ sourceText(item.source) }}</td>
              <td><span class="badge" :class="statusClass(item.status)">{{ statusText(item.status) }}</span></td>
              <td class="num">{{ item.items?.length || 0 }}</td>
              <td><router-link class="link" :to="`/suggestions/${item.suggestionNo}`">查看详情</router-link></td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { bizApi } from '../api'

const router = useRouter()
const list = ref([])
const error = ref('')

function sourceText(source) {
  return source === 'CHAT' ? '对话生成' : '后台生成'
}

function statusText(status) {
  return { PENDING_CONFIRM: '待确认', EXECUTED: '已执行', CANCELLED: '已取消' }[status] || status
}

function statusClass(status) {
  return {
    PENDING_CONFIRM: 'badge-warn',
    EXECUTED: 'badge-ok',
    CANCELLED: 'badge-muted'
  }[status] || 'badge-muted'
}

async function load() {
  error.value = ''
  try {
    const data = await bizApi.suggestions()
    list.value = data.list || []
  } catch (e) {
    error.value = e.message
  }
}

async function createOne() {
  error.value = ''
  try {
    const created = await bizApi.createSuggestion()
    router.push(`/suggestions/${created.suggestionNo}`)
  } catch (e) {
    error.value = e.message
  }
}

onMounted(load)
</script>
