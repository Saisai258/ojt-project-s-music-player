package com.OJTProject.API.dto;

public class PlaylistFolderDTO {
	private Integer folderId;
    private String folderName;
    private Integer userId;

    public PlaylistFolderDTO(Integer folderId,String folderName, Integer userId) {
        this.folderId = folderId;
    	this.folderName = folderName;
        this.userId = userId;
    }

    public String getFolderName() {
        return folderName;
    }

    public Integer getUserId() {
        return userId;
    }

	public Integer getFolderId() {
		return folderId;
	}

	public void setFolderId(Integer folderId) {
		this.folderId = folderId;
	}
}
