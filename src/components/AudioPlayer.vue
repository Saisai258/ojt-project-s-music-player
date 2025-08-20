<template>
  <v-sheet class="glass-panel audio-player" v-if="currentTrack">
    <div class="d-flex align-center pa-4">

      <!-- Track Image -->
      <v-avatar size="60" class="mr-4">
        <v-img :src="getImageUrl(currentTrack.image)" cover />
      </v-avatar>

      <!-- Track Info -->
      <div class="track-info mr-4">
        <div class="text-subtitle-1">{{ currentTrack.title }}</div>
        <div class="text-caption">{{ currentTrack.artist }}</div>
        <div class="d-flex mt-1">
          <v-btn icon size="small" variant="text"
                 :color="currentTrack.isLiked ? 'pink' : ''"
                 @click.stop="$emit('toggle-like', currentTrack)">
            <v-icon>mdi-heart</v-icon>
          </v-btn>
          <v-btn icon size="small" variant="text"
                 :color="currentTrack.isFavorite ? 'amber' : ''"
                 @click.stop="$emit('toggle-favorite', currentTrack)">
            <v-icon>mdi-star</v-icon>
          </v-btn>
        </div>
      </div>

      <!-- Player Controls -->
      <div class="player-controls flex-grow-1">
        <div class="d-flex justify-center align-center mb-2">
          <v-btn icon="mdi-shuffle-variant" variant="text" 
                 :color="isShuffleOn ? 'primary' : ''"
                 @click="$emit('toggle-shuffle')" />
          <v-btn icon="mdi-skip-previous" variant="text" @click="$emit('prev-track')" />
          <v-btn icon="mdi-play" variant="text" size="large" v-if="!isPlaying" @click="$emit('toggle-play')" />
          <v-btn icon="mdi-pause" variant="text" size="large" v-else @click="$emit('toggle-play')" />
          <v-btn icon="mdi-skip-next" variant="text" @click="$emit('next-track')" />
          <v-btn icon="mdi-repeat" variant="text" 
                 :color="isRepeatOn ? 'primary' : ''"
                 @click="$emit('toggle-repeat')" />
        </div>

        <!-- Progress Bar -->
        <div class="d-flex align-center">
          <span class="time mr-2">{{ formatTime(currentTime) }}</span>
          <v-slider v-model="localCurrentTime" :max="duration"
                    @update:modelValue="seekAudio" hide-details class="progress-slider" />
          <span class="time ml-2">{{ formatTime(duration) }}</span>
        </div>
      </div>

      <!-- Volume Control -->
      <div class="volume-control ml-4">
        <v-btn icon="mdi-volume-high" variant="text" v-if="volume > 0.5" @click="$emit('toggle-mute')" />
        <v-btn icon="mdi-volume-medium" variant="text" v-else-if="volume > 0" @click="$emit('toggle-mute')" />
        <v-btn icon="mdi-volume-off" variant="text" v-else @click="$emit('toggle-mute')" />
        <v-slider v-model="localVolume" min="0" max="1" step="0.01"
                  @update:modelValue="$emit('update-volume', localVolume)" hide-details class="volume-slider" />
      </div>

    </div>

    <!-- Native Audio Element -->
    <audio ref="audioPlayer" :src="getAudioUrl(currentTrack)"
           @timeupdate="$emit('update-progress', $event)"
           @loadedmetadata="$emit('set-duration', $event)"
           @ended="$emit('track-ended')" />
  </v-sheet>
</template>

<script setup>
import { ref, watch } from 'vue';

const props = defineProps({
  currentTrack: Object,
  isPlaying: Boolean,
  currentTime: Number,
  duration: Number,
  volume: Number,
  isShuffleOn: Boolean,
  isRepeatOn: Boolean
});

const emit = defineEmits([
  'toggle-like', 'toggle-favorite', 'toggle-shuffle', 'toggle-play',
  'prev-track', 'next-track', 'toggle-repeat', 'toggle-mute',
  'update-volume', 'update-progress', 'set-duration', 'track-ended', 'seek-audio'
]);

const localVolume = ref(props.volume || 0.7);
const localCurrentTime = ref(props.currentTime || 0);

watch(() => props.volume, val => { localVolume.value = val; });
watch(() => props.currentTime, val => { localCurrentTime.value = val; });

// Helpers
const formatTime = seconds => {
  if (isNaN(seconds)) return '0:00';
  const minutes = Math.floor(seconds / 60);
  const secs = Math.floor(seconds % 60);
  return `${minutes}:${secs < 10 ? '0' : ''}${secs}`;
};

const getImageUrl = image => {
  if (!image) return 'https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=150';
  return typeof image === 'string' && image.startsWith('http') ? image : `data:image/jpeg;base64,${image}`;
};

const getAudioUrl = track => {
  if (!track?.audio) return '';
  return typeof track.audio === 'string' && track.audio.startsWith('http') ? track.audio : `data:audio/mp3;base64,${track.audio}`;
};

const seekAudio = () => {
  emit('seek-audio', localCurrentTime.value);
};
</script>

<style scoped>
.audio-player { position: sticky; bottom: 20px; z-index: 100; }
.player-controls { max-width: 600px; margin: 0 auto; }
.progress-slider { flex-grow: 1; }
.volume-control { display: flex; align-items: center; min-width: 150px; }
.volume-slider { width: 100px; margin-left: 8px; }
.time { font-size: 0.8rem; color: rgba(255, 255, 255, 0.7); min-width: 40px; text-align: center; }
</style>
