package com.api.remitGuru.webapi.entity;

import java.util.Map;

public class EquitasIntegrationResponsetDTO extends RemitAPIResponseDTO{
	
	private Map<String, String> resultData;

	public Map<String, String> getResultData() {
		return resultData;
	}

	public void setResultData(Map<String, String> resMap) {
		this.resultData = resMap;
	}

	@Override
	public String toString() {
		return "EquitasIntegrationResponsetDTO [resultData=" + resultData + "]";
	}

}
