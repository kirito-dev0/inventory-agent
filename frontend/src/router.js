import { createRouter, createWebHistory } from 'vue-router'
import SkuStockView from './views/SkuStockView.vue'
import ChatView from './views/ChatView.vue'
import SuggestionListView from './views/SuggestionListView.vue'
import SuggestionDetailView from './views/SuggestionDetailView.vue'
import LedgerView from './views/LedgerView.vue'
import InspectView from './views/InspectView.vue'

export default createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/skus' },
    { path: '/skus', component: SkuStockView },
    { path: '/chat', component: ChatView },
    { path: '/suggestions', component: SuggestionListView },
    { path: '/suggestions/:suggestionNo', component: SuggestionDetailView },
    { path: '/ledgers', component: LedgerView },
    { path: '/inspect', component: InspectView }
  ]
})
