<template>
  <v-app class="app-container">
    <!-- App Bar -->
    <v-app-bar app class="glass-blur-bar">
      <v-app-bar-nav-icon @click="drawer = !drawer" />

      <!-- Logo -->
      <v-toolbar-title class="d-flex align-center">
        <div class="logo-container mr-2" style="cursor: pointer;" @click="$router.push('/')">
          <img :src="logo" alt="Logo" class="logo-img" />
        </div>
      </v-toolbar-title>

      <v-spacer />

      <!-- Search Field -->
      <v-row no-gutters class="align-center" style="max-width: 420px; margin-right: 16px;">
        <v-col>
          <v-autocomplete 
            v-model="searchQuery" 
            :items="searchResults" 
            :loading="isSearching"
            v-model:search-input="searchInput" 
            item-text="name" 
            item-value="id" 
            color="white" 
            class="search-field"
            placeholder="Search music, artists, albums..." 
            prepend-inner-icon="mdi-magnify" 
            hide-no-data 
            hide-details
            flat 
            solo-inverted 
            clearable 
            @update:search-input="handleSearchInput" 
            @keyup.enter="performSearch"
          >
            <template v-slot:item="{ item }">
              <v-list-item-content>
                <v-list-item-title>{{ item.name }}</v-list-item-title>
                <v-list-item-subtitle>{{ item.artist }} • {{ item.album }}</v-list-item-subtitle>
              </v-list-item-content>
            </template>
          </v-autocomplete>
        </v-col>
      </v-row>

      <!-- Auth Buttons -->
      <template v-if="!isAuthenticated">
        <v-btn text to="/login" class="mr-2">
          <v-icon left>mdi-login</v-icon>
          Login
        </v-btn>
        <v-btn text to="/register">
          <v-icon left>mdi-account-plus</v-icon>
          Register
        </v-btn>
      </template>

      <!-- User Menu -->
      <template v-else>
        <v-menu offset-y transition="scale-transition">
          <template #activator="{ props }">
            <v-btn icon v-bind="props">
              <v-avatar size="36">
                <v-img v-if="userAvatar" :src="userAvatar" />
                <v-icon v-else>mdi-account-circle</v-icon>
              </v-avatar>
            </v-btn>
          </template>

          <v-list class="glass-blur-menu">
            <v-list-item @click="$router.push('/profile')">
              <v-list-item-icon>
                <v-icon>mdi-account</v-icon>
              </v-list-item-icon>
              <v-list-item-title>Profile</v-list-item-title>
            </v-list-item>

            <v-list-item @click="$router.push('/settings')">
              <v-list-item-icon>
                <v-icon>mdi-cog</v-icon>
              </v-list-item-icon>
              <v-list-item-title>Settings</v-list-item-title>
            </v-list-item>

            <v-divider class="my-1" style="border-color: rgba(255, 255, 255, 0.1)" />

            <v-list-item @click="logout">
              <v-list-item-icon>
                <v-icon>mdi-logout</v-icon>
              </v-list-item-icon>
              <v-list-item-title>Logout</v-list-item-title>
            </v-list-item>
          </v-list>
        </v-menu>
      </template>
    </v-app-bar>

    <!-- Navigation Drawer -->
    <NavDrawer v-model="drawer" />

    <!-- Main Content -->
    <v-main class="main-content">
      <v-container fluid>
        <router-view @login-success="handleLoginSuccess" />
      </v-container>
    </v-main>
  </v-app>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { debounce } from 'lodash';
import { useStore } from 'vuex';
import { useRouter } from 'vue-router';
import logo from '@/assets/project-logo.png';
import NavDrawer from '@/components/NavDrawer.vue';
import api from '@/utils/api';

const store = useStore();
const router = useRouter();

// State
const drawer = ref(true); // Navigation drawer state
const searchQuery = ref(''); // Search query binding
const searchInput = ref(''); // Search input binding
const searchResults = ref([]); // Search results
const isSearching = ref(false); // Search loading state

// Computed
const isAuthenticated = computed(() => store.getters.isAuthenticated);
const userAvatar = computed(() => store.getters.userAvatar);

// Methods
const performSearch = debounce(async () => {
  if (!searchInput.value || searchInput.value.length < 2) {
    searchResults.value = [];
    return;
  }

  try {
    isSearching.value = true;
    const results = await api.searchSongs(searchInput.value);
    searchResults.value = results?.tracks?.map(track => ({
      id: track.id,
      name: track.name,
      artist: track.artists?.map(a => a.name).join(', ') || 'Unknown Artist',
      album: track.album?.name || 'Unknown Album',
      image: track.album?.images?.[0]?.url,
      preview_url: track.preview_url
    })) || [];
  } catch (error) {
    console.error('Search error:', error);
    searchResults.value = [];
  } finally {
    isSearching.value = false;
  }
}, 500);

const handleSearchInput = (val) => {
  searchInput.value = val;
  if (val && val.length >= 2) {
    performSearch();
  } else {
    searchResults.value = [];
  }
};

const handleLoginSuccess = (userData) => {
  store.dispatch('login', {
    user: userData,
    token: userData.token
  });
};

const logout = async () => {
  if (confirm('Are you sure you want to logout?')) {
    try {
      await store.dispatch('logout');
      router.push('/login');
    } catch (error) {
      console.error('Logout error:', error);
    }
  }
};

// Initialize auth state
onMounted(() => {
  store.dispatch('initializeStore');
});
</script>

<style scoped>
.app-container {
  background-image: url('https://images.unsplash.com/photo-1470225620780-dba8ba36b745?w=1920');
  background-size: cover;
  background-position: center;
  background-attachment: fixed;
  min-height: 100vh;
}

.v-application__wrap {
  background: transparent !important;
}

.main-content {
  background: transparent !important;
}

.glass-blur-bar {
  background: rgba(0, 0, 0, 0.7) !important;
  backdrop-filter: blur(10px) !important;
  -webkit-backdrop-filter: blur(10px) !important;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1) !important;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1) !important;
}

.glass-blur-bar .v-btn,
.glass-blur-bar .v-toolbar-title {
  color: white !important;
}

.logo-container {
  display: flex;
  align-items: center;
  justify-content: center;
  background: transparent;
  border-radius: 6px;
  padding: 4px;
}

.logo-img {
  height: 50px;
  width: 100px;
  object-fit: contain;
  border-radius: 8px;
}

.search-field {
  max-width: 400px;
  border-radius: 8px;
  background-color: rgba(255, 255, 255, 0.15) !important;
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  transition: all 0.3s ease;
}

.search-field input {
  color: white !important;
}

.search-field input::placeholder {
  color: rgba(255, 255, 255, 0.7) !important;
}

.search-field .v-input__prepend-inner i {
  color: rgba(255, 255, 255, 0.7) !important;
}

.search-field:hover {
  background-color: rgba(255, 255, 255, 0.25) !important;
}

.glass-blur-menu {
  background: rgba(255, 255, 255, 0.15) !important;
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.18);
  border-radius: 8px !important;
  overflow: hidden;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3) !important;
}

.glass-blur-menu .v-list-item {
  color: rgba(255, 255, 255, 0.9) !important;
  transition: all 0.2s ease;
}

.glass-blur-menu .v-list-item:hover {
  background: rgba(255, 255, 255, 0.1) !important;
  color: white !important;
}

.glass-blur-menu .v-icon {
  color: rgba(255, 255, 255, 0.7) !important;
  margin-right: 12px;
}

.glass-blur-menu .v-list-item:hover .v-icon {
  color: white !important;
}

.v-menu__content {
  margin-top: 8px !important;
}

.v-autocomplete__content {
  background: rgba(0, 0, 0, 0.7) !important;
  backdrop-filter: blur(10px) !important;
  -webkit-backdrop-filter: blur(10px) !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
  border-radius: 8px !important;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3) !important;
  margin-top: 8px !important;
}

.v-autocomplete__content .v-list-item {
  color: white !important;
}

.v-autocomplete__content .v-list-item:hover {
  background: rgba(255, 255, 255, 0.1) !important;
}

.v-list-item__title {
  color: white !important;
}

.v-list-item__subtitle {
  color: rgba(255, 255, 255, 0.7) !important;
}

.v-autocomplete__content .v-progress-circular {
  color: white !important;
}
</style>