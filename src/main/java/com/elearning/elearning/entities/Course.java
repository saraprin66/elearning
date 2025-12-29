package com.elearning.elearning.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name="courses")
public class Course {  
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable=false)
	private String title;
	
	@Column(columnDefinition="TEXT")
	private String description;
	private String category;
	private String difficulty;
	
	@ManyToOne(fetch=FetchType.LAZY)
	@JoinColumn(name="teacher_id", nullable=false)
	private User teacher;
	
	private LocalDateTime createdAt;
	 
	@OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<Module> modules = new ArrayList<>();
	 
	@PrePersist
	protected void onCreate() {
		createdAt = LocalDateTime.now();
	}
	
	// Constructeur par défaut OBLIGATOIRE
	public Course() {
	}
	
	// GETTERS
	public Long getId() {
		return id;
	}

	public String getTitle() {
		return title;
	}

	public String getDescription() {
		return description;
	}

	public String getCategory() {
		return category;
	}

	public String getDifficulty() {
		return difficulty;
	}

	public User getTeacher() {
		return teacher;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public List<Module> getModules() {
		return modules;
	}
	
	public void setId(Long id) {
		this.id = id;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public void setDifficulty(String difficulty) {
		this.difficulty = difficulty;
	}

	public void setTeacher(User teacher) {
		this.teacher = teacher;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public void setModules(List<Module> modules) {
		this.modules = modules;
	}
}