<!--
 * 单轮对话实录插槽组件 (ReplayTurn)
 * 配合 AgentReplay 使用，支持用户/代理/工具/系统角色标识、Prompt 一键复制、原生 details 折叠与 Shiki Diff 渲染
 * @author Ateng
 * @since 2026-12-20
-->

<script setup lang="ts">
import { computed, ref } from 'vue'
import ReplayCopyButton from './ReplayCopyButton.vue'

export type ReplayRole = 'user' | 'agent' | 'tool' | 'system'

export interface ReplayTurnProps {
  /** 消息角色：user（开发者 Prompt）、agent（AI 回复）、tool（工具调用/终端日志）、system（阶段边界/系统提示） */
  role?: ReplayRole
  /** 自定义角色展示标题，未传时按 role 自动补全 */
  label?: string
  /** 右侧可选元信息（如 'Round 1'、'mvn test -Plab-bug'） */
  meta?: string
  /** 是否提供一键复制按钮；未显式传入时对 user 角色默认开启 */
  copyable?: boolean
  /** 指定要复制的纯文本；未传时自动提取清洗后的插槽纯文本（排除代码块行号与装饰按钮） */
  copyText?: string
  /** 是否使用原生 details 折叠展示；未显式传入时对 tool 角色默认开启 */
  collapsible?: boolean
  /** 折叠模式下的初始展开状态，默认收起 */
  defaultOpen?: boolean
  /** 折叠模式下的摘要文案，未传时取 label */
  summary?: string
}

const ROLE_META: Record<ReplayRole, { label: string; icon: string }> = {
  user: { label: '开发者 Prompt', icon: 'i-lucide-user' },
  agent: { label: 'AI Agent', icon: 'i-lucide-bot' },
  tool: { label: '工具调用 / 终端日志', icon: 'i-lucide-terminal' },
  system: { label: '阶段边界 / 系统事件', icon: 'i-lucide-compass' },
}

const props = withDefaults(defineProps<ReplayTurnProps>(), {
  role: 'agent',
  label: '',
  meta: '',
  copyable: undefined,
  copyText: '',
  collapsible: undefined,
  defaultOpen: false,
  summary: '',
})

const contentRef = ref<HTMLElement | null>(null)

const resolvedLabel = computed(() => props.label || ROLE_META[props.role].label)
const resolvedIcon = computed(() => ROLE_META[props.role].icon)
const isCopyable = computed(() => (props.copyable !== undefined ? props.copyable : props.role === 'user'))
const isCollapsible = computed(() => (props.collapsible !== undefined ? props.collapsible : props.role === 'tool'))
const resolvedSummary = computed(() => props.summary || resolvedLabel.value)
const idleCopyLabel = computed(() => (props.role === 'user' ? '复制 Prompt' : '复制内容'))

/**
 * 提取插槽纯文本，并剔除 VitePress 代码块内置的行号列、语言角标与复制按钮噪音
 */
function extractCleanCopyText(): string {
  if (props.copyText) return props.copyText
  const root = contentRef.value
  if (!root || typeof document === 'undefined') return ''

  // 无嵌套代码块时直接采用 innerText 保留浏览器渲染换行
  if (!root.querySelector('div[class*="language-"]')) {
    return root.innerText.trim()
  }

  const clone = root.cloneNode(true) as HTMLElement
  clone.querySelectorAll('.line-numbers-wrapper, span.lang, button.copy').forEach((el) => el.remove())

  const chunks: string[] = []
  for (const child of Array.from(clone.children)) {
    const codeEl = child.matches('div[class*="language-"]') ? child.querySelector('pre code') : null
    const chunk = (codeEl ? codeEl.textContent : child.textContent) || ''
    const trimmed = chunk.replace(/\r\n/g, '\n').trim()
    if (trimmed) chunks.push(trimmed)
  }

  return (chunks.length > 0 ? chunks.join('\n\n') : (clone.textContent || '')).trim()
}
</script>

<template>
  <article class="replay-turn" :class="`role-${role}`">
    <!-- 1. 可折叠形态（常用于工具调用与较长终端日志，采用原生 details/summary） -->
    <details v-if="isCollapsible" class="replay-details" :open="defaultOpen">
      <summary class="replay-summary">
        <span class="replay-summary-left">
          <span :class="resolvedIcon" class="replay-role-icon" aria-hidden="true" />
          <span class="replay-role-label">{{ resolvedSummary }}</span>
          <span v-if="meta" class="replay-meta">{{ meta }}</span>
        </span>
        <span class="replay-summary-hint" aria-hidden="true">点击展开 / 收起</span>
      </summary>

      <div class="replay-details-body">
        <div v-if="isCopyable" class="replay-details-toolbar">
          <ReplayCopyButton :get-text="extractCleanCopyText" :idle-label="idleCopyLabel" />
        </div>

        <div ref="contentRef" class="replay-body">
          <slot />
        </div>
      </div>
    </details>

    <!-- 2. 常驻展开形态（用户 Prompt、Agent 回复、阶段边界提示） -->
    <template v-else>
      <div class="replay-turn-header">
        <div class="replay-turn-identity">
          <span class="replay-avatar" aria-hidden="true">
            <span :class="resolvedIcon" class="replay-role-icon" />
          </span>
          <span class="replay-role-label">{{ resolvedLabel }}</span>
          <span v-if="meta" class="replay-meta">{{ meta }}</span>
        </div>

        <ReplayCopyButton
          v-if="isCopyable"
          :get-text="extractCleanCopyText"
          :idle-label="idleCopyLabel"
        />
      </div>

      <div ref="contentRef" class="replay-body">
        <slot />
      </div>
    </template>
  </article>
</template>

<style scoped>
.replay-turn {
  border-radius: 10px;
  border: 1px solid var(--vp-c-divider);
  background-color: var(--vp-c-bg);
  transition: border-color 0.2s ease;
}

/* 按角色赋予清晰的左边界与浅色徽标语义 */
.replay-turn.role-user {
  border-inline-start: 3px solid var(--vp-c-brand-1);
  background-color: color-mix(in srgb, var(--vp-c-brand-soft) 32%, var(--vp-c-bg));
}

.replay-turn.role-agent {
  border-inline-start: 3px solid #10b981;
}

.replay-turn.role-tool {
  border-inline-start: 3px solid #f59e0b;
  background-color: var(--vp-c-bg-alt);
}

.replay-turn.role-system {
  border-inline-start: 3px solid #64748b;
  border-style: dashed;
  border-inline-start-style: solid;
  background-color: var(--vp-c-bg-alt);
}

.replay-turn-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 8px;
  padding: 10px 14px 8px;
  border-bottom: 1px solid color-mix(in srgb, var(--vp-c-divider) 70%, transparent);
}

.replay-turn-identity {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  min-width: 0;
}

.replay-avatar {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  border-radius: 7px;
  flex-shrink: 0;
  font-size: 14px;
}

.role-user .replay-avatar {
  background-color: var(--vp-c-brand-soft);
  color: var(--vp-c-brand-1);
}

.role-agent .replay-avatar {
  background-color: rgba(16, 185, 129, 0.14);
  color: #10b981;
}

.role-tool .replay-avatar,
.role-tool .replay-role-icon {
  color: #d97706;
}

.role-system .replay-avatar {
  background-color: rgba(100, 116, 139, 0.16);
  color: var(--vp-c-text-2);
}

.replay-role-label {
  font-size: 13px;
  font-weight: 600;
  color: var(--vp-c-text-1);
  line-height: 1.4;
}

.replay-meta {
  font-family: var(--vp-font-family-mono);
  font-size: 11.5px;
  color: var(--vp-c-text-2);
  background-color: var(--vp-c-bg-mute);
  padding: 1px 7px;
  border-radius: 6px;
}

/* 原生 details/summary 折叠样式（紧邻左侧旋转指示器 + 渐进平滑展开） */
.replay-details {
  width: 100%;
}

.replay-summary {
  list-style: none;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  padding: 10px 14px;
  cursor: pointer;
  user-select: none;
}

.replay-summary::-webkit-details-marker {
  display: none;
}

.replay-summary-left {
  display: inline-flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 7px;
  min-width: 0;
}

.replay-summary-left::before {
  content: '';
  display: inline-block;
  inline-size: 0.45rem;
  block-size: 0.45rem;
  margin-inline-end: 2px;
  border-inline-end: 1.8px solid currentColor;
  border-block-end: 1.8px solid currentColor;
  color: var(--vp-c-text-2);
  transform: rotate(-45deg);
  flex-shrink: 0;
}

.replay-details[open] > .replay-summary .replay-summary-left::before {
  transform: rotate(45deg);
}

@media (prefers-reduced-motion: no-preference) {
  .replay-summary-left::before {
    transition: transform 0.2s ease;
  }
}

.replay-summary:hover {
  background-color: color-mix(in srgb, var(--vp-c-bg-mute) 60%, transparent);
}

.replay-summary:focus-visible {
  outline: 2px solid var(--vp-c-brand-1);
  outline-offset: -2px;
  border-radius: 9px;
}

.replay-summary-hint {
  font-size: 11.5px;
  color: var(--vp-c-text-3);
  white-space: nowrap;
  flex-shrink: 0;
}

.replay-details::details-content {
  interpolate-size: allow-keywords;
  overflow: clip;
  contain: layout;
}

.replay-details:not([open])::details-content {
  block-size: 0;
}

@media (prefers-reduced-motion: no-preference) {
  .replay-details::details-content {
    transition: block-size 0.24s ease-in-out, content-visibility 0.24s ease-in-out allow-discrete;
  }
}

.replay-details-body {
  border-top: 1px solid var(--vp-c-divider);
}

.replay-details-toolbar {
  display: flex;
  justify-content: flex-end;
  padding: 8px 14px 0;
}

/* 正文与原生 Shiki 代码块/Diff 无缝兼容排版 */
.replay-body {
  padding: 12px 14px;
  font-size: 14px;
  line-height: 1.72;
  color: var(--vp-c-text-1);
  overflow-x: auto;
}

.replay-body :deep(> :first-child) {
  margin-top: 0;
}

.replay-body :deep(> :last-child) {
  margin-bottom: 0;
}

.replay-body :deep(p) {
  margin: 8px 0;
}

.replay-body :deep(ul),
.replay-body :deep(ol) {
  margin: 8px 0;
  padding-left: 1.35em;
}

.replay-body :deep(div[class*='language-']) {
  margin: 10px 0;
  border-radius: 8px;
}

@media (max-width: 640px) {
  .replay-summary-hint {
    display: none;
  }
}
</style>
