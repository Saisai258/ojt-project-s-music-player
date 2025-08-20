const LOGIN_URL = "http://localhost:8082/api/auth/login";
const PLAYLIST_FOLDER_URL = "http://localhost:8082/playlist-folder";
const USER_PLAYLIST_URL = "http://localhost:8082/user-playlist";
const FAVORITES_URL = "http://localhost:8082/favorites";
const LIKED_URL = "http://localhost:8082/liked";

const BASE_URL = "http://localhost:8082/user";
const MUSIC_URL = "http://localhost:8082/music";
// Add to your api.js file
async function exploreSpotify() {
  try {
    const response = await fetch('http://localhost:8082/api/spotify/explore', {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
      }
    });
    
    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`);
    }
    
    return await response.json();
  } catch (error) {
    console.error('Explore Spotify error:', error);
    throw error;
  }
}

// Don't forget to export it
async function getAllUsers() {
  try {
    const response = await fetch(`${BASE_URL}/getAll`);
    if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);
    const data = await response.json();
    console.log('Raw API data:', data); // Debug log
    return data;
  } catch (error) {
    console.error('Get all users error:', error);
    throw error;
  }
}

async function deleteUser(id) {
  try {
    const response = await fetch(`${BASE_URL}/delete/${id}`, {
      method: 'DELETE'
    });
    
    if (!response.ok) {
      const error = await response.json();
      throw new Error(error.message || 'Failed to delete user');
    }
    
    return await response.json();
  } catch (error) {
    console.error('Delete error:', error);
    throw error;
  }
}

// Music operations
async function getAllMusic() {
  try {
    const response = await fetch(`${MUSIC_URL}/all`);
    if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);
    return await response.json();
  } catch (error) {
    console.error('Get music error:', error);
    throw error;
  }
}

async function saveMusic(formData) {
  try {
    const response = await fetch(`${MUSIC_URL}/save`, {
      method: 'POST',
      body: formData
    });
    if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);
    return await response.json();
  } catch (error) {
    console.error('Save music error:', error);
    throw error;
  }
}

async function updateMusic(id, formData) {
  try {
    const response = await fetch(`${MUSIC_URL}/update/${id}`, {
      method: 'PUT',
      body: formData
    });
    if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);
    return await response.json();
  } catch (error) {
    console.error('Update music error:', error);
    throw error;
  }
}

async function deleteMusic(id) {
  try {
    const response = await fetch(`${MUSIC_URL}/delete/${id}`, {
      method: 'DELETE'
    });
    if (!response.ok) {
      const errorData = await response.json();
      throw new Error(errorData.message || 'Failed to delete music');
    }
    return true;
  } catch (error) {
    console.error('Delete music error:', error);
    throw error;
  }
}

/**
 * User authentication
 */
async function login(credentials) {
  try {
    const response = await fetch(LOGIN_URL, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(credentials),
    });
    if (!response.ok) {
      const errorData = await response.json();
      throw new Error(errorData.message || 'Login failed');
    }
    return await response.json();
  } catch (error) {
    console.error('Login error:', error);
    throw error;
  }
}

/**
 * User operations
 */
async function getUserById(id) {
  try {
    const response = await fetch(`${BASE_URL}/getById/${id}`);
    if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);
    return await response.json();
  } catch (error) {
    console.error('Get user error:', error);
    return null;
  }
}


async function saveUser(formData) {
  try {
    const response = await fetch(`${BASE_URL}/save`, {
      method: 'POST',
      body: formData // FormData automatically sets Content-Type to multipart/form-data
    });
    if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);
    return await response.json();
  } catch (error) {
    console.error('Save user error:', error);
    return null;
  }
}

async function updateUser(id, formData) {
  try {
    const response = await fetch(`${BASE_URL}/update/${id}`, {
      method: 'PUT',
      body: formData
    });
    if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);
    return await response.text();
  } catch (error) {
    console.error('Update user error:', error);
    return null;
  }
}

/**
 * Music operations
 */


/**
 * Playlist folder operations
 */
async function getAllPlaylistFolders() {
  try {
    const response = await fetch(`${PLAYLIST_FOLDER_URL}/all`);
    if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);
    return await response.json();
  } catch (error) {
    console.error('Get playlist folders error:', error);
    return null;
  }
}

async function addPlaylistFolder(folderName, userId) {
  try {
    const formData = new FormData();
    formData.append('folder_name', folderName);
    formData.append('user_id', userId);
    
    const response = await fetch(`${PLAYLIST_FOLDER_URL}/add`, {
      method: 'POST',
      body: formData
    });
    if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);
    return await response.json();
  } catch (error) {
    console.error('Add playlist folder error:', error);
    return null;
  }
}

async function removePlaylistFolder(id) {
  try {
    const response = await fetch(`${PLAYLIST_FOLDER_URL}/remove/${id}`, {
      method: 'DELETE'
    });
    if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);
    return await response.text();
  } catch (error) {
    console.error('Remove playlist folder error:', error);
    return null;
  }
}

/**
 * User playlist operations
 */
async function getAllUserPlaylists() {
  try {
    const response = await fetch(`${USER_PLAYLIST_URL}/all`);
    if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);
    return await response.json();
  } catch (error) {
    console.error('Get user playlists error:', error);
    return null;
  }
}

async function getUserPlaylistById(id) {
  try {
    const response = await fetch(`${USER_PLAYLIST_URL}/${id}`);
    if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);
    return await response.json();
  } catch (error) {
    console.error('Get user playlist error:', error);
    return null;
  }
}

async function addUserPlaylist(folderId, musicId) {
  try {
    const formData = new FormData();
    formData.append('folder_id', folderId);
    formData.append('music_id', musicId);
    
    const response = await fetch(`${USER_PLAYLIST_URL}/add`, {
      method: 'POST',
      body: formData
    });
    if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);
    return await response.json();
  } catch (error) {
    console.error('Add user playlist error:', error);
    return null;
  }
}

async function updateUserPlaylist(id, folderId, musicId) {
  try {
    const formData = new FormData();
    formData.append('folder_id', folderId);
    formData.append('music_id', musicId);
    
    const response = await fetch(`${USER_PLAYLIST_URL}/update/${id}`, {
      method: 'PUT',
      body: formData
    });
    if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);
    return await response.json();
  } catch (error) {
    console.error('Update user playlist error:', error);
    return null;
  }
}

async function deleteUserPlaylist(id) {
  try {
    const response = await fetch(`${USER_PLAYLIST_URL}/delete/${id}`, {
      method: 'DELETE'
    });
    if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);
    return await response.text();
  } catch (error) {
    console.error('Delete user playlist error:', error);
    return null;
  }
}

/**
 * Favorite operations
 */
async function getAllFavorites() {
  try {
    const response = await fetch(`${FAVORITES_URL}/all`);
    if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);
    return await response.json();
  } catch (error) {
    console.error('Get favorites error:', error);
    return null;
  }
}

async function addFavorite(userId, musicId) {
  try {
    const formData = new FormData();
    formData.append('user_id', userId);
    formData.append('music_id', musicId);
    
    const response = await fetch(`${FAVORITES_URL}/add`, {
      method: 'POST',
      body: formData
    });
    if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);
    return await response.json();
  } catch (error) {
    console.error('Add favorite error:', error);
    return null;
  }
}

/**
 * Liked operations
 */
async function getAllLiked() {
  try {
    const response = await fetch(`${LIKED_URL}/all`);
    if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);
    return await response.json();
  } catch (error) {
    console.error('Get liked items error:', error);
    return null;
  }
}

async function addLiked(userId, musicId) {
  try {
    const formData = new FormData();
    formData.append('user_id', userId);
    formData.append('music_id', musicId);
    
    const response = await fetch(`${LIKED_URL}/save`, {
      method: 'POST',
      body: formData
    });
    if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);
    return await response.json();
  } catch (error) {
    console.error('Add liked error:', error);
    return null;
  }
}

async function removeLiked(id) {
  try {
    if (!id || isNaN(id)) {
      throw new Error('Invalid like ID');
    }
    
    const response = await fetch(`${LIKED_URL}/remove/${id}`, {
      method: 'DELETE'
    });
    
    if (!response.ok) {
      const errorData = await response.json();
      throw new Error(errorData.message || 'Failed to remove like');
    }
    
    return await response.text();
  } catch (error) {
    console.error('Remove liked error:', error);
    throw error;
  }
}

async function removeFavorite(id) {
  try {
    if (!id || isNaN(id)) {
      throw new Error('Invalid favorite ID');
    }
    
    const response = await fetch(`${FAVORITES_URL}/remove/${id}`, {
      method: 'DELETE'
    });
    
    if (!response.ok) {
      const errorData = await response.json();
      throw new Error(errorData.message || 'Failed to remove favorite');
    }
    
    return await response.text();
  } catch (error) {
    console.error('Remove favorite error:', error);
    throw error;
  }
}

export default {
  // Auth
  login,
  
  // User
  getUserById,
  getAllUsers,
  saveUser,
  updateUser,
  deleteUser,
  
  // Music
  getAllMusic,
  saveMusic,
  updateMusic,
  deleteMusic,
  
  // Playlist Folder
  getAllPlaylistFolders,
  addPlaylistFolder,
  removePlaylistFolder,
  
  // User Playlist
  getAllUserPlaylists,
  getUserPlaylistById,
  addUserPlaylist,
  updateUserPlaylist,
  deleteUserPlaylist,
  
  // Favorites
  getAllFavorites,
  addFavorite,
  removeFavorite,
  
  // Liked
  getAllLiked,
  addLiked,
  removeLiked,
  exploreSpotify
};