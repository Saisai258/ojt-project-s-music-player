package com.OJTProject.API.Controller;

import com.OJTProject.API.Service.MusicInfoService;
import com.OJTProject.API.dto.MusicInfoDTO;
import com.OJTProject.API.entity.MusicInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/music")
public class MusicInfoController {

	@Autowired
	private MusicInfoService musicService;

	@GetMapping("/all")
    public ResponseEntity<List<MusicInfoDTO>> getAllMusic() {
        return ResponseEntity.ok(musicService.getAllMusicDTOs());
    }

	@PostMapping(value = "/save", consumes = "multipart/form-data")
	public ResponseEntity<MusicInfo> saveMusic(@RequestParam("title") String title,
			@RequestParam("artist") String artist, @RequestParam("album") String album,
			@RequestParam("image") MultipartFile image, @RequestParam("audio") MultipartFile audio) {

		try {
			MusicInfo music = new MusicInfo();
			music.setTitle(title);
			music.setArtist(artist);
			music.setAlbum(album);
			music.setImage(image.getBytes());
			music.setAudioData(audio.getBytes());

			MusicInfo saved = musicService.addMusic(music);
			return new ResponseEntity<>(saved, HttpStatus.CREATED);

		} catch (IOException e) {
			return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

		@PutMapping(value = "/update/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
		public ResponseEntity<MusicInfoDTO> updateMusic(@PathVariable("id") Integer id,
				@RequestParam("title") String title, @RequestParam("artist") String artist,
				@RequestParam(value = "album", required = false) String album,
				@RequestParam(value = "image", required = false) MultipartFile image,
				@RequestParam(value = "audio", required = false) MultipartFile audio) {

			try {
				MusicInfo existing = musicService.getMusicById(id);
				if (existing == null) {
					return ResponseEntity.notFound().build();
				}

				existing.setTitle(title);
				existing.setArtist(artist);
				if (album != null)
					existing.setAlbum(album);
				if (image != null && !image.isEmpty())
					existing.setImage(image.getBytes());
				if (audio != null && !audio.isEmpty())
					existing.setAudioData(audio.getBytes());

				MusicInfo updated = musicService.updateMusic(existing);
				return ResponseEntity.ok(musicService.convertToDTO(updated));
			} catch (IOException e) {
				return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
			}
		}

		@DeleteMapping("/delete/{id}")
		public ResponseEntity<String> deleteMusic(@PathVariable("id") Integer id) {
			try {
				boolean deleted = musicService.deleteMusic(id);
				return deleted ? ResponseEntity.ok("Music deleted successfully") : ResponseEntity.notFound().build();
			} catch (Exception e) {
				return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
						.body("Error deleting music: " + e.getMessage());
			}
	}
}
