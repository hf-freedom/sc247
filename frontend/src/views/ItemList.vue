<template>
  <div class="item-list">
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>物品列表</span>
          <el-button type="primary" size="small" @click="$router.push('/items/publish')">发布物品</el-button>
        </div>
      </template>

      <el-table :data="items" style="width: 100%">
        <el-table-column prop="name" label="物品名称" width="150" />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column prop="category" label="分类" width="100" />
        <el-table-column prop="originalPrice" label="原价" width="100">
          <template #default="{ row }">¥{{ row.originalPrice }}</template>
        </el-table-column>
        <el-table-column prop="estimatedValue" label="估价" width="100">
          <template #default="{ row }">¥{{ row.estimatedValue || '-' }}</template>
        </el-table-column>
        <el-table-column prop="ownerName" label="所有者" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="submitReview(row)" v-if="row.status === 'DRAFT'">提交审核</el-button>
            <el-button size="small" type="primary" @click="showReviewDialog(row)" v-if="isAdmin && row.status === 'PENDING_REVIEW'">审核</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="reviewDialogVisible" title="物品审核" width="500px">
      <el-form :model="reviewForm" label-width="80px">
        <el-form-item label="审核结果">
          <el-radio-group v-model="reviewForm.approved">
            <el-radio :label="true">通过</el-radio>
            <el-radio :label="false">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="评估价格" v-if="reviewForm.approved">
          <el-input-number v-model="reviewForm.estimatedValue" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input type="textarea" v-model="reviewForm.remark" rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReviewResult">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted, computed } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'

export default {
  name: 'ItemList',
  setup() {
    const items = ref([])
    const reviewDialogVisible = ref(false)
    const reviewForm = ref({
      itemId: '',
      reviewerId: '',
      approved: true,
      remark: '',
      estimatedValue: 0
    })

    const currentUser = computed(() => {
      const userStr = localStorage.getItem('user')
      return userStr ? JSON.parse(userStr) : null
    })

    const isAdmin = computed(() => {
      return currentUser.value?.role === 'ADMIN' || currentUser.value?.role === 'APPROVER'
    })

    const loadItems = async () => {
      try {
        const res = await axios.get('/api/items')
        if (res.data.code === 200) {
          items.value = res.data.data
        }
      } catch (e) {
        ElMessage.error('加载失败')
      }
    }

    const submitReview = async (item) => {
      try {
        const res = await axios.post(`/api/items/${item.id}/submit?userId=${currentUser.value.id}`)
        if (res.data.code === 200) {
          ElMessage.success('提交成功')
          loadItems()
        } else {
          ElMessage.error(res.data.message)
        }
      } catch (e) {
        ElMessage.error('操作失败')
      }
    }

    const showReviewDialog = (item) => {
      reviewForm.value.itemId = item.id
      reviewForm.value.reviewerId = currentUser.value.id
      reviewForm.value.approved = true
      reviewForm.value.remark = ''
      reviewForm.value.estimatedValue = item.originalPrice * 0.5
      reviewDialogVisible.value = true
    }

    const submitReviewResult = async () => {
      try {
        const res = await axios.post('/api/items/review', reviewForm.value)
        if (res.data.code === 200) {
          ElMessage.success('审核成功')
          reviewDialogVisible.value = false
          loadItems()
        } else {
          ElMessage.error(res.data.message)
        }
      } catch (e) {
        ElMessage.error('操作失败')
      }
    }

    const getStatusType = (status) => {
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

    const getStatusText = (status) => {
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
      loadItems()
    })

    return { 
      items, reviewDialogVisible, reviewForm, currentUser, isAdmin,
      submitReview, showReviewDialog, submitReviewResult,
      getStatusType, getStatusText
    }
  }
}
</script>

<style scoped>
.item-list {
  padding: 10px;
}
</style>
