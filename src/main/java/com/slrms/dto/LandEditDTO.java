package com.slrms.dto;

import jakarta.validation.constraints.Size;

public class LandEditDTO {

    @Size(max = 1000, message = "Description cannot exceed 1000 characters.")
    private String propertyDescription;

    private boolean isPublic;

    public LandEditDTO() {}

    public LandEditDTO(String propertyDescription, boolean isPublic) {
        this.propertyDescription = propertyDescription;
        this.isPublic = isPublic;
    }

    public String getPropertyDescription() { return propertyDescription; }
    public void setPropertyDescription(String propertyDescription) { this.propertyDescription = propertyDescription; }

    public boolean isPublic() { return isPublic; }
    public void setPublic(boolean aPublic) { isPublic = aPublic; }
}
