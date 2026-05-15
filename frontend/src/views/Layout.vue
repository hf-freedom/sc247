<template>
  <el-container class="layout-container">
    <el-aside width="200px">
      <div class="logo">
        <h3>置换系统</h3>
      </div>
      <el-menu
        :default-active="activeMenu"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF">
        <el-menu-item index="/">
          <el-icon><House /></el-icon>
          <span>首页</span>
        </el-menu-item>
        <el-sub-menu index="items">
          <template #title>
            <el-icon><Box /></el-icon>
            <span>物品管理</span>
          </template>
          <el-menu-item index="/items">物品列表</el-menu-item>
          <el-menu-item index="/items/publish">发布物品</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="orders">
          <template #title>
            <el-icon><Document /></el-icon>
            <span>置换订单</span>
          </template>
          <el-menu-item index="/orders">订单列表</el-menu-item>
          <el-menu-item index="/orders/create">发起置换</el-menu-item>
        </el-sub-menu>
        <el-menu-item index="/deposit">
          <el-icon><Wallet /></el-icon>
          <span>保证金</span>
        </el-menu-item>
        <el-menu-item index="/disputes">
          <el-icon><Warning /></el-icon>
          <span>纠纷处理</span>
        </el-menu-item>
        <el-menu-item index="/statistics">
          <el-icon><DataLine /></el-icon>
          <span>统计分析</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header>
        <div class="header-content">
          <span class="user-info">{{ currentUser?.name }} ({{ currentUser?.role }})</span>
          <el-button type="text" @click="handleLogout">退出登录</el-button>
        </div>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { House, Box, Document, Wallet, Warning, DataLine } from '@element-plus/icons-vue'

export default {
  name: 'Layout',
  components: { House, Box, Document, Wallet, Warning, DataLine },
  setup() {
    const router = useRouter()
    const route = useRoute()

    const currentUser = computed(() => {
      const userStr = localStorage.getItem('user')
      return userStr ? JSON.parse(userStr) : null
    })

    const activeMenu = computed(() => route.path)

    const handleLogout = () => {
      localStorage.removeItem('user')
      router.push('/login')
    }

    return { currentUser, activeMenu, handleLogout }
  }
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
}
.el-aside {
  background-color: #304156;
}
.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  color: white;
  font-size: 18px;
  font-weight: bold;
  border-bottom: 1px solid #1f2d3d;
}
.el-header {
  background-color: white;
  border-bottom: 1px solid #e6e6e6;
  display: flex;
  align-items: center;
  justify-content: flex-end;
}
.header-content {
  display: flex;
  align-items: center;
  gap: 20px;
}
.user-info {
  color: #666;
}
.el-main {
  background-color: #f0f2f5;
}
</style>
