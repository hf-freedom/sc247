<template>
  <div class="order-create">
    <el-card>
      <template #header>
        <span>发起置换申请</span>
      </template>
      <el-form :model="swapForm" label-width="120px" style="max-width: 800px">
        <el-form-item label="选择我的物品">
          <el-select v-model="swapForm.initiatorItemId" placeholder="请选择要交换的物品" style="width: 100%">
            <el-option
              v-for="item in myItems"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="选择交换对象">
          <el-select v-model="swapForm.counterpartId" placeholder="请选择交换对象" style="width: 100%" @change="loadCounterpartItems">
            <el-option
              v-for="user in users"
              :key="user.id"
              :label="user.name"
              :value="user.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="选择对方物品">
          <el-select v-model="swapForm.counterpartItemId" placeholder="请选择要交换的物品" style="width: 100%">
            <el-option
              v-for="item in counterpartItems"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="我的保证金">
          <el-input-number v-model="swapForm.initiatorDeposit" :min="0" :precision="2" />
        </el-form-item>

        <el-form-item label="对方保证金">
          <el-input-number v-model="swapForm.counterpartDeposit" :min="0" :precision="2" />
        </el-form-item>

        <el-form-item label="备注">
          <el-input type="textarea" v-model="swapForm.remark" :rows="3" placeholder="请输入备注信息" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="submitForm">提交申请</el-button>
          <el-button @click="$router.push('/orders')">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'

export default {
  name: 'SwapOrderCreate',
  setup() {
    const router = useRouter()

    const currentUser = computed(() => {
      const userStr = localStorage.getItem('user')
      return userStr ? JSON.parse(userStr) : null
    })

    const myItems = ref([])
    const users = ref([])
    const counterpartItems = ref([])

    const swapForm = ref({
      initiatorId: currentUser.value?.id || '',
      initiatorItemId: '',
      counterpartId: '',
      counterpartItemId: '',
      initiatorDeposit: 0,
      counterpartDeposit: 0,
      remark: ''
    })

    const loadMyItems = async () => {
      try {
        const res = await axios.get(`/api/items/owner/${currentUser.value.id}`)
        if (res.data.code === 200) {
          myItems.value = res.data.data.filter(i => i.status === 'AVAILABLE')
        }
      } catch (e) {
        ElMessage.error('加载物品失败')
      }
    }

    const loadUsers = async () => {
      try {
        const res = await axios.get('/api/users')
        if (res.data.code === 200) {
          users.value = res.data.data.filter(u => u.id !== currentUser.value.id)
        }
      } catch (e) {
        ElMessage.error('加载用户失败')
      }
    }

    const loadCounterpartItems = async () => {
      if (!swapForm.value.counterpartId) {
        counterpartItems.value = []
        return
      }
      try {
        const res = await axios.get(`/api/items/owner/${swapForm.value.counterpartId}`)
        if (res.data.code === 200) {
          counterpartItems.value = res.data.data.filter(i => i.status === 'AVAILABLE')
        }
      } catch (e) {
        ElMessage.error('加载对方物品失败')
      }
    }

    const submitForm = async () => {
      if (!swapForm.value.initiatorItemId || !swapForm.value.counterpartId || !swapForm.value.counterpartItemId) {
        ElMessage.warning('请填写完整信息')
        return
      }

      try {
        const res = await axios.post('/api/swap-orders', swapForm.value)
        if (res.data.code === 200) {
          ElMessage.success('申请提交成功')
          router.push('/orders')
        } else {
          ElMessage.error(res.data.message)
        }
      } catch (e) {
        ElMessage.error('提交失败')
      }
    }

    onMounted(() => {
      loadMyItems()
      loadUsers()
    })

    return { 
      myItems, users, counterpartItems, swapForm,
      loadCounterpartItems, submitForm
    }
  }
}
</script>

<style scoped>
.order-create {
  padding: 10px;
}
</style>
