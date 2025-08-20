<template>
  <v-container class="d-flex flex-column align-center justify-center glass-background"
    style="min-height: 100vh; padding: 2rem;">
    <v-card class="glass-card px-6 py-6" width="1200" elevation="12">
      <v-card-title class="text-h4 text-center text-contrast mb-6">
        <v-icon class="mr-2" large>mdi-shield-account</v-icon>
        Admin Home Dashboard
      </v-card-title>

      <v-divider class="mb-4"></v-divider>

      <v-tabs v-model="tab" grow color="white">
        <v-tab value="music">
          <v-icon class="mr-2">mdi-music</v-icon>
          Music Management
        </v-tab>
        <v-tab value="users">
          <v-icon class="mr-2">mdi-account-multiple</v-icon>
          User Management
        </v-tab>
      </v-tabs>

      <v-window v-model="tab">
        <v-window-item value="music">
          <v-row class="mt-4">
            <!-- Add Music Card -->
            <v-col cols="12" md="6">
              <v-card class="glass-card-inner" elevation="4">
                <v-card-title class="text-contrast">
                  <v-icon class="mr-2">mdi-music-plus</v-icon>
                  Add Music
                </v-card-title>
                <v-card-text>
                  <v-form @submit.prevent="addMusic" class="mt-4">
                    <v-text-field v-model="newMusic.title" label="Title" outlined dense dark class="text-contrast"
                      required></v-text-field>

                    <v-text-field v-model="newMusic.artist" label="Artist" outlined dense dark class="text-contrast"
                      required></v-text-field>

                    <v-text-field v-model="newMusic.album" label="Album" outlined dense dark
                      class="text-contrast"></v-text-field>

                    <v-file-input v-model="newMusic.image" label="Cover Image" outlined dense dark class="text-contrast"
                      prepend-icon="mdi-image" accept="image/*"></v-file-input>

                    <v-file-input v-model="newMusic.audio" label="Audio File" outlined dense dark class="text-contrast"
                      prepend-icon="mdi-music" accept="audio/*" required></v-file-input>

                    <v-btn type="submit" color="primary" block class="mt-2" :loading="addingMusic">
                      Add Music
                    </v-btn>
                  </v-form>
                </v-card-text>
              </v-card>
            </v-col>

            <!-- Music List Card -->
            <v-col cols="12" md="6">
              <v-card class="glass-card-inner" elevation="4">
                <v-card-title class="text-contrast">
                  <v-icon class="mr-2">mdi-playlist-music</v-icon>
                  Music List
                </v-card-title>
                <v-card-text>
                  <v-text-field v-model="musicSearch" append-icon="mdi-magnify" label="Search" single-line hide-details
                    dark class="mb-4"></v-text-field>

                  <v-data-table :headers="musicHeaders" :items="musicList" :search="musicSearch" :loading="loadingMusic"
                    dark class="glass-table">
                    <!-- eslint-disable-next-line vue/valid-v-slot -->
                    <template v-slot:item.image="{ item }">
                      <v-img v-if="item.image" :src="getImageUrl(item.image)" width="50" height="50"
                        class="rounded"></v-img>
                      <v-icon v-else>mdi-music</v-icon>
                    </template>

                    <!-- eslint-disable-next-line vue/valid-v-slot -->
                    <template v-slot:item.audio="{ item }">
                      <audio :data-id="item.music_id" style="width: 100%" controls>
                        <source :src="getAudioUrl(item.audio)" type="audio/mpeg">
                        Your browser does not support the audio element.
                      </audio>
                    </template>
                    <!-- eslint-disable-next-line vue/valid-v-slot -->
                    <template v-slot:item.actions="{ item }">
                      <v-btn icon small color="primary" @click="editMusic(item)">
                        <v-icon>mdi-pencil</v-icon>
                      </v-btn>
                      <v-btn icon small color="error" @click="confirmDeleteMusic(item)">
                        <v-icon>mdi-delete</v-icon>
                      </v-btn>
                      <v-btn icon small :color="currentlyPlaying === item.music_id ? 'primary' : 'success'"
                        @click="togglePlay(item)">
                        <v-icon>{{ currentlyPlaying === item.music_id ? 'mdi-pause' : 'mdi-play' }}</v-icon>
                      </v-btn>
                    </template>
                  </v-data-table>
                </v-card-text>
              </v-card>
            </v-col>
          </v-row>
        </v-window-item>

        <v-window-item value="users">
          <v-row class="mt-4">
            <v-col cols="12">
              <v-card class="glass-card-inner" elevation="4">
                <v-card-title class="text-contrast">
                  <v-icon class="mr-2">mdi-account-multiple</v-icon>
                  User Management
                </v-card-title>
                <v-card-text>
                  <v-data-table :headers="userHeaders" :items="users" :loading="loadingUsers" item-key="userId" dark
                    class="glass-table">
                    <!-- eslint-disable-next-line vue/valid-v-slot -->
                    <template v-slot:item.actions="{ item }">
                      <v-btn icon small color="error" @click="confirmDelete(item)">
                        <v-icon>mdi-delete</v-icon>
                      </v-btn>
                    </template>
                  </v-data-table>
                </v-card-text>
              </v-card>
            </v-col>
          </v-row>
        </v-window-item>
      </v-window>
    </v-card>

    <!-- Edit Music Dialog -->
    <v-dialog v-model="editDialog" max-width="600" persistent>
      <v-card class="glass-card">
        <v-card-title class="text-contrast">
          Edit Music
        </v-card-title>
        <v-card-text>
          <v-form @submit.prevent="updateMusic">
            <v-text-field v-model="editingMusic.title" label="Title" outlined dense dark class="text-contrast"
              required></v-text-field>

            <v-text-field v-model="editingMusic.artist" label="Artist" outlined dense dark class="text-contrast"
              required></v-text-field>

            <v-text-field v-model="editingMusic.album" label="Album" outlined dense dark
              class="text-contrast"></v-text-field>

            <v-file-input v-model="editingMusic.newImage" label="New Cover Image (optional)" outlined dense dark
              class="text-contrast" prepend-icon="mdi-image" accept="image/*"></v-file-input>

            <v-file-input v-model="editingMusic.newAudio" label="New Audio File (optional)" outlined dense dark
              class="text-contrast" prepend-icon="mdi-music" accept="audio/*"></v-file-input>

            <div class="d-flex justify-end mt-4">
              <v-btn color="error" class="mr-2" @click="editDialog = false">Cancel</v-btn>
              <v-btn type="submit" color="primary" :loading="updatingMusic">
                Update Music
              </v-btn>
            </div>
          </v-form>
        </v-card-text>
      </v-card>
    </v-dialog>

    <!-- Confirmation Dialog -->
    <v-dialog v-model="confirmDialog" max-width="400" persistent>
      <v-card class="glass-card">
        <v-card-title class="text-contrast">
          Confirm Delete
        </v-card-title>
        <v-card-text class="text-contrast">
          {{ confirmMessage }}
        </v-card-text>
        <v-card-actions>
          <v-spacer></v-spacer>
          <v-btn color="error" @click="confirmDialog = false">Cancel</v-btn>
          <v-btn color="primary" @click="executeDelete">Confirm</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>
  </v-container>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import api from '@/utils/api';

const tab = ref('music');
const musicSearch = ref('');
const editDialog = ref(false);
const confirmDialog = ref(false);
const addingMusic = ref(false);
const updatingMusic = ref(false);
const loadingMusic = ref(false);
const loadingUsers = ref(false);
const currentlyPlaying = ref(null);
const deleteType = ref('');
const itemToDelete = ref(null);
const confirmMessage = ref('');

const newMusic = ref({
  title: '',
  artist: '',
  album: '',
  image: null,
  audio: null
});

const editingMusic = ref({
  id: null,
  title: '',
  artist: '',
  album: '',
  image: null,
  audio: null,
  newImage: null,
  newAudio: null
});

const musicList = ref([]);
const users = ref([]);

// Update musicHeaders to match your backend
const musicHeaders = ref([
  { text: 'Cover', value: 'image', sortable: false },
  { text: 'Title', value: 'title' },
  { text: 'Artist', value: 'artist' },
  { text: 'Album', value: 'album' },
  { text: 'Audio Preview', value: 'audioData', sortable: false }, // Changed from 'audio' to 'audioData'
  { text: 'Actions', value: 'actions', sortable: false }
]);

// Update your userHeaders to match backend response
const userHeaders = ref([
  { text: 'ID', value: 'userId' },
  { text: 'Name', value: 'name' },
  { text: 'Email', value: 'email' },
  { text: 'Role', value: 'role' },
  { text: 'Actions', value: 'actions', sortable: false }
]);

onMounted(() => {
  fetchMusic();
  fetchUsers();
});

function getImageUrl(image) {
  if (!image) return '';
  if (typeof image === 'string' && image.startsWith('data:')) return image;
  return `data:image/jpeg;base64,${image}`;
}

function getAudioUrl(audio) {
  if (!audio) return '';
  if (typeof audio === 'string' && audio.startsWith('data:')) return audio;
  return `data:audio/mp3;base64,${audio}`;
}

async function fetchMusic() {
  loadingMusic.value = true;
  try {
    const data = await api.getAllMusic();
    musicList.value = data.map(music => ({
      music_id: music.id, // Changed to match your backend
      title: music.title,
      artist: music.artist,
      album: music.album,
      image: music.image,
      audioData: music.audioData // Changed from 'audio' to 'audioData'
    }));
  } catch (error) {
    console.error('Fetch music error:', error);
  } finally {
    loadingMusic.value = false;
  }
}

// Update fetchUsers function
// Update your fetchUsers function to log the API response
// Update fetchUsers function
async function fetchUsers() {
  loadingUsers.value = true;
  try {
    const response = await api.getAllUsers();
    console.log('Users API response:', response);

    // If API returns { data: [...] }
    const data = Array.isArray(response) ? response : response.data;

    if (Array.isArray(data)) {
      users.value = data.map(u => ({
        userId: u.userId,
        name: u.name || 'No name',
        email: u.email || 'No email',
        role: u.role || 'user'
      }));
    } else {
      console.error('Unexpected response format:', response);
      users.value = [];
    }
  } catch (error) {
    console.error('Failed to fetch users:', error);
    alert('Failed to load users. Check console for details.');
    users.value = [];
  } finally {
    loadingUsers.value = false;
  }
}

// Update addMusic function
async function addMusic() {
  if (!newMusic.value.title || !newMusic.value.artist || !newMusic.value.audio) {
    alert('Please fill all required fields (Title, Artist, and Audio File)');
    return;
  }

  addingMusic.value = true;
  try {
    const formData = new FormData();
    formData.append('title', newMusic.value.title);
    formData.append('artist', newMusic.value.artist);
    formData.append('album', newMusic.value.album || '');
    if (newMusic.value.image) formData.append('image', newMusic.value.image);
    if (newMusic.value.audio) formData.append('audio', newMusic.value.audio);

    const res = await api.saveMusic(formData);
    if (res) {
      await fetchMusic(); // Refresh the list instead of unshift
    }
  } catch (error) {
    console.error('Add music error:', error);
    alert('Failed to add music: ' + error.message);
  } finally {
    addingMusic.value = false;
  }
}

function editMusic(item) {
  editingMusic.value = {
    id: item.music_id,
    title: item.title,
    artist: item.artist,
    album: item.album,
    image: item.image,
    audio: item.audio,
    newImage: null,
    newAudio: null
  };
  editDialog.value = true;
}

function confirmDeleteMusic(item) {
  deleteType.value = 'music';
  itemToDelete.value = item.music_id;
  confirmMessage.value = `Are you sure you want to delete "${item.title}" by ${item.artist}?`;
  confirmDialog.value = true;
}

// Replace the confirmDelete function with this:
function confirmDelete(item) {
  deleteType.value = 'user';
  itemToDelete.value = item.userId;
  confirmMessage.value = `Are you sure you want to delete user "${item.name}"?`;
  confirmDialog.value = true;
}

// Add this deleteUser function to your script:
// Update executeDelete to handle both music and user deletion:
async function executeDelete() {
  try {
    if (deleteType.value === 'music' && itemToDelete.value) {
      await api.deleteMusic(itemToDelete.value);
      musicList.value = musicList.value.filter(m => m.music_id !== itemToDelete.value);
      // Stop playback if deleting currently playing track
      if (currentlyPlaying.value === itemToDelete.value) {
        document.querySelectorAll('audio').forEach(audio => audio.pause());
        currentlyPlaying.value = null;
      }
      alert('Music deleted successfully');
    }
    else if (deleteType.value === 'user' && itemToDelete.value) {
      await api.deleteUser(itemToDelete.value);
      users.value = users.value.filter(u => u.userId !== itemToDelete.value);
      alert('User deleted successfully');
    }
  } catch (error) {
    console.error('Delete error:', error);
    alert('Error deleting: ' + error.message);
  } finally {
    confirmDialog.value = false;
  }
}

// In your script setup section:

// Update the music update function
async function updateMusic() {
  if (!editingMusic.value.id) return;

  updatingMusic.value = true;
  try {
    const formData = new FormData();
    formData.append('title', editingMusic.value.title);
    formData.append('artist', editingMusic.value.artist);
    formData.append('album', editingMusic.value.album || '');

    if (editingMusic.value.newImage) {
      formData.append('image', editingMusic.value.newImage);
    }
    if (editingMusic.value.newAudio) {
      formData.append('audio', editingMusic.value.newAudio);
    }

    await api.updateMusic(editingMusic.value.id, formData);
    await fetchMusic(); // Refresh the list
    editDialog.value = false;
  } catch (error) {
    console.error('Update music error:', error);
    alert('Failed to update music: ' + error.message);
  } finally {
    updatingMusic.value = false;
  }
}

function togglePlay(item) {
  const id = item.music_id;
  const audioElements = document.querySelectorAll(`audio[data-id="${id}"]`);

  if (!audioElements.length) return;

  const audioElement = audioElements[0];

  // Pause all other audio elements
  document.querySelectorAll('audio').forEach(audio => {
    if (audio !== audioElement && !audio.paused) {
      audio.pause();
    }
  });

  if (currentlyPlaying.value === id) {
    audioElement.pause();
    currentlyPlaying.value = null;
  } else {
    audioElement.currentTime = 0;
    audioElement.play()
      .then(() => {
        currentlyPlaying.value = id;
        audioElement.onended = () => {
          currentlyPlaying.value = null;
        };
      })
      .catch(error => {
        console.error('Playback failed:', error);
        alert('Failed to play audio: ' + error.message);
      });
  }
}
</script>


<style scoped>
.glass-background {
  background-image: url('https://source.unsplash.com/random/?music,blur');
  background-size: cover;
  background-position: center;
  background-attachment: fixed;
}

.glass-card {
  backdrop-filter: blur(15px);
  background-color: rgba(255, 255, 255, 0.1);
  border-radius: 20px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.25);
  border: 1px solid rgba(255, 255, 255, 0.18);
}

.glass-card-inner {
  background-color: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(8px);
  border-radius: 16px;
  padding: 16px;
  transition: 0.3s ease;
}

.glass-card-inner:hover {
  transform: translateY(-4px);
  background-color: rgba(255, 255, 255, 0.25);
}

.text-contrast {
  color: white;
  text-shadow: 1px 1px 2px #000;
}

.glass-table {
  background-color: rgba(255, 255, 255, 0.1) !important;
  border-radius: 8px;
  overflow: hidden;
}

.glass-table>>>th {
  background-color: rgba(255, 255, 255, 0.2) !important;
  color: white !important;
}

.glass-table>>>td {
  background-color: rgba(255, 255, 255, 0.1) !important;
  color: white !important;
}

.glass-table>>>.v-data-footer {
  background-color: rgba(255, 255, 255, 0.2) !important;
  color: white !important;
}

audio {
  max-width: 200px;
  height: 40px;
}

audio {
  max-width: 200px;
  height: 40px;
  background-color: rgba(255, 255, 255, 0.1);
  border-radius: 20px;
  padding: 4px;
}

audio::-webkit-media-controls-panel {
  background-color: rgba(255, 255, 255, 0.1);
}

audio::-webkit-media-controls-play-button,
audio::-webkit-media-controls-mute-button {
  filter: invert(1);
}
</style>