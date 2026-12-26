<template>
  <div class="shell">
    <aside class="sidebar">
      <div class="brand">
        <div class="brand-mark">库</div>
        <div>
          <strong>库存运营台</strong>
          <span>单店补货工作台</span>
        </div>
      </div>
      <nav class="side-nav">
        <router-link to="/skus">商品库存</router-link>
        <router-link to="/chat">对话助手</router-link>
        <router-link to="/suggestions">补货建议单</router-link>
        <router-link to="/ledgers">库存流水</router-link>
        <router-link to="/inspect">数据对照</router-link>
      </nav>
      <div class="sidebar-foot">
        店铺 10001<br />
        演示账号 demo-operator
      </div>
    </aside>
    <div class="workspace">
      <header class="topbar">
        <div>
          <div class="crumb">商家后台 / 库存中心</div>
          <h1>{{ pageTitle }}</h1>
        </div>
        <div class="topbar-right">
          <span class="shop-chip">店铺 10001</span>
          <span class="user-chip">demo-operator</span>
          <button class="btn btn-danger" @click="resetDemo">重置演示数据</button>
        </div>
      </header>
      <main class="main">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { agentApi, bizApi } from './api'

const route = useRoute()
const titles = {
  '/skus': '商品库存',
  '/chat': '对话助手',
  '/suggestions': '补货建议单',
  '/ledgers': '库存流水',
  '/inspect': '数据对照'
}
const pageTitle = computed(() => {
  if (route.path.startsWith('/suggestions/')) return '建议单详情'
  return titles[route.path] || '库存运营台'
})

async function resetDemo() {
  if (!window.confirm('确认重置演示数据？')) return
  try {
    await bizApi.reset()
    await agentApi.reset()
    window.location.reload()
  } catch (e) {
    window.alert(e.message)
  }
}
</script>
