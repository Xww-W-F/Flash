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
  --fc-brand: #FF7A1A;
  --fc-brand-light: #FFF3EB;
  --fc-success: #11B5A4;
  --fc-danger: #F56C6C;
  --fc-warning: #E6A23C;
  --fc-info: #909399;
}
</style>
