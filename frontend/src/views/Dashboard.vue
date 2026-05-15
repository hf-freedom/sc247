<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #409EFF">
              <el-icon><Box /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalOrders || 0 }}</div>
              <div class="stat-label">总订单数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #67C23A">
              <el-icon><CircleCheck /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.completedOrders || 0 }}</div>
              <div class="stat-label">已完成</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #F56C6C">
              <el-icon><Warning /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.disputeOrders || 0 }}</div>
              <div class="stat-label">纠纷订单</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #E6A23C">
              <el-icon><DataAnalysis /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ (stats.successRate || 0).toFixed(1) }}%</div>
              <div class="stat-label">成功率</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>最近订单</span>
          </template>
          <el-table :data="recentOrders" style="width: 100%" size="small">
            <el-table-column prop="orderNo" label="订单号" width="150" />
            <el-table-column prop="initiatorItemName" label="我方物品" show-overflow-tooltip />
            <el-table-column prop="counterpartItemName" label="对方物品" show-overflow-tooltip />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusText(row.status) }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>我的物品</span>
          </template>
          <el-table :data="myItems" style="width: 100%" size="small">
            <el-table-column prop="name" label="物品名称" show-overflow-tooltip />
            <el-table-column prop="category" label="分类" width="100" />
            <el-table-column prop="estimatedValue" label="估价" width="100">
              <template #default="{ row }">¥{{ row.estimatedValue || '-' }}</template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getItemStatusType(row.status)" size="small">{{ getItemStatusText(row.status) }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { Box, CircleCheck, Warning, DataAnalysis } from '@element-plus/icons-vue'
import axios from 'axios'

export default {
  name: 'Dashboard',
  components: { Box, CircleCheck, Warning, DataAnalysis },
  setup() {
    const stats = ref({})
    const recentOrders = ref([])
    const myItems = ref([])

    const getCurrentUser = () => {
      const userStr = localStorage.getItem('user')
      return userStr ? JSON.parse(userStr) : null
    }

    const loadStats = async () => {
      try {
        const res = await axios.get('/api/statistics/overall')
        if (res.data.code === 200) {
          stats.value = res.data.data
        }
      } catch (e) {
        console.error(e)
      }
    }

    const loadOrders = async () => {
      try {
        const user = getCurrentUser()
        const res = await axios.get(`/api/swap-orders/user/${user.id}`)
        if (res.data.code === 200) {
          recentOrders.value = res.data.data.slice(0, 5)
        }
      } catch (e) {
        console.error(e)
      }
    }

    const loadItems = async () => {
      try {
        const user = getCurrentUser()
        const res = await axios.get(`/api/items/owner/${user.id}`)
        if (res.data.code === 200) {
          myItems.value = res.data.data.slice(0, 5)
        }
      } catch (e) {
        console.error(e)
      }
    }

    const getStatusType = (status) => {
      const types = {
        PENDING_MATCH: 'info',
        PENDING_CONFIRM: 'warning',
        CONFIRMED: 'primary',
        IN_TRANSIT: 'warning',
        COMPLETED: 'success',
        IN_DISPUTE: 'danger',
        CANCELLED: 'info',
        CLOSED: 'info'
      }
      return types[status] || 'info'
    }

    const getStatusText = (status) => {
      const texts = {
        PENDING_MATCH: '待匹配',
        PENDING_CONFIRM: '待确认',
        CONFIRMED: '已确认',
        IN_TRANSIT: '交接中',
        COMPLETED: '已完成',
        IN_DISPUTE: '纠纷中',
        CANCELLED: '已取消',
        CLOSED: '已关闭'
      }
      return texts[status] || status
    }

    const getItemStatusType = (status) => {
      const types = {
        DRAFT: 'info',
        PENDING_REVIEW: 'warning',
        APPROVED: 'success',
        REJECTED: 'danger',
        AVAILABLE: 'success',
        LOCKED: 'warning',
        EXCHANGING: 'primary',
        EXCHANGED: 'success',
        ABNORMAL: 'danger'
      }
      return types[status] || 'info'
    }

    const getItemStatusText = (status) => {
      const texts = {
        DRAFT: '草稿',
        PENDING_REVIEW: '待审核',
        APPROVED: '已审核',
        REJECTED: '已拒绝',
        AVAILABLE: '可交换',
        LOCKED: '已锁定',
        EXCHANGING: '交换中',
        EXCHANGED: '已交换',
        ABNORMAL: '异常'
      }
      return texts[status] || status
    }

    onMounted(() => {
      loadStats()
      loadOrders()
      loadItems()
    })

    return { stats, recentOrders, myItems, getStatusType, getStatusText, getItemStatusType, getItemStatusText }
  }
}
</script>

<style scoped>
.dashboard {
  padding: 10px;
}
.stat-card {
  margin-bottom: 20px;
}
.stat-content {
  display: flex;
  align-items: center;
  gap: 20px;
}
.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 24px;
}
.stat-info {
  flex: 1;
}
.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
}
.stat-label {
  font-size: 14px;
  color: #666;
  margin-top: 5px;
}
</style>
