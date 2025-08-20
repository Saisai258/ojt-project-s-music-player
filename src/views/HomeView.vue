<template>
  <v-app class="glass-app">
    <v-main class="glass-main">
      <v-container>
        <!-- Hero Section with Featured Track -->
        <v-sheet class="glass-panel hero mb-8">
          <div class="d-flex flex-column flex-md-row align-center pa-8">
            <div class="text-group mr-md-8 mb-4 mb-md-0">
              <h1 class="text-h3 font-weight-bold mb-4">{{ featuredTrack?.title || 'Discover New Music' }}</h1>
              <p class="text-h6 mb-6">{{ featuredTrack?.artist || 'Explore the latest releases and playlists' }}</p>
              <v-btn color="primary" size="x-large" prepend-icon="mdi-play" @click="playFeaturedTrack">Play Now</v-btn>
            </div>
            <v-img 
              :src="getImageUrl(featuredTrack?.image)" 
              class="banner-img" 
              max-width="300" 
              cover
              @error="handleImageError"
            ></v-img>
          </div>
        </v-sheet>

        <!-- Recently Added Section -->
        <v-sheet class="glass-panel pa-6 mb-8">
          <div class="d-flex justify-space-between align-center mb-6">
            <h2 class="text-h5">Recently Added</h2>
            <v-btn variant="text" color="primary" @click="fetchRecentTracks" :loading="loading.recentTracks">
              <v-icon left>mdi-refresh</v-icon>
              Refresh
            </v-btn>
          </div>

          <v-table class="glass-table">
            <thead>
              <tr>
                <th class="text-left">#</th>
                <th class="text-left">Title</th>
                <th class="text-left">Artist</th>
                <th class="text-left">Album</th>
                <th class="text-left">Actions</th>
              </tr>
            </thead>
            <tbody>
              <tr 
                v-for="(track, index) in recentTracks" 
                :key="track.music_id" 
                @click="playTrack(track)"
                class="track-row"
              >
                <td>{{ index + 1 }}</td>
                <td>
                  <div class="d-flex align-center">
                    <v-avatar size="40" class="mr-3">
                      <v-img :src="getImageUrl(track.image)" cover></v-img>
                    </v-avatar>
                    {{ track.title }}
                  </div>
                </td>
                <td>{{ track.artist }}</td>
                <td>{{ track.album || 'Single' }}</td>
                <td>
                  <div class="track-actions">
                    <v-btn 
                      icon 
                      variant="text" 
                      :color="track.isLiked ? 'pink' : ''"
                      @click.stop="toggleLike(track)"
                    >
                      <v-icon>mdi-heart</v-icon>
                    </v-btn>
                    <v-btn 
                      icon 
                      variant="text" 
                      :color="track.isFavorite ? 'amber' : ''"
                      @click.stop="toggleFavorite(track)"
                    >
                      <v-icon>mdi-star</v-icon>
                    </v-btn>
                  </div>
                </td>
              </tr>
            </tbody>
          </v-table>
        </v-sheet>

        <!-- New Releases Section -->
        <v-sheet class="glass-panel pa-6 mb-8">
          <div class="d-flex justify-space-between align-center mb-6">
            <h2 class="text-h5">New Releases</h2>
            <v-btn variant="text" color="primary" @click="fetchNewReleases" :loading="loading.newReleases">
              <v-icon left>mdi-refresh</v-icon>
              Refresh
            </v-btn>
          </div>

          <v-slide-group show-arrows>
            <v-slide-group-item v-for="album in newReleases" :key="album.id">
              <v-card class="ma-2 glass-card" width="200" @click="playAlbum(album)">
                <v-img :src="getImageUrl(album.image)" height="200" cover>
                  <v-overlay v-model="album.hover" contained scrim="#00000060">
                    <v-btn icon="mdi-play" size="x-large" color="primary"></v-btn>
                  </v-overlay>
                </v-img>
                <v-card-title class="text-subtitle-1">{{ album.title }}</v-card-title>
                <v-card-subtitle>{{ album.artist }}</v-card-subtitle>
                <v-card-subtitle class="text-caption">{{ formatDate(album.release_date) }}</v-card-subtitle>
              </v-card>
            </v-slide-group-item>
          </v-slide-group>
        </v-sheet>

        <!-- Favorite Albums Section -->
        <v-sheet class="glass-panel pa-6 mb-8" v-if="favoriteAlbums.length > 0">
          <div class="d-flex justify-space-between align-center mb-6">
            <h2 class="text-h5">Your Favorite Albums</h2>
            <v-btn variant="text" color="primary" @click="fetchFavorites" :loading="loading.favorites">
              <v-icon left>mdi-refresh</v-icon>
              Refresh
            </v-btn>
          </div>

          <v-row>
            <v-col v-for="album in favoriteAlbums" :key="album.album" cols="6" sm="4" md="3">
              <v-card class="glass-card" @click="playAlbum(album)">
                <v-img :src="getImageUrl(album.image)" height="200" cover>
                  <v-overlay v-model="album.hover" contained scrim="#00000060">
                    <v-btn icon="mdi-play" size="x-large" color="primary"></v-btn>
                  </v-overlay>
                </v-img>
                <v-card-title class="text-subtitle-1">{{ album.album }}</v-card-title>
                <v-card-subtitle>{{ album.artist }}</v-card-subtitle>
              </v-card>
            </v-col>
          </v-row>
        </v-sheet>

        <!-- Audio Player -->
        <v-sheet class="glass-panel audio-player" v-if="currentTrack">
          <div class="d-flex align-center pa-4">
            <v-avatar size="60" class="mr-4">
              <v-img :src="getImageUrl(currentTrack.image)" cover></v-img>
            </v-avatar>
            
            <div class="track-info mr-4">
              <div class="text-subtitle-1">{{ currentTrack.title }}</div>
              <div class="text-caption">{{ currentTrack.artist }}</div>
              <div class="d-flex mt-1">
                <v-btn 
                  icon 
                  size="small" 
                  variant="text" 
                  :color="currentTrack.isLiked ? 'pink' : ''"
                  @click.stop="toggleLike(currentTrack)"
                >
                  <v-icon>mdi-heart</v-icon>
                </v-btn>
                <v-btn 
                  icon 
                  size="small" 
                  variant="text" 
                  :color="currentTrack.isFavorite ? 'amber' : ''"
                  @click.stop="toggleFavorite(currentTrack)"
                >
                  <v-icon>mdi-star</v-icon>
                </v-btn>
              </div>
            </div>
            
            <div class="player-controls flex-grow-1">
              <div class="d-flex justify-center align-center mb-2">
                <v-btn icon="mdi-shuffle-variant" variant="text" 
                  :color="isShuffleOn ? 'primary' : ''" @click="toggleShuffle"></v-btn>
                <v-btn icon="mdi-skip-previous" variant="text" @click="prevTrack"></v-btn>
                <v-btn icon="mdi-play" variant="text" size="large" v-if="!isPlaying" @click="togglePlay"></v-btn>
                <v-btn icon="mdi-pause" variant="text" size="large" v-else @click="togglePlay"></v-btn>
                <v-btn icon="mdi-skip-next" variant="text" @click="nextTrack"></v-btn>
                <v-btn icon="mdi-repeat" variant="text" 
                  :color="isRepeatOn ? 'primary' : ''" @click="toggleRepeat"></v-btn>
              </div>
              
              <div class="d-flex align-center">
                <span class="time mr-2">{{ formatTime(currentTime) }}</span>
                <v-slider
                  v-model="currentTime"
                  :max="duration"
                  @update:modelValue="seekAudio"
                  hide-details
                  class="progress-slider"
                ></v-slider>
                <span class="time ml-2">{{ formatTime(duration) }}</span>
              </div>
            </div>
            
            <div class="volume-control ml-4">
              <v-btn icon="mdi-volume-high" variant="text" v-if="volume > 0.5" @click="toggleMute"></v-btn>
              <v-btn icon="mdi-volume-medium" variant="text" v-else-if="volume > 0" @click="toggleMute"></v-btn>
              <v-btn icon="mdi-volume-off" variant="text" v-else @click="toggleMute"></v-btn>
              <v-slider
                v-model="volume"
                min="0"
                max="1"
                step="0.01"
                @update:modelValue="setVolume"
                hide-details
                class="volume-slider"
              ></v-slider>
            </div>
          </div>
          
          <audio 
            ref="audioPlayer" 
            :src="getAudioUrl(currentTrack)" 
            @timeupdate="updateProgress"
            @loadedmetadata="setDuration"
            @ended="handleTrackEnd"
          ></audio>
        </v-sheet>
      </v-container>
    </v-main>
  </v-app>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue';
import api from '@/utils/api';

// Refs
const currentTrack = ref(null);
const isPlaying = ref(false);
const currentTime = ref(0);
const duration = ref(0);
const volume = ref(0.7);
const previousVolume = ref(0.7);
const recentTracks = ref([]);
const favoriteAlbums = ref([]);
const featuredTrack = ref(null);
const isShuffleOn = ref(false);
const isRepeatOn = ref(false);
const playQueue = ref([]);
const originalQueueOrder = ref([]);
const audioPlayer = ref(null);
const currentUser = ref(null);

const loading = ref({
  recentTracks: false,
  newReleases: false,
  favorites: false
});

const newReleases = ref([]);

// Helper functions
const formatDate = (dateString) => {
  const options = { year: 'numeric', month: 'short', day: 'numeric' };
  return new Date(dateString).toLocaleDateString(undefined, options);
};

const formatTime = (seconds) => {
  if (isNaN(seconds)) return "0:00";
  const minutes = Math.floor(seconds / 60);
  const remainingSeconds = Math.floor(seconds % 60);
  return `${minutes}:${remainingSeconds < 10 ? '0' : ''}${remainingSeconds}`;
};

const getImageUrl = (image) => {
  if (!image) return getFallbackImage(0);
  if (typeof image === 'string' && image.startsWith('data:')) return image;
  if (typeof image === 'string' && image.startsWith('http')) return image;
  return `data:image/jpeg;base64,${image}`;
};

const getAudioUrl = (track) => {
  if (!track?.audio) return '';
  if (typeof track.audio === 'string' && track.audio.startsWith('data:')) return track.audio;
  if (typeof track.audio === 'string' && track.audio.startsWith('http')) return track.audio;
  return `data:audio/mp3;base64,${track.audio}`;
};

const getFallbackImage = (index) => {
  const images = [
    "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=150",
    "https://images.unsplash.com/photo-1526170375885-4d8ecf77b99f?w=150",
    "https://images.unsplash.com/photo-1544785349-c4a5301826fd?w=150"
  ];
  return images[index] || "https://images.unsplash.com/photo-1507874457470-272b3c8d8ee2?w=150";
};

const handleImageError = (event) => {
  event.target.src = getFallbackImage(0); 
};

// Data fetching
const fetchAllData = async () => {
  try {
    await Promise.all([
      fetchRecentTracks(),
      fetchNewReleases(),
      fetchFavorites()
    ]);
  } catch (error) {
    console.error('Error fetching data:', error);
  }
};

const fetchRecentTracks = async () => {
  try {
    loading.value.recentTracks = true;
    const [tracksResponse, likesResponse, favoritesResponse] = await Promise.all([
      api.getAllMusic(),
      api.getAllLiked(),
      api.getAllFavorites()
    ]);
    
    recentTracks.value = (tracksResponse?.slice(0, 10) || []);
    
    recentTracks.value.forEach(track => {
      const like = likesResponse?.find(l => l.music_id === track.music_id);
      track.isLiked = !!like;
      track.like_id = like?.id;
      
      const favorite = favoritesResponse?.find(f => f.music_id === track.music_id);
      track.isFavorite = !!favorite;
      track.favorite_id = favorite?.id;
    });
    
    if (recentTracks.value.length > 0 && !featuredTrack.value) {
      featuredTrack.value = recentTracks.value[Math.floor(Math.random() * recentTracks.value.length)];
    }
  } catch (error) {
    console.error('Error fetching recent tracks:', error);
    recentTracks.value = [
      {
        music_id: '1',
        title: 'Sample Track',
        artist: 'Sample Artist',
        album: 'Sample Album',
        image: getFallbackImage(0),
        audio: '',
        isLiked: false,
        isFavorite: false
      }
    ];
  } finally {
    loading.value.recentTracks = false;
  }
};

const fetchNewReleases = async () => {
  try {
    loading.value.newReleases = true;
    const response = await api.exploreSpotify('new_releases', 8);
    
    if (response?.albums) {
      newReleases.value = response.albums.items.map(album => ({
        id: album.id,
        title: album.name,
        artist: album.artists.map(a => a.name).join(', '),
        image: album.images[0]?.url,
        release_date: album.release_date,
        hover: false,
        tracks: []
      }));
    } else {
      newReleases.value = [
        {
          id: 'fallback1',
          title: 'Sample Album',
          artist: 'Sample Artist',
          image: getFallbackImage(0),
          release_date: '2023-01-01',
          hover: false,
          tracks: []
        }
      ];
    }
  } catch (error) {
    console.error('Error fetching new releases:', error);
  } finally {
    loading.value.newReleases = false;
  }
};

const fetchFavorites = async () => {
  try {
    loading.value.favorites = true;
    const response = await api.getAllFavorites();
    const favorites = response || [];
    
    const albumMap = new Map();
    favorites.forEach(fav => {
      if (!albumMap.has(fav.album)) {
        albumMap.set(fav.album, {
          album: fav.album,
          artist: fav.artist,
          image: fav.image,
          tracks: []
        });
      }
      albumMap.get(fav.album).tracks.push(fav);
    });
    
    favoriteAlbums.value = Array.from(albumMap.values()).slice(0, 4);
  } catch (error) {
    console.error('Error fetching favorites:', error);
    favoriteAlbums.value = [];
  } finally {
    loading.value.favorites = false;
  }
};

// Player controls
const playFeaturedTrack = () => {
  if (featuredTrack.value) {
    playTrack(featuredTrack.value);
  }
};

const playAlbum = (album) => {
  if (album.tracks && album.tracks.length > 0) {
    playQueue.value = [...album.tracks];
    originalQueueOrder.value = [...album.tracks];
    playTrack(playQueue.value[0]);
  }
};

const togglePlay = () => {
  if (!audioPlayer.value) return;

  if (isPlaying.value) {
    audioPlayer.value.pause();
    isPlaying.value = false;
  } else {
    audioPlayer.value.play()
      .then(() => isPlaying.value = true)
      .catch(error => {
        console.error("Playback failed:", error);
        isPlaying.value = false;
      });
  }
};

const updateProgress = () => {
  if (audioPlayer.value) {
    currentTime.value = audioPlayer.value.currentTime;
  }
};

const setDuration = () => {
  if (audioPlayer.value) {
    duration.value = audioPlayer.value.duration;
  }
};

const seekAudio = () => {
  if (audioPlayer.value) {
    audioPlayer.value.currentTime = currentTime.value;
  }
};

const setVolume = () => {
  if (audioPlayer.value) {
    audioPlayer.value.volume = volume.value;
  }
};

const toggleShuffle = () => {
  isShuffleOn.value = !isShuffleOn.value;

  if (playQueue.value.length > 0) {
    if (isShuffleOn.value) {
      if (originalQueueOrder.value.length === 0) {
        originalQueueOrder.value = [...playQueue.value];
      }
      const currentIndex = playQueue.value.findIndex(t => t.music_id === currentTrack.value?.music_id);
      let tracksToShuffle = [...playQueue.value];
      if (currentIndex !== -1) {
        const [currentTrack] = tracksToShuffle.splice(currentIndex, 1);
        tracksToShuffle = tracksToShuffle.sort(() => Math.random() - 0.5);
        tracksToShuffle.unshift(currentTrack);
      } else {
        tracksToShuffle = tracksToShuffle.sort(() => Math.random() - 0.5);
      }
      playQueue.value = tracksToShuffle;
    } else {
      playQueue.value = [...originalQueueOrder.value];
      originalQueueOrder.value = [];
    }
  }
};

const playTrack = (track, list = null) => {
  if (!track) return;

  if (list && list.length > 0) {
    playQueue.value = [...list];
    originalQueueOrder.value = [...list];
  }
  else if (playQueue.value.length === 0) {
    playQueue.value = [...recentTracks.value];
    originalQueueOrder.value = [...recentTracks.value];
  }

  currentTrack.value = track;

  nextTick(() => {
    if (audioPlayer.value) {
      audioPlayer.value.currentTime = 0;
      audioPlayer.value.play()
        .then(() => isPlaying.value = true)
        .catch(error => {
          console.error("Playback failed:", error);
          isPlaying.value = false;
        });
    }
  });
};

const prevTrack = () => {
  if (!currentTrack.value || !audioPlayer.value) return;

  if (audioPlayer.value.currentTime > 3) {
    audioPlayer.value.currentTime = 0;
    return;
  }

  const queue = playQueue.value.length > 0 ? playQueue.value : recentTracks.value;

  if (queue.length < 2) return;

  const currentIndex = queue.findIndex(t => t.music_id === currentTrack.value.music_id);

  if (currentIndex <= 0) {
    if (isRepeatOn.value) {
      playTrack(queue[queue.length - 1]);
    }
    return;
  }

  playTrack(queue[currentIndex - 1]);
};

const nextTrack = () => {
  if (!currentTrack.value) return;

  const queue = playQueue.value.length > 0 ? playQueue.value : recentTracks.value;

  if (queue.length < 2) return;

  const currentIndex = queue.findIndex(t => t.music_id === currentTrack.value.music_id);

  if (currentIndex === -1 || currentIndex >= queue.length - 1) {
    if (isRepeatOn.value) {
      playTrack(queue[0]);
    }
    return;
  }

  playTrack(queue[currentIndex + 1]);
};

const handleTrackEnd = () => {
  if (isRepeatOn.value && audioPlayer.value) {
    audioPlayer.value.currentTime = 0;
    audioPlayer.value.play();
  } else {
    nextTrack();
  }
};

const toggleRepeat = () => {
  isRepeatOn.value = !isRepeatOn.value;
};

const toggleMute = () => {
  if (volume.value > 0) {
    previousVolume.value = volume.value;
    volume.value = 0;
  } else {
    volume.value = previousVolume.value || 0.7;
  }
  setVolume();
};

// Like/Favorite functionality
const toggleLike = async (track) => {
  try {
    if (track.isLiked) {
      await api.removeLiked(track.like_id);
      track.isLiked = false;
      track.like_id = null;
    } else {
      const response = await api.addLiked(currentUser.value.id, track.music_id);
      track.isLiked = true;
      track.like_id = response.id;
    }
  } catch (error) {
    console.error('Error toggling like:', error);
  }
};

const toggleFavorite = async (track) => {
  try {
    if (track.isFavorite) {
      await api.removeFavorite(track.favorite_id);
      track.isFavorite = false;
      track.favorite_id = null;
    } else {
      const response = await api.addFavorite(currentUser.value.id, track.music_id);
      track.isFavorite = true;
      track.favorite_id = response.id;
    }
  } catch (error) {
    console.error('Error toggling favorite:', error);
  }
};

// Initialize
onMounted(async () => {
  const userId = localStorage.getItem('userId');
  if (userId) {
    currentUser.value = await api.getUserById(userId);
  }
  fetchAllData();
});
</script>

<style scoped>
.glass-app {
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.1), rgba(255, 255, 255, 0));
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10p x);
}

.glass-main {
  background: url('https://source.unsplash.com/random/1920x1080/?music') no-repeat center center fixed;
  background-size: cover;
  min-height: 100vh;
}

.glass-panel {
  background: rgba(255, 255, 255, 0.15) !important;
  backdrop-filter: blur(10px) !important;
  -webkit-backdrop-filter: blur(10px) !important;
  border-radius: 12px !important;
  border: 1px solid rgba(255, 255, 255, 0.18) !important;
  box-shadow: 0 8px 32px 0 rgba(31, 38, 135, 0.15) !important;
}

.glass-card {
  background: rgba(255, 255, 255, 0.1) !important;
  backdrop-filter: blur(5px) !important;
  -webkit-backdrop-filter: blur(5px) !important;
  border-radius: 8px !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
  transition: all 0.3s ease;
  cursor: pointer;
}

.glass-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.2) !important;
}

.glass-table {
  background: rgba(255, 255, 255, 0.1) !important;
  backdrop-filter: blur(5px) !important;
  -webkit-backdrop-filter: blur(5px) !important;
}

.track-row {
  cursor: pointer;
  transition: background-color 0.2s;
}

.track-row:hover {
  background-color: rgba(255, 255, 255, 0.1) !important;
}

.hero {
  background: rgba(255, 255, 255, 0.2) !important;
}

.text-group {
  flex: 1;
  min-width: 50%;
}

.banner-img {
  border-radius: 8px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.2);
  flex: 1;
  max-width: 300px;
}

.audio-player {
  position: sticky;
  bottom: 20px;
  z-index: 100;
}

.player-controls {
  max-width: 600px;
  margin: 0 auto;
}

.progress-slider {
  flex-grow: 1;
}

.volume-control {
  display: flex;
  align-items: center;
  min-width: 150px;
}

.volume-slider {
  width: 100px;
  margin-left: 8px;
}

.time {
  font-size: 0.8rem;
  color: rgba(255, 255, 255, 0.7);
  min-width: 40px;
  text-align: center;
}

.track-actions {
  display: flex;
  gap: 4px;
}

.v-btn--icon.v-btn--density-default {
  height: 36px;
  width: 36px;
}

/* Responsive adjustments */
@media (max-width: 960px) {
  .hero {
    flex-direction: column;
    text-align: center;
  }
  
  .text-group {
    margin-bottom: 20px;
  }
  
  .banner-img {
    max-width: 100%;
  }
  
  .audio-player {
    padding: 12px !important;
  }
  
  .player-controls {
    order: 1;
    width: 100%;
    margin-top: 12px;
  }
  
  .volume-control {
    display: none;
  }
}

@media (max-width: 600px) {
  .v-card {
    width: 150px !important;
  }
  
  .v-img {
    height: 150px !important;
  }
  
  .text-subtitle-1 {
    font-size: 0.8rem !important;
  }
  
  .text-subtitle-2 {
    font-size: 0.7rem !important;
  }
  
  .audio-player {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .track-info {
    margin-left: 0;
    margin-top: 8px;
  }
}
</style>