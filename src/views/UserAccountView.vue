<template>
  <v-container class="glass-panel" fluid>
    <v-row justify="center">
      <v-col cols="12" md="8">
        <v-card class="pa-4">
          <!-- Display View -->
          <template v-if="!showEditForm">
            <v-row>
              <v-col cols="12" class="text-center">
                <v-avatar size="120" class="mb-4">
                  <v-img
                    :src="user.photoUrl || 'https://cdn.vuetifyjs.com/images/john.jpg'"
                    alt="Profile Photo"
                  ></v-img>
                </v-avatar>
                <h1 class="text-h4">{{ user.name || user.username }}</h1>
                <p class="text-subtitle-1">{{ user.email }}</p>
                <v-btn color="primary" @click="editAccount" class="mt-4">
                  <v-icon left>mdi-account-edit</v-icon>
                  Edit Account
                </v-btn>
              </v-col>
            </v-row>

            <v-divider class="my-4"></v-divider>

            <v-row>
              <v-col cols="12" md="6">
                <h2 class="text-h5 mb-4">Your Playlists</h2>
                <v-list v-if="playlists.length" class="glass-list">
                  <v-list-item
                    v-for="playlist in playlists"
                    :key="playlist.id"
                    @click="viewPlaylist(playlist.id)"
                  >
                    <template v-slot:prepend>
                      <v-icon>mdi-playlist-music</v-icon>
                    </template>
                    <v-list-item-title>{{ playlist.name }}</v-list-item-title>
                  </v-list-item>
                </v-list>
                <v-alert v-else type="info" outlined>
                  You don't have any playlists yet.
                </v-alert>
              </v-col>

              <v-col cols="12" md="6">
                <h2 class="text-h5 mb-4">Liked Songs</h2>
                <v-list v-if="likedSongs.length" class="glass-list">
                  <v-list-item
                    v-for="song in likedSongs"
                    :key="song.id"
                    @click="playSong(song.id)"
                  >
                    <template v-slot:prepend>
                      <v-icon>mdi-heart</v-icon>
                    </template>
                    <v-list-item-title>{{ song.title }} - {{ song.artist }}</v-list-item-title>
                  </v-list-item>
                </v-list>
                <v-alert v-else type="info" outlined>
                  You haven't liked any songs yet.
                </v-alert>
              </v-col>
            </v-row>
          </template>

          <!-- Edit Form -->
          <template v-else>
            <v-row>
              <v-col cols="12" class="text-center">
                <h2 class="text-h4 mb-6">Edit Account</h2>
              </v-col>

              <v-col cols="12" md="8" offset-md="2">
                <v-row justify="center">
                  <v-col cols="12" class="text-center">
                    <v-avatar size="150" class="mb-4">
                      <v-img
                        :src="previewImage || user.photoUrl || 'https://cdn.vuetifyjs.com/images/john.jpg'"
                        alt="Profile Photo"
                      ></v-img>
                    </v-avatar>
                    <v-file-input
                      v-model="editForm.photoFile"
                      accept="image/*"
                      label="Change Profile Photo"
                      prepend-icon="mdi-camera"
                      @update:modelValue="handleFileChange"
                      outlined
                      dense
                      class="mt-2"
                    ></v-file-input>
                  </v-col>
                </v-row>

                <v-text-field
                  v-model="editForm.name"
                  label="Name"
                  outlined
                  dense
                  color="primary"
                  prepend-inner-icon="mdi-account"
                  class="mb-4"
                ></v-text-field>

                <v-text-field
                  v-model="editForm.email"
                  label="Email"
                  outlined
                  dense
                  color="primary"
                  prepend-inner-icon="mdi-email"
                  class="mb-4"
                ></v-text-field>

                <v-row class="mt-6" justify="center">
                  <v-btn color="primary" class="mr-4" @click="saveChanges" :loading="loading">
                    <v-icon left>mdi-content-save</v-icon>
                    Save Changes
                  </v-btn>
                  <v-btn color="secondary" @click="cancelEdit">
                    <v-icon left>mdi-close</v-icon>
                    Cancel
                  </v-btn>
                </v-row>
              </v-col>
            </v-row>
          </template>
        </v-card>
      </v-col>
    </v-row>
  </v-container>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue';
import { useStore } from 'vuex';
import { useRouter } from 'vue-router';
import api from '@/utils/api';

const store = useStore();
const router = useRouter();

const user = ref({});
const playlists = ref([]);
const likedSongs = ref([]);
const favorites = ref([]);

const showEditForm = ref(false);
const loading = ref(false);
const previewImage = ref(null);
const editForm = ref({
  name: '',
  email: '',
  photoFile: null
});

const handleFileChange = (file) => {
  if (file) {
    const reader = new FileReader();
    reader.onload = (e) => {
      previewImage.value = e.target.result;
    };
    reader.readAsDataURL(file);
  } else {
    previewImage.value = null;
  }
};

// Watch for file changes
watch(() => editForm.value.photoFile, (newFile) => {
  if (newFile) {
    handleFileChange(newFile);
  }
});

onMounted(() => {
  loadUserData();
});

const loadUserData = async () => {
  try {
    const currentUser = store.state.user;
    
    if (!currentUser || !currentUser.id) {
      console.error('No user logged in');
      router.push('/login');
      return;
    }

    const userData = await api.getUserById(currentUser.id);
    user.value = userData;
    
    const playlistsResponse = await api.getAllPlaylistFolders();
    playlists.value = playlistsResponse.filter(folder => folder.user_id === currentUser.id);
    
    const likedResponse = await api.getAllLiked();
    likedSongs.value = likedResponse.filter(like => like.user_id === currentUser.id)
      .map(like => ({
        id: like.music_id,
        title: like.music_title || 'Unknown',
        artist: like.artist || 'Unknown'
      }));
    
    const favoritesResponse = await api.getAllFavorites();
    favorites.value = favoritesResponse.filter(fav => fav.user_id === currentUser.id)
      .map(fav => ({
        id: fav.music_id,
        title: fav.music_title || 'Unknown',
        artist: fav.artist || 'Unknown'
      }));

  } catch (error) {
    console.error('Error loading user data:', error);
  }
};

const editAccount = () => {
  editForm.value = {
    name: user.value.name,
    email: user.value.email,
    photoFile: null
  };
  previewImage.value = null;
  showEditForm.value = true;
};

const saveChanges = async () => {
  loading.value = true;
  
  try {
    const formData = new FormData();
    formData.append('name', editForm.value.name);
    formData.append('email', editForm.value.email);
    
    if (editForm.value.photoFile) {
      formData.append('photo', editForm.value.photoFile);
    }

    const updatedUser = await api.updateUser(user.value.id, formData);
    
    user.value = {
      ...user.value,
      name: updatedUser.name,
      email: updatedUser.email,
      photoUrl: updatedUser.photoUrl || user.value.photoUrl
    };
    
    store.commit('SET_AUTH', {
      user: user.value,
      token: store.state.token
    });
    
    showEditForm.value = false;
  } catch (error) {
    console.error('Error updating user:', error);
    alert(error.response?.data?.message || 'Failed to update profile. Please try again.');
  } finally {
    loading.value = false;
  }
};

const cancelEdit = () => {
  showEditForm.value = false;
};

const viewPlaylist = (playlistId) => {
  router.push(`/playlist/${playlistId}`); 
};

const playSong = (songId) => {
  router.push(`/play/${songId}`);
};
</script>

<style scoped>
/* Previous styles remain the same */
.glass-panel {
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
  border-radius: 12px;
  min-height: 80vh;
  padding: 2rem;
}

.glass-list {
  background: rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  backdrop-filter: blur(5px);
}

.v-card {
  background: rgba(255, 255, 255, 0.2) !important;
  backdrop-filter: blur(10px);
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2) !important;
}

.v-list-item {
  transition: all 0.3s ease;
  border-radius: 6px;
  margin-bottom: 4px;
}

.v-list-item:hover {
  background: rgba(255, 255, 255, 0.2) !important;
  transform: translateX(4px);
}

.text-h1,
.text-h2,
.text-h4,
.text-h5 {
  color: white;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
}

.text-subtitle-1 {
  color: rgba(255, 255, 255, 0.8);
}

.v-btn {
  backdrop-filter: blur(5px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  transition: all 0.3s ease;
}

.v-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2) !important;
}

.v-avatar {
  border: 3px solid rgba(255, 255, 255, 0.3);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}

.glass-panel {
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
  border-radius: 12px;
  min-height: 80vh;
  padding: 2rem;
}

.glass-list {
  background: rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  backdrop-filter: blur(5px);
}

.v-card {
  background: rgba(255, 255, 255, 0.2) !important;
  backdrop-filter: blur(10px);
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2) !important;
}

.v-list-item {
  transition: all 0.3s ease;
  border-radius: 6px;
  margin-bottom: 4px;
}

.v-list-item:hover {
  background: rgba(255, 255, 255, 0.2) !important;
  transform: translateX(4px);
}

.text-h1,
.text-h2,
.text-h4,
.text-h5 {
  color: white;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
}

.text-subtitle-1 {
  color: rgba(255, 255, 255, 0.8);
}

.v-btn {
  backdrop-filter: blur(5px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  transition: all 0.3s ease;
}

.v-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2) !important;
}

.v-avatar {
  border: 3px solid rgba(255, 255, 255, 0.3);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}
</style>