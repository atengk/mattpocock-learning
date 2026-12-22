<!--
 * 单轮对话实录插槽组件 (ReplayTurn)
 * 现代 AI 工作台风格卡片：无粗重左侧彩条冲突、紧致单行 Tool 折叠条、居中 System 分割事件、降噪行内代码与 Shiki Diff 兼容
 * @author Ateng
 * @since 2026-12-20
-->

<script setup lang="ts">
import { computed, ref } from 'vue'
import { useData } from 'vitepress'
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
  agent: { label: 'AI Agent', icon: 'i-lucide-sparkles' },
  tool: { label: '工具调用 / 终端日志', icon: 'i-lucide-wrench' },
  system: { label: '阶段边界 / 系统事件', icon: 'i-lucide-milestone' },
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

const { isDark } = useData()
const contentRef = ref<HTMLElement | null>(null)

const resolvedLabel = computed(() => props.label || ROLE_META[props.role].label)
const resolvedIcon = computed(() => ROLE_META[props.role].icon)
const isCopyable = computed(() => (props.copyable !== undefined ? props.copyable : props.role === 'user'))
const isCollapsible = computed(() => (props.collapsible !== undefined ? props.collapsible : props.role === 'tool'))
const resolvedSummary = computed(() => props.summary || resolvedLabel.value)
const idleCopyLabel = computed(() => (props.role === 'user' ? '复制' : '复制内容'))

/**
 * 提取插槽纯文本，并剔除 VitePress 代码块内置的行号列、语言角标、复制与换行按钮噪音
 */
function extractCleanCopyText(): string {
  if (props.copyText) return props.copyText
  const root = contentRef.value
  if (!root || typeof document === 'undefined') return ''

  if (!root.querySelector('div[class*="language-"]')) {
    return root.innerText.trim()
  }

  const clone = root.cloneNode(true) as HTMLElement
  clone
    .querySelectorAll('.vp-code-header, .line-numbers-wrapper, span.lang, button.copy, button.vp-code-wrap-toggle')
    .forEach((el) => el.remove())

  const chunks: string[] = []
  for (const child of Array.from(clone.children)) {
    const isCodeBlock = child.matches('.vp-code-card, div[class*="language-"]')
    const codeEl = isCodeBlock ? child.querySelector('pre code') : null
    const chunk = (codeEl ? codeEl.textContent : child.textContent) || ''
    const trimmed = chunk.replace(/\r\n/g, '\n').trim()
    if (trimmed) chunks.push(trimmed)
  }

  return (chunks.length > 0 ? chunks.join('\n\n') : (clone.textContent || '')).trim()
}
</script>

<template>
  <article class="replay-turn" :class="[`role-${role}`, { 'is-dark': isDark }]">
    <!-- 1. 可折叠形态（紧致现代 Tool Step 风格，仅保留单个旋转 chevron，杜绝双箭头） -->
    <details v-if="isCollapsible" class="replay-details" :open="defaultOpen">
      <summary class="replay-summary">
        <span class="replay-summary-left">
          <span class="replay-chevron" aria-hidden="true" />
          <span class="replay-tool-badge" aria-hidden="true">
            <span :class="resolvedIcon" class="replay-role-icon" />
          </span>
          <span class="replay-summary-title">{{ resolvedSummary }}</span>
        </span>
        <span class="replay-summary-right">
          <span v-if="meta" class="replay-meta">{{ meta }}</span>
          <span class="replay-summary-state" aria-hidden="true">
            <span class="state-closed">展开</span>
            <span class="state-open">收起</span>
          </span>
        </span>
      </summary>

      <div class="replay-details-body">
        <div v-if="isCopyable" class="replay-details-toolbar">
          <ReplayCopyButton :get-text="extractCleanCopyText" :idle-label="idleCopyLabel" />
        </div>

        <div ref="contentRef" class="replay-body is-tool-body">
          <slot />
        </div>
      </div>
    </details>

    <!-- 2. 阶段边界 / 系统事件（居中时间线分割风格，清晰区分于正文对话） -->
    <template v-else-if="role === 'system'">
      <div class="replay-system-rail">
        <span class="replay-system-pill">
          <span :class="resolvedIcon" class="replay-system-icon" aria-hidden="true" />
          <span class="replay-system-label">{{ resolvedLabel }}</span>
          <span v-if="meta" class="replay-system-meta">{{ meta }}</span>
        </span>
      </div>
      <div ref="contentRef" class="replay-body is-system-body">
        <slot />
      </div>
    </template>

    <!-- 3. 常驻展开形态（开发者 Prompt / AI Agent 回复） -->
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
/* 基础卡片：柔和完整圆角细边框 + 克制层叠阴影（告别粗重左彩条割裂） */
.replay-turn {
  border-radius: 10px;
  border: 1px solid var(--vp-c-divider);
  background-color: var(--vp-c-bg);
  transition: border-color 0.15s ease, box-shadow 0.15s ease;
}

/* 开发者 Prompt：柔和品牌色淡底气泡 */
.replay-turn.role-user {
  border-color: color-mix(in oklab, var(--vp-c-brand-1) 28%, var(--vp-c-divider));
  background-color: color-mix(in oklab, var(--vp-c-brand-soft) 45%, var(--vp-c-bg));
  box-shadow: 0 1px 3px rgba(15, 23, 42, 0.03);
}

/* AI Agent 回复：干净抬升白底卡片 */
.replay-turn.role-agent {
  background-color: var(--vp-c-bg);
  box-shadow: 0 1px 4px rgba(15, 23, 42, 0.04);
}

/* 工具调用 / 终端日志：紧致轻巧的低干扰内嵌折叠条 */
.replay-turn.role-tool {
  border-radius: 9px;
  border-color: color-mix(in oklab, var(--vp-c-divider) 90%, transparent);
  background-color: var(--vp-c-bg-alt);
}

.replay-turn.role-tool:hover {
  border-color: color-mix(in oklab, #d97706 42%, var(--vp-c-divider));
}

/* 系统事件 / 阶段边界：去卡片重框感，改为轻盈分割线 */
.replay-turn.role-system {
  border: 1px dashed color-mix(in oklab, var(--vp-c-text-3) 45%, transparent);
  background-color: color-mix(in oklab, var(--vp-c-bg-alt) 70%, transparent);
  padding: 10px 14px;
}

/* 顶栏 */
.replay-turn-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 8px;
  padding: 9px 14px 8px;
  border-bottom: 1px solid color-mix(in oklab, var(--vp-c-divider) 55%, transparent);
}

.replay-turn.role-user .replay-turn-header {
  border-bottom-color: color-mix(in oklab, var(--vp-c-brand-1) 14%, transparent);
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
  font-size: 13.5px;
}

.role-user .replay-avatar {
  background-color: color-mix(in oklab, var(--vp-c-brand-1) 16%, transparent);
  color: var(--vp-c-brand-1);
}

.role-agent .replay-avatar {
  background-color: rgba(16, 185, 129, 0.14);
  color: #059669;
}

.replay-turn.is-dark.role-agent .replay-avatar {
  background-color: rgba(16, 185, 129, 0.2);
  color: #34d399;
}

.replay-role-label {
  font-size: 12.5px;
  font-weight: 650;
  color: var(--vp-c-text-1);
  line-height: 1.4;
}

.replay-meta {
  font-family: var(--vp-font-family-mono);
  font-size: 11px;
  font-weight: 500;
  color: var(--vp-c-text-2);
  background-color: color-mix(in oklab, var(--vp-c-bg-mute) 85%, transparent);
  border: 1px solid color-mix(in oklab, var(--vp-c-divider) 65%, transparent);
  padding: 1px 7px;
  border-radius: 9999px;
  white-space: nowrap;
}

/* Tool 折叠条：单一旋转 SVG chevron + 琥珀微徽章 + 右对齐 meta */
.replay-details {
  width: 100%;
}

.replay-summary {
  list-style: none;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 8px 12px;
  cursor: pointer;
  user-select: none;
  border-radius: 8px;
  transition: background-color 0.15s ease;
}

.replay-summary::-webkit-details-marker {
  display: none;
}

.replay-details[open] > .replay-summary {
  border-bottom-left-radius: 0;
  border-bottom-right-radius: 0;
}

.replay-summary:hover {
  background-color: color-mix(in oklab, var(--vp-c-bg-mute) 65%, transparent);
}

.replay-summary:focus-visible {
  outline: 2px solid var(--vp-c-brand-1);
  outline-offset: -2px;
  border-radius: 8px;
}

.replay-summary-left {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
  flex: 1 1 auto;
}

.replay-chevron {
  display: inline-block;
  inline-size: 14px;
  block-size: 14px;
  flex-shrink: 0;
  background-color: var(--vp-c-text-3);
  mask: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='none' stroke='black' stroke-width='2.2' stroke-linecap='round' stroke-linejoin='round'%3E%3Cpolyline points='9 18 15 12 9 6'/%3E%3C/svg%3E") no-repeat center / contain;
  -webkit-mask: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='none' stroke='black' stroke-width='2.2' stroke-linecap='round' stroke-linejoin='round'%3E%3Cpolyline points='9 18 15 12 9 6'/%3E%3C/svg%3E") no-repeat center / contain;
  transform: rotate(0deg);
}

.replay-details[open] > .replay-summary .replay-chevron {
  transform: rotate(90deg);
  background-color: #d97706;
}

@media (prefers-reduced-motion: no-preference) {
  .replay-chevron {
    transition: transform 0.2s ease, background-color 0.2s ease;
  }
}

.replay-tool-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 21px;
  height: 21px;
  border-radius: 6px;
  flex-shrink: 0;
  background-color: rgba(245, 158, 11, 0.14);
  color: #b45309;
  font-size: 12px;
}

.replay-turn.is-dark .replay-tool-badge {
  background-color: rgba(245, 158, 11, 0.18);
  color: #fbbf24;
}

.replay-summary-title {
  font-size: 12.5px;
  font-weight: 550;
  color: var(--vp-c-text-1);
  line-height: 1.4;
  min-width: 0;
}

.replay-summary-right {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
}

.replay-summary-state {
  font-size: 11px;
  font-weight: 500;
  color: var(--vp-c-text-3);
  white-space: nowrap;
}

.replay-details:not([open]) .replay-summary-state .state-open,
.replay-details[open] .replay-summary-state .state-closed {
  display: none;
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
    transition: block-size 0.22s ease-in-out, content-visibility 0.22s ease-in-out allow-discrete;
  }
}

.replay-details-body {
  border-top: 1px solid color-mix(in oklab, var(--vp-c-divider) 80%, transparent);
  background-color: var(--vp-c-bg);
  border-bottom-left-radius: 8px;
  border-bottom-right-radius: 8px;
}

.replay-details-toolbar {
  display: flex;
  justify-content: flex-end;
  padding: 8px 12px 0;
}

/* 阶段边界 / 系统事件 */
.replay-system-rail {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 6px;
}

.replay-system-rail::after {
  content: '';
  flex: 1 1 auto;
  height: 1px;
  background-color: color-mix(in oklab, var(--vp-c-divider) 75%, transparent);
}

.replay-system-pill {
  display: inline-flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
  font-size: 12px;
  font-weight: 600;
  color: var(--vp-c-text-1);
}

.replay-system-icon {
  font-size: 13.5px;
  color: var(--vp-c-text-2);
}

.replay-system-meta {
  font-family: var(--vp-font-family-mono);
  font-size: 11px;
  font-weight: 500;
  color: var(--vp-c-text-2);
  padding: 0 6px;
  border-radius: 9999px;
  background-color: var(--vp-c-bg-mute);
}

/* 正文与降噪行内代码 */
.replay-body {
  padding: 12px 15px 14px;
  font-size: 14px;
  line-height: 1.72;
  color: var(--vp-c-text-1);
  overflow-x: auto;
}

.replay-body.is-tool-body {
  padding: 10px 12px 12px;
  font-size: 13.5px;
}

.replay-body.is-system-body {
  padding: 0;
  font-size: 13px;
  line-height: 1.65;
  color: var(--vp-c-text-2);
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

.replay-body :deep(li + li) {
  margin-top: 4px;
}

/* 对话气泡内行内代码降噪：收敛底色饱和度与尺寸，消除满屏“蓝补丁”感 */
.replay-body :deep(:not(pre) > code) {
  font-size: 0.86em;
  font-weight: 500;
  padding: 1px 5px;
  border-radius: 5px;
  color: var(--vp-c-text-1);
  background-color: color-mix(in oklab, var(--vp-c-bg-mute) 85%, transparent);
  border: 1px solid color-mix(in oklab, var(--vp-c-divider) 60%, transparent);
}

.replay-turn.role-user .replay-body :deep(:not(pre) > code) {
  background-color: color-mix(in oklab, var(--vp-c-bg) 75%, transparent);
  border-color: color-mix(in oklab, var(--vp-c-brand-1) 18%, var(--vp-c-divider));
}

.replay-body :deep(div[class*='language-']) {
  margin: 10px 0;
  border-radius: 8px;
  border: 1px solid color-mix(in oklab, var(--vp-c-divider) 70%, transparent);
}

@media (max-width: 640px) {
  .replay-summary {
    align-items: flex-start;
    flex-wrap: wrap;
    gap: 6px;
  }

  .replay-summary-right {
    padding-inline-start: 44px;
  }

  .replay-summary-state {
    display: none;
  }

  .replay-body {
    padding: 10px 12px 12px;
  }
}
</style>
