<template>
  <section>
    <div class="page-head">
      <div>
        <h2>商品库存</h2>
        <p>查看近 7 / 30 日销量、可售库存和可售天数，优先处理高销低库存商品。</p>
      </div>
    </div>
    <div class="panel">
      <div class="filters">
        <input v-model="keyword" placeholder="搜索商品名 / SKU" @keyup.enter="load" />
        <label class="check"><input type="checkbox" v-model="hotOnly" @change="load" /> 仅看高销低库存</label>
        <button class="btn btn-primary" @click="load">查询</button>
      </div>
      <p v-if="error" class="alert alert-error">{{ error }}</p>
      <div v-if="!list.length && !error" class="empty">没有匹配的商品</div>
      <div v-else class="table-wrap">
        <table>
          <thead>
            <tr>
              <th>SKU</th><th>商品</th><th>规格</th><th class="num">近7日</th><th class="num">近30日</th>
              <th class="num">库存</th><th class="num">日均</th><th class="num">可售天数</th><th>标记</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in list" :key="item.skuCode">
              <td class="sku-code">{{ item.skuCode }}</td>
              <td>{{ item.spuName }}</td>
              <td>{{ item.spec }}</td>
              <td class="num">{{ item.sales7d }}</td>
              <td class="num">{{ item.sales30d }}</td>
              <td class="num" :class="{ low: item.hotLowStock }">{{ item.sellableQty }}</td>
              <td class="num">{{ item.avgDailySales7d }}</td>
              <td class="num" :class="{ low: item.hotLowStock }">{{ item.coverDays7d ?? '-' }}</td>
              <td>
                <span v-if="item.hotLowStock" class="badge badge-warn">高销低库存</span>
                <span v-else class="badge badge-muted">正常</span>
              </td>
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

const keyword = ref('')
const hotOnly = ref(false)
const list = ref([])
const error = ref('')

async function load() {
  error.value = ''
  try {
    const data = await bizApi.skus({ keyword: keyword.value, hotLowStockOnly: hotOnly.value })
    list.value = data.list || []
  } catch (e) {
    error.value = e.message
  }
}

onMounted(load)
</script>
