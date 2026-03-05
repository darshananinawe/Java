package com.api.oneRemit.webapi.entity;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;

@XmlAccessorType(XmlAccessType.FIELD)
public class UserDataListRequestDTO extends RemitAPIRequestDTO {

	@XmlElement(nillable = true)
	private String favouriteFlag;
	@XmlElement(nillable = true)
	private String startIndex;
	@XmlElement(nillable = true)
	private String recordsPerRequest;
	@XmlElement(nillable = true)
	private String search;
	@XmlElement(nillable = true)
	private String keyword;
	@XmlElement(nillable = true)
	private String statusFlag;

	public String getFavouriteFlag() {
		return favouriteFlag;
	}

	public void setFavouriteFlag(String favouriteFlag) {
		this.favouriteFlag = favouriteFlag;
	}

	public String getStartIndex() {
		return startIndex;
	}

	public void setStartIndex(String startIndex) {
		this.startIndex = startIndex;
	}

	public String getRecordsPerRequest() {
		return recordsPerRequest;
	}

	public void setRecordsPerRequest(String recordsPerRequest) {
		this.recordsPerRequest = recordsPerRequest;
	}

	public String getSearch() {
		return search;
	}

	public void setSearch(String search) {
		this.search = search;
	}

	public String getKeyword() {
		return keyword;
	}

	public void setKeyword(String keyword) {
		this.keyword = keyword;
	}

	public final String getStatusFlag() {
		return statusFlag;
	}

	public final void setStatusFlag(String statusFlag) {
		this.statusFlag = statusFlag;
	}

	@Override
	public String toString() {
		return "UserDataListRequestDTO [favouriteFlag=" + favouriteFlag + ", startIndex=" + startIndex
				+ ", recordsPerRequest=" + recordsPerRequest + ", search=" + search + ", keyword=" + keyword
				+ ", statusFlag=" + statusFlag + "]";
	}

}
