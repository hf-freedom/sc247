<template>
  <div class="item-publish">
    <el-card>
      <template #header>
        <span>发布物品</span>
      </template>
      <el-form :model="itemForm" label-width="100px" style="max-width: 600px">
        <el-form-item label="物品名称">
          <el-input v-model="itemForm.name" placeholder="请输入物品名称" />
        </el-form-item>
        <el-form-item label="物品描述">
          <el-input type="textarea" v-model="itemForm.description" :rows="4" placeholder="请输入物品描述" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="itemForm.category" placeholder="请选择分类">
            <el-option label="电子产品" value="电子产品" />
            <el-option label="运动户外" value="运动户外" />
            <el-option label="图书音像" value="图书音像" />
            <el-option label="家居用品" value="家居用品" />
            <el-option label="服装鞋帽" value="服装鞋帽" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="购买价格">
          <el-input-number v-model="itemForm.originalPrice" :min="0" :precision="2" style="width: 200px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submitForm">发布</el-button>
          <el-button @click="$router.push('/items')">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { ref, computed } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'

export default {
  name: 'ItemPublish',
  setup() {
    const router = useRouter()

    const currentUser = computed(() => {
      const userStr = localStorage.getItem('user')
      return userStr ? JSON.parse(userStr) : null
    })

    const itemForm = ref({
      name: '',
      description: '',
      category: '',
      originalPrice: 0,
      ownerId: currentUser.value?.id || '',
      ownerName: currentUser.value?.name || ''
    })

    const submitForm = async () => {
      if (!itemForm.value.name || !itemForm.value.category) {
        ElMessage.warning('请填写完整信息')
        return
      }

      try {
        const res = await axios.post('/api/items', itemForm.value)
        if (res.data.code === 200) {
          ElMessage.success('发布成功，请等待审核')
          router.push('/items')
        } else {
          ElMessage.error(res.data.message)
        }
      } catch (e) {
        ElMessage.error('发布失败')
      }
    }

    return { itemForm, submitForm }
  }
}
</script>

<style scoped>
.item-publish {
  padding: 10px;
}
</style>
