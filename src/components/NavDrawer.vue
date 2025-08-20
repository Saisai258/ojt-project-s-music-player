<template>
  <v-navigation-drawer
    v-model="drawer"
    app
    width="280"
    class="glass-nav-drawer"
    :temporary="$vuetify.display.mobile"
  >
    <!-- MENU SECTION -->
    <v-list dense nav class="glass-list">
      <v-subheader class="text-contrast small-uppercase">MENU</v-subheader>

      <!-- Always show these items -->
      <v-list-item
        to="/explore"
        exact
        link
        active-class="active-nav-item"
        class="glass-list-item"
      >
        <v-list-item-icon>
          <v-icon class="text-contrast">mdi-magnify</v-icon>
        </v-list-item-icon>
        <v-list-item-title class="text-contrast">Explore</v-list-item-title>
      </v-list-item>

      <!-- Only show when authenticated -->
      <template v-if="isAuthenticated">
        <v-list-item
          to="/"
          exact
          link
          active-class="active-nav-item"
          class="glass-list-item"
        >
          <v-list-item-icon>
            <v-icon class="text-contrast">mdi-home</v-icon>
          </v-list-item-icon>
          <v-list-item-title class="text-contrast">Home</v-list-item-title>
        </v-list-item>

        <!-- YOUR LIBRARY SECTION -->
        <v-subheader class="text-contrast small-uppercase">YOUR LIBRARY</v-subheader>

        <v-list-item
          to="/liked"
          exact
          link
          class="glass-list-item"
          active-class="active-nav-item"
        >
          <v-list-item-icon>
            <v-icon class="text-contrast">mdi-heart</v-icon>
          </v-list-item-icon>
          <v-list-item-title class="text-contrast">Liked Songs</v-list-item-title>
        </v-list-item>

        <v-list-item
          to="/favorites"
          exact
          link
          class="glass-list-item"
          active-class="active-nav-item"
        >
          <v-list-item-icon>
            <v-icon class="text-contrast">mdi-star</v-icon>
          </v-list-item-icon>
          <v-list-item-title class="text-contrast">Favorites</v-list-item-title>
        </v-list-item>

        <v-list-item
          to="/playlist"
          exact
          link
          class="glass-list-item"
          active-class="active-nav-item"
        >
          <v-list-item-icon>
            <v-icon class="text-contrast">mdi-folder-music</v-icon>
          </v-list-item-icon>
          <v-list-item-title class="text-contrast">Playlist</v-list-item-title>
        </v-list-item>
      </template>
    </v-list>
  </v-navigation-drawer>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useStore } from 'vuex'

const store = useStore()
const drawer = ref(true)

const isAuthenticated = computed(() => store.getters.isAuthenticated)
</script>

<style scoped>
.glass-nav-drawer {
  background: rgba(51, 50, 50, 0.6);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-right: 1px solid rgba(255, 255, 255, 0.08);
  color: white;
}

.text-contrast {
  color: rgba(255, 255, 255, 0.87);
}

.glass-list-item {
  border-radius: 10px;
  transition: all 0.3s ease;
  margin: 4px 8px;
}

.glass-list-item:hover {
  background: rgba(255, 255, 255, 0.08);
  transform: translateX(6px);
}

.active-nav-item {
  background: rgba(255, 255, 255, 0.12) !important;
  color: white !important;
}

.small-uppercase {
  font-size: 11px;
  letter-spacing: 1px;
  font-weight: 600;
  text-transform: uppercase;
  color: rgba(255, 255, 255, 0.6);
  margin-top: 16px;
  margin-bottom: 8px;
}

.v-list-item-title {
  font-size: 14px;
}
</style>