<template>
  <div class="bn">
    <div v-for="item in items" :key="item.key" :class="['ni', { ac: active === item.key }]" @click="$router.push(item.path)">
      <svg viewBox="0 0 24 24"><path :d="item.icon" /></svg>
      <span>{{ item.label }}</span>
      <span v-if="item.dot" class="dot"></span>
    </div>
  </div>
</template>

<script setup>
defineProps({ active: String })
const items = [
  { key: 'dashboard', label: '工作台', path: '/teacher/dashboard', icon: 'M10 20v-6h4v6h5v-8h3L12 3 2 12h3v8z' },
  { key: 'plaza', label: '广场', path: '/teacher/plaza', icon: 'M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z' },
  { key: 'messages', label: '消息', path: '/teacher/messages', icon: 'M20 2H4c-1.1 0-2 .9-2 2v18l4-4h14c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zm0 14H6l-2 2V4h16v12z', dot: true },
  { key: 'profile', label: '我的', path: '/teacher/profile', icon: 'M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z' }
]
</script>

<style scoped>
.bn{position:fixed;bottom:0;left:0;right:0;height:64px;background:rgba(255,255,255,.95);backdrop-filter:blur(10px);display:flex;justify-content:space-around;align-items:center;border-top:1px solid rgba(0,0,0,.04);padding-bottom:env(safe-area-inset-bottom);z-index:20}
.ni{display:flex;flex-direction:column;align-items:center;gap:2px;font-size:10px;color:var(--sub);cursor:pointer;transition:all .2s;position:relative}
.ni svg{width:22px;height:22px;fill:currentColor}
.ni.ac{color:var(--primary);transform:translateY(-2px)}
.dot{position:absolute;top:-2px;right:-6px;width:7px;height:7px;background:var(--accent-deep);border-radius:50%}
</style>
