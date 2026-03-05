package com.api.oneRemit.benefit.entity;

public class AgentDTO {
	
    String agentCode;
    String agentName;
	public String getAgentCode() {
		return agentCode;
	}
	public void setAgentCode(String agentCode) {
		this.agentCode = agentCode;
	}
	public String getAgentName() {
		return agentName;
	}
	public void setAgentName(String agentName) {
		this.agentName = agentName;
	}
	@Override
	public String toString() {
		return "AgentDTO [agentCode=" + agentCode + ", agentName=" + agentName + "]";
	}
	
	

}
