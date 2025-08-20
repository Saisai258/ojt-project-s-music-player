<template>
  <v-app class="glass-app">
    <v-main class="glass-main">
      <v-container>
        <!-- Explore Hero -->
        <v-sheet class="glass-panel hero mb-8">
          <div class="d-flex flex-column flex-md-row align-center pa-8">
            <div class="text-group mr-md-8 mb-4 mb-md-0">
              <h1 class="text-h3 font-weight-bold mb-4">Explore Music</h1>
              <p class="text-h6 mb-6">Discover trending songs, albums, and playlists</p>
              <v-btn color="primary" size="x-large" prepend-icon="mdi-compass">Start Exploring</v-btn>
            </div>
            <v-img
              src="https://images.unsplash.com/photo-1526170375885-4d8ecf77b99f?w=500"
              class="banner-img"
              max-width="300"
              cover
            ></v-img>
          </div>
        </v-sheet>

        <!-- Trending Playlists -->
        <v-sheet class="glass-panel pa-6 mb-8">
          <div class="d-flex justify-space-between align-center mb-6">
            <h2 class="text-h5">🔥 Trending Playlists</h2>
            <v-btn variant="text" color="primary" @click="fetchTrending">Refresh</v-btn>
          </div>

          <v-slide-group show-arrows>
            <v-slide-group-item v-for="playlist in trendingPlaylists" :key="playlist.id">
              <v-card class="ma-2 glass-card" width="200" @click="openPlaylist(playlist)">
                <v-img :src="getImageUrl(playlist.image)" height="200" cover>
                  <v-overlay contained scrim="#00000060">
                    <v-btn icon="mdi-play" size="x-large" color="primary"></v-btn>
                  </v-overlay>
                </v-img>
                <v-card-title class="text-subtitle-1">{{ playlist.title }}</v-card-title>
                <v-card-subtitle>{{ playlist.creator }}</v-card-subtitle>
              </v-card>
            </v-slide-group-item>
          </v-slide-group>
        </v-sheet>

        <!-- New Releases -->
        <v-sheet class="glass-panel pa-6 mb-8">
          <div class="d-flex justify-space-between align-center mb-6">
            <h2 class="text-h5">🎵 New Releases</h2>
            <v-btn variant="text" color="primary" @click="fetchNewReleases">Refresh</v-btn>
          </div>

          <v-row>
            <v-col v-for="album in newReleases" :key="album.id" cols="6" sm="4" md="3">
              <v-card class="glass-card" @click="playAlbum(album)">
                <v-img :src="getImageUrl(album.image)" height="200" cover>
                  <v-overlay contained scrim="#00000060">
                    <v-btn icon="mdi-play" size="x-large" color="primary"></v-btn>
                  </v-overlay>
                </v-img>
                <v-card-title class="text-subtitle-1">{{ album.title }}</v-card-title>
                <v-card-subtitle>{{ album.artist }}</v-card-subtitle>
              </v-card>
            </v-col>
          </v-row>
        </v-sheet>

        <!-- Recommended Artists -->
        <v-sheet class="glass-panel pa-6 mb-8">
          <div class="d-flex justify-space-between align-center mb-6">
            <h2 class="text-h5">✨ Recommended Artists</h2>
            <v-btn variant="text" color="primary" @click="fetchArtists">Refresh</v-btn>
          </div>

          <v-slide-group show-arrows>
            <v-slide-group-item v-for="artist in recommendedArtists" :key="artist.id">
              <v-card class="ma-2 glass-card" width="180">
                <v-avatar size="150" class="mx-auto mt-4">
                  <v-img :src="getImageUrl(artist.image)" cover></v-img>
                </v-avatar>
                <v-card-title class="text-center">{{ artist.name }}</v-card-title>
              </v-card>
            </v-slide-group-item>
          </v-slide-group>
        </v-sheet>
      </v-container>
    </v-main>
  </v-app>
</template>

<script setup>
import { ref, onMounted } from "vue";

const trendingPlaylists = ref([]);
const newReleases = ref([]);
const recommendedArtists = ref([]);

const getImageUrl = (image) => {
  if (!image) return "https://images.unsplash.com/photo-1507874457470-272b3c8d8ee2?w=200";
  return image;
};

const fetchTrending = async () => {
  trendingPlaylists.value = [
    { id: 1, title: "Top Hits 2025", creator: "Spotify", image: "https://source.unsplash.com/random/300x300?party" },
    { id: 2, title: "Chill Vibes", creator: "Deezer", image: "https://source.unsplash.com/random/300x300?chill" },
  ];
};

const fetchNewReleases = async () => {
  newReleases.value = [
    { id: 1, title: "Future Sounds", artist: "DJ Nova", image: "https://source.unsplash.com/random/300x300?music" },
    { id: 2, title: "Golden Era", artist: "Retro Band", image: "https://source.unsplash.com/random/300x300?album" },
  ];
};

const fetchArtists = async () => {
  recommendedArtists.value = [
    { id: 1, name: "Ariana Sound", image: "https://source.unsplash.com/random/200x200?woman" },
    { id: 2, name: "Beat Maker", image: "https://source.unsplash.com/random/200x200?man" },
  ];
};

// 👇 Add this function to handle playlist clicks
const openPlaylist = (playlist) => {
  console.log("Opening playlist:", playlist);
  // Example: navigate to a playlist page
  // router.push({ name: "PlaylistDetail", params: { id: playlist.id } });
};

onMounted(() => {
  fetchTrending();
  fetchNewReleases();
  fetchArtists();
});
</script>


<style scoped>
/* ===========================
   Glass Effects & Layout
=========================== */
.glass-app {
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.1), rgba(255, 255, 255, 0));
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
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

/* ===========================
   Home & Loading
=========================== */
.home-view {
  display: flex;
  flex-direction: column;
  gap: 30px;
  padding: 20px;
  padding-bottom: 100px;
  color: white;
}

.loading-state {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  color: white;
  font-size: 1.2rem;
}

/* ===========================
   Banner
=========================== */
.banner {
  background: rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.15);
  padding: 25px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  transition: all 0.3s ease;
}

.banner:hover {
  transform: translateY(-5px);
  box-shadow: 0 12px 40px rgba(31, 38, 135, 0.2);
  border-color: rgba(255, 255, 255, 0.25);
}

.text-group {
  max-width: 60%;
  flex: 1;
  min-width: 50%;
}

.text-group h2 {
  font-size: 2rem;
  margin-bottom: 10px;
}

.text-group p {
  opacity: 0.8;
  margin-bottom: 20px;
  font-size: 14px;
}

.listen-now {
  margin-top: 10px;
  padding: 12px 25px;
  background: var(--primary-color, #1DB954);
  border: none;
  color: white;
  border-radius: 30px;
  cursor: pointer;
  font-weight: 600;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(29, 185, 84, 0.3);
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.listen-now:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(29, 185, 84, 0.4);
  background: rgba(29, 185, 84, 0.9);
}

.banner-img {
  width: 150px;
  height: 150px;
  border-radius: 12px;
  object-fit: cover;
  border: 1px solid rgba(255, 255, 255, 0.2);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.2);
  flex: 1;
  max-width: 300px;
}

/* ===========================
   Favorites
=========================== */
.favorites h3 {
  font-size: 1.5rem;
  margin-bottom: 15px;
}

.album-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
  gap: 20px;
}

.album-card {
  background: rgba(255, 255, 255, 0.05);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border-radius: 12px;
  padding: 15px;
  text-align: center;
  transition: all 0.3s ease;
  cursor: pointer;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.album-card:hover {
  transform: translateY(-5px);
  background: rgba(255, 255, 255, 0.1);
  box-shadow: 0 12px 40px rgba(31, 38, 135, 0.15);
  border-color: rgba(255, 255, 255, 0.2);
}

.album-card img {
  width: 100%;
  border-radius: 8px;
  margin-bottom: 12px;
  aspect-ratio: 1/1;
  object-fit: cover;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.album-card h4 {
  font-size: 14px;
  margin-bottom: 5px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.album-card p {
  font-size: 12px;
  opacity: 0.7;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* ===========================
   Recently Added
=========================== */
.recently-played {
  margin-top: 30px;
  padding: 16px;
  color: white;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.refresh-btn {
  background: transparent;
  border: none;
  color: var(--primary-color, #1DB954);
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 14px;
  transition: opacity 0.2s;
}

.refresh-btn:hover {
  opacity: 0.8;
}

.track-table {
  background: rgba(255, 255, 255, 0.05);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  overflow: hidden;
}

table {
  width: 100%;
  border-collapse: collapse;
}

th {
  text-align: left;
  padding: 12px 16px;
  font-weight: 500;
  border-bottom: 1px solid rgba(255, 255, 255, 0.2);
}

td {
  padding: 12px 16px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.track-row {
  cursor: pointer;
  transition: background-color 0.2s;
}

.track-row:hover {
  background-color: rgba(255, 255, 255, 0.08);
}

.track-info-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.track-image {
  width: 40px;
  height: 40px;
  border-radius: 4px;
  object-fit: cover;
}

.track-actions {
  display: flex;
  gap: 8px;
}

.action-btn {
  background: transparent;
  border: none;
  color: rgba(255, 255, 255, 0.6);
  cursor: pointer;
  font-size: 16px;
  transition: all 0.2s;
}

.action-btn:hover {
  transform: scale(1.1);
}

.action-btn.active {
  color: var(--primary-color, #1DB954);
}

/* ===========================
   Audio Player
=========================== */
.audio-player-glass {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: rgba(30, 30, 30, 0.95);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  padding: 12px 20px;
  display: flex;
  align-items: center;
  color: white;
  z-index: 100;
}

.player-section {
  display: flex;
  align-items: center;
  gap: 15px;
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
}

.album-art {
  width: 50px;
  height: 50px;
  border-radius: 4px;
  object-fit: cover;
  flex-shrink: 0;
}

.controls {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
}

.icon-btn {
  background: transparent;
  border: none;
  color: white;
  cursor: pointer;
  padding: 8px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
  width: 40px;
  height: 40px;
}

.icon-btn:hover {
  background: rgba(255, 255, 255, 0.1);
  transform: scale(1.1);
}

.icon-btn.active {
  color: var(--primary-color, #1DB954);
}

.play-pause {
  background: white;
  color: black;
  width: 48px;
  height: 48px;
}

.play-pause:hover {
  background: rgba(255, 255, 255, 0.9);
  transform: scale(1.05);
}

.progress-bar,
.progress-slider {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-grow: 1;
  min-width: 200px;
}

.progress-slider {
  flex-grow: 1;
  height: 4px;
  cursor: pointer;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 2px;
}

.progress-slider::-webkit-slider-thumb {
  -webkit-appearance: none;
  width: 12px;
  height: 12px;
  background: var(--primary-color, #1DB954);
  border-radius: 50%;
  cursor: pointer;
}

.volume-control {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 120px;
}

.volume-slider {
  width: 80px;
  height: 4px;
  cursor: pointer;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 2px;
}

.volume-slider::-webkit-slider-thumb {
  -webkit-appearance: none;
  width: 12px;
  height: 12px;
  background: var(--primary-color, #1DB954);
  border-radius: 50%;
  cursor: pointer;
}

.time {
  font-size: 12px;
  width: 40px;
  text-align: center;
  opacity: 0.7;
}

/* ===========================
   Responsive
=========================== */
@media (max-width: 1024px) {
  .banner {
    padding: 20px;
  }
  .banner-img {
    width: 120px;
    height: 120px;
  }
  .text-group h2 {
    font-size: 1.8rem;
  }
}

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

@media (max-width: 768px) {
  .banner {
    flex-direction: column;
    text-align: center;
    gap: 20px;
  }
  .text-group {
    max-width: 100%;
  }
  .album-grid {
    grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
  }
  .player-section {
    flex-wrap: wrap;
    gap: 10px;
    padding-bottom: 10px;
  }
  .progress-bar {
    order: 1;
    width: 100%;
    margin-top: 10px;
  }
  
  /* Adjust recently added table for mobile */
  .track-info-cell span {
    display: none;
  }
  th:nth-child(4), td:nth-child(4) {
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
  
  /* Further adjust recently added table for small screens */
  th:nth-child(3), td:nth-child(3) {
    display: none;
  }
}

@media (max-width: 480px) {
  .banner {
    padding: 15px;
  }
  .text-group h2 {
    font-size: 1.5rem;
  }
  .album-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .audio-player-glass {
    padding: 10px 15px;
  }
  .track-info {
    min-width: 120px;
  }
  .volume-bar {
    display: none;
  }
}
</style>