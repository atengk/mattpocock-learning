<!--
 * 声明式 AI Agent 多轮实战对话实录容器组件 (AgentReplay)
 * 提供现代工作台级会话外壳、整齐双区顶栏、一键展开/收起全部工具日志与柔和消息流排版
 * @author Ateng
 * @since 2026-12-20
-->

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'

export interface AgentReplayProps {
  /** 实录卡片主标题 */
  title?: string
  /** 关联技能斜杠命令胶囊（如 '/diagnosing-bugs'） */
  skill?: string
  /** 场景或环境元数据（如 'sandbox/ · Local Markdown 模式'） */
  badge?: string
  /** 底部补充图注 */
  caption?: string
}

withDefaults(defineProps<AgentReplayProps>(), {
  title: '沙盒实战对话实录',
  skill: '',
  badge: '',
  caption: '',
})

const streamRef = ref<HTMLElement | null>(null)
const hasCollapsibles = ref(false)
const allExpanded = ref(false)

/**
 * 同步内部所有原生 details 工具折叠块的展开态
 */
function syncExpandState() {
  const root = streamRef.value
  if (!root) return
  const items = Array.from(root.querySelectorAll<HTMLDetailsElement>('details.replay-details'))
  hasCollapsibles.value = items.length > 0
  allExpanded.value = items.length > 0 && items.every((d) => d.open)
}

function toggleAllTools() {
  const root = streamRef.value
  if (!root) return
  const items = Array.from(root.querySelectorAll<HTMLDetailsElement>('details.replay-details'))
  if (items.length === 0) return
  const nextOpen = !allExpanded.value
  for (const item of items) {
    item.open = nextOpen
  }
  allExpanded.value = nextOpen
}

function onToggleCapture(event: Event) {
  if (event.target instanceof HTMLDetailsElement && event.target.classList.contains('replay-details')) {
    syncExpandState()
  }
}

onMounted(() => {
  syncExpandState()
  streamRef.value?.addEventListener('toggle', onToggleCapture, true)
})

onUnmounted(() => {
  streamRef.value?.removeEventListener('toggle', onToggleCapture, true)
})
</script>

<template>
  <section class="agent-replay" :aria-label="title">
    <header class="agent-replay-header">
      <div class="agent-replay-header-main">
        <div class="agent-replay-title-group">
          <span class="agent-replay-icon-badge" aria-hidden="true">
            <span class="i-lucide-messages-square" />
          </span>
          <span class="agent-replay-title">{{ title }}</span>
        </div>

        <div class="agent-replay-header-actions">
          <code v-if="skill" class="agent-replay-skill">{{ skill }}</code>
          <button
            v-if="hasCollapsibles"
            type="button"
            class="agent-replay-toggle-all"
            :aria-expanded="allExpanded"
            :title="allExpanded ? '收起全部工具日志' : '展开全部工具日志'"
            @click="toggleAllTools"
          >
            <span :class="allExpanded ? 'i-lucide-chevrons-down-up' : 'i-lucide-chevrons-up-down'" aria-hidden="true" />
            <span>{{ allExpanded ? '收起日志' : '展开日志' }}</span>
          </button>
        </div>
      </div>

      <div v-if="badge" class="agent-replay-meta-row">
        <span class="agent-replay-badge">
          <span class="i-lucide-folder-git-2 badge-icon" aria-hidden="true" />
          <span>{{ badge }}</span>
        </span>
      </div>
    </header>

    <div ref="streamRef" class="agent-replay-stream">
      <slot />
    </div>

    <footer v-if="caption || $slots.footer" class="agent-replay-footer">
      <slot name="footer">
        <span class="i-lucide-info footer-icon" aria-hidden="true" />
        <span>{{ caption }}</span>
      </slot>
    </footer>
  </section>
</template>

<style scoped>
.agent-replay {
  margin: 24px 0;
  border-radius: 14px;
  border: 1px solid var(--vp-c-divider);
  background-color: var(--vp-c-bg-soft);
  box-shadow: 0 4px 20px rgba(15, 23, 42, 0.045);
  overflow: hidden;
}

.agent-replay-header {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 12px 16px;
  background-color: var(--vp-c-bg-alt);
  border-bottom: 1px solid var(--vp-c-divider);
}

.agent-replay-header-main {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
}

.agent-replay-title-group {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
  flex: 1 1 240px;
}

.agent-replay-icon-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 26px;
  height: 26px;
  border-radius: 7px;
  flex-shrink: 0;
  font-size: 14px;
  color: var(--vp-c-brand-1);
  background-color: var(--vp-c-brand-soft);
  border: 1px solid color-mix(in oklab, var(--vp-c-brand-1) 20%, transparent);
}

.agent-replay-title {
  font-size: 13.5px;
  font-weight: 650;
  color: var(--vp-c-text-1);
  line-height: 1.4;
}

.agent-replay-header-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
  flex-wrap: wrap;
}

.agent-replay-skill {
  font-family: var(--vp-font-family-mono);
  font-size: 11.5px;
  font-weight: 600;
  padding: 2px 8px;
  border-radius: 6px;
  color: var(--vp-c-brand-1);
  background-color: var(--vp-c-brand-soft);
  border: 1px solid color-mix(in oklab, var(--vp-c-brand-1) 24%, transparent);
  white-space: nowrap;
}

.agent-replay-toggle-all {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 3px 9px;
  border-radius: 6px;
  border: 1px solid var(--vp-c-divider);
  background-color: var(--vp-c-bg);
  color: var(--vp-c-text-2);
  font-size: 11.5px;
  font-weight: 500;
  line-height: 1.4;
  cursor: pointer;
  white-space: nowrap;
  transition: border-color 0.15s ease, color 0.15s ease, background-color 0.15s ease;
}

.agent-replay-toggle-all:hover {
  border-color: var(--vp-c-brand-1);
  color: var(--vp-c-brand-1);
  background-color: var(--vp-c-brand-soft);
}

.agent-replay-toggle-all:focus-visible {
  outline: 2px solid var(--vp-c-brand-1);
  outline-offset: 2px;
}

.agent-replay-meta-row {
  display: flex;
  align-items: center;
  padding-inline-start: 36px;
}

.agent-replay-badge {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  font-size: 11.5px;
  font-weight: 500;
  font-family: var(--vp-font-family-mono);
  color: var(--vp-c-text-2);
  line-height: 1.4;
}

.badge-icon {
  font-size: 12.5px;
  color: var(--vp-c-text-3);
  flex-shrink: 0;
}

.agent-replay-stream {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 16px;
}

.agent-replay-footer {
  display: flex;
  align-items: flex-start;
  gap: 7px;
  padding: 10px 16px;
  border-top: 1px solid var(--vp-c-divider);
  background-color: var(--vp-c-bg-alt);
  font-size: 12.5px;
  color: var(--vp-c-text-2);
  line-height: 1.55;
}

.footer-icon {
  font-size: 14px;
  color: var(--vp-c-text-3);
  margin-top: 2px;
  flex-shrink: 0;
}

@media (max-width: 640px) {
  .agent-replay-header {
    padding: 11px 12px;
  }

  .agent-replay-meta-row {
    padding-inline-start: 0;
  }

  .agent-replay-stream {
    padding: 12px;
    gap: 10px;
  }

  .agent-replay-footer {
    padding: 9px 12px;
  }
}
</style>
