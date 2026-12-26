<template>
  <section v-if="detail">
    <div class="page-head">
      <div>
        <h2>{{ detail.suggestionNo }}</h2>
        <p>建议单会固化当时的销量、库存和建议补货量，确认后按快照加库存。</p>
      </div>
      <div class="toolbar" style="padding:0;border:0" v-if="detail.status === 'PENDING_CONFIRM'">
        <button class="btn btn-primary" :disabled="acting" @click="confirm">{{ acting ? '补货中...' : '确认补货' }}</button>
        <button class="btn" :disabled="acting" @click="cancel">取消</button>
      </div>
    </div>
    <p v-if="message" class="alert" :class="failed ? 'alert-error' : 'alert-ok'">{{ message }}</p>
    <div class="panel" style="margin-bottom:16px" v-if="result?.items?.length">
      <div class="panel-title" style="padding:14px 16px;border-bottom:1px solid var(--line);font-weight:600">补货后库存</div>
      <div class="table-wrap">
        <table>
          <thead>
            <tr><th>SKU</th><th class="num">补货前</th><th class="num">补货数量</th><th class="num">补货后</th><th class="num">当前库存</th></tr>
          </thead>
          <tbody>
            <tr v-for="item in result.items" :key="item.skuCode">
              <td class="sku-code">{{ item.skuCode }}</td>
              <td class="num">{{ item.qtyBefore }}</td>
              <td class="num">+{{ item.qtyDelta }}</td>
              <td class="num">{{ item.qtyAfter }}</td>
              <td class="num">{{ item.currentStock }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
    <div class="panel" style="margin-bottom:16px">
      <div class="meta-grid">
        <div class="meta-item"><span>状态</span><strong>{{ statusText(detail.status) }}</strong></div>
        <div class="meta-item"><span>销量窗口</span><strong>{{ detail.salesWindowDays }} 日</strong></div>
        <div class="meta-item"><span>Top N</span><strong>{{ detail.topN }}</strong></div>
        <div class="meta-item"><span>目标可售天数</span><strong>{{ detail.coverDays }} 天</strong></div>
      </div>
    </div>
    <div class="panel">
      <div class="table-wrap">
        <table>
          <thead>
            <tr>
              <th>SKU</th><th class="num">销量</th><th class="num">日均</th><th class="num">补货前库存</th>
              <th class="num">可售天数</th><th class="num">建议补货</th><th class="num">预期库存</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in detail.items" :key="item.skuCode">
              <td class="sku-code">{{ item.skuCode }}</td>
              <td class="num">{{ item.salesQty }}</td>
              <td class="num">{{ item.avgDailySales }}</td>
              <td class="num">{{ item.stockBefore }}</td>
              <td class="num low">{{ item.coverDaysBefore }}</td>
              <td class="num">{{ item.suggestQty }}</td>
              <td class="num">{{ item.stockAfterExpected }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </section>
  <p v-else-if="message" class="alert alert-error">{{ message }}</p>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { bizApi } from '../api'
import { buildConfirmFeedback, buildExecutedFeedback, queryCurrentStocks } from '../confirmResult'

const route = useRoute()
const detail = ref(null)
const result = ref(null)
const message = ref('')
const failed = ref(false)
const acting = ref(false)

function statusText(status) {
  return { PENDING_CONFIRM: '待确认', EXECUTED: '已执行', CANCELLED: '已取消' }[status] || status
}

async function load() {
  detail.value = await bizApi.suggestion(route.params.suggestionNo)
  if (detail.value.status === 'EXECUTED') {
    const stocks = await queryCurrentStocks((detail.value.items || []).map(item => item.skuCode))
    result.value = buildExecutedFeedback(detail.value, stocks)
  }
}

async function confirm() {
  acting.value = true
  failed.value = false
  try {
    const confirmResult = await bizApi.confirm(route.params.suggestionNo)
    const stocks = await queryCurrentStocks((confirmResult.items || []).map(item => item.skuCode))
    result.value = buildConfirmFeedback(confirmResult, stocks)
    message.value = confirmResult.alreadyExecuted
      ? '该建议单此前已执行，库存未重复增加。已重新核对当前库存。'
      : '补货成功，已重新核对当前库存。'
    await load()
  } catch (e) {
    failed.value = true
    result.value = null
    message.value = `补货失败：${e.message}`
    try { await load() } catch (ignored) {}
  } finally {
    acting.value = false
  }
}

async function cancel() {
  acting.value = true
  failed.value = false
  try {
    await bizApi.cancel(route.params.suggestionNo)
    result.value = null
    message.value = '已取消，库存没有变化'
    await load()
  } catch (e) {
    failed.value = true
    message.value = `取消失败：${e.message}`
  } finally {
    acting.value = false
  }
}

onMounted(async () => {
  try {
    await load()
    if (detail.value?.status === 'EXECUTED') {
      message.value = '该建议单已执行，下面是补货后重新核对的当前库存。'
    }
  } catch (e) {
    failed.value = true
    message.value = e.message
  }
})
</script>
