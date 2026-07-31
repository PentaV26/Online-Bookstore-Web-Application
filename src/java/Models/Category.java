package Models;

/**
 * Model ánh xạ bảng Categories trong Database.
 * Author: Nhat Minh (book-management module)
 */
public class Category {

    private long id;
    private String name;
    private String slug;
    private String description;

    // ==================== Constructors ====================

    public Category() {
    }

    public Category(long id, String name, String slug, String description) {
        this.id = id;
        this.name = name;
        this.slug = slug;
        this.description = description;
    }

    // ==================== Getters & Setters ====================

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "Category{id=" + id + ", name='" + name + "'}";
    }
}
