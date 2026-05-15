<template>
  <div class="order-list">
    <el-card>
      <template #header>
        <span>置换订单列表</span>
      </template>
      <el-table :data="orders" style="width: 100%">
        <el-table-column prop="orderNo" label="订单号" width="150" />
        <el-table-column prop="initiatorName" label="发起方" width="100" />
        <el-table-column prop="initiatorItemName" label="发起方物品" show-overflow-tooltip />
        <el-table-column prop="counterpartName" label="对方" width="100" />
        <el-table-column prop="counterpartItemName" label="对方物品" show-overflow-tooltip />
        <el-table-column prop="initiatorDeposit" label="保证金" width="100">
          <template #default="{ row }">¥{{ row.initiatorDeposit }} / ¥{{ row.counterpartDeposit }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="物流状态" width="150">
          <template #default="{ row }">
            <div v-if="logisticsMap[row.id]">
              <div v-for="log in logisticsMap[row.id]" :key="log.id" style="font-size: 12px; margin-bottom: 4px;">
                <span>{{ log.senderName }} → {{ log.receiverName }}:</span>
                <el-tag :type="getLogisticsType(log.status)" size="small" style="margin-left: 4px;">
                  {{ getLogisticsText(log.status) }}
                </el-tag>
              </div>
            </div>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="320" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 'PENDING_MATCH' || row.status === 'PENDING_CONFIRM'">
              <el-button size="small" type="success" @click="confirmOrder(row, true)" v-if="row.counterpartId === currentUser.id">
                {{ row.status === 'PENDING_MATCH' ? '同意交换' : '确认' }}
              </el-button>
              <el-button size="small" @click="confirmOrder(row, false)" v-if="row.counterpartId === currentUser.id">拒绝</el-button>
            </template>
            <el-button size="small" @click="cancelOrder(row)" v-if="row.status === 'PENDING_MATCH' || row.status === 'PENDING_CONFIRM'">取消订单</el-button>
            <el-button size="small" type="primary" @click="showShipDialog(row)" v-if="row.status === 'CONFIRMED' || row.status === 'IN_TRANSIT'">发货</el-button>
            <template v-if="row.status === 'IN_TRANSIT'">
              <el-button size="small" type="success" @click="showReceiveDialog(row)" v-if="canReceiveAny(row)">确认收货</el-button>
            </template>
            <el-button size="small" @click="viewDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="shipDialogVisible" title="发货" width="500px">
      <el-form :model="shipForm" label-width="100px">
        <el-form-item label="快递公司">
          <el-select v-model="shipForm.courierCompany" placeholder="请选择快递公司">
            <el-option label="顺丰" value="SF" />
            <el-option label="京东" value="JD" />
            <el-option label="圆通" value="YT" />
            <el-option label="中通" value="ZTO" />
          </el-select>
        </el-form-item>
        <el-form-item label="快递单号">
          <el-input v-model="shipForm.trackingNo" placeholder="请输入快递单号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="shipDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitShip">提交</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="receiveDialogVisible" title="确认收货" width="500px">
      <el-form label-width="100px">
        <el-form-item label="选择物流">
          <el-select v-model="selectedLogisticsId" placeholder="请选择要确认收货的物流">
            <el-option 
              v-for="log in currentOrderLogistics" 
              :key="log.id" 
              :label="`${log.senderName} → ${log.receiverName} (${log.courierCompany}: ${log.trackingNo})`"
              :value="log.id" 
              :disabled="log.status === 'RECEIVED' || log.receiverId !== currentUser.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="receiveDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReceive">确认收货</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailDialogVisible" title="订单详情" width="700px">
      <el-descriptions :column="2" border v-if="currentOrder">
        <el-descriptions-item label="订单号">{{ currentOrder.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentOrder.status)">{{ getStatusText(currentOrder.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="发起方">{{ currentOrder.initiatorName }}</el-descriptions-item>
        <el-descriptions-item label="发起方物品">{{ currentOrder.initiatorItemName }}</el-descriptions-item>
        <el-descriptions-item label="对方">{{ currentOrder.counterpartName }}</el-descriptions-item>
        <el-descriptions-item label="对方物品">{{ currentOrder.counterpartItemName }}</el-descriptions-item>
        <el-descriptions-item label="发起方保证金">¥{{ currentOrder.initiatorDeposit }}</el-descriptions-item>
        <el-descriptions-item label="对方保证金">¥{{ currentOrder.counterpartDeposit }}</el-descriptions-item>
      </el-descriptions>
      
      <h4 style="margin-top: 20px;">物流信息</h4>
      <el-table :data="currentOrderLogistics" style="width: 100%" size="small">
        <el-table-column prop="senderName" label="发件人" width="100" />
        <el-table-column prop="receiverName" label="收件人" width="100" />
        <el-table-column prop="courierCompany" label="快递公司" width="100" />
        <el-table-column prop="trackingNo" label="快递单号" width="150" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getLogisticsType(row.status)" size="small">{{ getLogisticsText(row.status) }}</el-tag>
          </template>
        </el-table-column>
      </el-table>

      <h4 style="margin-top: 20px;">操作记录</h4>
      <el-table :data="operationLogs" style="width: 100%" size="small">
        <el-table-column prop="operatorName" label="操作人" width="100" />
        <el-table-column prop="operation" label="操作" width="100" />
        <el-table-column prop="beforeStatus" label="之前状态" width="120" />
        <el-table-column prop="afterStatus" label="之后状态" width="120" />
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
        <el-table-column prop="createTime" label="时间" width="160" />
      </el-table>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted, computed } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'

export default {
  name: 'SwapOrderList',
  setup() {
    const router = useRouter()
    const orders = ref([])
    const logisticsMap = ref({})
    const shipDialogVisible = ref(false)
    const receiveDialogVisible = ref(false)
    const detailDialogVisible = ref(false)
    const currentOrder = ref(null)
    const currentOrderLogistics = ref([])
    const operationLogs = ref([])
    const selectedLogisticsId = ref('')
    const shipForm = ref({
      orderId: '',
      userId: '',
      trackingNo: '',
      courierCompany: ''
    })

    const currentUser = computed(() => {
      const userStr = localStorage.getItem('user')
      return userStr ? JSON.parse(userStr) : null
    })

    const loadOrders = async () => {
      try {
        const res = await axios.get(`/api/swap-orders/user/${currentUser.value.id}`)
        if (res.data.code === 200) {
          orders.value = res.data.data
          await loadAllLogistics()
        }
      } catch (e) {
        ElMessage.error('加载失败')
      }
    }

    const loadAllLogistics = async () => {
      const map = {}
      for (const order of orders.value) {
        try {
          const res = await axios.get(`/api/swap-orders/logistics/${order.id}`)
          if (res.data.code === 200) {
            map[order.id] = res.data.data
          }
        } catch (e) {
          console.error(e)
        }
      }
      logisticsMap.value = map
    }

    const loadOrderLogistics = async (orderId) => {
      try {
        const res = await axios.get(`/api/swap-orders/logistics/${orderId}`)
        if (res.data.code === 200) {
          currentOrderLogistics.value = res.data.data
        }
      } catch (e) {
        console.error(e)
      }
    }

    const loadOperationLogs = async (orderId) => {
      try {
        const res = await axios.get(`/api/swap-orders/${orderId}/logs`)
        if (res.data.code === 200) {
          operationLogs.value = res.data.data
        }
      } catch (e) {
        console.error(e)
      }
    }

    const confirmOrder = async (order, agreed) => {
      try {
        const res = await axios.post(`/api/swap-orders/${order.id}/confirm?userId=${currentUser.value.id}&agreed=${agreed}`)
        if (res.data.code === 200) {
          ElMessage.success(agreed ? '确认成功' : '已拒绝')
          loadOrders()
        } else {
          ElMessage.error(res.data.message)
        }
      } catch (e) {
        ElMessage.error('操作失败')
      }
    }

    const cancelOrder = async (order) => {
      try {
        const res = await axios.post(`/api/swap-orders/${order.id}/cancel?userId=${currentUser.value.id}`)
        if (res.data.code === 200) {
          ElMessage.success('取消成功')
          loadOrders()
        } else {
          ElMessage.error(res.data.message)
        }
      } catch (e) {
        ElMessage.error('操作失败')
      }
    }

    const showShipDialog = (order) => {
      currentOrder.value = order
      shipForm.value.orderId = order.id
      shipForm.value.userId = currentUser.value.id
      shipForm.value.trackingNo = ''
      shipForm.value.courierCompany = ''
      shipDialogVisible.value = true
    }

    const submitShip = async () => {
      if (!shipForm.value.trackingNo || !shipForm.value.courierCompany) {
        ElMessage.warning('请填写完整信息')
        return
      }

      try {
        const res = await axios.post(`/api/swap-orders/${shipForm.value.orderId}/ship?userId=${currentUser.value.id}&trackingNo=${shipForm.value.trackingNo}&courierCompany=${shipForm.value.courierCompany}`)
        if (res.data.code === 200) {
          ElMessage.success('发货成功')
          shipDialogVisible.value = false
          loadOrders()
        } else {
          ElMessage.error(res.data.message)
        }
      } catch (e) {
        ElMessage.error('操作失败')
      }
    }

    const canReceiveAny = (order) => {
      const logs = logisticsMap.value[order.id] || []
      return logs.some(l => l.receiverId === currentUser.value.id && l.status !== 'RECEIVED')
    }

    const showReceiveDialog = async (order) => {
      currentOrder.value = order
      selectedLogisticsId.value = ''
      await loadOrderLogistics(order.id)
      receiveDialogVisible.value = true
    }

    const submitReceive = async () => {
      if (!selectedLogisticsId.value) {
        ElMessage.warning('请选择要确认收货的物流')
        return
      }

      try {
        const res = await axios.post(`/api/swap-orders/logistics/${selectedLogisticsId.value}/receive?userId=${currentUser.value.id}`)
        if (res.data.code === 200) {
          ElMessage.success('收货成功')
          receiveDialogVisible.value = false
          loadOrders()
        } else {
          ElMessage.error(res.data.message)
        }
      } catch (e) {
        ElMessage.error('操作失败')
      }
    }

    const viewDetail = async (order) => {
      currentOrder.value = order
      await loadOrderLogistics(order.id)
      await loadOperationLogs(order.id)
      detailDialogVisible.value = true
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

    const getLogisticsType = (status) => {
      const types = {
        PENDING_SHIP: 'info',
        SHIPPED: 'warning',
        IN_TRANSIT: 'warning',
        RECEIVED: 'success'
      }
      return types[status] || 'info'
    }

    const getLogisticsText = (status) => {
      const texts = {
        PENDING_SHIP: '待发货',
        SHIPPED: '已发货',
        IN_TRANSIT: '运输中',
        RECEIVED: '已签收'
      }
      return texts[status] || status
    }

    onMounted(() => {
      loadOrders()
    })

    return { 
      orders, currentUser, logisticsMap,
      shipDialogVisible, receiveDialogVisible, detailDialogVisible,
      currentOrder, currentOrderLogistics, operationLogs, selectedLogisticsId, shipForm,
      confirmOrder, cancelOrder, showShipDialog, submitShip,
      canReceiveAny, showReceiveDialog, submitReceive, viewDetail,
      getStatusType, getStatusText, getLogisticsType, getLogisticsText
    }
  }
}
</script>

<style scoped>
.order-list {
  padding: 10px;
}
h4 {
  margin: 20px 0 10px 0;
  color: #606266;
  font-size: 14px;
  font-weight: 600;
}
</style>
