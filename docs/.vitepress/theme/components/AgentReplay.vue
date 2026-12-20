<!--
 * 声明式 AI Agent 多轮实战对话实录容器组件 (AgentReplay)
 * 配合 ReplayTurn 插槽展示用户 Prompt、工具输出折叠日志与 Agent 原生高亮回复及 Diff
 * @author Ateng
 * @since 2026-12-20
-->

<script setup lang="ts">
export interface AgentReplayProps {
  /** 实录卡片主标题 */
  title?: string
  /** 关联技能斜杠命令胶囊（如 '/diagnosing-bugs'） */
  skill?: string
  /** 右侧场景或环境徽标（如 'sandbox/buggy'） */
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
</script>

<template>
  <section class="agent-replay" :aria-label="title">
    <header class="agent-replay-header">
      <div class="agent-replay-header-left">
        <span class="agent-replay-dots" aria-hidden="true">
          <span class="dot dot-red" />
          <span class="dot dot-amber" />
          <span class="dot dot-green" />
        </span>
        <span class="agent-replay-title">{{ title }}</span>
        <code v-if="skill" class="agent-replay-skill">{{ skill }}</code>
      </div>

      <span v-if="badge" class="agent-replay-badge">{{ badge }}</span>
    </header>

    <div class="agent-replay-stream">
      <slot />
    </div>

    <footer v-if="caption || $slots.footer" class="agent-replay-footer">
      <slot name="footer">{{ caption }}</slot>
    </footer>
  </section>
</template>

<style scoped>
.agent-replay {
  margin: 22px 0;
  border-radius: 12px;
  border: 1px solid var(--vp-c-divider);
  background-color: var(--vp-c-bg-soft);
  box-shadow: 0 4px 20px rgba(15, 23, 42, 0.05);
  overflow: hidden;
}

.agent-replay-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 10px;
  padding: 11px 16px;
  background-color: var(--vp-c-bg-alt);
  border-bottom: 1px solid var(--vp-c-divider);
}

.agent-replay-header-left {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
  min-width: 0;
}

.agent-replay-dots {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  flex-shrink: 0;
}

.dot {
  width: 9px;
  height: 9px;
  border-radius: 9999px;
  opacity: 0.85;
}

.dot-red {
  background-color: #f87171;
}

.dot-amber {
  background-color: #fbbf24;
}

.dot-green {
  background-color: #34d399;
}

.agent-replay-title {
  font-size: 13.5px;
  font-weight: 600;
  color: var(--vp-c-text-1);
  line-height: 1.4;
}

.agent-replay-skill {
  font-family: var(--vp-font-family-mono);
  font-size: 12px;
  font-weight: 600;
  padding: 2px 8px;
  border-radius: 6px;
  color: var(--vp-c-brand-1);
  background-color: var(--vp-c-brand-soft);
  border: 1px solid color-mix(in srgb, var(--vp-c-brand-1) 24%, transparent);
}

.agent-replay-badge {
  font-size: 11.5px;
  font-weight: 500;
  font-family: var(--vp-font-family-mono);
  padding: 2px 9px;
  border-radius: 9999px;
  color: var(--vp-c-text-2);
  background-color: var(--vp-c-bg-mute);
  border: 1px solid var(--vp-c-divider);
  white-space: nowrap;
}

.agent-replay-stream {
  display: flex;
  flex-direction: column;
  gap: 14px;
  padding: 16px;
}

.agent-replay-footer {
  padding: 9px 16px;
  border-top: 1px solid var(--vp-c-divider);
  background-color: var(--vp-c-bg-alt);
  font-size: 12.5px;
  color: var(--vp-c-text-2);
  line-height: 1.5;
}

@media (max-width: 640px) {
  .agent-replay-header {
    padding: 10px 12px;
  }

  .agent-replay-stream {
    padding: 12px;
    gap: 12px;
  }
}
</style>
