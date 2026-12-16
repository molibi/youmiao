import { ref } from 'vue'

export const THEME_STORAGE_KEY = 'youmiao_theme'

// 默认日间主题；深色 = 护眼模式
export const theme = ref('light')

function applyToDom(name) {
  if (typeof document === 'undefined') return
  document.documentElement.classList.toggle('dark', name === 'dark')
}

export function initTheme() {
  let saved = 'light'
  try {
    saved = localStorage.getItem(THEME_STORAGE_KEY) === 'dark' ? 'dark' : 'light'
  } catch (e) {
    saved = 'light'
  }
  theme.value = saved
  applyToDom(saved)
}

export function setTheme(name) {
  const next = name === 'dark' ? 'dark' : 'light'
  theme.value = next
  applyToDom(next)
  try {
    localStorage.setItem(THEME_STORAGE_KEY, next)
  } catch (e) {
    // 隐私模式下无法写入时仅本次生效
  }
}

export function toggleTheme() {
  setTheme(theme.value === 'dark' ? 'light' : 'dark')
}

export function useTheme() {
  return { theme, setTheme, toggleTheme }
}
