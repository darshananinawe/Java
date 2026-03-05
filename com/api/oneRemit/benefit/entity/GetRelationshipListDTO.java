package com.api.oneRemit.benefit.entity;

import com.api.oneRemit.benefit.validations.Mandatory;

public class GetRelationshipListDTO {

	
	@Mandatory(message = "relations is mandatory field")
	String relations;

	public String getRelations() {
		return relations;
	}

	public void setRelations(String relations) {
		this.relations = relations;
	}

	@Override
	public String toString() {
		return "GetRelationshipListDTO [relations=" + relations + "]";
	}

	
	
	
	
}
