package com.pg.leverx.RatingSystem.models.game;

import jakarta.persistence.*;

import java.util.*;

@Entity
public class Game {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String title;

    @Column(nullable = false)
    private String description;

    @ManyToMany
    @JoinTable(
            name = "game_game_category",
            joinColumns = @JoinColumn(name = "game_id"),
            inverseJoinColumns = @JoinColumn(name = "category_id")
    )
    private Set<GameCategory> categories = new HashSet<>();

    @OneToMany(mappedBy = "game")
    private List<GameObject> gameObjects = new ArrayList<>();

    protected Game() {
    }

    public Game(String title, String description) {
        this.title = title;
        this.description = description;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Set<GameCategory> getCategories() {
        return categories;
    }

    public void setCategories(Set<GameCategory> categories) {
        this.categories = categories;
    }

    public void addCategory(GameCategory category) {
        this.categories.add(category);
        category.getGames().add(this);
    }

    public List<GameObject> getGameObjects() {
        return gameObjects;
    }

    public void setGameObjects(List<GameObject> gameObjects) {
        this.gameObjects = gameObjects;
    }
}