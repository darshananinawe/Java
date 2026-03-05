package com.api.remitGuru.webapi.entity;

import java.util.Map;

public class CustSessionEventReqDTO extends RemitAPIRequestDTO {
	
    private String custId;
    private String eventName;
    private String pageName;
    private String pageCode;
    private String eventType;
    private String timestamp;
    private Map<String, String> additionalData;

   
    public String getCustId() {
        return custId;
    }

    public void setCustId(String custId) {
        this.custId = custId;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public String getPageName() {
        return pageName;
    }

    public void setPageName(String pageName) {
        this.pageName = pageName;
    }

    public String getPageCode() {
        return pageCode;
    }

    public void setPageCode(String pageCode) {
        this.pageCode = pageCode;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(String timestamp) {
		this.timestamp = timestamp;
	}

	public Map<String, String> getAdditionalData() {
        return additionalData;
    }

    public void setAdditionalData(Map<String, String> additionalData) {
        this.additionalData = additionalData;
    }

	@Override
	public String toString() {
		return "CustSessionEventReqDTO [custId=" + custId + ", eventName=" + eventName + ", pageName=" + pageName
				+ ", pageCode=" + pageCode + ", eventType=" + eventType + ", timestamp=" + timestamp
				+ ", additionalData=" + additionalData + "]";
	}

	

}
