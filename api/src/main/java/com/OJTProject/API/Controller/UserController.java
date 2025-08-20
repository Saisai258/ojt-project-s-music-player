package com.OJTProject.API.Controller;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.OJTProject.API.LoginAccept;
import com.OJTProject.API.Service.UserService;
import com.OJTProject.API.dto.UserDTO;
import com.OJTProject.API.entity.User;
@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/user")
public class UserController {

	@Autowired
	UserService service;

	 @GetMapping("/getById/{id}")
	public ResponseEntity<User> getById(@PathVariable String id) {
	    try {
	        int userId = Integer.parseInt(id);
	        User user = service.getById(userId);
	        if (user == null) {
	            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
	        }
	        return new ResponseEntity<>(user, HttpStatus.OK);
	    } catch (NumberFormatException e) {
	        return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
	    }
	}

	@GetMapping("/getAll")
	public ResponseEntity<List<UserDTO>> getAllUsers() {
	    List<User> users = service.getAll();
	    List<UserDTO> userDTOs = users.stream()
	        .map(user -> new UserDTO( 
	            user.getUserId(),
	            user.getName(),
	            user.getEmail(),
	            user.getRole()
	        ))
	        .collect(Collectors.toList());
	    return ResponseEntity.ok(userDTOs);
	}

	@PostMapping(value = "/save", consumes = "multipart/form-data")
	public ResponseEntity<User> saveUser(
			@RequestParam("name") String name, 
			@RequestParam("email") String email,
			@RequestParam("password") String password, 
			@RequestParam("photo") MultipartFile photo) {
		try {
			// Validate file size (e.g., 5MB max)
			if (photo.getSize() > 5_242_880) {
				return new ResponseEntity<>(HttpStatus.PAYLOAD_TOO_LARGE);
			}

			User user = new User();
			user.setName(name);
			user.setEmail(email);
			user.setPassword(password);
			user.setPhoto(photo.getBytes());

			boolean result = service.save(user);
			if (result) {
				return new ResponseEntity<>(user, HttpStatus.CREATED);
			} else {
				return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
			}
		} catch (IOException e) {
			return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PutMapping(value = "/update/{id}", consumes = "multipart/form-data")
	public ResponseEntity<String> update(@PathVariable int id, @RequestParam("name") String name,
			@RequestParam("email") String email, @RequestParam("password") String password,
			@RequestParam("photo") MultipartFile photo) {

		try {
			User user = new User();
			user.setUserId(id);
			user.setName(name);
			user.setEmail(email);
			user.setPhoto(photo.getBytes());

			boolean result = service.update(user);

			if (!result) {
				return new ResponseEntity<>("Update failed: user not found", HttpStatus.BAD_REQUEST);
			}

			return new ResponseEntity<>("User updated successfully", HttpStatus.OK);

		} catch (IOException e) {
			return new ResponseEntity<>("Photo processing failed", HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@DeleteMapping("/delete/{id}")
	public ResponseEntity<String> delete(@PathVariable int id) {
	    try {
	        boolean result = service.delete(id);
	        if (result) {
	            return ResponseEntity.ok("User and all related data deleted successfully");
	        } else {
	            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
	        }
	    } catch (Exception e) {
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                .body("Error deleting user: " + e.getMessage());
	    }
	}

	@PostMapping("/check")
	public ResponseEntity<User> check(@RequestBody LoginAccept login) {
		User user = service.loginCheck(login.getEmail(), login.getPassword());
		if (user == null) {
			return new ResponseEntity<User>(user, HttpStatus.BAD_REQUEST);
		} else {
			return new ResponseEntity<User>(user, HttpStatus.OK);
		}
	}

	@RestController
	@RequestMapping("/api/auth")
	public class AuthController {

		@Autowired
		private UserService userService;
		
		@PostMapping("/login")
		public ResponseEntity<?> login(@RequestBody LoginAccept login) {
			User user = userService.loginCheck(login.getEmail(), login.getPassword());

			if (user == null) {
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Invalid username or password"));
			}

			// Generate fake token for now (use JWT later if needed)
			String fakeToken = "token-" + user.getUserId();

			return ResponseEntity.ok(Map.of(
				"user", user,
				"token", fakeToken
			));
		}

	}

}
