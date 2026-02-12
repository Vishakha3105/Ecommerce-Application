package com.ecommerce.dto;

public class CategoryDTO {
    private Long id;
    private String name;
    private String description;
    private String parentCategoryName;
    private Boolean active;

    public CategoryDTO() {}

    public CategoryDTO(Long id, String name, String description, String parentCategoryName, Boolean active) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.parentCategoryName = parentCategoryName;
        this.active = active;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getParentCategoryName() { return parentCategoryName; }
    public void setParentCategoryName(String parentCategoryName) { this.parentCategoryName = parentCategoryName; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}
