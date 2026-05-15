<template>
  <div class="statistics-page">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon" style="background: #409EFF">
            <el-icon><Document /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.totalOrders || 0 }}</div>
            <div class="stat-label">总订单数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon" style="background: #67C23A">
            <el-icon><SuccessFilled /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.completedOrders || 0 }}</div>
            <div class="stat-label">已完成订单</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon" style="background: #F56C6C">
            <el-icon><Warning /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.disputeOrders || 0 }}</div>
            <div class="stat-label">纠纷订单</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon" style="background: #E6A23C">
            <el-icon><Wallet /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">¥{{ stats.totalDeductAmount || 0 }}</div>
            <div class="stat-label">扣除保证金总额</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>成功率</span>
          </template>
          <div style="text-align: center; padding: 20px">
            <el-progress :percentage="stats.successRate || 0" :stroke-width="20" status="success" />
            <p style="margin-top: 10px; color: #666">{{ (stats.successRate || 0).toFixed(1) }}%</p>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>纠纷率</span>
          </template>
          <div style="text-align: center; padding: 20px">
            <el-progress :percentage="stats.disputeRate || 0" :stroke-width="20" color="#F56C6C" />
            <p style="margin-top: 10px; color: #666">{{ (stats.disputeRate || 0).toFixed(1) }}%</p>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row style="margin-top: 20px">
      <el-col :span="24">
        <el-card>
          <template #header>
            <span>平均成交周期</span>
          </template>
          <div style="text-align: center; padding: 20px">
            <span style="font-size: 36px; font-weight: bold; color: #409EFF">{{ (stats.avgCycleHours || 0).toFixed(1) }}</span>
            <span style="font-size: 16px; color: #666; margin-left: 10px">小时</span>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { Document, SuccessFilled, Warning, Wallet } from '@element-plus/icons-vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'

export default {
  name: 'Statistics',
  components: { Document, SuccessFilled, Warning, Wallet },
  setup() {
    const stats = ref({})

    const loadStats = async () => {
      try {
        const res = await axios.get('/api/statistics/overall')
        if (res.data.code === 200) {
          stats.value = res.data.data
        }
      } catch (e) {
        ElMessage.error('加载统计数据失败')
      }
    }

    onMounted(() => {
      loadStats()
    })

    return { stats }
  }
}
</script>

<style scoped>
.statistics-page {
  padding: 10px;
}
.stat-card {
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
.stat-content {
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
