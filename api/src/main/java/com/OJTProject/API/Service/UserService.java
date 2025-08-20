package com.OJTProject.API.Service;

import java.util.List;

import com.OJTProject.API.entity.User;

public interface UserService {
	List<User> getAll();
	User getById(int id);
	boolean save(User new_user);
	boolean update(User updatedUser);
	boolean delete(int id);
	User loginCheck(String email, String pwd);
	}
