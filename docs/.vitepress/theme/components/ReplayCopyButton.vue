<!--
 * 对话实录一键复制按钮子组件 (ReplayCopyButton)
 * 封装 Async Clipboard API、非安全上下文降级（带焦点无损恢复）与按钮外部 role="status" 无障碍播报
 * @author Ateng
 * @since 2026-12-20
-->

<script setup lang="ts">
import { computed, onUnmounted, ref } from 'vue'

export interface ReplayCopyButtonProps {
  /** 获取待复制文本的延迟回调（仅在点击时执行，避免提前读取 DOM） */
  getText: () => string
  /** 默认按钮展示文案 */
  idleLabel?: string
}

const props = withDefaults(defineProps<ReplayCopyButtonProps>(), {
  idleLabel: '复制内容',
})

const copyState = ref<'idle' | 'copied' | 'failed'>('idle')
const statusMessage = ref('')
let resetTimer: ReturnType<typeof setTimeout> | null = null
let lastAnnounced = ''

const copyIcon = computed(() => {
  if (copyState.value === 'copied') return 'i-lucide-check'
  if (copyState.value === 'failed') return 'i-lucide-alert-circle'
  return 'i-lucide-copy'
})

const buttonLabel = computed(() => {
  if (copyState.value === 'copied') return '已复制'
  if (copyState.value === 'failed') return '重试复制'
  return props.idleLabel
})

/**
 * 剪贴板 API 不可用或被拒时的最后降级路径，复制后无损恢复焦点避免键盘用户丢失定位
 */
function legacyCopy(text: string): boolean {
  if (typeof document === 'undefined') return false
  const previousFocus = document.activeElement instanceof HTMLElement ? document.activeElement : null
  const textarea = document.createElement('textarea')
  textarea.value = text
  textarea.setAttribute('readonly', '')
  textarea.style.cssText = 'position:fixed;inset-block-start:0;opacity:0;pointer-events:none'
  document.body.append(textarea)
  textarea.select()
  try {
    return document.execCommand('copy')
  } catch {
    return false
  } finally {
    textarea.remove()
    previousFocus?.focus({ preventScroll: true })
  }
}

/**
 * 同步图标/状态属性与外部无障碍 live region（重复点击交替追加不间断空格防止 VoiceOver 静默跳过）
 */
function announceResult(ok: boolean) {
  if (resetTimer) clearTimeout(resetTimer)
  copyState.value = ok ? 'copied' : 'failed'

  let msg = ok ? '已复制' : '复制失败'
  if (msg === lastAnnounced) {
    msg += '\u00A0'
  }
  lastAnnounced = msg
  statusMessage.value = msg

  resetTimer = setTimeout(() => {
    copyState.value = 'idle'
    statusMessage.value = ''
  }, 2000)
}

async function handleCopy() {
  if (typeof window === 'undefined') return
  const text = props.getText().trim()
  if (!text) return

  let ok = false
  try {
    if (typeof navigator !== 'undefined' && navigator.clipboard?.writeText) {
      await navigator.clipboard.writeText(text)
      ok = true
    } else {
      ok = legacyCopy(text)
    }
  } catch {
    ok = legacyCopy(text)
  }

  announceResult(ok)
}

onUnmounted(() => {
  if (resetTimer) clearTimeout(resetTimer)
})
</script>

<template>
  <span class="replay-copy-wrap">
    <button
      type="button"
      class="replay-copy-btn"
      :data-copied="copyState === 'copied' ? '' : undefined"
      :data-failed="copyState === 'failed' ? '' : undefined"
      @click="handleCopy"
    >
      <span :class="copyIcon" class="replay-copy-icon" aria-hidden="true" />
      <span>{{ buttonLabel }}</span>
    </button>
    <span
      class="replay-copy-status"
      :class="{ 'is-visible': Boolean(statusMessage) }"
      role="status"
      aria-live="polite"
    >
      {{ statusMessage }}
    </span>
  </span>
</template>

<style scoped>
.replay-copy-wrap {
  position: relative;
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.replay-copy-btn {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  min-inline-size: 28px;
  min-block-size: 28px;
  padding: 3px 10px;
  border-radius: 7px;
  border: 1px solid var(--vp-c-divider);
  background-color: var(--vp-c-bg);
  color: var(--vp-c-text-2);
  font-size: 12px;
  font-weight: 500;
  line-height: 1;
  cursor: pointer;
  transition: border-color 0.15s ease, color 0.15s ease, background-color 0.15s ease;
}

.replay-copy-btn:hover {
  border-color: var(--vp-c-brand-1);
  color: var(--vp-c-brand-1);
  background-color: var(--vp-c-brand-soft);
}

.replay-copy-btn:focus-visible {
  outline: 2px solid var(--vp-c-brand-1);
  outline-offset: 2px;
}

.replay-copy-btn[data-copied] {
  border-color: #10b981;
  color: #059669;
  background-color: rgba(16, 185, 129, 0.12);
}

.replay-copy-btn[data-failed] {
  border-color: #ef4444;
  color: #dc2626;
  background-color: rgba(239, 68, 68, 0.12);
}

.replay-copy-icon {
  font-size: 13px;
  flex-shrink: 0;
}

.replay-copy-status {
  position: absolute;
  width: 1px;
  height: 1px;
  padding: 0;
  margin: -1px;
  overflow: hidden;
  clip-path: inset(50%);
  white-space: nowrap;
  border: 0;
  opacity: 0;
}

.replay-copy-status.is-visible {
  opacity: 1;
}
</style>
