import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'
import LoginView from '@/views/LoginView.vue'
import RegisterView from '@/views/RegisterView.vue'
import ExploreView from '@/views/ExploreView.vue'
import UserAccountView from '@/views/UserAccountView.vue'
import PlaylistView from '@/views/PlaylistView.vue'
import LikedView from '@/views/LikedView.vue'
import FavoritesView from '@/views/FavoritesView.vue'
import SettingView from '@/views/SettingView.vue'
import AdminView from '@/views/AdminView.vue'

const routes = [
  {
    path: '/',
    name: 'home',
    component: HomeView,
    meta: {
      requiresAuth: true // This route requires authentication
    }
  },
  {
    path: '/admin',
    name: 'admin',
    component: AdminView,
  },
  {
    path: '/explore',
    name: 'explore',
    component: ExploreView,
  },

  {
    path: '/profile',
    name: 'profile',
    component: UserAccountView,
  },
  {
    path: '/login',
    component: LoginView
  },

  {
    path: '/register',
    name: 'register',
    component: RegisterView
  },
  {
    path: '/playlist',
    name: 'playlist',
    // route level code-splitting
    // this generates a separate chunk (about.[hash].js) for this route
    // which is lazy-loaded when the route is visited.
    component: PlaylistView,
    meta: {
      requiresAuth: true // This route requires authentication
    }
  },
  {
    path: '/favorites',
    name: 'favorites',
    // route level code-splitting
    // this generates a separate chunk (about.[hash].js) for this route
    // which is lazy-loaded when the route is visited.
    component: FavoritesView,
    meta: {
      requiresAuth: true // This route requires authentication
    }
  },
  {
    path: '/liked',
    name: 'liked',
    // route level code-splitting
    // this generates a separate chunk (about.[hash].js) for this route
    // which is lazy-loaded when the route is visited.
    component: LikedView,
    meta: {
      requiresAuth: true // This route requires authentication
    }
  },
{
    path: '/setting',
    name: 'setting',
    // route level code-splitting
    // this generates a separate chunk (about.[hash].js) for this route
    // which is lazy-loaded when the route is visited.
    component: SettingView,
    meta: {
      requiresAuth: true // This route requires authentication
    }
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes
});

router.beforeEach((to, from, next) => {
  const authUser = JSON.parse(localStorage.getItem('authUser'));

  if (to.meta.requiresAuth && !authUser) {
    next('/login');
  } else {
    next();
  }
});

router.beforeEach((to, from, next) => {
  const login = localStorage.getItem("token") // Check login state from localStorage

  if (to.meta.requiresAuth && login) {
    next()
  }
  else if (to.meta.requiresAuth && !login) {
    next("/login") // Redirect to login if not authenticated
  }
  else {
    next()
  }
}
)

export default router
