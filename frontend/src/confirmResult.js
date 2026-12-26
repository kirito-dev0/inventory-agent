import { bizApi } from './api'

export async function queryCurrentStocks(skuCodes) {
  const data = await bizApi.skus()
  const map = Object.fromEntries((data.list || []).map(item => [item.skuCode, item]))
  return (skuCodes || []).map(code => map[code]).filter(Boolean)
}

export function buildConfirmFeedback(result, stocks) {
  const stockMap = Object.fromEntries((stocks || []).map(item => [item.skuCode, item.sellableQty]))
  const items = (result.items || []).map(item => ({
    skuCode: item.skuCode,
    qtyBefore: item.qtyBefore,
    qtyDelta: item.qtyDelta,
    qtyAfter: item.qtyAfter,
    currentStock: stockMap[item.skuCode] ?? item.qtyAfter
  }))
  return {
    ok: true,
    alreadyExecuted: Boolean(result.alreadyExecuted),
    suggestionNo: result.suggestionNo,
    items
  }
}

export function buildExecutedFeedback(detail, stocks) {
  const stockMap = Object.fromEntries((stocks || []).map(item => [item.skuCode, item.sellableQty]))
  const items = (detail.items || []).map(item => ({
    skuCode: item.skuCode,
    qtyBefore: item.stockBefore,
    qtyDelta: item.suggestQty,
    qtyAfter: item.stockAfterExpected,
    currentStock: stockMap[item.skuCode] ?? item.stockAfterExpected
  }))
  return {
    ok: true,
    alreadyExecuted: true,
    suggestionNo: detail.suggestionNo,
    items
  }
}

export function confirmSummary(feedback) {
  if (!feedback) return ''
  if (!feedback.ok) return feedback.message || '补货失败'
  const title = feedback.alreadyExecuted
    ? `建议单 ${feedback.suggestionNo} 此前已执行，库存未重复增加。`
    : `建议单 ${feedback.suggestionNo} 补货成功。`
  const lines = (feedback.items || []).map(item =>
    `${item.skuCode}：${item.qtyBefore} → ${item.currentStock}`
  )
  return [title, '当前库存：', ...lines].join('\n')
}
