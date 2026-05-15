<template>
  <div class="login-container">
    <el-card class="login-card">
      <h2 class="login-title">二手物品置换撮合系统</h2>
      <el-form :model="loginForm" label-width="80px">
        <el-form-item label="用户名">
          <el-input v-model="loginForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleLogin" style="width: 100%">登录</el-button>
        </el-form-item>
      </el-form>
      <div class="demo-accounts">
        <p>测试账号：</p>
        <p>管理员： admin / 123456 (管理员)</p>
        <p>user1 / 123456 (张三)</p>
        <p>user2 / 123456 (李四)</p>
      </div>
    </el-card>
  </div>
</template>

<script>
import axios from 'axios'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

export default {
  name: 'Login',
  setup() {
    const router = useRouter()
    const loginForm = {
      username: '',
      password: ''
    }

    const handleLogin = async () => {
      try {
        const res = await axios.post(`/api/users/login?username=${loginForm.username}&password=${loginForm.password}`)
        if (res.data.code === 200) {
          localStorage.setItem('user', JSON.stringify(res.data.data))
          ElMessage.success('登录成功')
          router.push('/')
        } else {
          ElMessage.error(res.data.message || '登录失败')
        }
      } catch (e) {
        ElMessage.error('登录失败: ' + e.message)
      }
    }

    return { loginForm, handleLogin }
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}
.login-card {
  width: 400px;
}
.login-title {
  text-align: center;
  margin-bottom: 20px;
  color: #333;
}
.demo-accounts {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #eee;
  font-size: 12px;
  color: #666;
}
.demo-accounts p {
  margin: 5px 0;
}
</style>
