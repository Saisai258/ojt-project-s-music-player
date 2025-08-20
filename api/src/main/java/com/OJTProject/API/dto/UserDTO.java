package com.OJTProject.API.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserDTO {
	private Integer userId;
    private String name;
    private String email;
    private String role;
    
    public UserDTO(int userId2, String name2, String email2, String role2) {
		// TODO Auto-generated constructor stub
    	this.userId=userId2;
    	this.name=name2;
    	this.email=email2;
    	this.role=role2;
	}
}
