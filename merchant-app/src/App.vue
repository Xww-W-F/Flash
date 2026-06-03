<script setup>
import { RouterView } from 'vue-router'
</script>

<template>
  <RouterView />
</template>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  background-color: #f5f7fa;
}

:root {
  --merchant-brand: #3B82F6;
  --merchant-brand-light: #EFF6FF;
  --merchant-success: #10B981;
  --merchant-danger: #F56C6C;
  --merchant-warning: #F59E0B;
  --merchant-info: #6B7280;
}
</style>
