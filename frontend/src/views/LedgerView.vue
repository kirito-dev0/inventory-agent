<template>
  <section>
    <div class="page-head">
      <div>
        <h2>库存流水</h2>
        <p>初始化入库和确认补货都会留下流水，可按 SKU 或建议单号追查。</p>
      </div>
    </div>
    <div class="panel">
      <div class="filters">
        <input v-model="skuCode" placeholder="SKU" />
        <input v-model="suggestionNo" placeholder="建议单号" />
        <button class="btn btn-primary" @click="load">查询</button>
      </div>
      <p v-if="error" class="alert alert-error">{{ error }}</p>
      <div v-if="!list.length && !error" class="empty">没有匹配的流水</div>
      <div v-else class="table-wrap">
        <table>
          <thead>
            <tr>
              <th>流水号</th><th>SKU</th><th>类型</th><th class="num">变更前</th>
              <th class="num">变更</th><th class="num">变更后</th><th>建议单</th><th>来源</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in list" :key="item.ledgerNo">
              <td class="sku-code">{{ item.ledgerNo }}</td>
              <td class="sku-code">{{ item.skuCode }}</td>
              <td>
                <span class="badge" :class="item.changeType === 'REPLENISH' ? 'badge-ok' : 'badge-muted'">
                  {{ item.changeType === 'REPLENISH' ? '补货入库' : '初始化' }}
                </span>
              </td>
              <td class="num">{{ item.qtyBefore }}</td>
              <td class="num">{{ item.qtyDelta > 0 ? `+${item.qtyDelta}` : item.qtyDelta }}</td>
              <td class="num">{{ item.qtyAfter }}</td>
              <td>{{ item.suggestionNo || '-' }}</td>
              <td>{{ sourceText(item.source) }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { bizApi } from '../api'

const skuCode = ref('')
const suggestionNo = ref('')
const list = ref([])
const error = ref('')

function sourceText(source) {
  return { SEED: '种子数据', BUTTON: '按钮确认', CHAT: '对话' }[source] || source
}

async function load() {
  error.value = ''
  try {
    const data = await bizApi.ledgers({ skuCode: skuCode.value, suggestionNo: suggestionNo.value })
    list.value = data.list || []
  } catch (e) {
    error.value = e.message
  }
}

onMounted(load)
</script>
