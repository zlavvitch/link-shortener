
package ru.mifi.model;

import java.util.UUID;

public class User {

    private UUID id;
    private String name;

    public User() {
    }

    public User(UUID id) {
        this.id = id;
        this.name = "User-" + id.toString().substring(0, 8);
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
