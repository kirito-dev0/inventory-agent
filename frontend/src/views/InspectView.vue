<template>
  <section class="inspect-page">
    <div class="page-head">
      <div>
        <h2>数据对照</h2>
        <p>只读查看当前库表和 Redis。对话时开着这个页，就能对上每一步产生的数据。</p>
      </div>
      <div class="inspect-actions">
        <span class="muted">{{ status }}</span>
        <label class="check"><input type="checkbox" v-model="autoRefresh" /> 自动刷新</label>
        <button class="btn" @click="load">立即刷新</button>
        <a class="btn" href="http://localhost:8083" target="_blank" rel="noreferrer">独立窗口打开</a>
      </div>
    </div>

    <div class="inspect-layout">
      <div class="panel">
        <div class="panel-title">本轮步骤</div>
        <div class="inspect-runtime">
          <span>running：{{ runtime.running ?? '-' }}</span>
          <span>currentStep：{{ runtime.currentStep ?? '-' }}</span>
          <span>latestCursor：{{ runtime.latestCursor ?? '-' }}</span>
        </div>
        <div v-if="!steps.length" class="empty">还没有步骤。先去对话页发一句。</div>
        <button
          v-for="step in steps"
          :key="step.id"
          class="inspect-step"
          :class="{ active: selectedStepId === step.id }"
          @click="selectedStepId = step.id"
        >
          <span class="muted">#{{ step.seq }} · {{ step.step_type }} · {{ step.run_id }}</span>
          <strong>{{ step.title }}</strong>
          <span class="muted">{{ step.created_at }}</span>
        </button>
      </div>

      <div class="inspect-main">
        <div class="inspect-tabs">
          <button
            v-for="tab in tabs"
            :key="tab.id"
            class="btn"
            :class="{ 'btn-primary': selectedTab === tab.id }"
            @click="selectedTab = tab.id"
          >
            {{ tab.label }}
          </button>
        </div>

        <div class="panel">
          <div class="panel-title">{{ selectedStep ? `${selectedStep.step_type} · ${selectedStep.title}` : '步骤详情' }}</div>
          <pre class="inspect-json">{{ selectedDetail }}</pre>
        </div>

        <div class="panel">
          <div class="panel-title">{{ tableTitle }}</div>
          <div v-if="selectedTab === '__redis__'" class="inspect-redis">
            <p v-if="redisError" class="alert alert-error">{{ redisError }}</p>
            <p v-else-if="!redisKeys.length" class="empty">当前没有 Redis key，可能还没对话，或进度已过期。</p>
            <div v-for="item in redisKeys" :key="item.key" class="inspect-redis-item">
              <strong>{{ item.key }}</strong>
              <div class="muted">{{ item.type }} · TTL {{ item.ttlSeconds }}s</div>
              <pre class="inspect-json">{{ pretty(item.value) }}</pre>
            </div>
          </div>
          <div v-else-if="currentTable?.error" class="alert alert-error">{{ currentTable.error }}</div>
          <div v-else-if="!tableRows.length" class="empty">空表</div>
          <div v-else class="table-wrap inspect-table">
            <table>
              <thead>
                <tr>
                  <th v-for="col in tableCols" :key="col">{{ col }}</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="(row, index) in tableRows" :key="index">
                  <td v-for="col in tableCols" :key="col">{{ formatCell(row[col]) }}</td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { inspectApi } from '../api'

const autoRefresh = ref(true)
const status = ref('未刷新')
const snapshot = ref(null)
const selectedStepId = ref(null)
const selectedTab = ref('run_step')
let timer = null
let lastLatestStepId = null

const timeline = computed(() => snapshot.value?.timeline || {})
const runtime = computed(() => timeline.value.runtime || {})
const steps = computed(() => timeline.value.steps || [])
const tables = computed(() => snapshot.value?.tables || [])
const redisKeys = computed(() => snapshot.value?.redis?.keys || [])
const redisError = computed(() => snapshot.value?.redis && snapshot.value.redis.ok === false ? snapshot.value.redis.error : '')
const selectedStep = computed(() => steps.value.find(item => item.id === selectedStepId.value) || steps.value[0] || null)
const selectedDetail = computed(() => pretty(selectedStep.value?.detail_json ?? selectedStep.value ?? '点左侧一步，查看当时写入的 JSON。'))
const currentTable = computed(() => tables.value.find(item => item.name === selectedTab.value) || null)
const tableRows = computed(() => currentTable.value?.rows || [])
const tableCols = computed(() => tableRows.value.length ? Object.keys(tableRows.value[0]) : [])
const tableTitle = computed(() => {
  if (selectedTab.value === '__redis__') return 'Redis'
  return currentTable.value ? `${currentTable.value.label}（${currentTable.value.name}）` : '表数据'
})
const tabs = computed(() => [
  ...tables.value.map(item => ({ id: item.name, label: `${item.label} · ${item.count}` })),
  { id: '__redis__', label: `Redis · ${redisKeys.value.length}` }
])

async function load() {
  try {
    snapshot.value = await inspectApi.snapshot('c_10001_demo')
    const latestId = steps.value[0]?.id
    if (latestId && latestId !== lastLatestStepId) {
      selectedStepId.value = latestId
      lastLatestStepId = latestId
    } else if (!selectedStepId.value && latestId) {
      selectedStepId.value = latestId
    }
    status.value = `已刷新 ${snapshot.value.generatedAt}`
  } catch (e) {
    status.value = e.message || '对照服务不可用，请先启动 backend-inspect'
  }
}

function pretty(value) {
  if (value == null) return ''
  if (typeof value === 'string') return value
  return JSON.stringify(value, null, 2)
}

function formatCell(value) {
  if (value == null) return ''
  if (typeof value === 'object') return JSON.stringify(value)
  return String(value)
}

onMounted(() => {
  load()
  timer = setInterval(() => {
    if (autoRefresh.value) load()
  }, 1000)
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>
