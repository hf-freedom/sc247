<template>
  <div class="deposit-page">
    <el-card>
      <template #header>
        <span>保证金账户</span>
      </template>

      <el-descriptions :column="2" border v-if="deposit">
        <el-descriptions-item label="账户状态">
          <el-tag :type="getStatusType(deposit.status)">{{ getStatusText(deposit.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="总金额">
          <span style="color: #F56C6C; font-weight: bold; font-size: 20px">¥{{ deposit.amount || 0 }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="冻结金额">¥{{ deposit.frozenAmount || 0 }}</el-descriptions-item>
        <el-descriptions-item label="占用金额">¥{{ deposit.occupiedAmount || 0 }}</el-descriptions-item>
        <el-descriptions-item label="可用金额">
          <span style="color: #67C23A; font-weight: bold">¥{{ getAvailableAmount() }}</span>
        </el-descriptions-item>
      </el-descriptions>

      <el-divider />

      <el-form :inline="true">
        <el-form-item label="充值金额">
          <el-input-number v-model="rechargeAmount" :min="0" :precision="2" :step="100" :max="10000" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="recharge">充值</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'

export default {
  name: 'Deposit',
  setup() {
    const deposit = ref(null)
    const rechargeAmount = ref(100)

    const currentUser = computed(() => {
      const userStr = localStorage.getItem('user')
      return userStr ? JSON.parse(userStr) : null
    })

    const loadDeposit = async () => {
      try {
        const res = await axios.get(`/api/deposits/user/${currentUser.value.id}`)
        if (res.data.code === 200) {
          deposit.value = res.data.data
        }
      } catch (e) {
        ElMessage.error('加载失败')
      }
    }

    const recharge = async () => {
      if (rechargeAmount.value <= 0) {
        ElMessage.warning('请输入有效金额')
        return
      }

      try {
        const res = await axios.post(`/api/deposits/recharge?userId=${currentUser.value.id}&amount=${rechargeAmount.value}`)
        if (res.data.code === 200) {
          ElMessage.success('充值成功')
          loadDeposit()
        } else {
          ElMessage.error(res.data.message)
        }
      } catch (e) {
        ElMessage.error('充值失败')
      }
    }

    const getAvailableAmount = () => {
      if (!deposit.value) return 0
      return (deposit.value.amount || 0) - (deposit.value.frozenAmount || 0) - (deposit.value.occupiedAmount || 0)
    }

    const getStatusType = (status) => {
      const types = {
        AVAILABLE: 'success',
        FROZEN: 'warning',
        OCCUPIED: 'primary',
        DEDUCTED: 'danger',
        REFUNDED: 'success',
        ABNORMAL: 'danger'
      }
      return types[status] || 'info'
    }

    const getStatusText = (status) => {
      const texts = {
        AVAILABLE: '可用',
        FROZEN: '冻结',
        OCCUPIED: '占用',
        DEDUCTED: '已扣除',
        REFUNDED: '已退还',
        ABNORMAL: '异常'
      }
      return texts[status] || status
    }

    onMounted(() => {
      loadDeposit()
    })

    return { deposit, rechargeAmount, recharge, getAvailableAmount, getStatusType, getStatusText }
  }
}
</script>

<style scoped>
.deposit-page {
  padding: 10px;
}
</style>
