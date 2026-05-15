<template>
  <div class="dispute-list">
    <el-card>
      <template #header>
        <span>纠纷处理</span>
      </template>
      <el-table :data="disputes" style="width: 100%">
        <el-table-column prop="orderNo" label="订单号" width="150" />
        <el-table-column prop="complainantName" label="申诉人" width="100" />
        <el-table-column prop="respondentName" label="被申诉人" width="100" />
        <el-table-column prop="type" label="类型" width="120">
          <template #default="{ row }">{{ getTypeText(row.type) }}</template>
        </el-table-column>
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="showProcessDialog(row)" v-if="isAdmin && (row.status === 'PENDING' || row.status === 'PROCESSING')">处理</el-button>
            <el-button size="small" @click="escalate(row)" v-if="row.status === 'PENDING'">升级</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="processDialogVisible" title="处理纠纷" width="500px">
      <el-form :model="processForm" label-width="100px">
        <el-form-item label="处理结果">
          <el-input type="textarea" v-model="processForm.result" :rows="3" placeholder="请输入处理结果" />
        </el-form-item>
        <el-form-item label="扣除保证金金额">
          <el-input-number v-model="processForm.deductAmount" :min="0" :precision="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="processDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitProcess">提交</el-button>
      </template>
    </el-dialog>

    <el-divider />

    <el-card>
      <template #header>
        <span>发起纠纷申诉</span>
      </template>
      <el-form :model="disputeForm" label-width="100px" style="max-width: 600px">
        <el-form-item label="选择订单">
          <el-select v-model="disputeForm.orderId" placeholder="请选择订单" style="width: 100%">
            <el-option
              v-for="order in orders"
              :key="order.id"
              :label="order.orderNo"
              :value="order.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="纠纷类型">
          <el-select v-model="disputeForm.type" placeholder="请选择类型" style="width: 100%">
            <el-option label="单方反悔" value="PARTY_REGRET" />
            <el-option label="物品不符" value="ITEM_MISMATCH" />
            <el-option label="物流损坏" value="LOGISTICS_DAMAGE" />
            <el-option label="保证金争议" value="DEPOSIT_DISPUTE" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input type="textarea" v-model="disputeForm.description" :rows="4" placeholder="请详细描述问题" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="createDispute">提交申诉</el-button>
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
  name: 'DisputeList',
  setup() {
    const disputes = ref([])
    const orders = ref([])
    const processDialogVisible = ref(false)
    const currentDispute = ref(null)
    const processForm = ref({
      disputeId: '',
      handlerId: '',
      result: '',
      deductAmount: 0
    })

    const disputeForm = ref({
      orderId: '',
      complainantId: '',
      type: '',
      description: ''
    })

    const currentUser = computed(() => {
      const userStr = localStorage.getItem('user')
      return userStr ? JSON.parse(userStr) : null
    })

    const isAdmin = computed(() => {
      return currentUser.value?.role === 'ADMIN' || currentUser.value?.role === 'APPROVER'
    })

    const loadDisputes = async () => {
      try {
        const res = await axios.get('/api/disputes')
        if (res.data.code === 200) {
          disputes.value = res.data.data
        }
      } catch (e) {
        ElMessage.error('加载失败')
      }
    }

    const loadOrders = async () => {
      try {
        const res = await axios.get(`/api/swap-orders/user/${currentUser.value.id}`)
        if (res.data.code === 200) {
          orders.value = res.data.data.filter(o => o.status === 'CONFIRMED' || o.status === 'IN_TRANSIT')
        }
      } catch (e) {
        ElMessage.error('加载订单失败')
      }
    }

    const showProcessDialog = (dispute) => {
      currentDispute.value = dispute
      processForm.value.disputeId = dispute.id
      processForm.value.handlerId = currentUser.value.id
      processForm.value.result = ''
      processForm.value.deductAmount = 0
      processDialogVisible.value = true
    }

    const submitProcess = async () => {
      if (!processForm.value.result) {
        ElMessage.warning('请输入处理结果')
        return
      }

      try {
        const res = await axios.post(`/api/disputes/${processForm.value.disputeId}/process?handlerId=${currentUser.value.id}&result=${processForm.value.result}&deductAmount=${processForm.value.deductAmount}`)
        if (res.data.code === 200) {
          ElMessage.success('处理成功')
          processDialogVisible.value = false
          loadDisputes()
        } else {
          ElMessage.error(res.data.message)
        }
      } catch (e) {
        ElMessage.error('操作失败')
      }
    }

    const escalate = async (dispute) => {
      try {
        const res = await axios.post(`/api/disputes/${dispute.id}/escalate`)
        if (res.data.code === 200) {
          ElMessage.success('已升级')
          loadDisputes()
        } else {
          ElMessage.error(res.data.message)
        }
      } catch (e) {
        ElMessage.error('操作失败')
      }
    }

    const createDispute = async () => {
      if (!disputeForm.value.orderId || !disputeForm.value.type || !disputeForm.value.description) {
        ElMessage.warning('请填写完整信息')
        return
      }

      disputeForm.value.complainantId = currentUser.value.id

      try {
        const res = await axios.post('/api/disputes', disputeForm.value)
        if (res.data.code === 200) {
          ElMessage.success('申诉提交成功')
          loadDisputes()
          disputeForm.value = {
            orderId: '',
            complainantId: currentUser.value.id,
            type: '',
            description: ''
          }
        } else {
          ElMessage.error(res.data.message)
        }
      } catch (e) {
        ElMessage.error('提交失败')
      }
    }

    const getTypeText = (type) => {
      const texts = {
        PARTY_REGRET: '单方反悔',
        ITEM_MISMATCH: '物品不符',
        LOGISTICS_DAMAGE: '物流损坏',
        DEPOSIT_DISPUTE: '保证金争议',
        OTHER: '其他'
      }
      return texts[type] || type
    }

    const getStatusType = (status) => {
      const types = {
        PENDING: 'warning',
        PROCESSING: 'primary',
        RESOLVED: 'success',
        ESCALATED: 'danger',
        CLOSED: 'info'
      }
      return types[status] || 'info'
    }

    const getStatusText = (status) => {
      const texts = {
        PENDING: '待处理',
        PROCESSING: '处理中',
        RESOLVED: '已解决',
        ESCALATED: '已升级',
        CLOSED: '已关闭'
      }
      return texts[status] || status
    }

    onMounted(() => {
      loadDisputes()
      loadOrders()
    })

    return { 
      disputes, orders, processDialogVisible, processForm, disputeForm,
      currentUser, isAdmin,
      showProcessDialog, submitProcess, escalate, createDispute,
      getTypeText, getStatusType, getStatusText
    }
  }
}
</script>

<style scoped>
.dispute-list {
  padding: 10px;
}
</style>
