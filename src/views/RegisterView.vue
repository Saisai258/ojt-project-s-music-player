<template>
  <v-container class="d-flex justify-center align-center glass-background" style="height: 100vh;">
    <v-card class="register-card glass-blur" elevation="8" width="500">
      <v-card-title class="text-center text-h4 font-weight-bold text-contrast py-6">
        <v-icon large class="mr-2">mdi-account-plus</v-icon>
        Register
      </v-card-title>

      <v-alert v-if="error" type="error" dense class="mx-4">
        {{ errorMessage }}
      </v-alert>

      <v-form ref="form" @submit.prevent="register" class="px-4">
        <div class="d-flex justify-center mb-4">
          <v-avatar size="120" class="profile-avatar">
            <v-img v-if="profileImage" :src="profileImage" alt="Profile" cover></v-img>
            <v-icon v-else size="60" dark>mdi-account-circle</v-icon>
            <v-btn fab small color="primary" class="avatar-upload-btn" @click="triggerFileInput">
              <v-icon dark>mdi-camera</v-icon>
            </v-btn>
          </v-avatar>
          <input ref="fileInput" type="file" accept="image/*" style="display: none" @change="handleFileUpload" />
        </div>

        <v-text-field v-model="user.name" label="Username" prepend-inner-icon="mdi-account" outlined dense
          color="primary" class="text-contrast" :rules="[v => !!v || 'Username is required']" required></v-text-field>

        <v-text-field v-model="user.email" label="Email" prepend-inner-icon="mdi-email" outlined dense color="primary"
          class="text-contrast" :rules="[
            v => !!v || 'Email is required',
            v => /.+@.+\..+/.test(v) || 'Email must be valid'
          ]" required></v-text-field>

        <v-text-field v-model="user.password" label="Password" prepend-inner-icon="mdi-lock" outlined dense color="primary"
          class="text-contrast" :rules="[
            v => !!v || 'Password is required',
            v => v.length >= 6 || 'Password must be at least 6 characters'
          ]" type="password" required></v-text-field>

        <v-text-field v-model="confirmPassword" label="Confirm Password" prepend-inner-icon="mdi-lock-check" outlined
          dense color="primary" class="text-contrast" :rules="[
            v => !!v || 'Please confirm password',
            () => confirmPassword === user.password || 'Passwords do not match'
          ]" type="password" required></v-text-field>

        <v-btn type="submit" color="primary" block class="mt-2 mb-4 glass-button" :loading="loading"
          :disabled="loading">
          <v-icon left>mdi-account-plus</v-icon>
          Register
        </v-btn>

        <div class="text-center text-contrast mt-4">
          Already have an account?
          <v-btn class="glass-button" text color="primary" @click="$router.push('/login')">Login</v-btn>
        </div>
      </v-form>
    </v-card>
  </v-container>
</template>

<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import api from '@/utils/api';

const router = useRouter();
const form = ref(null);
const fileInput = ref(null);
const user = ref({
  name: '',
  email: '',
  password: '',
  photo: null
});
const profileImage = ref(null);
const confirmPassword = ref('');
const loading = ref(false);
const error = ref(false);
const errorMessage = ref('');

function triggerFileInput() {
  fileInput.value.click();
}

function handleFileUpload(event) {
  const file = event.target.files[0];
  if (file) {
    // Validate file type
    if (!file.type.match('image.*')) {
      error.value = true;
      errorMessage.value = 'Please select an image file';
      return;
    }

    // Validate file size (e.g., 2MB max)
    if (file.size > 2 * 1024 * 1024) {
      error.value = true;
      errorMessage.value = 'Image size should be less than 2MB';
      return;
    }

    // Create a preview of the image
    const reader = new FileReader();
    reader.onload = (e) => {
      profileImage.value = e.target.result;
      user.value.photo = file; // Store the actual file for upload
    };
    reader.readAsDataURL(file);

    error.value = false;
  }
}

async function register() {
  const { valid } = await form.value.validate();

  if (!valid) {
    error.value = true;
    errorMessage.value = 'Please fix all validation errors';
    return;
  }

  try {
    loading.value = true;
    error.value = false;

    // Create FormData to handle file upload
    const formData = new FormData();
    formData.append('name', user.value.name);
    formData.append('email', user.value.email);
    formData.append('password', user.value.password);
    if (user.value.photo) {
      formData.append('photo', user.value.photo);
    }

    const response = await api.saveUser(formData);

    if (response) {
      router.push('/login');
    }
  } catch (err) {
    error.value = true;
    errorMessage.value = err.message || 'Registration failed. Please try again.';
    console.error("Registration error:", err);
  } finally {
    loading.value = false;
  }
}
</script>

<style scoped>
/* Your existing styles remain the same */
.glass-background {
  background-image: url('https://source.unsplash.com/random/?music,abstract');
  background-size: cover;
  background-position: center;
}

.register-card {
  border-radius: 16px;
  overflow: hidden;
}

.glass-blur {
  background: rgba(255, 255, 255, 0.15) !important;
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.18);
}

.glass-button {
  background: rgba(255, 255, 255, 0.1) !important;
  backdrop-filter: blur(5px);
  -webkit-backdrop-filter: blur(5px);
  transition: all 0.3s ease;
}

.glass-button:hover {
  background: rgba(255, 255, 255, 0.2) !important;
  transform: translateY(-1px);
}

.text-contrast {
  color: white;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.5);
}

.v-text-field--outlined>>>fieldset {
  border-color: rgba(255, 255, 255, 0.3) !important;
}

.v-text-field>>>.v-label {
  color: rgba(255, 255, 255, 0.7) !important;
}

.v-text-field>>>input {
  color: white !important;
}

.profile-avatar {
  position: relative;
  border: 3px solid rgba(255, 255, 255, 0.3);
  transition: all 0.3s ease;
}

.profile-avatar:hover {
  transform: scale(1.05);
  border-color: rgba(255, 255, 255, 0.6);
}

.avatar-upload-btn {
  position: absolute;
  bottom: 0;
  right: 0;
  transform: translate(25%, 25%);
  background: rgba(0, 0, 0, 0.6) !important;
}

.avatar-upload-btn:hover {
  background: rgba(0, 0, 0, 0.8) !important;
}
</style>