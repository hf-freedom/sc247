import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Layout from '../views/Layout.vue'
import Dashboard from '../views/Dashboard.vue'
import ItemList from '../views/ItemList.vue'
import ItemPublish from '../views/ItemPublish.vue'
import SwapOrderList from '../views/SwapOrderList.vue'
import SwapOrderCreate from '../views/SwapOrderCreate.vue'
import Deposit from '../views/Deposit.vue'
import DisputeList from '../views/DisputeList.vue'
import Statistics from '../views/Statistics.vue'

const routes = [
  { path: '/login', component: Login },
  {
    path: '/',
    component: Layout,
    children: [
      { path: '', component: Dashboard },
      { path: 'items', component: ItemList },
      { path: 'items/publish', component: ItemPublish },
      { path: 'orders', component: SwapOrderList },
      { path: 'orders/create', component: SwapOrderCreate },
      { path: 'deposit', component: Deposit },
      { path: 'disputes', component: DisputeList },
      { path: 'statistics', component: Statistics }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const user = localStorage.getItem('user')
  if (to.path !== '/login' && !user) {
    next('/login')
  } else if (to.path === '/login' && user) {
    next('/')
  } else {
    next()
  }
})

export default router
