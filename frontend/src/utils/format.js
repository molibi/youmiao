export const money = (value) => Number(value || 0).toFixed(2)

export const yuan = (value) => {
  const n = Number(value || 0)
  return Number.isInteger(n) ? String(n) : n.toFixed(2)
}

// 把后端的 flavors: [{ name, value: '["1.5kg","5kg"]' }] 解析为可渲染的规格组
export function parseFlavorGroups(flavors) {
  if (!Array.isArray(flavors)) return []
  return flavors
    .map((f) => {
      let options = []
      try {
        options = JSON.parse(f.value || '[]')
      } catch (e) {
        options = []
      }
      if (!Array.isArray(options)) options = []
      return { name: f.name || '规格', options }
    })
    .filter((g) => g.options.length > 0)
}

export const ORDER_STATUS = {
  1: { text: '待付款', tone: 'warn', desc: '订单已提交，请尽快完成支付' },
  2: { text: '待接单', tone: 'primary', desc: '已支付成功，等待护理师/门店接单' },
  3: { text: '已接单', tone: 'accent', desc: '门店已接单，正在为您安排护理师' },
  4: { text: '服务中', tone: 'accent', desc: '护理师已出发 / 正在服务中，请保持电话畅通' },
  5: { text: '已完成', tone: 'success', desc: '服务已完成，感谢选择友喵' },
  6: { text: '已取消', tone: 'muted', desc: '订单已取消' }
}

export const statusText = (status) => ORDER_STATUS[status]?.text || '未知状态'

export const PAY_METHOD = { 1: '微信支付', 2: '支付宝' }

export function formatDateTime(date) {
  const d = date instanceof Date ? date : new Date(date)
  const pad = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`
}

// 稳定伪随机（用于评分、销量等展示信息，避免每次刷新变化）
export function seeded(id, min, max) {
  const x = Math.sin(Number(id) * 9301 + 49297) * 233280
  const r = x - Math.floor(x)
  return Math.floor(min + r * (max - min))
}

export const CATEGORY_COVER = {
  11: '/images/p-ragdoll-food.jpg',
  12: '/images/p-chicken-dry.jpg',
  13: '/images/p-tofu-litter.jpg',
  14: '/images/p-foam.jpg',
  15: '/images/p-sunglasses.jpg',
  16: '/images/s-bubble-spa.jpg'
}
