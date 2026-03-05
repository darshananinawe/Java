package com.api.remitGuru.webapi.entity;

public class SenderACHAccountAddResponseDTO extends RemitAPIResponseDTO {

	private String ACHAccId;
	private String processType; 

	public String getProcessType() {
		return processType;
	}

	public void setProcessType(String processType) {
		this.processType = processType;
	}

	public String getACHAccId() {
		return ACHAccId;
	}

	public void setACHAccId(String aCHAccId) {
		ACHAccId = aCHAccId;
	}

	@Override
	public String toString() {
		return "SenderACHAccountAddResponse [ACHAccId=" + ACHAccId + " processType= "+ processType + "]";
	}
}
