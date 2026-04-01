<template>
  <el-menu
    :default-active="activeMenu"
    :collapse="collapsed"
    :router="true"
    class="app-sidebar"
  >
    <el-menu-item index="/dashboard">
      <el-icon><DataAnalysis /></el-icon>
      <template #title>数据概览</template>
    </el-menu-item>
    
    <el-menu-item index="/records">
      <el-icon><List /></el-icon>
      <template #title>收支记录</template>
    </el-menu-item>
    
    <el-menu-item index="/records/add">
      <el-icon><Plus /></el-icon>
      <template #title>新增记录</template>
    </el-menu-item>
  </el-menu>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { DataAnalysis, List, Plus } from '@element-plus/icons-vue'

defineProps({
  collapsed: {
    type: Boolean,
    default: false
  }
})

const route = useRoute()

const activeMenu = computed(() => {
  return route.path
})
</script>

<style lang="scss" scoped>
.app-sidebar {
  height: 100%;
  border-right: none;
  
  &:not(.el-menu--collapse) {
    width: 220px;
  }
  
  .el-menu-item {
    &.is-active {
      background-color: rgba(64, 158, 255, 0.1);
    }
  }
}
</style>
