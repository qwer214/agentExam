<script setup>
import AiAssistant from './components/AiAssistant.vue'
// 组件逻辑
</script>

<template>
  <div id="app">
    <router-view />
    <AiAssistant />
  </div>
</template>

<style>
#app {
  width: 100%;
  height: 100vh;
}
</style>
