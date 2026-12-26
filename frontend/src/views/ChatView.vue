<template>
  <section>
    <div class="page-head">
      <div>
        <h2>对话助手</h2>
        <p>会先识别你的意图，再查询或生成补货建议。真正加库存必须点击确认补货。</p>
      </div>
      <router-link class="btn" to="/inspect">打开数据对照</router-link>
    </div>
    <div class="chat-layout">
      <div class="panel chat-panel">
        <div class="panel-title">运营会话</div>
        <div class="chat-log" ref="logRef">
          <div v-if="!messages.length" class="empty">试着问：最近哪些卖得好的商品库存不太够了？</div>
          <div v-for="(item, index) in messages" :key="index" class="bubble" :class="item.role === 'USER' ? 'user' : 'assistant'">
            <span class="role">{{ item.role === 'USER' ? '我' : '库存助手' }}</span>
            <span v-html="formatMessage(item.content)"></span>
          </div>
          <p v-if="progress" class="muted">{{ progress }}</p>
        </div>
        <div class="composer">
          <input v-model="query" placeholder="例如：最近哪些卖得好的商品库存不太够了？" @keyup.enter="send" />
          <button class="btn btn-primary" @click="send">发送</button>
        </div>
      </div>
      <div class="panel confirm-panel">
        <div class="panel-title">{{ result ? '操作结果' : '待确认建议单' }}</div>
        <div class="confirm-body" v-if="card">
          <p><strong>{{ card.suggestionNo }}</strong></p>
          <div class="table-wrap">
            <table>
              <thead>
                <tr><th>SKU</th><th class="num">库存</th><th class="num">可售天数</th><th class="num">建议补货</th></tr>
              </thead>
              <tbody>
                <tr v-for="item in card.items" :key="item.skuCode">
                  <td class="sku-code">{{ item.skuCode }}</td>
                  <td class="num">{{ item.stockBefore }}</td>
                  <td class="num low">{{ item.coverDaysBefore }}</td>
                  <td class="num">{{ item.suggestQty }}</td>
                </tr>
              </tbody>
            </table>
          </div>
          <div class="toolbar" style="padding:12px 0 0;border:0">
            <button class="btn btn-primary" :disabled="acting" @click="confirmCard">{{ acting ? '补货中...' : '确认补货' }}</button>
            <button class="btn" :disabled="acting" @click="cancelCard">取消</button>
          </div>
        </div>
        <div class="confirm-body" v-else-if="result">
          <p class="alert" :class="result.ok ? 'alert-ok' : 'alert-error'">
            {{ result.cancelled ? '建议单已取消，库存没有变化' : (result.ok ? (result.alreadyExecuted ? '该建议单此前已执行，库存未重复增加' : '补货成功') : '补货失败') }}
          </p>
          <p v-if="result.suggestionNo"><strong>{{ result.suggestionNo }}</strong></p>
          <p v-if="!result.ok" class="muted">{{ result.message }}</p>
          <div class="table-wrap" v-if="result.items?.length">
            <table>
              <thead>
                <tr><th>SKU</th><th class="num">补货前</th><th class="num">补货后</th><th class="num">当前库存</th></tr>
              </thead>
              <tbody>
                <tr v-for="item in result.items" :key="item.skuCode">
                  <td class="sku-code">{{ item.skuCode }}</td>
                  <td class="num">{{ item.qtyBefore }}</td>
                  <td class="num">{{ item.qtyAfter }}</td>
                  <td class="num">{{ item.currentStock }}</td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
        <div class="confirm-body" v-else>
          <ul class="hint-list">
            <li>先查询高销低库存商品</li>
            <li>再生成补货建议单</li>
            <li>对话里说确认不会加库存</li>
            <li>只有点击确认补货才会入库</li>
          </ul>
        </div>
      </div>
    </div>
    <p v-if="error" class="alert alert-error" style="margin-top:12px">{{ error }}</p>
  </section>
</template>

<script setup>
import { nextTick, onMounted, ref, watch } from 'vue'
import { agentApi, bizApi } from '../api'
import { buildConfirmFeedback, buildExecutedFeedback, confirmSummary, queryCurrentStocks } from '../confirmResult'

const conversationId = ref('c_10001_demo')
const query = ref('')
const messages = ref([])
const progress = ref('')
const card = ref(null)
const result = ref(null)
const acting = ref(false)
const error = ref('')
const cursor = ref('')
const logRef = ref(null)
let timer = null

function formatMessage(text) {
  const escaped = String(text || '')
    .replaceAll('&', '&amp;')
    .replaceAll('<', '&lt;')
    .replaceAll('>', '&gt;')
  return escaped.replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
}

async function scrollLog() {
  await nextTick()
  if (logRef.value) logRef.value.scrollTop = logRef.value.scrollHeight
}

watch([messages, progress], scrollLog)

async function boot() {
  error.value = ''
  try {
    const session = await agentApi.createSession()
    conversationId.value = session.conversationId
    const history = await agentApi.history(conversationId.value)
    messages.value = (history.messages || []).map(item => ({ role: item.role, content: item.content }))
    const runtime = await agentApi.runtime(conversationId.value)
    cursor.value = runtime.latestCursor && runtime.latestCursor !== '0-0' ? runtime.latestCursor : ''
    if (session.lastSuggestionNo) {
      try {
        const detail = await bizApi.suggestion(session.lastSuggestionNo)
        if (detail.status === 'PENDING_CONFIRM') card.value = detail
        if (detail.status === 'EXECUTED') {
          const stocks = await queryCurrentStocks((detail.items || []).map(item => item.skuCode))
          result.value = buildExecutedFeedback(detail, stocks)
        }
      } catch (e) {}
    }
    if (runtime.running) startPoll()
  } catch (e) {
    error.value = e.message
  }
}

async function send() {
  if (!query.value.trim()) return
  error.value = ''
  const text = query.value
  query.value = ''
  messages.value.push({ role: 'USER', content: text })
  try {
    await agentApi.send(conversationId.value, text)
    startPoll()
  } catch (e) {
    error.value = e.message
  }
}

function startPoll() {
  stopPoll()
  timer = setInterval(poll, 500)
  poll()
}

function stopPoll() {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
}

async function poll() {
  try {
    const data = await agentApi.events(conversationId.value, cursor.value)
    for (const event of data.list || []) {
      cursor.value = event.cursor
      if (event.type === 'PROGRESS' || event.type === 'RUN_STARTED') progress.value = event.message
      if (event.type === 'CONFIRM_CARD') {
        card.value = event.payload
        result.value = null
      }
      if (event.type === 'ASSISTANT_REPLY') {
        messages.value.push({ role: 'ASSISTANT', content: event.message })
        progress.value = ''
      }
      if (event.type === 'RUN_FAILED') {
        messages.value.push({ role: 'ASSISTANT', content: event.message })
        error.value = event.message
        progress.value = ''
        stopPoll()
      }
      if (event.type === 'RUN_SUCCEEDED') {
        progress.value = ''
        stopPoll()
      }
    }
  } catch (e) {
    error.value = e.message
  }
}

async function confirmCard() {
  error.value = ''
  acting.value = true
  const suggestionNo = card.value.suggestionNo
  const skuCodes = (card.value.items || []).map(item => item.skuCode)
  try {
    const confirmResult = await bizApi.confirm(suggestionNo)
    const stocks = await queryCurrentStocks(skuCodes)
    result.value = buildConfirmFeedback(confirmResult, stocks)
    card.value = null
    messages.value.push({ role: 'ASSISTANT', content: confirmSummary(result.value) })
  } catch (e) {
    result.value = { ok: false, suggestionNo, message: e.message, items: [] }
    error.value = e.message
    messages.value.push({ role: 'ASSISTANT', content: `建议单 ${suggestionNo} 补货失败：${e.message}` })
  } finally {
    acting.value = false
  }
}

async function cancelCard() {
  error.value = ''
  acting.value = true
  const suggestionNo = card.value.suggestionNo
  try {
    await bizApi.cancel(suggestionNo)
    card.value = null
    result.value = { ok: true, suggestionNo, alreadyExecuted: false, items: [], cancelled: true }
    messages.value.push({ role: 'ASSISTANT', content: `建议单 ${suggestionNo} 已取消，库存没有变化。` })
  } catch (e) {
    error.value = e.message
    messages.value.push({ role: 'ASSISTANT', content: `建议单 ${suggestionNo} 取消失败：${e.message}` })
  } finally {
    acting.value = false
  }
}

onMounted(boot)
</script>
