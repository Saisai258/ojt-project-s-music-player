<template>
  <v-container class="d-flex justify-center align-center glass-background" style="height: 100vh;">
    <v-card class="login-card glass-blur" elevation="8" width="450">
      <v-card-title class="text-center text-h4 font-weight-bold text-contrast py-6">
        <v-icon large class="mr-2">mdi-account-circle</v-icon>
        Login
      </v-card-title>

      <v-alert v-if="error" type="error" dense class="mx-4 glass-blur-light">
        {{ errorMessage }}
      </v-alert>

      <v-form ref="form" @submit.prevent="handleLogin" class="px-4">
        <v-text-field v-model="credentials.email" label="Email" prepend-inner-icon="mdi-email" outlined dense
          color="primary" class="text-contrast" :rules="[
            v => !!v || 'Email is required',
            v => /.+@.+\..+/.test(v) || 'Email must be valid'
          ]" required></v-text-field>

        <v-text-field v-model="credentials.password" label="Password" prepend-inner-icon="mdi-lock" outlined dense
          color="primary" class="text-contrast" :rules="[v => !!v || 'Password is required']" type="password"
          required></v-text-field>

        <v-btn type="submit" color="primary" block class="mt-2 mb-4 glass-button" :loading="loading"
          :disabled="loading">
          <v-icon left>mdi-login</v-icon>
          Login
        </v-btn>

        <div class="text-center text-contrast mt-4">
          Don't have an account?
          <v-btn text color="primary" @click="$router.push('/register')" class="glass-button">Register</v-btn>
        </div>
      </v-form>
    </v-card>
  </v-container>
</template>

<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { useStore } from 'vuex';
import api from '@/utils/api';

const router = useRouter();
const store = useStore();
const form = ref(null);

const credentials = ref({
  email: '',
  password: ''
});
const loading = ref(false);
const error = ref(false);
const errorMessage = ref('');

async function handleLogin() {
  const { valid } = await form.value.validate();

  if (!valid) {
    error.value = true;
    errorMessage.value = 'Please fill in all required fields correctly';
    return;
  }

  try {
    loading.value = true;
    error.value = false;

    // Admin Login Check
    if (credentials.value.email === 'admin@gmail.com' &&
      credentials.value.password === 'admin123') {
      const adminUser = {
        id: 1,
        name: 'Admin',
        email: 'admin@gmail.com',
        role: 'admin',
        token: 'admin-token'
      };
      store.dispatch('login', {
        user: adminUser,
        token: 'admin-token'
      });
      router.push('/admin');
      return;
    }

    // Normal User Login - Make sure your API expects 'password' not 'pwd'
    const response = await api.login({
      email: credentials.value.email,
      password: credentials.value.password
    });

    if (response) {
      store.dispatch('login', {
        user: response,
        token: 'dummy-token' // assign some token or empty string
      });
      router.push('/');
    } else {
      throw new Error('Invalid login response');
    }

  } catch (err) {
    error.value = true;
    errorMessage.value = err.response?.data?.message || 'Invalid email or password';
    console.error("Login error:", err);
  } finally {
    loading.value = false;
  }
}
</script>

<style scoped>
/* Your existing styles remain unchanged */
.glass-background {
  background-image: url('https://source.unsplash.com/random/?music,abstract');
  background-size: cover;
  background-position: center;
  background-attachment: fixed;
}

.login-card {
  border-radius: 16px;
  overflow: hidden;
}

.glass-blur {
  background: rgba(255, 255, 255, 0.1) !important;
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2) !important;
}

.glass-blur-light {
  background: rgba(255, 255, 255, 0.15) !important;
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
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
  color: rgba(255, 255, 255, 0.8) !important;
}

.v-text-field>>>input {
  color: white !important;
}

.v-text-field>>>.v-icon {
  color: rgba(255, 255, 255, 0.8) !important;
}
</style>