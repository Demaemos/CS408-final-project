package com.tylerandrews.lcg.model;
 
import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;
 
// LAYER: back end | model | Stores platform names and their game relationships.
/**
 * Represents the Platform data stored and used by the application.
 */
@Entity
@Table(name = "platforms")
public class Platform {
 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
 
    @Column(nullable = false, unique = true)
    private String name;
 
    @ManyToMany(mappedBy = "platforms")
    private Set<Game> games = new HashSet<>();
 
    public Platform() {}
    public Platform(String name) { this.name = name; }
 
    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Set<Game> getGames() { return games; }
}
 