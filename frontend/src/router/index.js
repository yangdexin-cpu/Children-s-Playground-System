import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'
import SongsView from '../views/SongsView.vue'
import StoriesView from '../views/StoriesView.vue'
import ClassicsView from '../views/ClassicsView.vue'
import AnimationView from '../views/AnimationView.vue'

const routes = [
  {
    path: '/',
    name: 'home',
    component: HomeView
  },
  {
    path: '/songs',
    name: 'songs',
    component: SongsView
  },
  {
    path: '/stories',
    name: 'stories',
    component: StoriesView
  },
  {
    path: '/classics',
    name: 'classics',
    component: ClassicsView
  },
  {
    path: '/animation',
    name: 'animation',
    component: AnimationView
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
