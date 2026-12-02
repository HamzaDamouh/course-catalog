package fr.etu.catalog;

/**
 * Un cours du catalogue (unité d'enseignement).
 */
public class Course {

    private String code;
    private String title;
    private int ects;
    private int semester;

    public Course() {
        // requis par Jackson
    }

    public Course(String code, String title, int ects, int semester) {
        this.code = code;
        this.title = title;
        this.ects = ects;
        this.semester = semester;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getEcts() {
        return ects;
    }

    public void setEcts(int ects) {
        this.ects = ects;
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        this.semester = semester;
    }
}
