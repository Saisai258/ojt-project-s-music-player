<template>
  <v-sheet class="glass-panel pa-6 mb-8">
    <!-- Header Section -->
    <div class="d-flex justify-space-between align-center mb-6">
      <h2 class="text-h5">⭐ Favorite Songs</h2>
      <v-btn variant="text" color="primary" @click="fetchFavorites" :loading="loading">
        <v-icon left>mdi-refresh</v-icon>
        Refresh
      </v-btn>
    </div>

    <!-- Songs Grid -->
    <v-row v-if="favoriteSongs.length > 0">
      <v-col 
        v-for="song in favoriteSongs" 
        :key="song.music_id" 
        cols="12" sm="6" md="4" lg="3"
      >
        <v-card class="glass-card" @click="playTrack(song)">
          <div class="d-flex">
            <v-avatar size="80" class="ma-3">
              <v-img :src="getImageUrl(song.image)" cover />
            </v-avatar>
            
            <div class="song-info pa-3">
              <div class="text-subtitle-1">{{ song.title }}</div>
              <div class="text-caption">{{ song.artist }}</div>
              
              <div class="song-actions mt-2">
                <v-btn 
                  icon size="small" variant="text" 
                  :color="song.isLiked ? 'pink' : 'grey'" 
                  @click.stop="toggleLike(song)"
                >
                  <v-icon>{{ song.isLiked ? 'mdi-heart' : 'mdi-heart-outline' }}</v-icon>
                </v-btn>
                <v-btn 
                  icon size="small" variant="text" 
                  :color="song.isFavorite ? 'amber' : 'grey'" 
                  @click.stop="toggleFavorite(song)"
                >
                  <v-icon>{{ song.isFavorite ? 'mdi-star' : 'mdi-star-outline' }}</v-icon>
                </v-btn>
              </div>
            </div>
          </div>
        </v-card>
      </v-col>
    </v-row>

    <!-- Empty State -->
    <v-row v-else>
      <v-col cols="12" class="text-center py-16">
        <v-icon size="64" color="grey">mdi-star-outline</v-icon>
        <h3 class="text-h5 mt-4">No favorite songs yet</h3>
        <p class="text-body-1 mt-2">Mark some songs as favorites to see them here</p>
      </v-col>
    </v-row>

    <!-- Audio Player -->
    <audio-player 
      v-if="currentTrack"
      :current-track="currentTrack"
      :is-playing="isPlaying"
      :current-time="currentTime"
      :duration="duration"
      :volume="volume"
      :is-shuffle-on="isShuffleOn"
      :is-repeat-on="isRepeatOn"
      @toggle-play="togglePlay"
      @next-track="nextTrack"
      @prev-track="prevTrack"
      @seek-audio="seekAudio"
      @update-volume="setVolume"
      @toggle-shuffle="toggleShuffle"
      @toggle-repeat="toggleRepeat"
    />
  </v-sheet>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import api from '@/utils/api';
import AudioPlayer from '@/components/AudioPlayer.vue';

// Reactive state
const favoriteSongs = ref([]);
const loading = ref(false);
const currentTrack = ref(null);
const isPlaying = ref(false);
const currentTime = ref(0);
const duration = ref(0);
const volume = ref(0.7);
const isShuffleOn = ref(false);
const isRepeatOn = ref(false);
const playQueue = ref([]);
const originalQueueOrder = ref([]);
const currentUser = ref(null);

// Helper functions
const getImageUrl = (image) => {
  if (!image) return "https://images.unsplash.com/photo-1507874457470-272b3c8d8ee2?w=200";
  if (typeof image === 'string' && (image.startsWith('data:') || image.startsWith('http'))) return image;
  return `data:image/jpeg;base64,${image}`;
};

const getAudioUrl = (track) => {
  if (!track?.audio) return '';
  if (typeof track.audio === 'string' && (track.audio.startsWith('data:') || track.audio.startsWith('http'))) return track.audio;
  return `data:audio/mp3;base64,${track.audio}`;
};

// Fetch favorite songs from API
const fetchFavorites = async () => {
  try {
    loading.value = true;
    const favoritesResponse = await api.getAllFavorites();
    const allMusic = await api.getAllMusic();
    
    // Map favorite songs with their full details
    favoriteSongs.value = favoritesResponse.map(fav => {
      const musicDetails = allMusic.find(music => music.music_id === fav.music_id) || {};
      return {
        ...musicDetails,
        isFavorite: true,
        favorite_id: fav.favorite_id,
        isLiked: fav.is_liked || false,
        like_id: fav.like_id || null
      };
    });

    playQueue.value = [...favoriteSongs.value];
    originalQueueOrder.value = [...favoriteSongs.value];
  } catch (error) {
    console.error('Error fetching favorite songs:', error);
  } finally {
    loading.value = false;
  }
};

// Toggle favorite status
const toggleFavorite = async (song) => {
  try {
    if (song.isFavorite) {
      await api.removeFavorite(song.favorite_id);
      // Remove from local state
      favoriteSongs.value = favoriteSongs.value.filter(s => s.music_id !== song.music_id);
      playQueue.value = playQueue.value.filter(s => s.music_id !== song.music_id);
      originalQueueOrder.value = originalQueueOrder.value.filter(s => s.music_id !== song.music_id);
      
      // If current track is unfavorited, stop playback
      if (currentTrack.value?.music_id === song.music_id) {
        currentTrack.value = null;
        isPlaying.value = false;
      }
    } else {
      const response = await api.addFavorite(currentUser.value.user_id, song.music_id);
      song.isFavorite = true;
      song.favorite_id = response.favorite_id;
      favoriteSongs.value.push(song);
      playQueue.value.push(song);
      originalQueueOrder.value.push(song);
    }
  } catch (error) {
    console.error('Error toggling favorite:', error);
  }
};

// Toggle like status
const toggleLike = async (song) => {
  try {
    if (song.isLiked) {
      await api.removeLiked(song.like_id);
      song.isLiked = false;
      song.like_id = null;
    } else {
      const response = await api.addLiked(currentUser.value.user_id, song.music_id);
      song.isLiked = true;
      song.like_id = response.like_id;
    }
  } catch (error) {
    console.error('Error toggling like:', error);
  }
};

// Player controls
const playTrack = (track) => {
  currentTrack.value = {
    ...track,
    audioUrl: getAudioUrl(track)
  };
  isPlaying.value = true;
};

const togglePlay = () => {
  isPlaying.value = !isPlaying.value;
};

const nextTrack = () => {
  if (playQueue.value.length === 0) return;
  
  const currentIndex = playQueue.value.findIndex(t => t.music_id === currentTrack.value?.music_id);
  const nextIndex = (currentIndex + 1) % playQueue.value.length;
  playTrack(playQueue.value[nextIndex]);
};

const prevTrack = () => {
  if (playQueue.value.length === 0) return;
  
  const currentIndex = playQueue.value.findIndex(t => t.music_id === currentTrack.value?.music_id);
  const prevIndex = currentIndex <= 0 ? playQueue.value.length - 1 : currentIndex - 1;
  playTrack(playQueue.value[prevIndex]);
};

const seekAudio = (time) => {
  currentTime.value = time;
};

const setVolume = (vol) => {
  volume.value = vol;
};

const toggleShuffle = () => {
  isShuffleOn.value = !isShuffleOn.value;
  if (isShuffleOn.value) {
    // Save original order
    originalQueueOrder.value = [...playQueue.value];
    // Shuffle the queue (keep current track first if playing)
    const currentIndex = playQueue.value.findIndex(t => t.music_id === currentTrack.value?.music_id);
    let tracksToShuffle = [...playQueue.value];
    if (currentIndex !== -1) {
      const [current] = tracksToShuffle.splice(currentIndex, 1);
      tracksToShuffle = tracksToShuffle.sort(() => Math.random() - 0.5);
      tracksToShuffle.unshift(current);
    } else {
      tracksToShuffle = tracksToShuffle.sort(() => Math.random() - 0.5);
    }
    playQueue.value = tracksToShuffle;
  } else {
    // Restore original order
    playQueue.value = [...originalQueueOrder.value];
  }
};

const toggleRepeat = () => {
  isRepeatOn.value = !isRepeatOn.value;
};

// Initialize component
onMounted(async () => {
  const userId = localStorage.getItem('userId');
  if (userId) {
    currentUser.value = await api.getUserById(userId);
    fetchFavorites();
  }
});
</script>

<style scoped>
/* Glassmorphism styling */
.glass-panel {
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.18);
  box-shadow: 0 8px 32px rgba(31, 38, 135, 0.15);
}

.glass-card {
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(5px);
  -webkit-backdrop-filter: blur(5px);
  border-radius: 8px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  transition: all 0.3s ease;
  cursor: pointer;
}

.glass-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.2);
}

.song-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.song-actions {
  display: flex;
  gap: 8px;
}

.text-subtitle-1 {
  font-weight: 500;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.text-caption {
  opacity: 0.7;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* Responsive adjustments */
@media (max-width: 600px) {
  .glass-card {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .v-avatar {
    width: 100% !important;
    height: auto !important;
    aspect-ratio: 1/1;
  }
}
</style>